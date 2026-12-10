package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonBg
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueBg
import com.example.ui.theme.DarkEmeraldHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.MintGlow
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBg
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoftBg
import kotlinx.coroutines.launch

private val SPEAKER_NOTES: List<String> = listOf(
    "«حضرتك دايماً بتشجعينا إن دور الصيدلي مش مجرد صرف علبة دواء. عشان كده اشتغلت على مبادرة (نبض)، منصة إكلينيكية للفرع متوافقة مع معايير GAHAR وشروط UHI، وبعيدة تماماً عن المخزون وفارما برو.»",
    "«كل سيستم مخزون بيعدّ العلب، لكن مفيش أداة يومية في إيد الصيدلي على الشباك تحمي المريض من التداخلات أو تبعتله جدول الجرعات على الواتساب. هنا بالضبط فرق مبادرة نبض.»",
    "«المنصة بتجمع 4 محاور في تطبيق واحد: بطاقة واتساب للمريض، موسوعة تداخلات BNF، متابعة المزمن كل 30 يوم، وقائمة تحقق UHI مع تدريب يومي في دقيقتين.»",
    "«هنا شكل بطاقة الإرشاد اللي بتوصل للمريض على الواتساب بضغطة واحدة؛ جدول واضح بالفصل الزمني زي الغدة والحديد والكالسيوم، فتقل الأخطاء ويرتفع رضا المنتفعين فوراً.»",
    "«أهم نقطة هي الموثوقية: التداخلات بمرجعية BNF ومربوطة بدليل الأسماء العلمية والتجارية، والبحث ذكي يفهم حتى الكتابة السريعة بالأخطاء الإملائية على الشفت.»",
    "«بدل ما معايير GAHAR وشروط صرف UHI تفضل ورق في ملفات، حوّلناها لقائمة تحقق تفاعلية من 8 نقاط تغطي التحقق الثنائي للهوية، الاسم العلمي INN، وأدوية High-Alert.»",
    "«التطبيق بيبدأ معانا من الصفر بأرقام حقيقية تماماً، وبكده نقدر نعرض لحضرتك تقرير شهري فعلي بعدد المنتفعين المستفيدين والتداخلات اللي تم منعها.»",
    "«الخطة سهلة وبدون أي تكلفة على الفرع: خلال 4 أسابيع نجربها في فرعنا ونقيس الأثر تمهيداً لتعميمها على باقي فروع الإسماعيلية. تحبي نجربها عملياً دلوقتي؟»"
)

@Composable
fun PresentationDeckScreen(
    onClose: () -> Unit,
    onJumpToCounseling: () -> Unit,
    onJumpToSafety: () -> Unit,
    onJumpToUhi: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val pagerState = rememberPagerState(pageCount = { 8 })
    val scope = rememberCoroutineScope()
    var showSpeakerNotes by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Executive Deck Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSoftBg) {
                    Icon(
                        imageVector = Icons.Rounded.Slideshow,
                        contentDescription = null,
                        tint = DeepEmerald,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "العرض التقديمي — نبض",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "شريحة ${pagerState.currentPage + 1} من ${pagerState.pageCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepEmerald
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { showSpeakerNotes = !showSpeakerNotes },
                    modifier = Modifier.testTag("toggle_speaker_notes_btn"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = DeepEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showSpeakerNotes) "إخفاء الكلام" else "تقول إيه؟",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_presentation_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق العرض التقديمي"
                    )
                }
            }
        }

        // Slide Viewport
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
        ) { page ->
            when (page) {
                0 -> Slide1Cover()
                1 -> Slide2ProblemVsSolution()
                2 -> Slide3FourPillarsHub()
                3 -> Slide4WhatsAppCounselingMockup(onTryLive = onJumpToCounseling)
                4 -> Slide5BnfSmartSearch(onTryLive = onJumpToSafety)
                5 -> Slide6UhiGaharStandards(onTryLive = onJumpToUhi)
                6 -> Slide7ImpactAndKpis()
                else -> Slide8RoadmapAndClosing(onFinishPresentation = onClose)
            }
        }

        // Collapsible Speaker Notes Drawer ("ماذا أقول لمديرتي؟")
        AnimatedVisibility(visible = showSpeakerNotes) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = WarmAmberBg,
                border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ماذا تقول لمديرتك في هذه الشريحة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF6B3E00),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = SPEAKER_NOTES[pagerState.currentPage],
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4A2B00)
                    )
                }
            }
        }

        // Bottom Slide Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilledTonalIconButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                enabled = pagerState.currentPage > 0,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = EmeraldSoftBg,
                    contentColor = DeepEmerald
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("slide_prev_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "الشريحة السابقة")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(pagerState.pageCount) { index ->
                    val active = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) DeepEmerald else DeepEmerald.copy(alpha = 0.22f))
                    )
                }
            }

            FilledTonalIconButton(
                onClick = {
                    if (pagerState.currentPage < pagerState.pageCount - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                enabled = pagerState.currentPage < pagerState.pageCount - 1,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = DeepEmerald,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("slide_next_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "الشريحة التالية")
            }
        }
    }
}

