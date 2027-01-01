package com.example.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemePalette(val prefKey: String) {
    BURGUNDY("burgundy"),
    SLATE_BLUE("slate_blue");

    companion object {
        fun fromPrefKey(key: String?): AppThemePalette =
            entries.firstOrNull { it.prefKey.equals(key, ignoreCase = true) } ?: BURGUNDY
    }
}

@Immutable
data class FinanceExtendedColors(
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val burgundy: Color,
    val burgundyRich: Color,
    val champagne: Color,
    val terracotta: Color,
    val softSurface: Color,
    val border: Color,
    val heroText: Color,
    val heroSubText: Color,
    val heroAccent: Color,
    val heroGradientColors: List<Color>,
    val heroRimColors: List<Color>,
    val heroOrbColor: Color,
    val heroNegTint: Color,
    val buttonGradientColors: List<Color>,
    val badgeGradientColors: List<Color>,
    val ringSweepColors: List<Color>,
    val chartPalette: List<Color>,
    val chartBarIncomeColors: List<Color>,
    val chartBarExpenseColors: List<Color>,
    val chartOtTiffinColors: List<Color>,
    val chartOtRegularColors: List<Color>,
    val backdropVeilTop: Color,
    val backdropVeilMid: Color,
    val backdropVeilBottom: Color,
    val mutedText: Color,
    val glassSurfaceTop: Color,
    val glassSurfaceBottom: Color,
    val glassInnerTop: Color,
    val glassInnerBottom: Color,
    val glassInputBg: Color,
    val glassDialogBg: Color,
    val glassRimHighlight: Color,
    val glassRimSubtle: Color,
    val glassShadowSpot: Color,
    val glassShadowAmbient: Color,
    val navActiveBg: Color,
    val isDark: Boolean,
    val palette: AppThemePalette
)

private val BurgundyLightExtended = FinanceExtendedColors(
    positive = PositiveJade,
    positiveContainer = PositiveJadeContainer,
    negative = NegativeCrimson,
    negativeContainer = NegativeCrimsonContainer,
    burgundy = BurgundyDeep,
    burgundyRich = BurgundyRich,
    champagne = ChampagnePeach,
    terracotta = RoseTerracotta,
    softSurface = SilkBlush,
    border = SilkBorder,
    heroText = ChampagneBright,
    heroSubText = ChampagnePeach,
    heroAccent = ChampagneGoldAccent,
    heroGradientColors = listOf(HeroObsidianDeep, BurgundyDeep, HeroShimmerBurgundy, HeroShimmerRose),
    heroRimColors = listOf(ChampagneBright.copy(alpha = 0.62f), ChampagneGoldAccent.copy(alpha = 0.34f), BurgundyDeep.copy(alpha = 0.55f)),
    heroOrbColor = ChampagnePeach.copy(alpha = 0.62f),
    heroNegTint = NegativeChampagneTint,
    buttonGradientColors = listOf(BurgundyDeep, BurgundyRich, Color(0xFF96373B)),
    badgeGradientColors = listOf(BurgundyDeep, BurgundyMid),
    ringSweepColors = listOf(ChampagneBright, ChampagnePeach, RoseTerracotta, ChampagneBright),
    chartPalette = ChartPalette,
    chartBarIncomeColors = listOf(RoseTerracotta, BurgundyDeep),
    chartBarExpenseColors = listOf(ChampagnePeach, NegativeCrimson.copy(alpha = 0.85f)),
    chartOtTiffinColors = listOf(ChampagnePeach, RoseTerracotta),
    chartOtRegularColors = listOf(BurgundyMid, BurgundyDeep),
    backdropVeilTop = SilkBg.copy(alpha = 0.42f),
    backdropVeilMid = SilkBg.copy(alpha = 0.28f),
    backdropVeilBottom = SilkBg.copy(alpha = 0.42f),
    mutedText = MauveMuted,
    glassSurfaceTop = GlassLightTop,
    glassSurfaceBottom = GlassLightBottom,
    glassInnerTop = GlassLightInnerTop,
    glassInnerBottom = GlassLightInnerBottom,
    glassInputBg = GlassLightInput,
    glassDialogBg = GlassLightDialog,
    glassRimHighlight = GlassLightRimStart,
    glassRimSubtle = GlassLightRimEnd,
    glassShadowSpot = GlassLightShadowSpot,
    glassShadowAmbient = GlassLightShadowAmbient,
    navActiveBg = ChampagnePeach.copy(alpha = 0.58f),
    isDark = false,
    palette = AppThemePalette.BURGUNDY
)

