package com.charmaser.matterdcldemo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Matter/CSA inspired color palette with a tech-forward aesthetic
private val MatterTeal = Color(0xFF00BFA5)
private val MatterTealDark = Color(0xFF00897B)
private val MatterBlue = Color(0xFF0288D1)
private val MatterPurple = Color(0xFF7C4DFF)
private val DeepSpace = Color(0xFF0D1117)
private val CardDark = Color(0xFF161B22)
private val SurfaceDark = Color(0xFF21262D)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextSecondary = Color(0xFF8B949E)
private val SuccessGreen = Color(0xFF3FB950)
private val WarningYellow = Color(0xFFD29922)
private val ErrorRed = Color(0xFFF85149)

// Light theme colors
private val LightBackground = Color(0xFFFAFBFC)
private val LightSurface = Color(0xFFFFFFFF)
private val LightCard = Color(0xFFF6F8FA)
private val LightTextPrimary = Color(0xFF1F2937)
private val LightTextSecondary = Color(0xFF6B7280)

private val DarkColorScheme = darkColorScheme(
    primary = MatterTeal,
    onPrimary = DeepSpace,
    primaryContainer = MatterTealDark,
    onPrimaryContainer = TextPrimary,
    secondary = MatterBlue,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF01579B),
    onSecondaryContainer = TextPrimary,
    tertiary = MatterPurple,
    onTertiary = TextPrimary,
    background = DeepSpace,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = TextPrimary,
    outline = TextSecondary,
    outlineVariant = SurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = MatterTealDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00251A),
    secondary = MatterBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB3E5FC),
    onSecondaryContainer = Color(0xFF01579B),
    tertiary = MatterPurple,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,
    error = ErrorRed,
    onError = Color.White,
    outline = LightTextSecondary,
    outlineVariant = Color(0xFFE5E7EB)
)

object AppColors {
    val success = SuccessGreen
    val warning = WarningYellow
    val error = ErrorRed
    val matterTeal = MatterTeal
    val matterBlue = MatterBlue
    val scannerOverlay = Color(0x99000000)
    val scannerFrame = MatterTeal
}

@Composable
fun MatterDCLTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
