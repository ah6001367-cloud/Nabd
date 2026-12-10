package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CarePulseRepository
import com.example.data.ClinicalAiService
import com.example.data.ClinicalPresets
import com.example.data.model.AdherenceStatus
import com.example.data.model.ChronicCareCase
import com.example.data.model.ConditionTag
import com.example.data.model.CounselingPlanResult
import com.example.data.model.HuddleBriefing
import com.example.data.model.InteractionSafetyResult
import com.example.data.model.SavedCounselingCard
import com.example.data.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "CarePulseViewModel"

data class CounselingUiState(
    val medicationsInput: String = "",
    val patientContext: String = "",
    val patientPhone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val activePlan: CounselingPlanResult? = null
)

data class SafetyCheckUiState(
    val queryInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val result: InteractionSafetyResult? = null
)

data class HuddleUiState(
    val topicInput: String = "",
    val briefings: List<HuddleBriefing> = ClinicalPresets.curatedHuddles,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class CarePulseViewModel(
    private val repository: CarePulseRepository?,
    private val aiService: ClinicalAiService,
    val currentUserId: String?
) : ViewModel() {

    val isAuthenticated: Boolean = repository != null && !currentUserId.isNullOrBlank()

    // Local Guest Mode states (starts cleanly at 0 with zero Firestore calls when unauthenticated)
    private val _guestCases = MutableStateFlow<UiState<List<ChronicCareCase>>>(
        UiState.Success(emptyList())
    )
    private val _guestCards = MutableStateFlow<UiState<List<SavedCounselingCard>>>(
        UiState.Success(emptyList())
    )

    val careCasesState: StateFlow<UiState<List<ChronicCareCase>>> =
        if (repository != null && !currentUserId.isNullOrBlank()) {
            repository.observeCareCases(currentUserId)
                .map<List<ChronicCareCase>, UiState<List<ChronicCareCase>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing careCases", rootError)
                    emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل حالات المتابعة"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = UiState.Loading
                )
        } else {
            _guestCases.asStateFlow()
        }

    val savedCardsState: StateFlow<UiState<List<SavedCounselingCard>>> =
        if (repository != null && !currentUserId.isNullOrBlank()) {
            repository.observeCounselingCards(currentUserId)
                .map<List<SavedCounselingCard>, UiState<List<SavedCounselingCard>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing counselingCards", rootError)
                    emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل البطاقات المحفوظة"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = UiState.Loading
                )
        } else {
            _guestCards.asStateFlow()
        }

    private val _counselingState = MutableStateFlow(CounselingUiState())
    val counselingState: StateFlow<CounselingUiState> = _counselingState.asStateFlow()

    private val _safetyState = MutableStateFlow(SafetyCheckUiState())
    val safetyState: StateFlow<SafetyCheckUiState> = _safetyState.asStateFlow()

    private val _huddleState = MutableStateFlow(HuddleUiState())
    val huddleState: StateFlow<HuddleUiState> = _huddleState.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    // --- COUNSELING CARD GENERATOR ---

    fun updateCounselingMeds(input: String) {
        _counselingState.update { it.copy(medicationsInput = input.take(400), errorMessage = null) }
    }

    fun updateCounselingContext(input: String) {
        _counselingState.update { it.copy(patientContext = input.take(250), errorMessage = null) }
    }

    fun updateCounselingPhone(input: String) {
        val cleaned = input.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(25)
        _counselingState.update { it.copy(patientPhone = cleaned) }
    }

    fun applyCounselingTemplate(meds: String, context: String) {
        _counselingState.update {
            it.copy(medicationsInput = meds, patientContext = context, errorMessage = null)
        }
    }

    fun openSavedCounselingCard(card: SavedCounselingCard) {
        _counselingState.update {
            it.copy(
                medicationsInput = card.medicationsInput,
                patientContext = card.patientContext,
                activePlan = card.toPlanResult(),
                errorMessage = null
            )
        }
    }

    fun generateCounselingPlan() {
        val current = _counselingState.value
        val meds = current.medicationsInput.trim()
        if (meds.length < 3) {
            _counselingState.update { it.copy(errorMessage = "أدخل أسماء الأدوية أولاً (3 أحرف على الأقل).") }
            return
        }
        if (current.isLoading) return

        viewModelScope.launch {
            _counselingState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val plan = aiService.generateCounselingCard(meds, current.patientContext.trim())
                _counselingState.update { it.copy(isLoading = false, activePlan = plan) }

                val repo = repository
                if (repo != null && !currentUserId.isNullOrBlank()) {
                    repo.saveCounselingCard(plan)
                } else {
                    val localCard = SavedCounselingCard(
                        id = "local_card_${UUID.randomUUID().toString().take(8)}",
                        userId = "guest",
                        title = plan.title,
                        medicationsInput = plan.medicationsInput,
                        patientContext = plan.patientContext,
                        goldenTip = plan.goldenTip,
                        redFlagWarning = plan.redFlagWarning,
                        scheduleItems = plan.scheduleItems.map { it.toFirestoreMap() },
                        warnings = plan.warnings,
                        createdAt = Timestamp.now()
                    )
                    val prev = (_guestCards.value as? UiState.Success)?.data.orEmpty()
                    _guestCards.value = UiState.Success(listOf(localCard) + prev)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Counseling card generation timed out", e)
                _counselingState.update {
                    it.copy(isLoading = false, errorMessage = "استغرق إنشاء البطاقة وقتاً أطول من المعتاد. حاول مجدداً.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Counseling card generation failed", e)
                _counselingState.update {
                    it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "تعذر إنشاء بطاقة الإرشاد الآن.")
                }
            }
        }
    }

    fun deleteSavedCard(cardId: String) {
        val repo = repository
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                val res = repo.deleteCounselingCard(cardId)
                if (res.isFailure) {
                    _actionBanner.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف البطاقة."
                }
            }
        } else {
            val prev = (_guestCards.value as? UiState.Success)?.data.orEmpty()
            _guestCards.value = UiState.Success(prev.filterNot { it.id == cardId })
        }
    }

    // --- INTERACTION & SAFETY CHECK ---

    fun updateSafetyQuery(query: String) {
        _safetyState.update { it.copy(queryInput = query.take(400), errorMessage = null) }
    }

    fun runSafetyCheck() {
        val current = _safetyState.value
        val query = current.queryInput.trim()
        if (query.length < 4) {
            _safetyState.update { it.copy(errorMessage = "اكتب الأدوية أو حالة المريض للفحص أولاً.") }
            return
        }
        if (current.isLoading) return

        viewModelScope.launch {
            _safetyState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = aiService.checkInteractionSafety(query)
                _safetyState.update { it.copy(isLoading = false, result = result) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Safety check timed out", e)
                _safetyState.update {
                    it.copy(isLoading = false, errorMessage = "انتهى وقت الفحص. يرجى المحاولة مجدداً.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Safety check failed", e)
                _safetyState.update {
                    it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "تعذر إتمام الفحص الآن.")
                }
            }
        }
    }

    // --- CHRONIC CARE FOLLOW-UP TRACKER ---

    fun addChronicCase(
        patientLabel: String,
        patientPhone: String,
        conditionTag: ConditionTag,
        medicationsSummary: String,
        daysUntilFollowUp: Long,
        pharmacistNote: String
    ) {
        val cleanLabel = patientLabel.trim()
        val cleanPhone = patientPhone.trim().take(25)
        val cleanMeds = medicationsSummary.trim()
        if (cleanLabel.length < 2 || cleanMeds.length < 2) {
            _actionBanner.value = "يرجى إدخال اسم/كود الحالة وملخص الأدوية."
            return
        }

        val repo = repository
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                val res = repo.addCareCase(
                    patientLabel = cleanLabel,
                    patientPhone = cleanPhone,
                    conditionTag = conditionTag,
                    medicationsSummary = cleanMeds,
                    daysUntilFollowUp = daysUntilFollowUp,
                    pharmacistNote = pharmacistNote
                )
                _actionBanner.value = if (res.isSuccess) {
                    "تمت إضافة حالة المتابعة وحفظها سحابياً"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ الحالة."
                }
            }
        } else {
            val safeDays = daysUntilFollowUp.coerceIn(-30L, 180L)
            val status = when {
                safeDays < 0L -> AdherenceStatus.OVERDUE
                safeDays <= 3L -> AdherenceStatus.REMINDER_DUE
                else -> AdherenceStatus.ON_TRACK
            }
            val newCase = ChronicCareCase(
                id = "guest_case_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                patientLabel = cleanLabel,
                patientPhone = cleanPhone,
                conditionTag = conditionTag.name,
                medicationsSummary = cleanMeds,
                adherenceStatus = status.name,
                daysUntilFollowUp = safeDays,
                pharmacistNote = pharmacistNote.trim(),
                followUpCount = 1L,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            val prev = (_guestCases.value as? UiState.Success)?.data.orEmpty()
            _guestCases.value = UiState.Success((listOf(newCase) + prev).sortedBy { it.daysUntilFollowUp })
            _actionBanner.value = "تمت إضافة الحالة بنجاح!"
        }
    }

    fun logFollowUpTouch(careCase: ChronicCareCase) {
        val repo = repository
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                val res = repo.markFollowUpCompleted(careCase)
                _actionBanner.value = if (res.isSuccess) {
                    "تم تسجيل متابعة ${careCase.patientLabel} وتحديث الموعد القادم"
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث الحالة."
                }
            }
        } else {
            val prev = (_guestCases.value as? UiState.Success)?.data.orEmpty()
            val updated = prev.map {
                if (it.id == careCase.id) {
                    it.copy(
                        adherenceStatus = AdherenceStatus.ON_TRACK.name,
                        daysUntilFollowUp = 28L,
                        followUpCount = it.followUpCount + 1L
                    )
                } else it
            }.sortedBy { it.daysUntilFollowUp }
            _guestCases.value = UiState.Success(updated)
            _actionBanner.value = "تم تسجيل المتابعة بنجاح وتجديد الموعد بعد 28 يوماً"
        }
    }

    fun deleteCareCase(caseId: String) {
        val repo = repository
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                val res = repo.deleteCareCase(caseId)
                if (res.isFailure) {
                    _actionBanner.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حذف الحالة."
                }
            }
        } else {
            val prev = (_guestCases.value as? UiState.Success)?.data.orEmpty()
            _guestCases.value = UiState.Success(prev.filterNot { it.id == caseId })
        }
    }

    // --- DAILY TEAM HUDDLE ---

    fun updateHuddleTopic(topic: String) {
        _huddleState.update { it.copy(topicInput = topic.take(180), errorMessage = null) }
    }

    fun generateAiHuddle() {
        val current = _huddleState.value
        if (current.isGenerating) return

        viewModelScope.launch {
            _huddleState.update { it.copy(isGenerating = true, errorMessage = null) }
            try {
                val briefing = aiService.generateCounterHuddleCase(current.topicInput.trim())
                _huddleState.update {
                    it.copy(
                        isGenerating = false,
                        briefings = listOf(briefing) + it.briefings,
                        topicInput = ""
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Huddle generation timed out", e)
                _huddleState.update {
                    it.copy(isGenerating = false, errorMessage = "انتهى وقت التوليد. حاول مجدداً.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Huddle generation failed", e)
                _huddleState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = e.localizedMessage ?: "تعذر توليد الحالة التدريبية الآن."
                    )
                }
            }
        }
    }

    fun clearActionBanner() {
        _actionBanner.value = null
    }
}
