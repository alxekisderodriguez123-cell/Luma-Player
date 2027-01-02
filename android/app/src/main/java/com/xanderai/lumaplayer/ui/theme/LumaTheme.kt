package com.xanderai.lumaplayer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.model.AccentPreset
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.GestureSensitivity
import com.xanderai.lumaplayer.data.model.LibraryViewStyle
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.ThemeMode
import com.xanderai.lumaplayer.data.preferences.AppSettings

/**
 * Canonical Aureo visual identity palette:
 * - Black & graphite surfaces
 * - Gold brand accents
 * - White & silver typography/specular highlights
 * - Blue & cyan active states
 * - Restrained Google-inspired RGB stops for multicolor gradients (green never dominates solo)
 */
object AureoPalette {
    val Obsidian = Color(0xFF06080D)
    val Graphite = Color(0xFF0C1018)
    val GraphiteSurface = Color(0xFF141923)
    val GraphiteElevated = Color(0xFF1A202D)
    val GoldLight = Color(0xFFF5D38A)
    val GoldRich = Color(0xFFD99838)
    val GoldSoft = Color(0xFFE0C285)
    val GoldAmbient = Color(0xFF9C7228)
    val GoldDeepSurface = Color(0xFF1A150B)
    val Silver = Color(0xFFE2E8F0)
    val Cyan = Color(0xFF4EC2F6)
    val CyanDeep = Color(0xFF38A8E8)
    val ActivePillDark = Color(0xFF1E1A11)
    val GoogleBlue = Color(0xFF4285F4)
    val GoogleRed = Color(0xFFEA4335)
    val GoogleYellow = Color(0xFFFBBC05)
    val GoogleGreen = Color(0xFF34A853)
}

@Immutable
data class LumaGlassPalette(
    val isDark: Boolean,
    val hasCustomBackground: Boolean,
    val cardOpacity: Float,
    val glassBlurLevel: Float,
    val animationsEnabled: Boolean,
    val lightingEffectsEnabled: Boolean,
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassHighlightBorder: Color,
    val glassSubtleBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentGlow: Color,
    val orbOne: Color,
    val orbTwo: Color,
    val navSurface: Color,
    val danger: Color
)

