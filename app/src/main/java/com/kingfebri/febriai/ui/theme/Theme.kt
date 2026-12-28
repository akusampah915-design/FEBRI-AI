package com.kingfebri.febriai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kingfebri.febriai.data.model.ThemeMode

@Immutable
data class FebriThemeExtras(
    val isDark: Boolean,
    val isNeon: Boolean,
    val accent: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val aiCardSurface: Color,
    val aiCardBorder: Color,
    val userBubbleSurface: Color,
    val userBubbleBorder: Color,
    val composerSurface: Color,
    val composerBorderStart: Color,
    val composerBorderEnd: Color,
    val logoGlowColor: Color,
    val codeBlockBackground: Color,
    val codeBlockHeader: Color,
    val codeBlockText: Color,
    val codeBlockMuted: Color,
    val codeBlockBorder: Color
)

private val LightExtras = FebriThemeExtras(
    isDark = false,
    isNeon = false,
    accent = Color(0xFF2563EB),
    gradientStart = Color(0xFF7C3AED),
    gradientEnd = Color(0xFF2563EB),
    aiCardSurface = Color(0xFFF8FAFC),
    aiCardBorder = Color(0xFFE2E8F0),
    userBubbleSurface = Color(0xFFEDEFF5),
    userBubbleBorder = Color(0xFFDCE1EC),
    composerSurface = Color(0xFFF4F6FA),
    composerBorderStart = Color(0xFFCBD5E1),
    composerBorderEnd = Color(0xFFCBD5E1),
    logoGlowColor = Color(0xFF7C3AED).copy(alpha = 0.14f),
    codeBlockBackground = CodeBlockBackground,
    codeBlockHeader = CodeBlockHeader,
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = CodeBlockBorder
)

private val DarkExtras = FebriThemeExtras(
    isDark = true,
    isNeon = false,
    accent = Color(0xFF60A5FA),
    gradientStart = Color(0xFF64748B),
    gradientEnd = Color(0xFF94A3B8),
    aiCardSurface = SurfaceDark,
    aiCardBorder = OutlineDark,
    userBubbleSurface = SurfaceVariantDark,
    userBubbleBorder = Color(0xFF3A4357),
    composerSurface = SurfaceDark,
    composerBorderStart = Color(0xFF3B4458),
    composerBorderEnd = Color(0xFF525E78),
    logoGlowColor = Color(0xFF38BDF8).copy(alpha = 0.16f),
    codeBlockBackground = CodeBlockBackground,
    codeBlockHeader = CodeBlockHeader,
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = CodeBlockBorder
)

private val NeonNightExtras = FebriThemeExtras(
    isDark = true,
    isNeon = true,
    accent = NeonNightAccent,
    gradientStart = NeonNightGradientStart,
    gradientEnd = NeonNightGradientEnd,
    aiCardSurface = NeonNightSurface,
    aiCardBorder = NeonNightOutline,
    userBubbleSurface = Color(0xFF202542),
    userBubbleBorder = NeonNightGradientStart.copy(alpha = 0.55f),
    composerSurface = NeonNightSurface,
    composerBorderStart = NeonNightGradientStart,
    composerBorderEnd = NeonNightAccent,
    logoGlowColor = NeonNightGradientStart.copy(alpha = 0.30f),
    codeBlockBackground = CodeBlockBackground,
    codeBlockHeader = Color(0xFF14182E),
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = Color(0xFF2E355A)
)

private val NeonCyberExtras = FebriThemeExtras(
    isDark = true,
    isNeon = true,
    accent = NeonCyberAccent,
    gradientStart = NeonCyberGradientStart,
    gradientEnd = NeonCyberGradientEnd,
    aiCardSurface = NeonCyberSurface,
    aiCardBorder = NeonCyberOutline,
    userBubbleSurface = Color(0xFF11313B),
    userBubbleBorder = NeonCyberAccent.copy(alpha = 0.50f),
    composerSurface = NeonCyberSurface,
    composerBorderStart = NeonCyberGradientStart,
    composerBorderEnd = NeonCyberAccent,
    logoGlowColor = NeonCyberGradientStart.copy(alpha = 0.28f),
    codeBlockBackground = Color(0xFF040B0F),
    codeBlockHeader = Color(0xFF0C2029),
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = Color(0xFF1E4654)
)

