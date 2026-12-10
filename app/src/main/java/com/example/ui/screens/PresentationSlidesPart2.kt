package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DrugInteractionsCatalog
import com.example.data.EgyptianDrugIndex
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
internal fun Slide5BnfSmartSearch(onTryLive: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "05", label = "نموذج حي من البرنامج • BNF & Generic-Brand Index")
        Text(
            text = "بحث ذكي يفهم الأخطاء الإملائية بمرجعية BNF",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        // Visual Transformation Diagram: Fast Typo Input -> Smart Engine -> Verified BNF Card
        Card(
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WarmAmberBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "كتابة سريعة على الشفت:",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmber,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "«بلافكس + نكسيوم»",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF5A3400),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = DeepEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSoftBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "ربط تلقائي (INN):",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Clopidogrel + Esomeprazole",
                                style = MaterialTheme.typography.labelMedium,
                                color = DarkEmeraldHeader,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Authentic miniature BNF Severe Card Preview
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AlertCrimsonBg,
                    border = BorderStroke(1.5.dp, AlertCrimson.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReportProblem,
                                contentDescription = null,
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "BNF: Severe — تجنّب الجمع (Avoid)",
                                style = MaterialTheme.typography.labelMedium,
                                color = AlertCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "تثبيط CYP2C19 يُفقد كلوبيدوجريل فاعليته ويزيد خطر جلطة الدعامة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "البديل الآمن (UHI): بانتوبرازول (Pantoprazole — كونترولوك)",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniMetricBadge(
                value = "${EgyptianDrugIndex.drugs.size}+",
                label = "دواء بدليل Brand-Generic",
                bg = EmeraldSoftBg,
                fg = DeepEmerald,
                modifier = Modifier.weight(1f)
            )
            MiniMetricBadge(
                value = "${DrugInteractionsCatalog.entries.size}+",
                label = "تداخل موثّق BNF",
                bg = ClinicalBlueBg,
                fg = ClinicalBlue,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = onTryLive,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
        ) {
            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("جرّب موسوعة BNF مباشرة الآن", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun Slide6UhiGaharStandards(onTryLive: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "06", label = "التوافق الكامل • الهيئة العامة للرعاية الصحية بالإسماعيلية")
        Text(
            text = "قائمة تحقق UHI و GAHAR في جيب كل صيدلي",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        // Custom Canvas Compliance Ring Infographic
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DarkEmeraldHeader),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(88.dp)) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.18f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = MintGlow,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "8 / 8",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "معيار GAHAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintGlow
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "تحويل المعايير من ملفات ورقية إلى تطبيق يومي حي",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "يدعم الصرف الآمن داخل منشآت التأمين الصحي الشامل بالإسماعيلية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        val standards = listOf(
            "NSR 01" to "التحقق الثنائي من هوية المنتفع قبل التسليم",
            "UHI-INN" to "الصرف بالاسم العلمي (المادة الفعالة) وصياغة طمأنة المنتفع",
            "NSR 03" to "التأكد المزدوج لأدوية High-Alert & LASA (أنسولين / وارفارين)",
            "ASP" to "ترشيد المضادات الحيوية ومنع الصرف العشوائي",
            "30 يوماً" to "تنظيم دورة صرف ومتابعة الأمراض المزمنة بـ UHI"
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            standards.forEach { (code, text) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = EmeraldSoftBg) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = DeepEmerald,
                            modifier = Modifier.size(18.dp)
                        )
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
            Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("افتح قائمة تحقق UHI و GAHAR الآن", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun Slide7ImpactAndKpis() {
    val barData = listOf(
        Triple("تثقيف واتساب ورضا المنتفعين", 0.94f, DeepEmerald),
        Triple("الوقاية من التداخلات (BNF)", 0.90f, EmeraldVibrant),
        Triple("جاهزية معايير اعتماد GAHAR", 0.96f, ClinicalBlue),
        Triple("التزام مرضى الأمراض المزمنة", 0.86f, WarmAmber)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "07", label = "مؤشرات الأداء والأثر الإداري (KPIs)")
        Text(
            text = "كيف نقيس نجاح المبادرة بالأرقام داخل الفرع؟",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        // Custom Canvas Bar Infographic
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الأثر المستهدف على جودة الخدمة الصيدلانية بالفرع",
                    style = MaterialTheme.typography.titleSmall,
                    color = DarkEmeraldHeader,
                    fontWeight = FontWeight.Bold
                )
                barData.forEach { (label, ratio, barColor) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "أثر مرتفع",
                                style = MaterialTheme.typography.labelSmall,
                                color = barColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                        ) {
                            drawRoundRect(
                                color = barColor.copy(alpha = 0.14f),
                                size = size,
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            drawRoundRect(
                                color = barColor,
                                size = Size(size.width * ratio, size.height),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldSoftBg,
            border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = DeepEmerald,
                    modifier = Modifier.size(24.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "بداية حقيقية من الصفر (0 بيانات وهمية)",
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkEmeraldHeader,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "كل الأرقام تبدأ من الصفر وتُسجَّل فعلياً مع أول منتفع لتقديم تقرير شهري حقيقي لإدارة الصيدلة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkEmeraldHeader
                    )
                }
            }
        }
    }
}

@Composable
internal fun Slide8RoadmapAndClosing(onFinishPresentation: () -> Unit) {
    val weeks = listOf(
        Triple("الأسبوع 1", "التدشين الداخلي", "اعتماد «نبض» مع فريق صيادلة الفرع وتطبيق قائمة تحقق UHI / GAHAR."),
        Triple("الأسبوع 2", "تفعيل إرشاد واتساب", "إرسال بطاقات الجرعات للمنتفعين أصحاب الوصفات المتعددة والحوامل."),
        Triple("الأسبوع 3", "أكاديمية الدقيقتين", "جرعة تدريبية يومية بداية كل شفت لتوحيد أسلوب المشورة بالاسم العلمي INN."),
        Triple("الأسبوع 4", "تقرير الأثر والتعميم", "عرض مؤشرات الفرع الحقيقية تمهيداً لتعميم المبادرة على فروع الإسماعيلية.")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlideHeaderBadge(number = "08", label = "خطة التنفيذ التجريبي (30 يوماً) • بدون تكلفة")
        Text(
            text = "جاهز للتطبيق الفوري في فرعنا خلال شهر واحد",
            style = MaterialTheme.typography.headlineSmall,
            color = DarkEmeraldHeader,
            fontWeight = FontWeight.Bold
        )

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                weeks.forEachIndexed { idx, (week, title, desc) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(DeepEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (idx < weeks.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(28.dp)
                                        .background(EmeraldSoftBg)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$week — $title",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkEmeraldHeader),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MintGlow,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "«نبض» — لأن كل منتفع يستحق دواءً آمناً ومشورةً واضحة تبقى معه بعد مغادرة الصيدلية",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "شكراً لثقتكم ودعمكم للتميّز الصيدلاني بفرع الإسماعيلية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MintGlow
                )
            }
        }

        Button(
            onClick = onFinishPresentation,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
        ) {
            Text("العودة للوحة التطبيق الرئيسية", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun SlideHeaderBadge(number: String, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(shape = CircleShape, color = DeepEmerald) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
        Surface(shape = RoundedCornerShape(50), color = EmeraldSoftBg) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = DeepEmerald,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
internal fun MiniMetricBadge(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = fg,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}