private val BurgundyDarkExtended = FinanceExtendedColors(
    positive = BordeauxPositive,
    positiveContainer = Color(0xFF17382D),
    negative = BordeauxNegative,
    negativeContainer = Color(0xFF4A1720),
    burgundy = BurgundyDeep,
    burgundyRich = BurgundyRich,
    champagne = ChampagnePeach,
    terracotta = RoseTerracotta,
    softSurface = BordeauxElevated,
    border = BordeauxBorder,
    heroText = ChampagneBright,
    heroSubText = ChampagnePeach,
    heroAccent = ChampagneGoldAccent,
    heroGradientColors = listOf(HeroObsidianDeep, BurgundyDeep, HeroShimmerBurgundy, HeroShimmerRose),
    heroRimColors = listOf(ChampagneBright.copy(alpha = 0.62f), ChampagneGoldAccent.copy(alpha = 0.34f), BurgundyDeep.copy(alpha = 0.55f)),
    heroOrbColor = ChampagnePeach.copy(alpha = 0.62f),
    heroNegTint = NegativeChampagneTint,
    buttonGradientColors = listOf(ChampagnePeach, Color(0xFFF3B38F)),
    badgeGradientColors = listOf(ChampagnePeach, RoseTerracotta),
    ringSweepColors = listOf(ChampagneBright, ChampagnePeach, RoseTerracotta, ChampagneBright),
    chartPalette = ChartPalette,
    chartBarIncomeColors = listOf(RoseTerracotta, BurgundyDeep),
    chartBarExpenseColors = listOf(ChampagnePeach, NegativeCrimson.copy(alpha = 0.85f)),
    chartOtTiffinColors = listOf(ChampagnePeach, RoseTerracotta),
    chartOtRegularColors = listOf(BurgundyMid, BurgundyDeep),
    backdropVeilTop = BordeauxNightBg.copy(alpha = 0.46f),
    backdropVeilMid = BordeauxNightBg.copy(alpha = 0.30f),
    backdropVeilBottom = BordeauxNightBg.copy(alpha = 0.48f),
    mutedText = ChampagneMuted,
    glassSurfaceTop = GlassDarkTop,
    glassSurfaceBottom = GlassDarkBottom,
    glassInnerTop = GlassDarkInnerTop,
    glassInnerBottom = GlassDarkInnerBottom,
    glassInputBg = GlassDarkInput,
    glassDialogBg = GlassDarkDialog,
    glassRimHighlight = GlassDarkRimStart,
    glassRimSubtle = GlassDarkRimEnd,
    glassShadowSpot = GlassDarkShadowSpot,
    glassShadowAmbient = GlassDarkShadowAmbient,
    navActiveBg = BurgundyRich.copy(alpha = 0.58f),
    isDark = true,
    palette = AppThemePalette.BURGUNDY
)

private val SlateLightExtended = FinanceExtendedColors(
    positive = PositiveJade,
    positiveContainer = PositiveJadeContainer,
    negative = NegativeCrimson,
    negativeContainer = NegativeCrimsonContainer,
    burgundy = SlateBlueDeep,
    burgundyRich = SlateBlueRich,
    champagne = SlateIceSilver,
    terracotta = SlateBlue,
    softSurface = SlateLightSurface,
    border = SlateLightBorder,
    heroText = SlatePureWhite,
    heroSubText = Color(0xFFE4ECF4),
    heroAccent = SlateIceSilver,
    heroGradientColors = listOf(SlateHeroObsidian, SlateHeroDeep, SlateHeroMid, SlateHeroLight),
    heroRimColors = listOf(SlatePureWhite.copy(alpha = 0.72f), SlateIceSilver.copy(alpha = 0.42f), SlateBlueDeep.copy(alpha = 0.55f)),
    heroOrbColor = SlatePureWhite.copy(alpha = 0.38f),
    heroNegTint = NegativeChampagneTint,
    buttonGradientColors = listOf(SlateBlueDeep, SlateBlueRich, SlateBlue),
    badgeGradientColors = listOf(SlateBlueDeep, SlateBlue),
    ringSweepColors = listOf(SlatePureWhite, SlateIceSilver, SlateBlueLight, SlatePureWhite),
    chartPalette = SlateChartPalette,
    chartBarIncomeColors = listOf(SlateBlue, SlateBlueDeep),
    chartBarExpenseColors = listOf(SlateIceSilver, NegativeCrimson.copy(alpha = 0.80f)),
    chartOtTiffinColors = listOf(SlateBlueLight, SlateBlue),
    chartOtRegularColors = listOf(SlateBlueRich, SlateBlueDeep),
    backdropVeilTop = SlateLightBg.copy(alpha = 0.62f),
    backdropVeilMid = SlatePureWhite.copy(alpha = 0.44f),
    backdropVeilBottom = SlateLightBg.copy(alpha = 0.64f),
    mutedText = SlateLightMuted,
    glassSurfaceTop = SlateGlassLightTop,
    glassSurfaceBottom = SlateGlassLightBottom,
    glassInnerTop = SlateGlassLightInnerTop,
    glassInnerBottom = SlateGlassLightInnerBottom,
    glassInputBg = SlateGlassLightInput,
    glassDialogBg = SlateGlassLightDialog,
    glassRimHighlight = SlateGlassLightRimStart,
    glassRimSubtle = SlateGlassLightRimEnd,
    glassShadowSpot = SlateGlassLightShadowSpot,
    glassShadowAmbient = SlateGlassLightShadowAmbient,
    navActiveBg = SlateBlue.copy(alpha = 0.20f),
    isDark = false,
    palette = AppThemePalette.SLATE_BLUE
)

