package com.heartwolfremain.enakievo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Background = Color(0xFF070B14)
val Panel = Color(0xFF0D1627)
val Panel2 = Color(0xFF111D33)
val Panel3 = Color(0xFF16243D)
val TextMain = Color(0xFFF3F7FF)
val Muted = Color(0xFF91A3BC)
val Muted2 = Color(0xFF657892)
val Amber = Color(0xFFFFB84D)
val Amber2 = Color(0xFFFF9E2C)
val Blue = Color(0xFF4DA3FF)
val Green = Color(0xFF57D68D)
val Violet = Color(0xFFB07CFF)
val Coral = Color(0xFFFF7A7A)
val Line = Color(0x1AFFFFFF)

fun districtColor(district: String): Color = when (district) {
    "vatutino" -> Blue
    "filtr" -> Violet
    "village" -> Green
    "satellite" -> Coral
    else -> Amber
}

private val DarkColors = darkColorScheme(
    primary = Amber,
    onPrimary = Background,
    secondary = Green,
    onSecondary = Background,
    tertiary = Blue,
    background = Background,
    onBackground = TextMain,
    surface = Panel,
    onSurface = TextMain,
    surfaceVariant = Panel2,
    onSurfaceVariant = Muted,
    outline = Color(0x33FFFFFF),
    error = Coral,
    onError = Background
)

@Composable
fun EnakievoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography(
            headlineLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = (-0.6).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                letterSpacing = (-0.4).sp
            ),
            titleLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            ),
            titleMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                lineHeight = 19.sp
            ),
            labelLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        ),
        content = content
    )
}
