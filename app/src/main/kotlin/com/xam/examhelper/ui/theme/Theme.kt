package com.xam.examhelper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class XamAtmosphericPalette(
    val isDarkAtmospheric: Boolean,
    val backgroundBrush: Brush,
    val headerTitleColor: Color,
    val headerSubtitleColor: Color,
    val headerChipBg: Color,
    val cardSurface: Color,
    val cardSecondarySurface: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val ctaContainer: Color,
    val ctaContent: Color,
    val progressTrack: Color,
    val progressIndicator: Color,
    val weekActivePill: Color,
)

private val LightAtmospheric = XamAtmosphericPalette(
    isDarkAtmospheric = false,
    backgroundBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to LightSkyTop,
            0.26f to LightSkyMid,
            0.55f to LightSkyGlow,
            1.0f to LightCanvasBottom,
        )
    ),
    headerTitleColor = Color.White,
    headerSubtitleColor = Color(0xD9FFFFFF),
    headerChipBg = Color(0x33FFFFFF),
    cardSurface = FrostedWhite,
    cardSecondarySurface = FrostedWhiteSoft,
    cardBorder = Color(0x99FFFFFF),
    textPrimary = InkBlack,
    textSecondary = InkMuted,
    ctaContainer = InkBlack,
    ctaContent = Color.White,
    progressTrack = Color(0x33101419),
    progressIndicator = InkBlack,
    weekActivePill = Color.White,
)

private val DarkAtmospheric = XamAtmosphericPalette(
    isDarkAtmospheric = true,
    backgroundBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to DarkSkyTop,
            0.22f to DarkSkyMid,
            0.46f to DarkSkyBlue,
            0.74f to DarkCanvasGlow,
            1.0f to DarkCanvasBottom,
        )
    ),
    headerTitleColor = Color.White,
    headerSubtitleColor = Color(0xFFA2B8E0),
    headerChipBg = Color(0x28FFFFFF),
    cardSurface = FrostedWhite,
    cardSecondarySurface = Color(0xCCFFFFFF),
    cardBorder = Color(0x88FFFFFF),
    textPrimary = InkBlack,
    textSecondary = InkMuted,
    ctaContainer = InkBlack,
    ctaContent = Color.White,
    progressTrack = Color(0x33FFFFFF),
    progressIndicator = Color.White,
    weekActivePill = Color.White,
)

val LocalXamPalette = staticCompositionLocalOf { LightAtmospheric }

private val XamColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = Color.White,
    secondary = AccentBlue,
    background = LightCanvasBottom,
    surface = Color.White,
    onBackground = InkBlack,
    onSurface = InkBlack,
)

@Composable
fun XamTheme(
    isDarkAtmospheric: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = if (isDarkAtmospheric) DarkAtmospheric else LightAtmospheric
    CompositionLocalProvider(LocalXamPalette provides palette) {
        MaterialTheme(
            colorScheme = XamColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
