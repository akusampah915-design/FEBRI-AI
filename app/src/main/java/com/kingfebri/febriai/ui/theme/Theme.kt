package com.kingfebri.febriai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ThemeMode

@Immutable
data class FebriThemeExtras(
    val isDark: Boolean,
    val isNeon: Boolean,
    val is3D: Boolean,
    val useMonospaceBrand: Boolean,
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
    val depthShadowColor: Color,
    val depthHighlightColor: Color,
    val gridColor: Color,
    val codeBlockBackground: Color,
    val codeBlockHeader: Color,
    val codeBlockText: Color,
    val codeBlockMuted: Color,
    val codeBlockBorder: Color
)

private data class NeonSpec(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val outline: Color,
    val accent: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val onPrimary: Color,
    val onSecondary: Color,
    val userBubbleSurface: Color,
    val codeBackground: Color,
    val codeHeader: Color,
    val codeBorder: Color,
    val is3D: Boolean = false,
    val useMonospaceBrand: Boolean = false,
    val glowAlpha: Float = 0.28f
)

private fun NeonSpec.toColorScheme(): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = onPrimary,
    primaryContainer = surfaceVariant,
    onPrimaryContainer = DarkTextPrimary,
    secondary = gradientStart,
    onSecondary = onSecondary,
    secondaryContainer = surfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    background = background,
    onBackground = DarkTextPrimary,
    surface = surface,
    onSurface = DarkTextPrimary,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = outline,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private fun NeonSpec.toExtras(): FebriThemeExtras = FebriThemeExtras(
    isDark = true,
    isNeon = true,
    is3D = is3D,
    useMonospaceBrand = useMonospaceBrand,
    accent = accent,
    gradientStart = gradientStart,
    gradientEnd = gradientEnd,
    aiCardSurface = surface,
    aiCardBorder = if (is3D) accent.copy(alpha = 0.42f) else outline,
    userBubbleSurface = userBubbleSurface,
    userBubbleBorder = accent.copy(alpha = if (is3D) 0.65f else 0.45f),
    composerSurface = surface,
    composerBorderStart = gradientStart,
    composerBorderEnd = gradientEnd,
    logoGlowColor = gradientStart.copy(alpha = glowAlpha),
    depthShadowColor = Color.Black.copy(alpha = if (is3D) 0.65f else 0.35f),
    depthHighlightColor = accent.copy(alpha = if (is3D) 0.42f else 0.14f),
    gridColor = if (is3D) accent.copy(alpha = 0.22f) else Color.Transparent,
    codeBlockBackground = codeBackground,
    codeBlockHeader = codeHeader,
    codeBlockText = DarkTextPrimary,
    codeBlockMuted = DarkTextSecondary,
    codeBlockBorder = codeBorder
)

private val LightExtras = FebriThemeExtras(
    isDark = false,
    isNeon = false,
    is3D = false,
    useMonospaceBrand = false,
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
    depthShadowColor = Color(0xFF0F172A).copy(alpha = 0.08f),
    depthHighlightColor = Color.White.copy(alpha = 0.7f),
    gridColor = Color.Transparent,
    codeBlockBackground = CodeBlockBackground,
    codeBlockHeader = CodeBlockHeader,
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = CodeBlockBorder
)

private val DarkExtras = FebriThemeExtras(
    isDark = true,
    isNeon = false,
    is3D = false,
    useMonospaceBrand = false,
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
    depthShadowColor = Color.Black.copy(alpha = 0.35f),
    depthHighlightColor = Color.White.copy(alpha = 0.08f),
    gridColor = Color.Transparent,
    codeBlockBackground = CodeBlockBackground,
    codeBlockHeader = CodeBlockHeader,
    codeBlockText = CodeBlockText,
    codeBlockMuted = CodeBlockMuted,
    codeBlockBorder = CodeBlockBorder
)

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

