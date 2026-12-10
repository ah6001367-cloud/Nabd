package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.AdherenceStatus
import com.example.data.model.ChronicCareCase
import com.example.data.model.ConditionTag
import com.example.data.model.CounselingPlanResult
import com.example.data.model.SavedCounselingCard
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CarePulseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
        }
        return uid
    }

    fun observeCareCases(userId: String): Flow<List<ChronicCareCase>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user care case read blocked." }
        val path = "users/$uid/careCases"
        emitAll(
            db.collection("users").document(uid).collection("careCases")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChronicCareCase::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.daysUntilFollowUp }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCounselingCards(userId: String): Flow<List<SavedCounselingCard>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user counseling card read blocked." }
        val path = "users/$uid/counselingCards"
        emitAll(
            db.collection("users").document(uid).collection("counselingCards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedCounselingCard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCareCase(
        patientLabel: String,
        patientPhone: String,
        conditionTag: ConditionTag,
        medicationsSummary: String,
        daysUntilFollowUp: Long,
        pharmacistNote: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanLabel = patientLabel.trim()
            val cleanPhone = patientPhone.trim().take(25)
            val cleanMeds = medicationsSummary.trim()
            require(cleanLabel.length in 2..50) { "اسم الحالة أو الكود يجب أن يكون بين حرفين و50 حرفاً." }
            require(cleanMeds.length in 2..240) { "ملخص الأدوية مطلوب." }
            val safeDays = daysUntilFollowUp.coerceIn(-30L, 180L)
            val status = when {
                safeDays < 0L -> AdherenceStatus.OVERDUE
                safeDays <= 3L -> AdherenceStatus.REMINDER_DUE
                else -> AdherenceStatus.ON_TRACK
            }

            val caseId = "case_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val docRef = db.collection("users").document(uid).collection("careCases").document(caseId)
            path = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "patientLabel" to cleanLabel,
                "patientPhone" to cleanPhone,
                "conditionTag" to conditionTag.name,
                "medicationsSummary" to cleanMeds,
                "adherenceStatus" to status.name,
                "daysUntilFollowUp" to safeDays,
                "pharmacistNote" to pharmacistNote.trim().take(400),
                "followUpCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markFollowUpCompleted(careCase: ChronicCareCase): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(careCase.id.isNotBlank()) { "معرّف الحالة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("careCases").document(careCase.id)
            path = docRef.path

            docRef.update(
                mapOf(
                    "adherenceStatus" to AdherenceStatus.ON_TRACK.name,
                    "daysUntilFollowUp" to 28L,
                    "followUpCount" to (careCase.followUpCount + 1L).coerceAtMost(5000L),
                    "pharmacistNote" to careCase.pharmacistNote.take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCareCase(caseId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(caseId.isNotBlank()) { "معرّف الحالة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("careCases").document(caseId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCounselingCard(plan: CounselingPlanResult): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cardId = "card_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val docRef = db.collection("users").document(uid)
                .collection("counselingCards").document(cardId)
            path = docRef.path

            val safeSteps = plan.scheduleItems.take(10).map { it.toFirestoreMap() }
            require(safeSteps.isNotEmpty()) { "البطاقة لا تحتوي على خطوات جرعات." }

            val payload = mapOf(
                "userId" to uid,
                "title" to plan.title.trim().ifBlank { "بطاقة إرشاد المريض" }.take(140).padEnd(2, ' '),
                "medicationsInput" to plan.medicationsInput.trim().ifBlank { "أدوية" }.take(400).padEnd(2, ' '),
                "patientContext" to plan.patientContext.trim().take(250),
                "goldenTip" to plan.goldenTip.trim().take(400),
                "redFlagWarning" to plan.redFlagWarning.trim().take(400),
                "scheduleItems" to safeSteps,
                "warnings" to plan.warnings.take(10).map { it.take(220) },
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCounselingCard(cardId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(cardId.isNotBlank()) { "معرّف البطاقة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("counselingCards").document(cardId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
