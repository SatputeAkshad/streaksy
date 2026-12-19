package com.daytoday.streaksy.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Dopamine Maximalism: a deep indigo canvas so saturated neon reads loud, chunky rounded cards
 * filled with each habit's colour, sticker badges and bouncy check-ins.
 */
object Dopamine {
    val Canvas = Color(0xFF140E2B)
    val Card = Color(0xFF221A47)
    val CardHigh = Color(0xFF2D2359)
    val Line = Color(0xFF3F3377)
    val Ink = Color(0xFF1A1033)

    val Pink = Color(0xFFFF3D9A)
    val Lime = Color(0xFFC6FF2E)
    val Cobalt = Color(0xFF5B7BFF)
    val Orange = Color(0xFFFF8A1F)
    val Cyan = Color(0xFF28E0FF)
    val Violet = Color(0xFFB05CFF)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB9AEE0)

    /** Hot gradient used on hero tiles and the progress bar. */
    val Hot = listOf(Pink, Orange, Lime)
}

private val DopamineColors = darkColorScheme(
    primary = Dopamine.Lime,
    onPrimary = Dopamine.Ink,
    primaryContainer = Dopamine.Line,
    onPrimaryContainer = Dopamine.Lime,
    secondary = Dopamine.Pink,
    onSecondary = Dopamine.Ink,
    secondaryContainer = Dopamine.Pink,
    onSecondaryContainer = Dopamine.Ink,
    background = Dopamine.Canvas,
    onBackground = Dopamine.TextPrimary,
    surface = Dopamine.Canvas,
    onSurface = Dopamine.TextPrimary,
    surfaceVariant = Dopamine.Card,
    onSurfaceVariant = Dopamine.TextSecondary,
    surfaceContainer = Dopamine.Card,
    surfaceContainerLow = Dopamine.CardHigh,
    surfaceContainerHigh = Dopamine.CardHigh,
    surfaceContainerHighest = Dopamine.CardHigh,
    outline = Color(0xFF7C70B8),
    outlineVariant = Dopamine.Line,
    error = Color(0xFFFF6B8A),
)

private val AppTypography = Typography(
    displayMedium = TextStyle(fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp),
    headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(36.dp),
)

@Composable
fun StreaksyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DopamineColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