// === 5 TEMA KHUSUS 3D ===
private val Cyberpunk3DSpec = NeonSpec(
    background = Cyberpunk3DBackground,
    surface = Cyberpunk3DSurface,
    surfaceVariant = Cyberpunk3DSurfaceVariant,
    outline = Cyberpunk3DOutline,
    accent = Cyberpunk3DAccent,
    gradientStart = Cyberpunk3DGradientStart,
    gradientEnd = Cyberpunk3DGradientEnd,
    onPrimary = Cyberpunk3DOnPrimary,
    onSecondary = Cyberpunk3DOnPrimary,
    userBubbleSurface = Color(0xFF1A1E34),
    codeBackground = Color(0xFF06070D),
    codeHeader = Color(0xFF151828),
    codeBorder = Color(0xFF2E3858),
    is3D = true,
    useMonospaceBrand = true,
    glowAlpha = 0.34f
)

private val Matrix3DSpec = NeonSpec(
    background = Matrix3DBackground,
    surface = Matrix3DSurface,
    surfaceVariant = Matrix3DSurfaceVariant,
    outline = Matrix3DOutline,
    accent = Matrix3DAccent,
    gradientStart = Matrix3DGradientStart,
    gradientEnd = Matrix3DGradientEnd,
    onPrimary = Matrix3DOnPrimary,
    onSecondary = Matrix3DOnPrimary,
    userBubbleSurface = Color(0xFF0A2112),
    codeBackground = Color(0xFF020703),
    codeHeader = Color(0xFF081A0D),
    codeBorder = Color(0xFF184A26),
    is3D = true,
    useMonospaceBrand = true,
    glowAlpha = 0.30f
)

private val Synthwave3DSpec = NeonSpec(
    background = Synthwave3DBackground,
    surface = Synthwave3DSurface,
    surfaceVariant = Synthwave3DSurfaceVariant,
    outline = Synthwave3DOutline,
    accent = Synthwave3DAccent,
    gradientStart = Synthwave3DGradientStart,
    gradientEnd = Synthwave3DGradientEnd,
    onPrimary = Synthwave3DOnPrimary,
    onSecondary = Synthwave3DOnPrimary,
    userBubbleSurface = Color(0xFF2E1552),
    codeBackground = Color(0xFF0D041A),
    codeHeader = Color(0xFF220E3F),
    codeBorder = Color(0xFF4F247F),
    is3D = true,
    useMonospaceBrand = false,
    glowAlpha = 0.34f
)

private val Oled3DSpec = NeonSpec(
    background = Oled3DBackground,
    surface = Oled3DSurface,
    surfaceVariant = Oled3DSurfaceVariant,
    outline = Oled3DOutline,
    accent = Oled3DAccent,
    gradientStart = Oled3DGradientStart,
    gradientEnd = Oled3DGradientEnd,
    onPrimary = Oled3DOnPrimary,
    onSecondary = Oled3DOnPrimary,
    userBubbleSurface = Color(0xFF161A24),
    codeBackground = Color(0xFF040507),
    codeHeader = Color(0xFF11141C),
    codeBorder = Color(0xFF2C3448),
    is3D = true,
    useMonospaceBrand = false,
    glowAlpha = 0.24f
)

private val Crimson3DSpec = NeonSpec(
    background = Crimson3DBackground,
    surface = Crimson3DSurface,
    surfaceVariant = Crimson3DSurfaceVariant,
    outline = Crimson3DOutline,
    accent = Crimson3DAccent,
    gradientStart = Crimson3DGradientStart,
    gradientEnd = Crimson3DGradientEnd,
    onPrimary = Crimson3DOnPrimary,
    onSecondary = Crimson3DOnPrimary,
    userBubbleSurface = Color(0xFF2A141A),
    codeBackground = Color(0xFF08080A),
    codeHeader = Color(0xFF1C1317),
    codeBorder = Color(0xFF47212B),
    is3D = true,
    useMonospaceBrand = true,
    glowAlpha = 0.32f
)

// === TEMA NEON STANDAR ===
private val NeonNightSpec = NeonSpec(
    background = NeonNightBackground,
    surface = NeonNightSurface,
    surfaceVariant = NeonNightSurfaceVariant,
    outline = NeonNightOutline,
    accent = NeonNightAccent,
    gradientStart = NeonNightGradientStart,
    gradientEnd = NeonNightGradientEnd,
    onPrimary = NeonNightOnPrimary,
    onSecondary = Color(0xFFFFFFFF),
    userBubbleSurface = Color(0xFF202542),
    codeBackground = CodeBlockBackground,
    codeHeader = Color(0xFF14182E),
    codeBorder = Color(0xFF2E355A),
    glowAlpha = 0.30f
)