private val NeonMagentaExtras = FebriThemeExtras(
    isDark = true,
    isNeon = true,
    accent = NeonMagentaAccent,
    gradientStart = NeonMagentaGradientStart,
    gradientEnd = NeonMagentaGradientEnd,
    aiCardSurface = NeonMagentaSurface,
    aiCardBorder = NeonMagentaOutline,
    userBubbleSurface = Color(0xFF2D1938),
    userBubbleBorder = NeonMagentaAccent.copy(alpha = 0.52f),
    composerSurface = NeonMagentaSurface,
    composerBorderStart = NeonMagentaGradientStart,
    composerBorderEnd = NeonMagentaGradientEnd,
    logoGlowColor = NeonMagentaGradientStart.copy(alpha = 0.28f),
    codeBlockBackground = Color(0xFF0B060E),
    codeBlockHeader = Color(0xFF1F1228),
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = Color(0xFF422554)
)

val LocalFebriThemeExtras = staticCompositionLocalOf { NeonNightExtras }

object FebriTheme {
    val extras: FebriThemeExtras
        @Composable
        get() = LocalFebriThemeExtras.current
}

data class ThemeSwatch(
    val background: Color,
    val start: Color,
    val end: Color
)

fun swatchForTheme(mode: ThemeMode): ThemeSwatch = when (mode) {
    ThemeMode.SYSTEM -> ThemeSwatch(Color(0xFF1B1F27), Color(0xFFFFFFFF), Color(0xFF64748B))
    ThemeMode.LIGHT -> ThemeSwatch(BackgroundLight, Color(0xFFE2E8F0), Color(0xFF0F172A))
    ThemeMode.DARK -> ThemeSwatch(BackgroundDark, Color(0xFF334155), Color(0xFFF1F5F9))
    ThemeMode.NEON_NIGHT -> ThemeSwatch(NeonNightBackground, NeonNightGradientStart, NeonNightAccent)
    ThemeMode.NEON_CYBER -> ThemeSwatch(NeonCyberBackground, NeonCyberGradientStart, NeonCyberAccent)
    ThemeMode.NEON_MAGENTA -> ThemeSwatch(NeonMagentaBackground, NeonMagentaGradientStart, NeonMagentaGradientEnd)
}

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private val NeonNightColorScheme = darkColorScheme(
    primary = NeonNightAccent,
    onPrimary = NeonNightOnPrimary,
    primaryContainer = Color(0xFF1F1B4B),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = NeonNightGradientStart,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = NeonNightSurfaceVariant,
    onSecondaryContainer = Color(0xFFF1F5F9),
    background = NeonNightBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = NeonNightSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NeonNightSurfaceVariant,
    onSurfaceVariant = Color(0xFFA5B4CB),
    outline = NeonNightOutline,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private val NeonCyberColorScheme = darkColorScheme(
    primary = NeonCyberAccent,
    onPrimary = NeonCyberOnPrimary,
    primaryContainer = Color(0xFF0E333E),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = NeonCyberGradientStart,
    onSecondary = Color(0xFF041A18),
    secondaryContainer = NeonCyberSurfaceVariant,
    onSecondaryContainer = Color(0xFFF1F5F9),
    background = NeonCyberBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = NeonCyberSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NeonCyberSurfaceVariant,
    onSurfaceVariant = Color(0xFFA5B4CB),
    outline = NeonCyberOutline,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private val NeonMagentaColorScheme = darkColorScheme(
    primary = NeonMagentaAccent,
    onPrimary = NeonMagentaOnPrimary,
    primaryContainer = Color(0xFF3A1645),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = NeonMagentaGradientEnd,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = NeonMagentaSurfaceVariant,
    onSecondaryContainer = Color(0xFFF1F5F9),
    background = NeonMagentaBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = NeonMagentaSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NeonMagentaSurfaceVariant,
    onSurfaceVariant = Color(0xFFA5B4CB),
    outline = NeonMagentaOutline,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

@Composable
fun FebriAiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val (colorScheme, extras) = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) DarkColorScheme to DarkExtras else LightColorScheme to LightExtras
        ThemeMode.LIGHT -> LightColorScheme to LightExtras
        ThemeMode.DARK -> DarkColorScheme to DarkExtras
        ThemeMode.NEON_NIGHT -> NeonNightColorScheme to NeonNightExtras
        ThemeMode.NEON_CYBER -> NeonCyberColorScheme to NeonCyberExtras
        ThemeMode.NEON_MAGENTA -> NeonMagentaColorScheme to NeonMagentaExtras
    }

    CompositionLocalProvider(LocalFebriThemeExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FebriAiTypography,
            content = content
        )
    }
}
