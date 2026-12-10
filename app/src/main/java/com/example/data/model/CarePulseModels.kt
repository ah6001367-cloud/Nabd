package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ConditionTag(val arabicLabel: String) {
    HYPERTENSION("ضغط الدم"),
    DIABETES("السكري"),
    THYROID("الغدة الدرقية"),
    ASTHMA("الربو والحساسية"),
    VITAMINS("فيتامينات ومكملات"),
    OTHER("متابعة أخرى");

    companion object {
        fun fromRaw(raw: String?): ConditionTag =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class AdherenceStatus(val arabicLabel: String) {
    ON_TRACK("ملتزم بالخطة"),
    REMINDER_DUE("يحتاج تذكير قريباً"),
    OVERDUE("تأخر عن الموعد");

    companion object {
        fun fromRaw(raw: String?): AdherenceStatus =
            entries.firstOrNull { it.name == raw } ?: ON_TRACK
    }
}

enum class SafetySeverity(val arabicLabel: String) {
    SAFE("آمن مبدئياً"),
    CAUTION("يحتاج حذر وتوقيت"),
    HIGH_RISK("تداخل هام — راجع الطبيب");

    companion object {
        fun fromRaw(raw: String?): SafetySeverity =
            entries.firstOrNull { it.name == raw } ?: CAUTION
    }
}

@Keep
@IgnoreExtraProperties
data class ChronicCareCase(
    @DocumentId val id: String = "",
    val userId: String = "",
    val patientLabel: String = "",
    val patientPhone: String = "",
    val conditionTag: String = ConditionTag.HYPERTENSION.name,
    val medicationsSummary: String = "",
    val adherenceStatus: String = AdherenceStatus.ON_TRACK.name,
    val daysUntilFollowUp: Long = 14L,
    val pharmacistNote: String = "",
    val followUpCount: Long = 1L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun resolvedCondition(): ConditionTag = ConditionTag.fromRaw(conditionTag)
    fun resolvedStatus(): AdherenceStatus = AdherenceStatus.fromRaw(adherenceStatus)

    fun buildFollowUpMessage(): String = buildString {
        appendLine("السلام عليكم أ/ $patientLabel، معك فريق الرعاية الصيدلانية (نبض) 🌿")
        appendLine("نطمئن على صحتك والتزامك بجرعات (${resolvedCondition().arabicLabel}) ضمن متابعة الأمراض المزمنة:")
        appendLine("• $medicationsSummary")
        if (pharmacistNote.isNotBlank()) {
            appendLine("• تذكير صيدلاني: $pharmacistNote")
        }
        appendLine("• تذكير مهم: يُرجى مراجعة موعد تجديد صرف العلاج الشهري بالوحدة/الفرع قبل نفاد الجرعة بـ 3 أيام مع إحضار بطاقة التأمين الصحي الشامل.")
        appendLine("يسعدنا الرد على أي استفسار دوائي. دمت بخير وعافية!")
    }
}

data class ScheduleStep(
    val timeSlot: String,
    val medicineName: String,
    val instruction: String
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "timeSlot" to timeSlot.take(80),
        "medicineName" to medicineName.take(100),
        "instruction" to instruction.take(240)
    )

    companion object {
        fun fromFirestoreMap(map: Map<String, Any>): ScheduleStep? {
            val timeSlot = map["timeSlot"] as? String ?: return null
            val medicineName = map["medicineName"] as? String ?: return null
            val instruction = map["instruction"] as? String ?: ""
            return ScheduleStep(timeSlot, medicineName, instruction)
        }
    }
}

data class CounselingPlanResult(
    val title: String,
    val medicationsInput: String,
    val patientContext: String,
    val scheduleItems: List<ScheduleStep>,
    val warnings: List<String>,
    val goldenTip: String,
    val redFlagWarning: String
) {
    fun buildShareableWhatsAppCard(): String = buildString {
        appendLine("🌿 بطاقة إرشاد المنتفع — تطبيق نبض")
        appendLine("🏥 رعاية صيدلانية متوافقة مع معايير GAHAR / UHI")
        appendLine("📌 $title")
        appendLine("────────────────────")
        appendLine("🕒 جدول الجرعات اليومي:")
        scheduleItems.forEach { step ->
            appendLine("• [${step.timeSlot}] ${step.medicineName}")
            appendLine("  ${step.instruction}")
        }
        if (warnings.isNotEmpty()) {
            appendLine()
            appendLine("⚠️ تنبيهات التداخلات والطعام:")
            warnings.forEach { w -> appendLine("• $w") }
        }
        if (goldenTip.isNotBlank()) {
            appendLine()
            appendLine("✨ نصيحة الصيدلي الذهبية: $goldenTip")
        }
        if (redFlagWarning.isNotBlank()) {
            appendLine()
            appendLine("🩺 متى تراجع الطبيب فوراً: $redFlagWarning")
        }
        appendLine("────────────────────")
        appendLine("🔒 احفظ الأدوية بعيداً عن متناول الأطفال وفي درجة الحرارة الموصى بها. نتمنى لك تمام الصحة والعافية!")
    }
}

@Keep
@IgnoreExtraProperties
data class SavedCounselingCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val medicationsInput: String = "",
    val patientContext: String = "",
    val goldenTip: String = "",
    val redFlagWarning: String = "",
    val scheduleItems: List<Map<String, Any>> = emptyList(),
    val warnings: List<String> = emptyList(),
    val createdAt: Timestamp? = null
) {
    fun toPlanResult(): CounselingPlanResult = CounselingPlanResult(
        title = title,
        medicationsInput = medicationsInput,
        patientContext = patientContext,
        scheduleItems = scheduleItems.mapNotNull { ScheduleStep.fromFirestoreMap(it) },
        warnings = warnings,
        goldenTip = goldenTip,
        redFlagWarning = redFlagWarning
    )
}

data class InteractionSafetyResult(
    val headline: String,
    val severity: SafetySeverity,
    val clinicalExplanation: String,
    val pharmacistAction: String,
    val saferAlternatives: List<String>,
    val counterQuestions: List<String>
)

data class HuddleBriefing(
    val id: String,
    val tag: String,
    val title: String,
    val counterScenario: String,
    val commonMistake: String,
    val goldStandardScript: String,
    val keyClinicalPearl: String,
    val aiGenerated: Boolean = false
)
