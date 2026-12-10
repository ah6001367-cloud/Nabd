package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicalPresets
import com.example.data.model.CounselingPlanResult
import com.example.data.model.SavedCounselingCard
import com.example.data.model.UiState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonBg
import com.example.ui.theme.DarkEmeraldHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoftBg
import com.example.util.WhatsAppHelper
import com.example.viewmodel.CounselingUiState

@Composable
fun CounselingScreen(
    uiState: CounselingUiState,
    savedCardsState: UiState<List<SavedCounselingCard>>,
    onMedsChanged: (String) -> Unit,
    onContextChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onApplyTemplate: (String, String) -> Unit,
    onGenerateClick: () -> Unit,
    onOpenSavedCard: (SavedCounselingCard) -> Unit,
    onDeleteSavedCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedCards = (savedCardsState as? UiState.Success)?.data.orEmpty()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(id = R.string.counseling_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(id = R.string.counseling_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "input_form") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "أمثلة سريعة للتجربة الفورية:",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClinicalPresets.counselingQuickTemplates.forEachIndexed { idx, (meds, note) ->
                                AssistChip(
                                    onClick = { onApplyTemplate(meds, note) },
                                    modifier = Modifier.testTag("counseling_template_$idx"),
                                    label = {
                                        Text(
                                            text = meds.take(28) + if (meds.length > 28) "…" else "",
                                            maxLines = 1
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = EmeraldSoftBg,
                                        labelColor = DarkEmeraldHeader
                                    ),
                                    border = null
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.medicationsInput,
                            onValueChange = onMedsChanged,
                            label = { Text(stringResource(id = R.string.counseling_meds_label)) },
                            placeholder = { Text(stringResource(id = R.string.counseling_meds_placeholder)) },
                            supportingText = {
                                Text("اكتب بأي أسلوب (عربي، إنجليزي، تجاري، أو حتى بأخطاء إملائية) وسيعرف «نبض» الدواء تلقائياً")
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("counseling_meds_input")
                        )

                        val liveSuggestions = androidx.compose.runtime.remember(uiState.medicationsInput) {
                            com.example.util.SmartDrugMatcher.suggestDrugs(uiState.medicationsInput, limit = 5)
                        }
                        if (liveSuggestions.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "اقتراحات ذكية (Generic ↔ Brand Index) — اضغط للإضافة:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    liveSuggestions.forEach { drug ->
                                        AssistChip(
                                            onClick = {
                                                onMedsChanged(
                                                    com.example.util.SmartDrugMatcher.applySuggestionToInput(
                                                        uiState.medicationsInput,
                                                        drug
                                                    )
                                                )
                                            },
                                            modifier = Modifier.testTag("counseling_suggest_${drug.id}"),
                                            label = {
                                                Text(
                                                    text = "${drug.displayTitle()} • ${drug.genericEn.substringBefore(" ")}",
                                                    maxLines = 1
                                                )
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = if (drug.isHighAlert) AlertCrimsonBg else EmeraldSoftBg,
                                                labelColor = if (drug.isHighAlert) AlertCrimson else DarkEmeraldHeader
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                if (drug.isHighAlert) AlertCrimson.copy(alpha = 0.4f) else DeepEmerald.copy(alpha = 0.3f)
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        val recognizedDrugs = androidx.compose.runtime.remember(uiState.medicationsInput) {
                            com.example.util.SmartDrugMatcher.resolveRecognizedDrugsHint(uiState.medicationsInput)
                        }
                        if (recognizedDrugs.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "تم التعرف تلقائياً (${recognizedDrugs.size} دواء من دليل Generic-Brand):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                    recognizedDrugs.forEach { d ->
                                        val alertTag = if (d.isHighAlert) " [High-Alert]" else ""
                                        Text(
                                            text = "• ${d.genericEn} — ${d.displayTitle()}$alertTag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.patientContext,
                            onValueChange = onContextChanged,
                            label = { Text(stringResource(id = R.string.counseling_profile_label)) },
                            placeholder = { Text(stringResource(id = R.string.counseling_profile_placeholder)) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("counseling_context_input")
                        )

                        OutlinedTextField(
                            value = uiState.patientPhone,
                            onValueChange = onPhoneChanged,
                            label = { Text(stringResource(id = R.string.counseling_phone_label)) },
                            placeholder = { Text(stringResource(id = R.string.counseling_phone_placeholder)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = null,
                                    tint = WhatsAppGreen
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("counseling_phone_input")
                        )

                        if (!uiState.errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AlertCrimsonBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AlertCrimson,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onGenerateClick,
                            enabled = !uiState.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("counseling_generate_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = stringResource(id = R.string.counseling_generating))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(id = R.string.counseling_generate_btn),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.activePlan != null) {
                item(key = "active_plan") {
                    RenderedCounselingPlanCard(
                        plan = uiState.activePlan,
                        patientPhone = uiState.patientPhone,
                        onPhoneChanged = onPhoneChanged,
                        onSendWhatsApp = {
                            WhatsAppHelper.openWhatsAppDirect(
                                context = context,
                                phoneNumber = uiState.patientPhone,
                                message = uiState.activePlan.buildShareableWhatsAppCard(),
                                fallbackChooserTitle = "إرسال بطاقة الإرشاد للمريض"
                            )
                        },
                        onShareOther = {
                            WhatsAppHelper.sharePlainText(
                                context = context,
                                message = uiState.activePlan.buildShareableWhatsAppCard(),
                                chooserTitle = "مشاركة بطاقة الإرشاد"
                            )
                        }
                    )
                }
            }

            if (savedCards.isNotEmpty()) {
                item(key = "saved_header") {
                    Text(
                        text = stringResource(id = R.string.counseling_saved_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(savedCards, key = { it.id }) { card ->
                    SavedCardRow(
                        card = card,
                        onOpen = { onOpenSavedCard(card) },
                        onDelete = { onDeleteSavedCard(card.id) }
                    )
                }
            }

            item(key = "disclaimer") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.medical_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderedCounselingPlanCard(
    plan: CounselingPlanResult,
    patientPhone: String,
    onPhoneChanged: (String) -> Unit,
    onSendWhatsApp: () -> Unit,
    onShareOther: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("counseling_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, DeepEmerald.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkEmeraldHeader)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "بطاقة إرشاد المنتفع الجاهزة • نبض (GAHAR / UHI)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "جدول الجرعات اليومي",
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepEmerald,
                    fontWeight = FontWeight.Bold
                )

                plan.scheduleItems.forEach { step ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSoftBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = DeepEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = step.timeSlot,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = step.medicineName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = step.instruction,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (plan.warnings.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = WarmAmberBg,
                        border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = WarmAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "تنبيهات التوقيت والطعام",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF6B3E00),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            plan.warnings.forEach { warning ->
                                Text(
                                    text = "• $warning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF5A3400)
                                )
                            }
                        }
                    }
                }

                if (plan.goldenTip.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSoftBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = DeepEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "نصيحة الصيدلي الذهبية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DarkEmeraldHeader,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = plan.goldenTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkEmeraldHeader
                                )
                            }
                        }
                    }
                }

                if (plan.redFlagWarning.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AlertCrimsonBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MedicalServices,
                                contentDescription = null,
                                tint = AlertCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "متى تراجع الطبيب فوراً؟",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AlertCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = plan.redFlagWarning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AlertCrimson
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WhatsAppSoftBg,
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = patientPhone,
                            onValueChange = onPhoneChanged,
                            label = { Text("رقم واتساب المريض للإرسال المباشر") },
                            placeholder = { Text("010xxxxxxxx (اختياري)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = onSendWhatsApp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("counseling_whatsapp_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.counseling_whatsapp_btn),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onShareOther,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("counseling_share_btn"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(id = R.string.counseling_share_btn))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedCardRow(
    card: SavedCounselingCard,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldSoftBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = DeepEmerald,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = card.medicationsInput,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف البطاقة",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