private val SlateDarkExtended = FinanceExtendedColors(
    positive = BordeauxPositive,
    positiveContainer = Color(0xFF17382D),
    negative = BordeauxNegative,
    negativeContainer = Color(0xFF4A1720),
    burgundy = SlateBlueDeep,
    burgundyRich = SlateBlueRich,
    champagne = SlateIceSilver,
    terracotta = SlateBlueLight,
    softSurface = SlateDarkElevated,
    border = SlateDarkBorder,
    heroText = SlatePureWhite,
    heroSubText = SlateIceSilver,
    heroAccent = SlateIceSilver,
    heroGradientColors = listOf(Color(0xFF10171F), SlateHeroObsidian, SlateHeroDeep, SlateHeroMid),
    heroRimColors = listOf(SlatePureWhite.copy(alpha = 0.46f), SlateIceSilver.copy(alpha = 0.28f), SlateBlueDeep.copy(alpha = 0.55f)),
    heroOrbColor = SlateIceSilver.copy(alpha = 0.34f),
    heroNegTint = NegativeChampagneTint,
    buttonGradientColors = listOf(SlateIceSilver, SlateBlueLight),
    badgeGradientColors = listOf(SlateIceSilver, SlateBlue),
    ringSweepColors = listOf(SlatePureWhite, SlateIceSilver, SlateBlueLight, SlatePureWhite),
    chartPalette = SlateChartPalette,
    chartBarIncomeColors = listOf(SlateBlueLight, SlateBlue),
    chartBarExpenseColors = listOf(SlateIceSilver, BordeauxNegative.copy(alpha = 0.85f)),
    chartOtTiffinColors = listOf(SlateIceSilver, SlateBlueLight),
    chartOtRegularColors = listOf(SlateBlue, SlateBlueDeep),
    backdropVeilTop = SlateDarkBg.copy(alpha = 0.64f),
    backdropVeilMid = SlateDarkCard.copy(alpha = 0.46f),
    backdropVeilBottom = SlateDarkBg.copy(alpha = 0.68f),
    mutedText = SlateDarkMuted,
    glassSurfaceTop = SlateGlassDarkTop,
    glassSurfaceBottom = SlateGlassDarkBottom,
    glassInnerTop = SlateGlassDarkInnerTop,
    glassInnerBottom = SlateGlassDarkInnerBottom,
    glassInputBg = SlateGlassDarkInput,
    glassDialogBg = SlateGlassDarkDialog,
    glassRimHighlight = SlateGlassDarkRimStart,
    glassRimSubtle = SlateGlassDarkRimEnd,
    glassShadowSpot = SlateGlassDarkShadowSpot,
    glassShadowAmbient = SlateGlassDarkShadowAmbient,
    navActiveBg = SlateBlue.copy(alpha = 0.42f),
    isDark = true,
    palette = AppThemePalette.SLATE_BLUE
)

val LocalFinanceColors = staticCompositionLocalOf { BurgundyLightExtended }

