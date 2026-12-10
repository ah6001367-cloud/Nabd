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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicalPresets
import com.example.data.DrugIndexEntry
import com.example.data.DrugInteractionEntry
import com.example.data.DrugInteractionsCatalog
import com.example.data.EgyptianDrugIndex
import com.example.data.InteractionCategory
import com.example.data.model.InteractionSafetyResult
import com.example.data.model.SafetySeverity
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonBg
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueBg
import com.example.ui.theme.DarkEmeraldHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg
import com.example.util.SmartDrugMatcher
import com.example.viewmodel.SafetyCheckUiState

@Composable
fun SafetyCheckScreen(
    uiState: SafetyCheckUiState,
    onQueryChanged: (String) -> Unit,
    onCheckClick: () -> Unit,
    onOpenCounselingWithDrug: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 0 = BNF Interactions & Egyptian Generic-Brand Index, 1 = Custom BNF AI Checker
    var activeSegment by rememberSaveable { mutableIntStateOf(0) }
    var catalogSearch by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(InteractionCategory.ALL) }
    var onlyHighAlert by rememberSaveable { mutableStateOf(false) }

    val matchedDrugs = remember(catalogSearch) {
        if (catalogSearch.trim().length >= 2) {
            SmartDrugMatcher.suggestDrugs(catalogSearch, limit = 3)
        } else {
            emptyList()
        }
    }

    val filteredCatalog = remember(catalogSearch, selectedCategory, onlyHighAlert) {
        DrugInteractionsCatalog.entries.filter { entry ->
            val categoryMatch = selectedCategory == InteractionCategory.ALL || entry.category == selectedCategory
            val highAlertMatch = !onlyHighAlert || entry.isHighAlertOrLasa || entry.severity == SafetySeverity.HIGH_RISK
            categoryMatch && highAlertMatch && entry.matchesQuery(catalogSearch)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.safety_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(id = R.string.safety_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSoftBg,
                        border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = DeepEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مرجعية موثوقة: BNF + دليل Generic-Brand Index (${EgyptianDrugIndex.drugs.size} دواء رئيسي و ${DrugInteractionsCatalog.entries.size} تداخل موثق)",
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkEmeraldHeader,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item(key = "mode_switcher") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeSegment == 0,
                        onClick = { activeSegment = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("safety_tab_catalog"),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    ) {
                        Text("موسوعة BNF (${DrugInteractionsCatalog.entries.size})")
                    }
                    SegmentedButton(
                        selected = activeSegment == 1,
                        onClick = { activeSegment = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("safety_tab_ai"),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    ) {
                        Text("فحص BNF ذكي (AI)")
                    }
                }
            }

            if (activeSegment == 0) {
                item(key = "catalog_search") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = catalogSearch,
                                onValueChange = { catalogSearch = it.take(80) },
                                label = { Text("بحث ذكي (عربي / إنجليزي / حتى بأخطاء إملائية)") },
                                placeholder = { Text("مثال: مريفان، كنكور، اوجمنتن، بلافكس، جلكوفاج، conkor…") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = DeepEmerald
                                    )
                                },
                                trailingIcon = {
                                    if (catalogSearch.isNotEmpty()) {
                                        IconButton(onClick = { catalogSearch = "" }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "مسح البحث"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("catalog_search_input")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = onlyHighAlert,
                                    onClick = { onlyHighAlert = !onlyHighAlert },
                                    label = { Text("BNF Severe / High-Alert") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AlertCrimsonBg,
                                        selectedLabelColor = AlertCrimson
                                    )
                                )
                                InteractionCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.arabicLabel) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldSoftBg,
                                            selectedLabelColor = DeepEmerald
                                        )
                                    )
                                }
                            }

                            Text(
                                text = "نتائج التداخلات (BNF): ${filteredCatalog.size} تداخل",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live Drug Index cards matched by smart phonetic/typo-tolerant search
                if (matchedDrugs.isNotEmpty()) {
                    item(key = "drug_index_header") {
                        Text(
                            text = "بطاقة الدواء من دليل Generic ↔ Brand Index:",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(matchedDrugs, key = { "idx_${it.id}" }) { drug ->
                        DrugIndexQuickCard(
                            drug = drug,
                            onCreateCounselingCard = { onOpenCounselingWithDrug(drug.counselingInsertText()) },
                            onCheckWithAi = {
                                onQueryChanged("${drug.genericEn} (${drug.displayTitle()}) مع ")
                                activeSegment = 1
                            }
                        )
                    }
                }

                if (filteredCatalog.isEmpty()) {
                    item(key = "catalog_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "لم نجد هذا الدواء في التداخلات المخزنة محلياً",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "استخدم الفحص الذكي (BNF AI) وسيتعرف تلقائياً على الاسم حتى مع الأخطاء الإملائية.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        onQueryChanged(catalogSearch)
                                        activeSegment = 1
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("افحصه الآن بمرجعية BNF (AI)")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredCatalog, key = { it.id }) { entry ->
                        CatalogInteractionCard(
                            entry = entry,
                            onAskAiDeeper = {
                                onQueryChanged("${entry.drugAArabic} مع ${entry.drugBArabic}")
                                activeSegment = 1
                            }
                        )
                    }
                }
            } else {
                item(key = "query_card") {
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
                                text = "سيناريوهات كاونتر شائعة للفحص الذكي (BNF):",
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
                                ClinicalPresets.safetyQuickTemplates.forEachIndexed { idx, sample ->
                                    AssistChip(
                                        onClick = { onQueryChanged(sample) },
                                        modifier = Modifier.testTag("safety_template_$idx"),
                                        label = {
                                            Text(
                                                text = sample.take(30) + if (sample.length > 30) "…" else "",
                                                maxLines = 1
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = WarmAmberBg,
                                            labelColor = Color(0xFF6B3E00)
                                        ),
                                        border = null
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = uiState.queryInput,
                                onValueChange = onQueryChanged,
                                label = { Text(stringResource(id = R.string.safety_input_label)) },
                                placeholder = { Text(stringResource(id = R.string.safety_input_placeholder)) },
                                supportingText = {
                                    Text("اكتب أي دواء بالعربي أو الإنجليزي أو التجاري (حتى مع خطأ إملائي) للفحص وفق BNF")
                                },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("safety_query_input")
                            )

                            val aiDrugSuggestions = remember(uiState.queryInput) {
                                SmartDrugMatcher.suggestDrugs(uiState.queryInput, limit = 5)
                            }
                            if (aiDrugSuggestions.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    aiDrugSuggestions.forEach { drug ->
                                        AssistChip(
                                            onClick = {
                                                onQueryChanged(
                                                    SmartDrugMatcher.applySuggestionToInput(uiState.queryInput, drug)
                                                )
                                            },
                                            label = { Text(drug.displayTitle()) },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = EmeraldSoftBg,
                                                labelColor = DarkEmeraldHeader
                                            ),
                                            border = null
                                        )
                                    }
                                }
                            }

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
                                onClick = onCheckClick,
                                enabled = !uiState.isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("safety_check_btn"),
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
                                    Text(text = stringResource(id = R.string.safety_checking))
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.HealthAndSafety,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(id = R.string.safety_check_btn),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.result != null) {
                    item(key = "safety_result") {
                        SafetyResultCard(result = uiState.result)
                    }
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
private fun DrugIndexQuickCard(
    drug: DrugIndexEntry,
    onCreateCounselingCard: () -> Unit,
    onCheckWithAi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldSoftBg),
        border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = DeepEmerald,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${drug.genericAr} — ${drug.genericEn}",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkEmeraldHeader,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "الأسماء التجارية (Brand Index): ${drug.egyptianBrandsAr.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepEmerald
                    )
                }
                if (drug.isHighAlert) {
                    Surface(shape = RoundedCornerShape(50), color = AlertCrimson) {
                        Text(
                            text = "High-Alert",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = drug.bnfKeyNote,
                style = MaterialTheme.typography.bodySmall,
                color = DarkEmeraldHeader
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onCreateCounselingCard,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White,
                        contentColor = DeepEmerald
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Assignment,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("بطاقة إرشاد", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onCheckWithAi,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("فحص تفاعل AI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CatalogInteractionCard(
    entry: DrugInteractionEntry,
    onAskAiDeeper: () -> Unit
) {
    var expanded by rememberSaveable(entry.id) { mutableStateOf(false) }

    val (accentColor, accentBg, badgeIcon) = when (entry.severity) {
        SafetySeverity.SAFE -> Triple(DeepEmerald, EmeraldSoftBg, Icons.Rounded.Verified)
        SafetySeverity.CAUTION -> Triple(WarmAmber, WarmAmberBg, Icons.Rounded.GppMaybe)
        SafetySeverity.HIGH_RISK -> Triple(AlertCrimson, AlertCrimsonBg, Icons.Rounded.ReportProblem)
    }

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(50), color = accentBg) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = entry.bnfSeverityLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (entry.isHighAlertOrLasa) {
                    Surface(shape = RoundedCornerShape(50), color = AlertCrimson) {
                        Text(
                            text = "High-Alert GAHAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = entry.category.arabicLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${entry.drugAArabic}  +  ${entry.drugBArabic}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${entry.drugAEnglish} + ${entry.drugBEnglish}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = entry.summary,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                fontWeight = FontWeight.SemiBold
            )

            if (expanded) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "الآلية العلمية (BNF): ${entry.mechanism}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تصرف الصيدلي: ${entry.pharmacistAction}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkEmeraldHeader,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "البديل الآمن: ${entry.saferAlternative}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepEmerald
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ClinicalBlueBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = entry.bnfEvidence,
                                style = MaterialTheme.typography.labelSmall,
                                color = ClinicalBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "معيار UHI / GAHAR: ${entry.uhiGaharNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ClinicalBlue
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onAskAiDeeper,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تحليل حالة مريض مخصصة بالذكاء الاصطناعي")
                }
            } else {
                Text(
                    text = "اضغط لعرض الآلية (BNF)، البديل الآمن، وتوصية GAHAR / UHI ↓",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepEmerald,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SafetyResultCard(result: InteractionSafetyResult) {
    val (accentColor, accentBg, badgeIcon) = when (result.severity) {
        SafetySeverity.SAFE -> Triple(DeepEmerald, EmeraldSoftBg, Icons.Rounded.Verified)
        SafetySeverity.CAUTION -> Triple(WarmAmber, WarmAmberBg, Icons.Rounded.GppMaybe)
        SafetySeverity.HIGH_RISK -> Triple(AlertCrimson, AlertCrimsonBg, Icons.Rounded.ReportProblem)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("safety_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentBg)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = result.severity.arabicLabel,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${result.severity.arabicLabel} • BNF Reference",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = result.headline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "التحليل الإكلينيكي (BNF)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = result.clinicalExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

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
                            imageVector = Icons.Rounded.LocalHospital,
                            contentDescription = null,
                            tint = DeepEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "قرار الصيدلي العملي على الكاونتر",
                                style = MaterialTheme.typography.labelLarge,
                                color = DarkEmeraldHeader,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = result.pharmacistAction,
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkEmeraldHeader
                            )
                        }
                    }
                }

                if (result.saferAlternatives.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DeepEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "بدائل وخيارات أكثر أماناً (UHI)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        result.saferAlternatives.forEach { alt ->
                            Text(
                                text = "• $alt",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (result.counterQuestions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ClinicalBlueBg,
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
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = ClinicalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "أسئلة ذكية اسألها للمنتفع الآن",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ClinicalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            result.counterQuestions.forEach { q ->
                                Text(
                                    text = "• $q",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