private val NeonCyberSpec = NeonSpec(
    background = NeonCyberBackground,
    surface = NeonCyberSurface,
    surfaceVariant = NeonCyberSurfaceVariant,
    outline = NeonCyberOutline,
    accent = NeonCyberAccent,
    gradientStart = NeonCyberGradientStart,
    gradientEnd = NeonCyberGradientEnd,
    onPrimary = NeonCyberOnPrimary,
    onSecondary = Color(0xFF041A18),
    userBubbleSurface = Color(0xFF11313B),
    codeBackground = Color(0xFF040B0F),
    codeHeader = Color(0xFF0C2029),
    codeBorder = Color(0xFF1E4654)
)

private val NeonMagentaSpec = NeonSpec(
    background = NeonMagentaBackground,
    surface = NeonMagentaSurface,
    surfaceVariant = NeonMagentaSurfaceVariant,
    outline = NeonMagentaOutline,
    accent = NeonMagentaAccent,
    gradientStart = NeonMagentaGradientStart,
    gradientEnd = NeonMagentaGradientEnd,
    onPrimary = NeonMagentaOnPrimary,
    onSecondary = Color(0xFFFFFFFF),
    userBubbleSurface = Color(0xFF2D1938),
    codeBackground = Color(0xFF0B060E),
    codeHeader = Color(0xFF1F1228),
    codeBorder = Color(0xFF422554)
)

private val NeonGoldSpec = NeonSpec(
    background = NeonGoldBackground,
    surface = NeonGoldSurface,
    surfaceVariant = NeonGoldSurfaceVariant,
    outline = NeonGoldOutline,
    accent = NeonGoldAccent,
    gradientStart = NeonGoldGradientStart,
    gradientEnd = NeonGoldGradientEnd,
    onPrimary = NeonGoldOnPrimary,
    onSecondary = NeonGoldOnPrimary,
    userBubbleSurface = Color(0xFF29210F),
    codeBackground = Color(0xFF0B0904),
    codeHeader = Color(0xFF1D180C),
    codeBorder = Color(0xFF3F341A)
)

private val NeonGreenSpec = NeonSpec(
    background = NeonGreenBackground,
    surface = NeonGreenSurface,
    surfaceVariant = NeonGreenSurfaceVariant,
    outline = NeonGreenOutline,
    accent = NeonGreenAccent,
    gradientStart = NeonGreenGradientStart,
    gradientEnd = NeonGreenGradientEnd,
    onPrimary = NeonGreenOnPrimary,
    onSecondary = NeonGreenOnPrimary,
    userBubbleSurface = Color(0xFF123022),
    codeBackground = Color(0xFF040C08),
    codeHeader = Color(0xFF0D2117),
    codeBorder = Color(0xFF204834)
)

private val NeonRedSpec = NeonSpec(
    background = NeonRedBackground,
    surface = NeonRedSurface,
    surfaceVariant = NeonRedSurfaceVariant,
    outline = NeonRedOutline,
    accent = NeonRedAccent,
    gradientStart = NeonRedGradientStart,
    gradientEnd = NeonRedGradientEnd,
    onPrimary = NeonRedOnPrimary,
    onSecondary = Color(0xFFFFFFFF),
    userBubbleSurface = Color(0xFF2E161D),
    codeBackground = Color(0xFF0C0507),
    codeHeader = Color(0xFF211015),
    codeBorder = Color(0xFF4A232D)
)

private val NeonIceBlueSpec = NeonSpec(
    background = NeonIceBlueBackground,
    surface = NeonIceBlueSurface,
    surfaceVariant = NeonIceBlueSurfaceVariant,
    outline = NeonIceBlueOutline,
    accent = NeonIceBlueAccent,
    gradientStart = NeonIceBlueGradientStart,
    gradientEnd = NeonIceBlueGradientEnd,
    onPrimary = NeonIceBlueOnPrimary,
    onSecondary = NeonIceBlueOnPrimary,
    userBubbleSurface = Color(0xFF132B42),
    codeBackground = Color(0xFF040A12),
    codeHeader = Color(0xFF0E1D30),
    codeBorder = Color(0xFF213E5E)
)

