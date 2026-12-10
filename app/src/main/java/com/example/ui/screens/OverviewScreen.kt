package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdherenceStatus
import com.example.data.model.ChronicCareCase
import com.example.data.model.SavedCounselingCard
import com.example.data.model.UiState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonBg
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueBg
import com.example.ui.theme.DarkEmeraldHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.MintGlow
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg

@Composable
fun OverviewScreen(
    careCasesState: UiState<List<ChronicCareCase>>,
    savedCardsState: UiState<List<SavedCounselingCard>>,
    isAuthenticated: Boolean,
    userDisplayName: String?,
    isAuthBusy: Boolean,
    authErrorMessage: String?,
    onNavigateToCounseling: () -> Unit,
    onNavigateToSafety: () -> Unit,
    onNavigateToChronic: () -> Unit,
    onNavigateToHuddle: () -> Unit,
    onOpenPresentation: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cases = (careCasesState as? UiState.Success)?.data.orEmpty()
    val savedCards = (savedCardsState as? UiState.Success)?.data.orEmpty()

    val totalCases = cases.size
    val onTrackCount = cases.count { it.resolvedStatus() == AdherenceStatus.ON_TRACK }
    val adherencePercent = if (totalCases > 0) ((onTrackCount * 100) / totalCases) else 0
    val dueAttentionCount = cases.count {
        it.resolvedStatus() == AdherenceStatus.REMINDER_DUE || it.resolvedStatus() == AdherenceStatus.OVERDUE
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero_banner") {
                HeroBannerCard(
                    onNavigateToCounseling = onNavigateToCounseling,
                    onNavigateToSafety = onNavigateToSafety
                )
            }

            item(key = "presentation_launcher") {
                Card(
                    onClick = onOpenPresentation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_presentation_deck_btn"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmAmberBg),
                    border = BorderStroke(1.5.dp, WarmAmber.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "عرض تقديمي تفاعلي للإدارة (PowerPoint)",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF5A3400),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "8 شرائح مرئية بالأشكال والرسوم ونماذج حية من البرنامج + كلام جاهز للعرض أمام مديرتك ←",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B3E00)
                            )
                        }
                    }
                }
            }

            item(key = "kpi_grid") {
                BranchKpiSection(
                    totalCases = totalCases,
                    adherencePercent = adherencePercent,
                    dueAttentionCount = dueAttentionCount,
                    onNavigateToChronic = onNavigateToChronic,
                    onNavigateToSafety = onNavigateToSafety
                )
            }

            item(key = "manager_pitch") {
                ManagerPitchSection(
                    onNavigateToCounseling = onNavigateToCounseling,
                    onNavigateToSafety = onNavigateToSafety,
                    onNavigateToChronic = onNavigateToChronic,
                    onNavigateToHuddle = onNavigateToHuddle
                )
            }

            item(key = "cloud_sync_card") {
                CloudSyncCard(
                    isAuthenticated = isAuthenticated,
                    userDisplayName = userDisplayName,
                    isAuthBusy = isAuthBusy,
                    authErrorMessage = authErrorMessage,
                    onGoogleSignIn = onGoogleSignIn,
                    onSignOut = onSignOut
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onNavigateToCounseling: () -> Unit,
    onNavigateToSafety: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = DarkEmeraldHeader),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_pharmacy_hero),
                contentDescription = stringResource(id = R.string.cd_pharmacy_hero),
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier
                    .matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DarkEmeraldHeader.copy(alpha = 0.72f),
                                DeepEmerald.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MintGlow.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MintGlow.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPharmacy,
                            contentDescription = null,
                            tint = MintGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.overview_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.overview_hero_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(id = R.string.overview_hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNavigateToCounseling,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("overview_cta_counseling"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintGlow,
                            contentColor = DarkEmeraldHeader
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.overview_cta_counseling),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToSafety,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("overview_cta_safety"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.42f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.overview_cta_safety),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BranchKpiSection(
    totalCases: Int,
    adherencePercent: Int,
    dueAttentionCount: Int,
    onNavigateToChronic: () -> Unit,
    onNavigateToSafety: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "مؤشرات الرعاية الإكلينيكية بالفرع",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiStatCard(
                title = "حالات مزمنة متابَعة",
                value = "$totalCases",
                icon = Icons.Rounded.Favorite,
                accentColor = DeepEmerald,
                accentBg = EmeraldSoftBg,
                onClick = onNavigateToChronic,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                title = "تحتاج تواصل قريباً",
                value = "$dueAttentionCount",
                icon = Icons.Rounded.NotificationsActive,
                accentColor = if (dueAttentionCount > 0) AlertCrimson else EmeraldVibrant,
                accentBg = if (dueAttentionCount > 0) AlertCrimsonBg else EmeraldSoftBg,
                onClick = onNavigateToChronic,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiStatCard(
                title = "نسبة الالتزام بالخطة",
                value = "$adherencePercent%",
                icon = Icons.Rounded.VerifiedUser,
                accentColor = ClinicalBlue,
                accentBg = ClinicalBlueBg,
                onClick = onNavigateToChronic,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                title = "تداخل دوائي شهير",
                value = "${com.example.data.DrugInteractionsCatalog.entries.size}+",
                icon = Icons.AutoMirrored.Rounded.Assignment,
                accentColor = WarmAmber,
                accentBg = WarmAmberBg,
                onClick = onNavigateToSafety,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ManagerPitchSection(
    onNavigateToCounseling: () -> Unit,
    onNavigateToSafety: () -> Unit,
    onNavigateToChronic: () -> Unit,
    onNavigateToHuddle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(id = R.string.overview_manager_pitch_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "مسار إكلينيكي واحد متوافق مع الهيئة العامة للرعاية الصحية بالإسماعيلية (GAHAR) وشروط صرف التأمين الصحي الشامل (UHI) بدون تداخل مع المخزون:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        PitchPillarCard(
            numberBadge = "1",
            title = "إرشاد المنتفع وإرسال البطاقة على واتساب",
            description = "جدول جرعات واضح بالاسم العلمي والتجاري يصل مباشرة على رقم واتساب المريض مع تنبيهات الطعام والحفظ لرفع رضا المنتفعين.",
            icon = Icons.Rounded.Favorite,
            accentColor = DeepEmerald,
            accentBg = EmeraldSoftBg,
            actionLabel = "أرسل بطاقة واتساب الآن",
            onActionClick = onNavigateToCounseling
        )
        PitchPillarCard(
            numberBadge = "2",
            title = "موسوعة التداخلات الشهيرة + فحص ذكي (GAHAR)",
            description = "قاعدة فورية لأشهر الأدوية وتداخلاتها الخطيرة وأدوية High-Alert / LASA مع بدائل UHI الآمنة + فحص ذكي لأي روشتة.",
            icon = Icons.Rounded.HealthAndSafety,
            accentColor = WarmAmber,
            accentBg = WarmAmberBg,
            actionLabel = "افتح موسوعة التداخلات",
            onActionClick = onNavigateToSafety
        )
        PitchPillarCard(
            numberBadge = "3",
            title = "قائمة تحقق شروط صرف UHI وتدريب الفريق",
            description = "قائمة تحقق عملية لصرف الروشتة بالاسم العلمي INN، دورة المزمن 30 يوماً، وترشيد المضادات الحيوية + تدريب يومي للفريق.",
            icon = Icons.Rounded.Groups,
            accentColor = ClinicalBlue,
            accentBg = ClinicalBlueBg,
            actionLabel = "افتح معايير UHI و GAHAR",
            onActionClick = onNavigateToHuddle
        )

        FilledTonalButton(
            onClick = onNavigateToChronic,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("overview_open_chronic_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = EmeraldSoftBg,
                contentColor = DeepEmerald
            )
        ) {
            Text(
                text = "استعراض متابعة الأمراض المزمنة (دورة UHI 30 يوماً)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PitchPillarCard(
    numberBadge: String,
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Card(
        onClick = onActionClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = numberBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$actionLabel ←",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    isAuthenticated: Boolean,
    userDisplayName: String?,
    isAuthBusy: Boolean,
    authErrorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAuthenticated) EmeraldSoftBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAuthenticated) DeepEmerald.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isAuthenticated) DeepEmerald else EmeraldSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAuthenticated) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                        contentDescription = null,
                        tint = if (isAuthenticated) Color.White else DeepEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAuthenticated) {
                            "المزامنة السحابية مفعّلة"
                        } else {
                            stringResource(id = R.string.overview_sync_title)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAuthenticated) {
                            val name = userDisplayName?.takeIf { it.isNotBlank() } ?: "صيدلي الفرع"
                            "مرحباً د/ $name — تُحفظ سجلات المتابعة وبطاقات الإرشاد تلقائياً."
                        } else {
                            stringResource(id = R.string.overview_sync_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!authErrorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AlertCrimsonBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authErrorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertCrimson,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (isAuthenticated) {
                OutlinedButton(
                    onClick = onSignOut,
                    enabled = !isAuthBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("overview_sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(id = R.string.auth_sign_out))
                }
            } else {
                Button(
                    onClick = onGoogleSignIn,
                    enabled = !isAuthBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("overview_google_sign_in_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) {
                    if (isAuthBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(id = R.string.auth_sign_in_google),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
