package com.bonafide.orders.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bonafide.orders.domain.model.ThemeMode

// Palette taken from the Bonafide menu: sky blue + butter yellow + cream.
private val Blue = Color(0xFF1E6FD9)
private val BlueDark = Color(0xFF8DB8FF)
private val Butter = Color(0xFFFFC53D)
private val Cream = Color(0xFFFFF8EC)
private val Cocoa = Color(0xFF4A2C20)

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E6FF),
    onPrimaryContainer = Color(0xFF00296B),
    secondary = Butter,
    onSecondary = Cocoa,
    secondaryContainer = Color(0xFFFFEBB8),
    onSecondaryContainer = Cocoa,
    tertiary = Cocoa,
    background = Cream,
    surface = Color.White,
    surfaceVariant = Color(0xFFFFEFCF),
    onBackground = Color(0xFF1F1B16),
    onSurface = Color(0xFF1F1B16),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = BlueDark,
    onPrimary = Color(0xFF002E6B),
    primaryContainer = Color(0xFF0F3E85),
    onPrimaryContainer = Color(0xFFD8E6FF),
    secondary = Butter,
    onSecondary = Cocoa,
    secondaryContainer = Color(0xFF5C4300),
    onSecondaryContainer = Color(0xFFFFEBB8),
    tertiary = Color(0xFFE0B8A6),
    background = Color(0xFF14110F),
    surface = Color(0xFF1E1A17),
    surfaceVariant = Color(0xFF2D2722),
    onBackground = Color(0xFFEDE0D4),
    onSurface = Color(0xFFEDE0D4),
    error = Color(0xFFF2B8B5),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun BonafideTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
