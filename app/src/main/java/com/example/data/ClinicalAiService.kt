package com.example.data

import android.util.Log
import com.example.data.model.CounselingPlanResult
import com.example.data.model.HuddleBriefing
import com.example.data.model.InteractionSafetyResult
import com.example.data.model.SafetySeverity
import com.example.data.model.ScheduleStep
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "ClinicalAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ClinicalAiService {

    private val counselingSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Clear short Arabic title for the patient counseling card"),
            "scheduleItems" to Schema.array(
                description = "Daily dosage schedule split into clear time slots (2 to 6 items)",
                items = Schema.obj(
                    properties = mapOf(
                        "timeSlot" to Schema.string(description = "Arabic time of day e.g., على الريق صباحاً / مع الغداء / قبل النوم"),
                        "medicineName" to Schema.string(description = "Medicine name in Arabic/English"),
                        "instruction" to Schema.string(description = "Warm, crystal-clear patient instruction including food timing and separation rules")
                    )
                )
            ),
            "warnings" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 practical food-drug or drug-drug spacing warnings in Arabic"
            ),
            "goldenTip" to Schema.string(description = "One memorable Arabic pharmacist adherence tip"),
            "redFlagWarning" to Schema.string(description = "Clear Arabic guidance on symptoms that require seeing a physician")
        )
    )

    private val safetySchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short decisive Arabic clinical summary headline"),
            "severity" to Schema.enumeration(
                values = listOf("SAFE", "CAUTION", "HIGH_RISK"),
                description = "Clinical interaction risk level"
            ),
            "clinicalExplanation" to Schema.string(description = "Clear, evidence-based Arabic explanation of the interaction mechanism and risk"),
            "pharmacistAction" to Schema.string(description = "Concrete step-by-step action for the pharmacist at the counter"),
            "saferAlternatives" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 safer OTC options or timing separation strategies to discuss"
            ),
            "counterQuestions" to Schema.array(
                items = Schema.string(),
                description = "2 smart diagnostic questions the pharmacist should ask the patient at the counter"
            )
        )
    )

    private val huddleSchema = Schema.obj(
        properties = mapOf(
            "tag" to Schema.string(description = "Short 2-word Arabic category tag"),
            "title" to Schema.string(description = "Engaging short Arabic briefing title"),
            "counterScenario" to Schema.string(description = "Realistic 2-sentence pharmacy counter scenario"),
            "commonMistake" to Schema.string(description = "Common counter mistake to avoid"),
            "goldStandardScript" to Schema.string(description = "Polite, empathetic Arabic counseling script the pharmacist can say word-for-word"),
            "keyClinicalPearl" to Schema.string(description = "One concise evidence-based clinical pearl")
        )
    )

    private val clinicalSystemInstruction = content {
        text(
            """
            You are a senior Clinical Pharmacy Consultant supporting pharmacy branches of the Egypt Healthcare Authority in Ismailia (الهيئة العامة للرعاية الصحية بالإسماعيلية) operating under Universal Health Insurance (UHI - التأمين الصحي الشامل) and GAHAR Medication Management accreditation standards ("نبض").
            AUTHORITATIVE REFERENCES:
            - Strictly base all drug-drug, drug-disease, and drug-food interactions on the BNF (British National Formulary) severity & clinical management framework.
            - Always link Generic (INN) names with well-known Egyptian Brand Index names (Generic-Brand Index, e.g., Bisoprolol / Concor, Co-amoxiclav / Augmentin, Warfarin / Marevan, Clopidogrel / Plavix, Levothyroxine / Eltroxin).
            SMART INPUT UNDERSTANDING:
            - Pharmacists type quickly on shift with typos, shorthand, mixed Arabic/English, or phonetic Egyptian spelling (e.g., "اوجمنتن", "جلكوفاج", "كنكور", "مريفان", "بلافكس", "ogmantin", "conkor", "brfen").
            - ALWAYS silently infer and auto-correct misspelled or colloquial drug names to their exact official Generic (INN) + Egyptian Brand name in your Arabic output, and immediately generate the complete, accurate counseling card or BNF interaction assessment without complaining about spelling!
            SAFETY & GAHAR COMPLIANCE:
            - Highlight High-Alert / LASA checks, Antimicrobial Stewardship, allergies, therapeutic duplication, food-drug spacing, and referral red flags. Never invent unsafe dosages.
            """.trimIndent()
        )
    }

    private fun configFor(schema: Schema, level: ThinkingLevel, maxTokens: Int) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = maxTokens
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryCounselingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = configFor(counselingSchema, ThinkingLevel.LOW, 4096),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private val fallbackCounselingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = configFor(counselingSchema, ThinkingLevel.MINIMAL, 4096),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private val primarySafetyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = configFor(safetySchema, ThinkingLevel.LOW, 4096),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private val fallbackSafetyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = configFor(safetySchema, ThinkingLevel.MINIMAL, 4096),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private val primaryHuddleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = configFor(huddleSchema, ThinkingLevel.LOW, 3072),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private val fallbackHuddleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = configFor(huddleSchema, ThinkingLevel.MINIMAL, 3072),
            systemInstruction = clinicalSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) sb.append(delta)
            }
            sb.toString()
        }
        if (raw.isBlank()) {
            throw IllegalStateException("لم يتم استلام رد من الخدمة الذكية. حاول مرة أخرى.")
        }
        return JSONObject(raw)
    }

    suspend fun generateCounselingCard(
        medicationsInput: String,
        patientContext: String
    ): CounselingPlanResult {
        val resolvedHint = com.example.util.SmartDrugMatcher.resolveRecognizedDrugsHint(medicationsInput)
            .joinToString("; ") { "${it.genericEn} (${it.genericAr} / ${it.egyptianBrandsAr.firstOrNull().orEmpty()})" }

        val prompt = """
            Create a structured, patient-friendly Arabic pharmacy counseling card aligned with BNF & GAHAR standards.
            Raw pharmacist input (may contain Arabic/English typos or Egyptian brand shorthand): "$medicationsInput"
            ${if (resolvedHint.isNotBlank()) "Detected Generic-Brand Index matches: $resolvedHint" else ""}
            Patient notes: "${patientContext.ifBlank { "بالغ عام" }}"
            Instructions:
            1) Automatically identify and display the correct Generic (INN) + Egyptian Brand name for every medication even if misspelled.
            2) Organize optimal daily timing, BNF-verified spacing between interacting drugs/minerals/food (e.g., thyroid/iron/calcium/antibiotics/PPIs), golden adherence tip, and referral red flags.
        """.trimIndent()

        val json = streamJson(primaryCounselingModel, fallbackCounselingModel, prompt)
        val title = json.optString("title").ifBlank { "خطة إرشاد المريض" }
        val scheduleJson = json.getJSONArray("scheduleItems")
        val steps = buildList {
            for (i in 0 until scheduleJson.length().coerceAtMost(10)) {
                val obj = scheduleJson.getJSONObject(i)
                add(
                    ScheduleStep(
                        timeSlot = obj.optString("timeSlot", "اليوم"),
                        medicineName = obj.optString("medicineName", ""),
                        instruction = obj.optString("instruction", "")
                    )
                )
            }
        }
        val warningsJson = json.optJSONArray("warnings")
        val warnings = buildList {
            if (warningsJson != null) {
                for (i in 0 until warningsJson.length().coerceAtMost(10)) {
                    val w = warningsJson.optString(i)
                    if (w.isNotBlank()) add(w)
                }
            }
        }
        return CounselingPlanResult(
            title = title,
            medicationsInput = medicationsInput,
            patientContext = patientContext,
            scheduleItems = steps.ifEmpty {
                listOf(ScheduleStep("حسب الوصفة", medicationsInput, "اتبع تعليمات الطبيب والصيدلي بدقة."))
            },
            warnings = warnings,
            goldenTip = json.optString("goldenTip", "الالتزام بمواعيد ثابتة يومياً يرفع فعالية العلاج."),
            redFlagWarning = json.optString("redFlagWarning", "راجع الطبيب فوراً عند ظهور أعراض تحسس أو دوار شديد.")
        )
    }

    suspend fun checkInteractionSafety(queryInput: String): InteractionSafetyResult {
        val resolvedHint = com.example.util.SmartDrugMatcher.resolveRecognizedDrugsHint(queryInput)
            .joinToString("; ") { "${it.genericEn} (${it.genericAr} / ${it.egyptianBrandsAr.firstOrNull().orEmpty()})" }

        val prompt = """
            Analyze the following pharmacy counter clinical safety query strictly according to the BNF (British National Formulary) & Egyptian Generic-Brand Index, in clear Arabic:
            Raw query (may contain Arabic/English typos or Egyptian brand shorthand): "$queryInput"
            ${if (resolvedHint.isNotBlank()) "Detected Generic-Brand Index matches: $resolvedHint" else ""}
            Instructions:
            1) Automatically infer and state the official Generic (INN) + Egyptian Brand names.
            2) Assess drug-drug, drug-disease, or drug-food interaction risk strictly as SAFE, CAUTION, or HIGH_RISK matching BNF severity (Severe -> HIGH_RISK, Moderate -> CAUTION, Mild/None -> SAFE).
            3) Mention the BNF severity & clinical rationale, concrete pharmacist action under UHI/GAHAR, safer UHI Generic alternatives or spacing strategy, and 2 smart counter questions.
        """.trimIndent()

        val json = streamJson(primarySafetyModel, fallbackSafetyModel, prompt)
        val altJson = json.optJSONArray("saferAlternatives")
        val alternatives = buildList {
            if (altJson != null) {
                for (i in 0 until altJson.length().coerceAtMost(5)) {
                    val item = altJson.optString(i)
                    if (item.isNotBlank()) add(item)
                }
            }
        }
        val qJson = json.optJSONArray("counterQuestions")
        val questions = buildList {
            if (qJson != null) {
                for (i in 0 until qJson.length().coerceAtMost(4)) {
                    val q = qJson.optString(i)
                    if (q.isNotBlank()) add(q)
                }
            }
        }
        return InteractionSafetyResult(
            headline = json.optString("headline", "نتيجة الفحص الصيدلاني"),
            severity = SafetySeverity.fromRaw(json.optString("severity")),
            clinicalExplanation = json.optString("clinicalExplanation", ""),
            pharmacistAction = json.optString("pharmacistAction", ""),
            saferAlternatives = alternatives,
            counterQuestions = questions
        )
    }

    suspend fun generateCounterHuddleCase(focusTopic: String): HuddleBriefing {
        val prompt = """
            Create a fresh 2-minute daily pharmacy branch shift huddle training case in Arabic.
            Focus topic: "${focusTopic.ifBlank { "مشورة صيدلانية عملية على الكاونتر ترفع ثقة المريض" }}"
            Include a realistic counter scenario, common mistake to avoid, an empathetic word-for-word Arabic counseling script, and one crisp clinical pearl.
        """.trimIndent()

        val json = streamJson(primaryHuddleModel, fallbackHuddleModel, prompt)
        return HuddleBriefing(
            id = "ai_huddle_${UUID.randomUUID().toString().take(8)}",
            tag = json.optString("tag", "تدريب ذكي"),
            title = json.optString("title", "حالة كاونتر يومية"),
            counterScenario = json.optString("counterScenario", ""),
            commonMistake = json.optString("commonMistake", ""),
            goldStandardScript = json.optString("goldStandardScript", ""),
            keyClinicalPearl = json.optString("keyClinicalPearl", ""),
            aiGenerated = true
        )
    }
}