@Immutable
data class LumaEffectsConfig(
    val animationsEnabled: Boolean = true,
    val motionIntensity: MotionIntensity = MotionIntensity.FULL,
    val reducedMotion: Boolean = false,
    val batterySaverMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val artworkAnimationEnabled: Boolean = true,
    val dynamicBackgroundEnabled: Boolean = true,
    val lightingEffectsEnabled: Boolean = true,
    val glassBlurLevel: Float = 0.72f,
    val glassRefractionLevel: Float = 0.78f,
    val glassReflectionLevel: Float = 0.82f,
    val glassLightingLevel: Float = 0.82f,
    val liquidGlassMode: LiquidGlassMode = LiquidGlassMode.FULL,
    val gestureSensitivity: GestureSensitivity = GestureSensitivity.MEDIUM,
    val coverFlowEnabled: Boolean = true,
    val libraryViewStyle: LibraryViewStyle = LibraryViewStyle.COVER_FLOW,
    val transitionSpeed: Float = 1.0f,
    val coverFlowPerspective: Float = 0.78f,
    val cardScale: Float = 1.0f,
    val verticalStackEnabled: Boolean = false,
    val verticalStackPerspective: Float = 0.85f,
    val verticalStackCardScale: Float = 1.0f,
    val verticalStackOverlap: Float = 0.34f,
    val verticalStackSpeed: Float = 1.0f,
    val verticalStackMotionIntensity: MotionIntensity = MotionIntensity.FULL,
    val pinchZoomEnabled: Boolean = true,
    val dynamicColorsEnabled: Boolean = true,
    val lyricsAutoScrollEnabled: Boolean = true,
    val lyricsKaraokeEnabled: Boolean = true,
    val lyricsFontScale: Float = 1.0f,
    val videoEffectsEnabled: Boolean = true,
    val gestureHapticsEnabled: Boolean = true
) {
    val effectiveAnimations: Boolean
        get() = animationsEnabled && !reducedMotion && !batterySaverMode

    val effectiveGlassMode: LiquidGlassMode
        get() = if (batterySaverMode) LiquidGlassMode.OFF else liquidGlassMode

    val effectiveBlurLevel: Float
        get() = when (effectiveGlassMode) {
            LiquidGlassMode.FULL -> glassBlurLevel
            LiquidGlassMode.BALANCED -> glassBlurLevel * LiquidGlassMode.BALANCED.blurMultiplier
            LiquidGlassMode.LIGHT, LiquidGlassMode.OFF -> 0f
        }

    val effectiveRefractionLevel: Float
        get() = when (effectiveGlassMode) {
            LiquidGlassMode.FULL -> glassRefractionLevel.coerceIn(0f, 1f)
            LiquidGlassMode.BALANCED -> (glassRefractionLevel * 0.78f).coerceIn(0f, 1f)
            LiquidGlassMode.LIGHT, LiquidGlassMode.OFF -> 0f
        }

    val effectiveReflectionLevel: Float
        get() = when {
            !effectiveLighting -> 0f
            effectiveGlassMode == LiquidGlassMode.FULL -> glassReflectionLevel.coerceIn(0f, 1f)
            effectiveGlassMode == LiquidGlassMode.BALANCED -> (glassReflectionLevel * 0.72f).coerceIn(0f, 1f)
            else -> 0f
        }

    val effectiveLightingLevel: Float
        get() = when {
            !effectiveLighting -> 0f
            effectiveGlassMode == LiquidGlassMode.FULL -> glassLightingLevel.coerceIn(0f, 1f)
            effectiveGlassMode == LiquidGlassMode.BALANCED -> (glassLightingLevel * 0.76f).coerceIn(0f, 1f)
            effectiveGlassMode == LiquidGlassMode.LIGHT -> (glassLightingLevel * 0.45f).coerceIn(0f, 1f)
            else -> 0f
        }

    val effectiveLighting: Boolean
        get() = lightingEffectsEnabled && !batterySaverMode && effectiveGlassMode != LiquidGlassMode.OFF

    val effectiveDynamicBg: Boolean
        get() = dynamicBackgroundEnabled && !batterySaverMode

    val effectiveArtworkMotion: Boolean
        get() = artworkAnimationEnabled && !reducedMotion && !batterySaverMode

    val effectiveViewStyle: LibraryViewStyle
        get() = if (batterySaverMode) LibraryViewStyle.TRADITIONAL else libraryViewStyle

    val effectiveCoverFlow: Boolean
        get() = effectiveViewStyle == LibraryViewStyle.COVER_FLOW && !batterySaverMode

    val effectiveVerticalWheel: Boolean
        get() = effectiveViewStyle == LibraryViewStyle.VERTICAL_WHEEL && !batterySaverMode

    val effectiveVerticalStack: Boolean
        get() = verticalStackEnabled && !batterySaverMode

    val effectiveVerticalStackPerspective: Float
        get() = if (reducedMotion || batterySaverMode) 0.25f else verticalStackPerspective

    val effectivePerspective: Float
        get() = if (reducedMotion || batterySaverMode) 0.25f else coverFlowPerspective

    val effectiveDynamicColors: Boolean
        get() = dynamicColorsEnabled && !batterySaverMode

    val effectiveGestureHaptics: Boolean
        get() = hapticsEnabled && gestureHapticsEnabled

    fun duration(baseMs: Int): Int {
        if (!animationsEnabled || batterySaverMode) return 1
        val speedFactor = transitionSpeed.coerceIn(0.55f, 1.5f)
        if (reducedMotion) return ((baseMs * 0.35f) / speedFactor).toInt().coerceAtLeast(50)
        return ((baseMs * motionIntensity.speedMultiplier) / speedFactor).toInt().coerceAtLeast(60)
    }

    fun verticalStackDuration(baseMs: Int): Int {
        if (!animationsEnabled || batterySaverMode) return 1
        val speedFactor = verticalStackSpeed.coerceIn(0.55f, 1.5f)
        if (reducedMotion) return ((baseMs * 0.35f) / speedFactor).toInt().coerceAtLeast(50)
        return ((baseMs * verticalStackMotionIntensity.speedMultiplier) / speedFactor).toInt().coerceAtLeast(55)
    }
}