@Composable
private fun Slide1Cover() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkEmeraldHeader),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Decorative geometric mint glow arcs
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = MintGlow.copy(alpha = 0.14f),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.1f, size.height * 0.1f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = size.width * 0.35f,
                        center = Offset(size.width * 0.92f, size.height * 0.88f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintGlow.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, MintGlow.copy(alpha = 0.5f))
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
                                text = "الهيئة العامة للرعاية الصحية بالإسماعيلية • UHI & GAHAR",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_pitch_accreditation),
                        contentDescription = "درع التميز الصيدلاني لمبادرة نبض",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Text(
                        text = "مبادرة «نبض» للتميّز الصيدلاني الإكلينيكي",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "منصة ذكية لدعم الصيدلي على الكاونتر: بطاقات إرشاد واتساب، تداخلات BNF، متابعة المزمن، وشروط صرف التأمين الصحي الشامل.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniMetricBadge("BNF", "مرجعية التداخلات", EmeraldSoftBg, DeepEmerald, Modifier.weight(1f))
            MiniMetricBadge("WhatsApp", "إرشاد مباشر", WhatsAppSoftBg, WhatsAppGreen, Modifier.weight(1f))
            MiniMetricBadge("GAHAR", "جاهزية الاعتماد", ClinicalBlueBg, ClinicalBlue, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Slide2ProblemVsSolution() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "02", label = "التحدي اليومي مقابل الحل العملي")
        Text(
            text = "لماذا نحتاج «نبض» بجانب الأنظمة الحالية؟",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkEmeraldHeader,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "0% تداخل مع أنظمة المخزون أو فارما برو — تركيز 100% على أمان المريض وجودة المشورة!",
                style = MaterialTheme.typography.labelLarge,
                color = MintGlow,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(14.dp)
            )
        }

        // Before Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AlertCrimsonBg),
            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "التحدي الحالي على الشباك:",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlertCrimson,
                    fontWeight = FontWeight.Bold
                )
                Text("• المريض ينسى توقيت الجرعات والفصل بين الغدة والحديد والكالسيوم.", style = MaterialTheme.typography.bodySmall)
                Text("• ضغط الكاونتر يصعّب مراجعة تداخلات BNF لكل روشتة يدوياً.", style = MaterialTheme.typography.bodySmall)
                Text("• شروط صرف UHI ومعايير GAHAR موزعة في أدلة ورقية وليست تفاعلية.", style = MaterialTheme.typography.bodySmall)
            }
        }

        // After Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldSoftBg),
            border = BorderStroke(1.5.dp, DeepEmerald.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "التحول مع تطبيق «نبض»:",
                    style = MaterialTheme.typography.titleSmall,
                    color = DarkEmeraldHeader,
                    fontWeight = FontWeight.Bold
                )
                Text("• بطاقة جرعات عربية منسقة تصل على واتساب المنتفع في 15 ثانية.", style = MaterialTheme.typography.bodySmall, color = DarkEmeraldHeader)
                Text("• بحث ذكي بمرجعية BNF يفهم حتى الأخطاء الإملائية ويعرض البديل الآمن.", style = MaterialTheme.typography.bodySmall, color = DarkEmeraldHeader)
                Text("• قائمة تحقق UHI / GAHAR + متابعة شهرية مهذبة لمرضى الأمراض المزمنة.", style = MaterialTheme.typography.bodySmall, color = DarkEmeraldHeader)
            }
        }
    }
}