private val BurgundyLightColorScheme = lightColorScheme(
    primary = BurgundyDeep,
    onPrimary = ChampagneBright,
    primaryContainer = ChampagnePeach,
    onPrimaryContainer = BurgundyDeep,
    secondary = BurgundyRich,
    onSecondary = ChampagneBright,
    secondaryContainer = SilkBlush,
    onSecondaryContainer = BurgundyInk,
    tertiary = RoseTerracotta,
    onTertiary = Color.White,
    background = SilkBg,
    onBackground = BurgundyInk,
    surface = SilkCard,
    onSurface = BurgundyInk,
    surfaceVariant = SilkBlush,
    onSurfaceVariant = MauveMuted,
    outline = SilkBorder,
    error = NegativeCrimson,
    onError = Color.White,
    errorContainer = NegativeCrimsonContainer,
    onErrorContainer = NegativeCrimson
)

private val BurgundyDarkColorScheme = darkColorScheme(
    primary = ChampagnePeach,
    onPrimary = BurgundyDeep,
    primaryContainer = BordeauxElevated,
    onPrimaryContainer = ChampagnePeach,
    secondary = RoseTerracotta,
    onSecondary = BordeauxNightBg,
    secondaryContainer = BordeauxElevated,
    onSecondaryContainer = ChampagneInk,
    tertiary = BurgundyRich,
    onTertiary = ChampagneBright,
    background = BordeauxNightBg,
    onBackground = ChampagneInk,
    surface = BordeauxCard,
    onSurface = ChampagneInk,
    surfaceVariant = BordeauxElevated,
    onSurfaceVariant = ChampagneMuted,
    outline = BordeauxBorder,
    error = BordeauxNegative,
    onError = BordeauxNightBg,
    errorContainer = Color(0xFF4A1720),
    onErrorContainer = BordeauxNegative
)

private val SlateLightColorScheme = lightColorScheme(
    primary = SlateBlueDeep,
    onPrimary = SlatePureWhite,
    primaryContainer = Color(0xFFDCE5EE),
    onPrimaryContainer = SlateBlueDeep,
    secondary = SlateBlue,
    onSecondary = SlatePureWhite,
    secondaryContainer = SlateLightSurface,
    onSecondaryContainer = SlateLightInk,
    tertiary = SlateBlueLight,
    onTertiary = SlatePureWhite,
    background = SlateLightBg,
    onBackground = SlateLightInk,
    surface = SlateLightCard,
    onSurface = SlateLightInk,
    surfaceVariant = SlateLightSurface,
    onSurfaceVariant = SlateLightMuted,
    outline = SlateLightBorder,
    error = NegativeCrimson,
    onError = Color.White,
    errorContainer = NegativeCrimsonContainer,
    onErrorContainer = NegativeCrimson
)

private val SlateDarkColorScheme = darkColorScheme(
    primary = SlateIceSilver,
    onPrimary = SlateDarkBg,
    primaryContainer = SlateDarkElevated,
    onPrimaryContainer = SlateIceSilver,
    secondary = SlateBlueLight,
    onSecondary = SlateDarkBg,
    secondaryContainer = SlateDarkElevated,
    onSecondaryContainer = SlateDarkInk,
    tertiary = SlateBlue,
    onTertiary = SlatePureWhite,
    background = SlateDarkBg,
    onBackground = SlateDarkInk,
    surface = SlateDarkCard,
    onSurface = SlateDarkInk,
    surfaceVariant = SlateDarkElevated,
    onSurfaceVariant = SlateDarkMuted,
    outline = SlateDarkBorder,
    error = BordeauxNegative,
    onError = SlateDarkBg,
    errorContainer = Color(0xFF4A1720),
    onErrorContainer = BordeauxNegative
)

@Composable
fun MyFinancesTheme(
    darkTheme: Boolean = false,
    palette: AppThemePalette = AppThemePalette.BURGUNDY,
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (palette) {
        AppThemePalette.BURGUNDY -> if (darkTheme) BurgundyDarkColorScheme else BurgundyLightColorScheme
        AppThemePalette.SLATE_BLUE -> if (darkTheme) SlateDarkColorScheme else SlateLightColorScheme
    }
    val extended = remember(darkTheme, palette) {
        when (palette) {
            AppThemePalette.BURGUNDY -> if (darkTheme) BurgundyDarkExtended else BurgundyLightExtended
            AppThemePalette.SLATE_BLUE -> if (darkTheme) SlateDarkExtended else SlateLightExtended
        }
    }
    val typography = remember(isBengali) { buildAppTypography(isBengali) }

    CompositionLocalProvider(LocalFinanceColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                content = content
            )
        }
    }
}