fun defaultDynamicPaletteFor(palette: LumaGlassPalette): DynamicArtworkPalette = DynamicArtworkPalette(
    primary = palette.accentPrimary,
    secondary = palette.accentSecondary,
    accent = palette.accentSecondary,
    complementary = Color(0xFF9C6BFF),
    contrast = palette.textPrimary,
    hasArtwork = false
)

val LocalLumaPalette = staticCompositionLocalOf {
    buildLumaPalette(
        isDark = true,
        accent = AccentPreset.SKY_BLUE,
        cardTransparency = 0.65f,
        glassBlurLevel = 0.72f,
        hasCustomBackground = false,
        animationsEnabled = true,
        lightingEffectsEnabled = true
    )
}

val LocalLumaEffects = staticCompositionLocalOf { LumaEffectsConfig() }
val LocalLumaBackdropLayer = staticCompositionLocalOf<GraphicsLayer?> { null }
val LocalLumaContentLayer = staticCompositionLocalOf<GraphicsLayer?> { null }

fun buildLumaPalette(
    isDark: Boolean,
    accent: AccentPreset,
    cardTransparency: Float = 0.65f,
    glassBlurLevel: Float = 0.72f,
    hasCustomBackground: Boolean = false,
    animationsEnabled: Boolean = true,
    lightingEffectsEnabled: Boolean = true
): LumaGlassPalette {
    val accentPrimary = Color(accent.primaryHex)
    val accentSecondary = Color(accent.secondaryHex)
    val opacityScale = cardTransparency.coerceIn(0.15f, 1.0f)

    return if (isDark) {
        val baseAlpha = (0.12f + opacityScale * 0.28f).coerceIn(0.12f, 0.46f)
        val strongAlpha = (0.20f + opacityScale * 0.34f).coerceIn(0.20f, 0.62f)
        LumaGlassPalette(
            isDark = true,
            hasCustomBackground = hasCustomBackground,
            cardOpacity = opacityScale,
            glassBlurLevel = glassBlurLevel,
            animationsEnabled = animationsEnabled,
            lightingEffectsEnabled = lightingEffectsEnabled,
            backgroundTop = Color(0xFF070709),
            backgroundMid = Color(0xFF0C0C10),
            backgroundBottom = Color(0xFF050507),
            glassSurface = Color(0xFF141418).copy(alpha = baseAlpha),
            glassSurfaceStrong = Color(0xFF1C1B1E).copy(alpha = strongAlpha),
            glassHighlightBorder = Color(0x52F5DFB0),
            glassSubtleBorder = Color(0x20FFFFFF),
            textPrimary = Color(0xFFF7F7FA),
            textSecondary = Color(0xFFC5C7D0),
            textMuted = Color(0xFF888A94),
            accentPrimary = accentPrimary,
            accentSecondary = accentSecondary,
            accentGlow = AureoPalette.GoldRich.copy(alpha = 0.24f),
            orbOne = Color(0xFF5A4016).copy(alpha = 0.22f),
            orbTwo = Color(0xFF2B2418).copy(alpha = 0.20f),
            navSurface = Color(0xFF08080A).copy(alpha = (0.58f + opacityScale * 0.22f).coerceIn(0.56f, 0.88f)),
            danger = Color(0xFFFF6B8A)
        )
    } else {
        val baseAlpha = (0.48f + opacityScale * 0.38f).coerceIn(0.46f, 0.92f)
        val strongAlpha = (0.64f + opacityScale * 0.28f).coerceIn(0.62f, 0.95f)
        LumaGlassPalette(
            isDark = false,
            hasCustomBackground = hasCustomBackground,
            cardOpacity = opacityScale,
            glassBlurLevel = glassBlurLevel,
            animationsEnabled = animationsEnabled,
            lightingEffectsEnabled = lightingEffectsEnabled,
            backgroundTop = Color(0xFFF2F5FA),
            backgroundMid = Color(0xFFF8FAFD),
            backgroundBottom = Color(0xFFE6ECF5),
            glassSurface = Color.White.copy(alpha = baseAlpha),
            glassSurfaceStrong = Color.White.copy(alpha = strongAlpha),
            glassHighlightBorder = Color(0xFFFFFFFF),
            glassSubtleBorder = Color(0x3664748B),
            textPrimary = Color(0xFF0B1220),
            textSecondary = Color(0xFF344054),
            textMuted = Color(0xFF667085),
            accentPrimary = accentPrimary,
            accentSecondary = accentSecondary,
            accentGlow = accentPrimary.copy(alpha = 0.24f),
            orbOne = accentPrimary.copy(alpha = 0.18f),
            orbTwo = AureoPalette.GoldLight.copy(alpha = 0.22f),
            navSurface = Color(0xFFF7F9FC).copy(alpha = (0.66f + opacityScale * 0.20f).coerceIn(0.64f, 0.92f)),
            danger = Color(0xFFE11D48)
        )
    }
}

