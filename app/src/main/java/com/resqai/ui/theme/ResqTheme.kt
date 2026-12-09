package com.resqai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ResqColors {
    val NavyBackground = Color(0xFF070D19)
    val NavySurface = Color(0xFF0F1A2E)
    val NavySurfaceVariant = Color(0xFF162542)
    val NavyBorder = Color(0xFF23385E)

    val ElectricBlue = Color(0xFF2979FF)
    val ElectricBlueLight = Color(0xFF64B5F6)
    val CyanAccent = Color(0xFF00D4FF)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB6C4DC)
    val TextMuted = Color(0xFF7D90B2)

    val EmergencyRed = Color(0xFFFF3B5C)
    val WarningAmber = Color(0xFFFFB020)
    val SafeGreen = Color(0xFF1ED760)
}

private val ResqDarkColorScheme = darkColorScheme(
    primary = ResqColors.ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ResqColors.NavySurfaceVariant,
    onPrimaryContainer = ResqColors.CyanAccent,
    secondary = ResqColors.CyanAccent,
    onSecondary = ResqColors.NavyBackground,
    secondaryContainer = ResqColors.NavySurfaceVariant,
    onSecondaryContainer = ResqColors.TextPrimary,
    background = ResqColors.NavyBackground,
    onBackground = ResqColors.TextPrimary,
    surface = ResqColors.NavySurface,
    onSurface = ResqColors.TextPrimary,
    surfaceVariant = ResqColors.NavySurfaceVariant,
    onSurfaceVariant = ResqColors.TextSecondary,
    outline = ResqColors.NavyBorder,
    error = ResqColors.EmergencyRed,
    onError = Color.White
)

private val ResqTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = ResqColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        color = ResqColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = ResqColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = ResqColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = ResqColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = ResqColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = ResqColors.TextSecondary
    )
)

@Composable
fun ResqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ResqDarkColorScheme,
        typography = ResqTypography,
        content = content
    )
}
