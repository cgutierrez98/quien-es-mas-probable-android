package com.quienesmasprobable.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MidnightBg = Color(0xFF0C0A18)
val MidnightSurface = Color(0xFF171329)
val MidnightSurfaceHigh = Color(0xFF231D3D)
val BrandPrimary = Color(0xFFA78BFA)
val BrandPink = Color(0xFFF472B6)
val SoftWhite = Color(0xFFF8FAFC)
val MutedText = Color(0xFFA8A2C6)
val DividerSubtle = Color(0x1FFFFFFF)

private val AppDarkColorScheme = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = Color(0xFF180C38),
    secondary = BrandPink,
    onSecondary = Color(0xFF33061D),
    background = MidnightBg,
    onBackground = SoftWhite,
    surface = MidnightSurface,
    onSurface = SoftWhite,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = MutedText,
    outline = DividerSubtle
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun QuienEsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