private val LumaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun LumaPlayerTheme(
    settings: AppSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val effects = LumaEffectsConfig(
        animationsEnabled = settings.animationsEnabled,
        motionIntensity = settings.motionIntensity,
        reducedMotion = settings.reducedMotion,
        batterySaverMode = settings.batterySaverMode,
        hapticsEnabled = settings.hapticsEnabled,
        artworkAnimationEnabled = settings.artworkAnimationEnabled,
        dynamicBackgroundEnabled = settings.dynamicBackgroundEnabled,
        lightingEffectsEnabled = settings.lightingEffectsEnabled,
        glassBlurLevel = settings.glassBlurLevel,
        glassRefractionLevel = settings.glassRefractionLevel,
        glassReflectionLevel = settings.glassReflectionLevel,
        glassLightingLevel = settings.glassLightingLevel,
        liquidGlassMode = settings.liquidGlassMode,
        gestureSensitivity = settings.gestureSensitivity,
        coverFlowEnabled = settings.coverFlowEnabled,
        libraryViewStyle = settings.libraryViewStyle,
        transitionSpeed = settings.transitionSpeed,
        coverFlowPerspective = settings.coverFlowPerspective,
        cardScale = settings.cardScale,
        verticalStackEnabled = settings.verticalStackEnabled,
        verticalStackPerspective = settings.verticalStackPerspective,
        verticalStackCardScale = settings.verticalStackCardScale,
        verticalStackOverlap = settings.verticalStackOverlap,
        verticalStackSpeed = settings.verticalStackSpeed,
        verticalStackMotionIntensity = settings.verticalStackMotionIntensity,
        pinchZoomEnabled = settings.pinchZoomEnabled,
        dynamicColorsEnabled = settings.dynamicColorsEnabled,
        lyricsAutoScrollEnabled = settings.lyricsAutoScrollEnabled,
        lyricsKaraokeEnabled = settings.lyricsKaraokeEnabled,
        lyricsFontScale = settings.lyricsFontScale,
        videoEffectsEnabled = settings.videoEffectsEnabled,
        gestureHapticsEnabled = settings.gestureHapticsEnabled
    )

    val palette = buildLumaPalette(
        isDark = isDark,
        accent = settings.accentPreset,
        cardTransparency = settings.cardTransparency,
        glassBlurLevel = effects.effectiveBlurLevel,
        hasCustomBackground = !settings.customBackgroundPath.isNullOrBlank() ||
            settings.presetBackgroundId.isNotBlank(),
        animationsEnabled = effects.effectiveAnimations,
        lightingEffectsEnabled = effects.effectiveLighting
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accentPrimary,
            secondary = palette.accentSecondary,
            background = palette.backgroundBottom,
            surface = palette.glassSurfaceStrong,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.accentPrimary,
            secondary = palette.accentSecondary,
            background = palette.backgroundBottom,
            surface = palette.glassSurfaceStrong,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(
        LocalLumaPalette provides palette,
        LocalLumaEffects provides effects
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumaTypography,
            content = content
        )
    }
}