private val NeonPurpleSpec = NeonSpec(
    background = NeonPurpleBackground,
    surface = NeonPurpleSurface,
    surfaceVariant = NeonPurpleSurfaceVariant,
    outline = NeonPurpleOutline,
    accent = NeonPurpleAccent,
    gradientStart = NeonPurpleGradientStart,
    gradientEnd = NeonPurpleGradientEnd,
    onPrimary = NeonPurpleOnPrimary,
    onSecondary = Color(0xFFFFFFFF),
    userBubbleSurface = Color(0xFF251740),
    codeBackground = Color(0xFF090510),
    codeHeader = Color(0xFF1A102E),
    codeBorder = Color(0xFF3A2560)
)

private val NeonOrangeSpec = NeonSpec(
    background = NeonOrangeBackground,
    surface = NeonOrangeSurface,
    surfaceVariant = NeonOrangeSurfaceVariant,
    outline = NeonOrangeOutline,
    accent = NeonOrangeAccent,
    gradientStart = NeonOrangeGradientStart,
    gradientEnd = NeonOrangeGradientEnd,
    onPrimary = NeonOrangeOnPrimary,
    onSecondary = NeonOrangeOnPrimary,
    userBubbleSurface = Color(0xFF301D12),
    codeBackground = Color(0xFF0D0804),
    codeHeader = Color(0xFF22150D),
    codeBorder = Color(0xFF4A2E1C)
)

private val NeonMintSpec = NeonSpec(
    background = NeonMintBackground,
    surface = NeonMintSurface,
    surfaceVariant = NeonMintSurfaceVariant,
    outline = NeonMintOutline,
    accent = NeonMintAccent,
    gradientStart = NeonMintGradientStart,
    gradientEnd = NeonMintGradientEnd,
    onPrimary = NeonMintOnPrimary,
    onSecondary = NeonMintOnPrimary,
    userBubbleSurface = Color(0xFF11322D),
    codeBackground = Color(0xFF040C0B),
    codeHeader = Color(0xFF0C221F),
    codeBorder = Color(0xFF1F4A43)
)

private val NeonSakuraSpec = NeonSpec(
    background = NeonSakuraBackground,
    surface = NeonSakuraSurface,
    surfaceVariant = NeonSakuraSurfaceVariant,
    outline = NeonSakuraOutline,
    accent = NeonSakuraAccent,
    gradientStart = NeonSakuraGradientStart,
    gradientEnd = NeonSakuraGradientEnd,
    onPrimary = NeonSakuraOnPrimary,
    onSecondary = NeonSakuraOnPrimary,
    userBubbleSurface = Color(0xFF301B29),
    codeBackground = Color(0xFF0C060A),
    codeHeader = Color(0xFF22131E),
    codeBorder = Color(0xFF4A2940)
)

private val NeonMonoSpec = NeonSpec(
    background = NeonMonoBackground,
    surface = NeonMonoSurface,
    surfaceVariant = NeonMonoSurfaceVariant,
    outline = NeonMonoOutline,
    accent = NeonMonoAccent,
    gradientStart = NeonMonoGradientStart,
    gradientEnd = NeonMonoGradientEnd,
    onPrimary = NeonMonoOnPrimary,
    onSecondary = NeonMonoOnPrimary,
    userBubbleSurface = Color(0xFF222229),
    codeBackground = Color(0xFF060608),
    codeHeader = Color(0xFF17171C),
    codeBorder = Color(0xFF353540),
    glowAlpha = 0.22f
)

private val NeonLimeSpec = NeonSpec(
    background = NeonLimeBackground,
    surface = NeonLimeSurface,
    surfaceVariant = NeonLimeSurfaceVariant,
    outline = NeonLimeOutline,
    accent = NeonLimeAccent,
    gradientStart = NeonLimeGradientStart,
    gradientEnd = NeonLimeGradientEnd,
    onPrimary = NeonLimeOnPrimary,
    onSecondary = NeonLimeOnPrimary,
    userBubbleSurface = Color(0xFF212E11),
    codeBackground = Color(0xFF080B04),
    codeHeader = Color(0xFF17200C),
    codeBorder = Color(0xFF34461C)
)

