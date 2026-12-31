package com.jiupu.manager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// iOS 风格浅色配色
private val iOSBackground = Color(0xFFF2F2F7)
private val iOSCard = Color(0xFFFFFFFF)
private val iOSPrimary = Color(0xFF007AFF)
private val iOSLabel = Color(0xFF000000)
private val iOSSecondaryLabel = Color(0xFF8E8E93)
private val iOSSeparator = Color(0xFFC6C6C8)
private val iOSGreen = Color(0xFF34C759)
private val iOSRed = Color(0xFFFF3B30)
private val iOSOrange = Color(0xFFFF9500)

private val LightColorScheme = lightColorScheme(
    primary = iOSPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5F1FF),
    onPrimaryContainer = iOSPrimary,
    secondary = iOSSecondaryLabel,
    onSecondary = Color.White,
    background = iOSBackground,
    onBackground = iOSLabel,
    surface = iOSCard,
    onSurface = iOSLabel,
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = iOSSecondaryLabel,
    outline = iOSSeparator,
    error = iOSRed,
    onError = Color.White,
    tertiary = iOSGreen
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.White,
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFFF453A),
    tertiary = Color(0xFF30D158)
)

val JiupuTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal)
)

@Composable
fun JiupuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = JiupuTypography,
        content = content
    )
}

object JiupuColors {
    val background = iOSBackground
    val card = iOSCard
    val primary = iOSPrimary
    val label = iOSLabel
    val secondaryLabel = iOSSecondaryLabel
    val separator = iOSSeparator
    val green = iOSGreen
    val red = iOSRed
    val orange = iOSOrange
}