@Composable
private fun Slide3FourPillarsHub() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "03", label = "معمارية المنظومة")
        Text(
            text = "4 محاور إكلينيكية متكاملة في تطبيق واحد",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        Image(
            painter = painterResource(id = R.drawable.img_pitch_workflow),
            contentDescription = "رسم توضيحي لترابط الصيدلي مع المنتفع عبر نبض",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .clip(RoundedCornerShape(22.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PillarMiniBox(
                icon = Icons.AutoMirrored.Rounded.Send,
                title = "1. إرشاد واتساب",
                desc = "جدول جرعات ذكي يصل لواتساب المنتفع مباشرة.",
                tint = WhatsAppGreen,
                bg = WhatsAppSoftBg,
                modifier = Modifier.weight(1f)
            )
            PillarMiniBox(
                icon = Icons.Rounded.HealthAndSafety,
                title = "2. موسوعة BNF",
                desc = "تداخلات موثقة + دليل علمي/تجاري ذكي.",
                tint = AlertCrimson,
                bg = AlertCrimsonBg,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PillarMiniBox(
                icon = Icons.Rounded.Favorite,
                title = "3. متابعة المزمن",
                desc = "دورة صرف UHI 30 يوماً وتذكير واتساب مهذب.",
                tint = DeepEmerald,
                bg = EmeraldSoftBg,
                modifier = Modifier.weight(1f)
            )
            PillarMiniBox(
                icon = Icons.Rounded.FactCheck,
                title = "4. معايير UHI",
                desc = "قائمة تحقق GAHAR + تدريب دقيقتين للفريق.",
                tint = ClinicalBlue,
                bg = ClinicalBlueBg,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PillarMiniBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Slide4WhatsAppCounselingMockup(onTryLive: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "04", label = "نموذج حي من البرنامج • إرشاد واتساب")
        Text(
            text = "بطاقة جرعات ذكية تصل للمنتفع على واتساب",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        // Authentic In-Slide App Preview Frame
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, DeepEmerald.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(DarkEmeraldHeader, DeepEmerald))
                        )
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "معاينة بطاقة المنتفع • تطبيق نبض (GAHAR)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintGlow
                        )
                        Text(
                            text = "خطة جرعات الغدة الدرقية والأنيميا",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MockScheduleRow("فجراً (على الريق)", "ليفوثيروكسين 50 مكجم (إلتروكسين)", "قبل الإفطار بـ 45 دقيقة بكوب ماء فقط.")
                    MockScheduleRow("بعد الغداء بساعتين", "مكمل الحديد (فيروترون)", "بفارق 4 ساعات عن الغدة وساعتين عن الكالسيوم.")
                    MockScheduleRow("مع العشاء", "كالسيوم + فيتامين د (أوستيوكير)", "مع الوجبة لضمان أعلى امتصاص.")

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarmAmberBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarmAmber, modifier = Modifier.size(18.dp))
                            Text(
                                text = "تنبيه BNF: يمنع الجمع بين إلتروكسين والحديد أو الكالسيوم في نفس التوقيت.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5A3400),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WhatsAppGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "إرسال مباشر على واتساب المريض (+20 تلقائياً)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onTryLive,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
        ) {
            Text("جرّب شاشة إرشاد واتساب مباشرة الآن", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MockScheduleRow(time: String, med: String, note: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(16.dp))
            Column {
                Text(text = "$time — $med", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(text = note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