private val NeonCobaltSpec = NeonSpec(
    background = NeonCobaltBackground,
    surface = NeonCobaltSurface,
    surfaceVariant = NeonCobaltSurfaceVariant,
    outline = NeonCobaltOutline,
    accent = NeonCobaltAccent,
    gradientStart = NeonCobaltGradientStart,
    gradientEnd = NeonCobaltGradientEnd,
    onPrimary = NeonCobaltOnPrimary,
    onSecondary = Color(0xFFFFFFFF),
    userBubbleSurface = Color(0xFF172347),
    codeBackground = Color(0xFF040710),
    codeHeader = Color(0xFF101830),
    codeBorder = Color(0xFF253666)
)

private fun neonSpecFor(mode: ThemeMode): NeonSpec? = when (mode) {
    ThemeMode.CYBERPUNK_3D -> Cyberpunk3DSpec
    ThemeMode.MATRIX_3D -> Matrix3DSpec
    ThemeMode.SYNTHWAVE_3D -> Synthwave3DSpec
    ThemeMode.OLED_3D -> Oled3DSpec
    ThemeMode.CRIMSON_3D -> Crimson3DSpec
    ThemeMode.NEON_NIGHT -> NeonNightSpec
    ThemeMode.NEON_CYBER -> NeonCyberSpec
    ThemeMode.NEON_MAGENTA -> NeonMagentaSpec
    ThemeMode.NEON_GOLD -> NeonGoldSpec
    ThemeMode.NEON_GREEN -> NeonGreenSpec
    ThemeMode.NEON_RED -> NeonRedSpec
    ThemeMode.NEON_ICE_BLUE -> NeonIceBlueSpec
    ThemeMode.NEON_PURPLE -> NeonPurpleSpec
    ThemeMode.NEON_ORANGE -> NeonOrangeSpec
    ThemeMode.NEON_MINT -> NeonMintSpec
    ThemeMode.NEON_SAKURA -> NeonSakuraSpec
    ThemeMode.NEON_MONO -> NeonMonoSpec
    ThemeMode.NEON_LIME -> NeonLimeSpec
    ThemeMode.NEON_COBALT -> NeonCobaltSpec
    ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK -> null
}

private val DefaultNeonNightExtras = NeonNightSpec.toExtras()

val LocalFebriThemeExtras = staticCompositionLocalOf { DefaultNeonNightExtras }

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

fun swatchForTheme(mode: ThemeMode): ThemeSwatch {
    val neon = neonSpecFor(mode)
    return if (neon != null) {
        ThemeSwatch(neon.background, neon.gradientStart, neon.accent)
    } else {
        when (mode) {
            ThemeMode.SYSTEM -> ThemeSwatch(Color(0xFF1B1F27), Color(0xFFFFFFFF), Color(0xFF64748B))
            ThemeMode.LIGHT -> ThemeSwatch(BackgroundLight, Color(0xFFE2E8F0), Color(0xFF0F172A))
            else -> ThemeSwatch(BackgroundDark, Color(0xFF334155), DarkTextPrimary)
        }
    }
}

@Composable
fun FebriAiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScaleOption: FontScaleOption = FontScaleOption.NORMAL,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val neonSpec = neonSpecFor(themeMode)
    val (colorScheme, extras) = if (neonSpec != null) {
        neonSpec.toColorScheme() to neonSpec.toExtras()
    } else {
        when (themeMode) {
            ThemeMode.SYSTEM -> if (systemDark) DarkColorScheme to DarkExtras else LightColorScheme to LightExtras
            ThemeMode.LIGHT -> LightColorScheme to LightExtras
            else -> DarkColorScheme to DarkExtras
        }
    }

    CompositionLocalProvider(LocalFebriThemeExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildFebriTypography(fontScaleOption.multiplier),
            content = content
        )
    }
}
