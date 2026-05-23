package com.edgescribe.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val EdgeScribeDarkScheme = darkColorScheme(
    primary = EdgeCyan,
    onPrimary = EdgeInk,
    secondary = EdgeBlue,
    onSecondary = Color(0xFF041522),
    tertiary = EdgeEmerald,
    background = Color(0xFF07101F),
    onBackground = Color(0xFFF2F7FF),
    surface = Color(0xFF0B1628),
    onSurface = Color(0xFFF1F5FE),
    surfaceVariant = Color(0xFF1A2941),
    onSurfaceVariant = Color(0xFFB8C2D8),
    primaryContainer = Color(0xFF18485A),
    surfaceContainer = Color(0xFF111D31),
    surfaceContainerHigh = Color(0xFF17253B),
    surfaceContainerHighest = Color(0xFF21314C)
)

private val EdgeScribeLightScheme = lightColorScheme(
    primary = Color(0xFF096B86),
    onPrimary = Color.White,
    secondary = Color(0xFF315E8C),
    onSecondary = Color.White,
    tertiary = Color(0xFF167A58),
    background = Color(0xFFF3F8FF),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFE3ECF7),
    onSurfaceVariant = Color(0xFF667085),
    primaryContainer = Color(0xFFD7F5FF),
    surfaceContainer = Color(0xFFF5FAFF),
    surfaceContainerHigh = Color(0xFFEAF4FF),
    surfaceContainerHighest = Color(0xFFDCEBFA)
)

private val EdgeTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 38.sp,
        lineHeight = 42.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 28.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp
    )
)

private val EdgeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp)
)

@Composable
fun EdgeScribeTheme(content: @Composable () -> Unit) {
    val darkMode = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (darkMode) EdgeScribeDarkScheme else EdgeScribeLightScheme,
        typography = EdgeTypography,
        shapes = EdgeShapes,
        content = content
    )
}
