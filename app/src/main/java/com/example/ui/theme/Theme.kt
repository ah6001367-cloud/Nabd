package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val CarePulseLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoftBg,
    onPrimaryContainer = DarkEmeraldHeader,
    secondary = EmeraldVibrant,
    onSecondary = Color.White,
    secondaryContainer = ClinicalBlueBg,
    onSecondaryContainer = ClinicalBlue,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberBg,
    onTertiaryContainer = Color(0xFF6B3E00),
    background = IvoryCanvas,
    onBackground = InkPrimary,
    surface = PureCard,
    onSurface = InkPrimary,
    surfaceVariant = SoftTintCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = IvoryCanvas,
    surfaceContainer = SoftTintCard,
    surfaceContainerHigh = ElevatedTint,
    outline = SubtleBorder,
    outlineVariant = Color(0xFFE0ECE9),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonBg,
    onErrorContainer = AlertCrimson
)

val CarePulseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CarePulseTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = CarePulseLightColorScheme,
            typography = Typography,
            shapes = CarePulseShapes,
            content = content
        )
    }
}
