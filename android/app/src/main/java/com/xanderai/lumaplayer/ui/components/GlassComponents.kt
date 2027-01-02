package com.xanderai.lumaplayer.ui.components

import android.graphics.ImageDecoder
import android.graphics.Matrix as AndroidMatrix
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader as AndroidShader
import android.graphics.SweepGradient as AndroidSweepGradient
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.TextureView
import android.view.View
import android.widget.ImageView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import coil.size.Scale
import com.xanderai.lumaplayer.R
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.PresetBackgrounds
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaBackdropLayer
import com.xanderai.lumaplayer.ui.theme.LocalLumaContentLayer
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class LumaGlassTier(
    val baseBlurDp: Float,
    val frostAlphaBoost: Float,
    val shadowDp: Float
) {
    ROW(baseBlurDp = 0f, frostAlphaBoost = 0f, shadowDp = 0f),
    CARD(baseBlurDp = 18f, frostAlphaBoost = 0.04f, shadowDp = 10f),
    DOCK(baseBlurDp = 32f, frostAlphaBoost = 0.06f, shadowDp = 16f),
    MODAL(baseBlurDp = 36f, frostAlphaBoost = 0.10f, shadowDp = 22f)
}

/**
 * Strictly decoupled optical parameters for Liquid Glass surfaces so blur,
 * lens refraction, veil opacity, specular reflection, and Fresnel lighting
 * can be tuned independently per material level.
 */
@Immutable
data class LiquidGlassOpticalProfile(
    val refractionStrength: Float,
    val blurScale: Float,
    val surfaceOpacity: Float,
    val reflectionIntensity: Float,
    val lightingIntensity: Float
)

object LiquidGlassProfiles {
    /** Level A — Full optical lens glass (Dock, MiniPlayer, Hero, Floating Now Playing card). */
    val OPTICAL = LiquidGlassOpticalProfile(
        refractionStrength = 0.82f,
        blurScale = 0.90f,
        surfaceOpacity = 0.62f,
        reflectionIntensity = 0.88f,
        lightingIntensity = 0.86f
    )

    /** Level B — Crystal Minimal (secondary cards, chips, filters, auxiliary panels). */
    val CRYSTAL_MINIMAL = LiquidGlassOpticalProfile(
        refractionStrength = 0.36f,
        blurScale = 0.58f,
        surfaceOpacity = 0.80f,
        reflectionIntensity = 0.52f,
        lightingIntensity = 0.56f
    )

    /** Level C — Minimal UI (clean readable rows/dividers without refraction cost). */
    val MINIMAL_UI = LiquidGlassOpticalProfile(
        refractionStrength = 0f,
        blurScale = 0f,
        surfaceOpacity = 0.92f,
        reflectionIntensity = 0.18f,
        lightingIntensity = 0.25f
    )

    fun forTier(tier: LumaGlassTier): LiquidGlassOpticalProfile = when (tier) {
        LumaGlassTier.DOCK, LumaGlassTier.MODAL -> OPTICAL
        LumaGlassTier.CARD -> CRYSTAL_MINIMAL
        LumaGlassTier.ROW -> MINIMAL_UI
    }
}

/**
 * Lightweight ambient top gold radial glow used behind primary screen headers
 * to unify Aureo's obsidian-and-gold identity without extra GPU blur layers.
 */
@Composable
fun AureoAmbientHeaderWash(
    modifier: Modifier = Modifier,
    height: Dp = 260.dp,
    intensity: Float = 1f
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    if (!effects.effectiveLighting || intensity <= 0.01f) return
    val topAlpha = (if (palette.isDark) 0.22f else 0.10f) * intensity.coerceIn(0f, 1.4f)
    val midAlpha = (if (palette.isDark) 0.08f else 0.04f) * intensity.coerceIn(0f, 1.4f)
    val washColor = if (palette.isDark) AureoPalette.GoldAmbient else AureoPalette.GoldRich
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawWithCache {
                val center = Offset(size.width * 0.50f, size.height * 0.04f)
                val radius = maxOf(size.width * 0.92f, size.height * 0.96f).coerceAtLeast(1f)
                val brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to washColor.copy(alpha = topAlpha),
                        0.45f to washColor.copy(alpha = midAlpha),
                        1.00f to Color.Transparent
                    ),
                    center = center,
                    radius = radius
                )
                onDrawBehind {
                    drawRect(brush = brush)
                }
            }
    )
}

/**
 * Zero-layout-overhead ambient top gold radial glow modifier matching Aureo's
 * obsidian-and-gold identity across primary screens without changing layout nesting.
 */
@Composable
fun Modifier.aureoHeaderGlow(
    heightDp: Float = 260f,
    intensity: Float = 1f
): Modifier {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    if (!effects.effectiveLighting || intensity <= 0.01f) return this
    val topAlpha = (if (palette.isDark) 0.22f else 0.10f) * intensity.coerceIn(0f, 1.4f)
    val midAlpha = (if (palette.isDark) 0.08f else 0.04f) * intensity.coerceIn(0f, 1.4f)
    val washColor = if (palette.isDark) AureoPalette.GoldAmbient else AureoPalette.GoldRich
    return this.drawWithCache {
        val hPx = (heightDp * density).coerceAtLeast(1f)
        val center = Offset(size.width * 0.50f, hPx * 0.04f)
        val radius = maxOf(size.width * 0.94f, hPx * 0.98f).coerceAtLeast(1f)
        val brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to washColor.copy(alpha = topAlpha),
                0.46f to washColor.copy(alpha = midAlpha),
                1.00f to Color.Transparent
            ),
            center = center,
            radius = radius
        )
        onDrawBehind {
            drawRect(brush = brush, topLeft = Offset.Zero, size = Size(size.width, minOf(size.height, hPx)))
        }
    }
}

class LumaHapticsController(
    private val view: View,
    private val composeHaptic: HapticFeedback,
    private val enabled: Boolean
) {
    fun tick() {
        if (!enabled) return
        if (!view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)) {
            composeHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun impact() {
        if (!enabled) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.CONTEXT_CLICK
        }
        if (!view.performHapticFeedback(constant)) {
            composeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun heavy() {
        if (!enabled) return
        composeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

@Composable
fun rememberLumaHaptics(): LumaHapticsController {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val effects = LocalLumaEffects.current
    val enabled = effects.hapticsEnabled && !effects.batterySaverMode
    return remember(view, haptic, enabled) {
        LumaHapticsController(view, haptic, enabled)
    }
}

/**
 * Crisp animated RGB perimeter line that follows each active card's exact rounded border.
 * - API 33+ (Android 13+): AGSL RuntimeShader computing exact rounded-rect arc-length traversal
 *   in Google's 4 colors (#4285F4, #EA4335, #FBBC05, #34A853) with a razor-sharp thin stroke
 *   and ultra-tight glow strictly clinging to the line (keeping the card interior pure clean glass).
 * - API 26-32 fallback: Continuously rotating SweepGradient stroked along the rounded border.
 */
@Composable
fun Modifier.lumaRgbGlowBorder(
    enabled: Boolean = true,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.9.dp,
    glowSpread: Dp = 6.dp,
    dynamicPalette: DynamicArtworkPalette? = null,
    animate: Boolean = true,
    alphaMultiplier: Float = 1f
): Modifier {
    if (!enabled || alphaMultiplier <= 0.01f) return this
    val effects = LocalLumaEffects.current
    val palette = LocalLumaPalette.current
    val glassMode = effects.effectiveGlassMode
    if (!effects.effectiveLighting || glassMode == LiquidGlassMode.OFF) return this

    val isFull = glassMode == LiquidGlassMode.FULL
    val isLight = glassMode == LiquidGlassMode.LIGHT

    // Iconic Google 4-color RGB perimeter spectrum
    val cBlue = remember { Color(0xFF4285F4) }
    val cRed = remember { Color(0xFFEA4335) }
    val cYellow = remember { Color(0xFFFBBC05) }
    val cGreen = remember { Color(0xFF34A853) }

    val shouldAnimate = animate && !isLight && effects.effectiveAnimations && !effects.batterySaverMode
    val phaseRad = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "luma_card_rgb_perimeter")
        val baseCycle = if (isFull) 3100f else 4300f
        val cycleMs = (baseCycle / effects.transitionSpeed.coerceIn(0.65f, 1.6f)).toInt().coerceIn(2200, 6200)
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "card_rgb_phase"
        ).value
    } else {
        0.55f
    }

    val motionGain = when (glassMode) {
        LiquidGlassMode.FULL -> 1.0f
        LiquidGlassMode.BALANCED -> 0.88f
        LiquidGlassMode.LIGHT -> 0.62f
        LiquidGlassMode.OFF -> 0f
    }
    val intensity = (alphaMultiplier.coerceIn(0f, 1.25f) * motionGain * (if (palette.isDark) 1.0f else 0.86f)).coerceIn(0f, 1.15f)
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val cardGlowShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LiquidGlassShaderSupport.CARD_OPTICAL_GLOW_AGSL) }.getOrNull()
        } else null
    }
    val sweepMatrix = remember { AndroidMatrix() }
    val googleSweepColors = remember(cBlue, cRed, cYellow, cGreen) {
        intArrayOf(
            cBlue.toArgb(),
            cRed.toArgb(),
            cYellow.toArgb(),
            cGreen.toArgb(),
            cBlue.toArgb()
        )
    }

    return this
        .clip(shape)
        .drawWithCache {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val rPx = cornerRadius.toPx().coerceAtLeast(1f)
            val linePx = borderWidth.toPx().coerceIn(1.6f, 6.5f)
            val haloPx = glowSpread.toPx().coerceIn(linePx * 1.4f, linePx * 3.4f)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && cardGlowShader != null) {
                val brush = ShaderBrush(cardGlowShader)
                onDrawWithContent {
                    drawContent()
                    cardGlowShader.setFloatUniform("uSize", w, h)
                    cardGlowShader.setFloatUniform("uRadius", rPx)
                    cardGlowShader.setFloatUniform("uLineWidth", linePx)
                    cardGlowShader.setFloatUniform("uHaloWidth", haloPx)
                    cardGlowShader.setFloatUniform("uPhase", phaseRad)
                    cardGlowShader.setFloatUniform("uIntensity", intensity)
                    cardGlowShader.setFloatUniform("uC0", cBlue.red, cBlue.green, cBlue.blue)
                    cardGlowShader.setFloatUniform("uC1", cRed.red, cRed.green, cRed.blue)
                    cardGlowShader.setFloatUniform("uC2", cYellow.red, cYellow.green, cYellow.blue)
                    cardGlowShader.setFloatUniform("uC3", cGreen.red, cGreen.green, cGreen.blue)
                    drawRect(brush = brush)
                }
            } else {
                // Pre-API 33 fallback: crisp rotating SweepGradient stroked strictly along the rounded perimeter
                val cx = w * 0.5f
                val cy = h * 0.5f
                val sweepShader = AndroidSweepGradient(
                    cx,
                    cy,
                    googleSweepColors,
                    floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f)
                )
                val strokeBrush = ShaderBrush(sweepShader)
                val inset = linePx * 0.55f
                val cr = CornerRadius((rPx - inset).coerceAtLeast(1f), (rPx - inset).coerceAtLeast(1f))
                val drawSize = Size((w - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f))
                val haloStroke = Stroke(width = (linePx * 2.4f).coerceAtMost(haloPx))
                val coreStroke = Stroke(width = linePx)
                onDrawWithContent {
                    drawContent()
                    val degrees = Math.toDegrees(phaseRad.toDouble()).toFloat()
                    sweepMatrix.setRotate(degrees, cx, cy)
                    sweepShader.setLocalMatrix(sweepMatrix)
                    drawRoundRect(
                        brush = strokeBrush,
                        topLeft = Offset(inset, inset),
                        size = drawSize,
                        cornerRadius = cr,
                        alpha = (0.28f * intensity).coerceIn(0f, 0.42f),
                        style = haloStroke
                    )
                    drawRoundRect(
                        brush = strokeBrush,
                        topLeft = Offset(inset, inset),
                        size = drawSize,
                        cornerRadius = cr,
                        alpha = (0.94f * intensity).coerceIn(0f, 1f),
                        style = coreStroke
                    )
                }
            }
        }
}

@Composable
fun LumaBackdrop(
    customBackgroundPath: String? = null,
    customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
    presetBackgroundId: String = PresetBackgrounds.DEFAULT_ID,
    pauseBackgroundAnimation: Boolean = false,
    backgroundBlur: Float = 0.35f,
    backgroundDim: Float = 0.42f,
    backgroundBrightness: Float = 1.0f,
    ambientColors: Pair<Color, Color>? = null,
    extraAmbientColors: List<Color>? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val backdropLayer = rememberGraphicsLayer()

    val glassMode = effects.effectiveGlassMode
    val isFullGlass = glassMode == LiquidGlassMode.FULL
    val isOffGlass = glassMode == LiquidGlassMode.OFF
    val animateBackdrop = effects.effectiveDynamicBg &&
        effects.effectiveAnimations &&
        !pauseBackgroundAnimation &&
        !isOffGlass &&
        glassMode != LiquidGlassMode.LIGHT

    val driftValue: Float
    val driftPhaseValue: Float
    if (animateBackdrop) {
        val transition = rememberInfiniteTransition(label = "luma_waves")
        val driftState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isFullGlass) 16000 else 22000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "drift"
        )
        val driftPhaseState = if (isFullGlass) {
            transition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI.toFloat()),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 26000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "drift_phase"
            )
        } else null
        driftValue = driftState.value
        driftPhaseValue = driftPhaseState?.value ?: 0f
    } else {
        driftValue = 0f
        driftPhaseValue = 0f
    }

    val poolAlphaA = if (palette.isDark) 0.46f else 0.32f
    val poolAlphaB = if (palette.isDark) 0.40f else 0.28f
    val poolAlphaC = if (palette.isDark) 0.30f else 0.22f
    val poolAlphaD = if (palette.isDark) 0.24f else 0.16f

    val targetOrbA = if (effects.effectiveDynamicBg && ambientColors != null) {
        ambientColors.first.copy(alpha = poolAlphaA)
    } else {
        palette.orbOne
    }
    val targetOrbB = if (effects.effectiveDynamicBg && ambientColors != null) {
        ambientColors.second.copy(alpha = poolAlphaB)
    } else {
        palette.orbTwo
    }
    val targetOrbC = if (effects.effectiveDynamicBg && !extraAmbientColors.isNullOrEmpty()) {
        extraAmbientColors[0].copy(alpha = poolAlphaC)
    } else {
        lerp(palette.accentSecondary, Color(0xFF4F8CFF), 0.38f).copy(alpha = poolAlphaC)
    }
    val targetOrbD = if (effects.effectiveDynamicBg && (extraAmbientColors?.size ?: 0) >= 2) {
        extraAmbientColors!![1].copy(alpha = poolAlphaD)
    } else {
        Color(0xFF7B5CFF).copy(alpha = poolAlphaD)
    }

    val animatedOrbAState = animateColorAsState(
        targetValue = targetOrbA,
        animationSpec = tween(durationMillis = effects.duration(1150)),
        label = "orb_a_color"
    )
    val animatedOrbBState = animateColorAsState(
        targetValue = targetOrbB,
        animationSpec = tween(durationMillis = effects.duration(1250)),
        label = "orb_b_color"
    )
    val animatedOrbCState = animateColorAsState(
        targetValue = targetOrbC,
        animationSpec = tween(durationMillis = effects.duration(1400)),
        label = "orb_c_color"
    )
    val animatedOrbDState = animateColorAsState(
        targetValue = targetOrbD,
        animationSpec = tween(durationMillis = effects.duration(1500)),
        label = "orb_d_color"
    )

    val bgFile = remember(customBackgroundPath) {
        customBackgroundPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
    }
    val resolvedBgType = remember(bgFile, customBackgroundType) {
        if (bgFile == null) {
            CustomBackgroundType.NONE
        } else if (customBackgroundType != CustomBackgroundType.NONE) {
            customBackgroundType
        } else {
            val lower = bgFile.name.lowercase()
            when {
                lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mkv") || lower.endsWith(".mov") || lower.endsWith(".3gp") ->
                    CustomBackgroundType.VIDEO
                lower.endsWith(".gif") -> CustomBackgroundType.GIF
                else -> CustomBackgroundType.IMAGE
            }
        }
    }

    val bgGradientBrush = remember(palette.backgroundTop, palette.backgroundMid, palette.backgroundBottom) {
        Brush.verticalGradient(
            colors = listOf(
                palette.backgroundTop,
                palette.backgroundMid,
                palette.backgroundBottom
            )
        )
    }
    val brightnessFilter = remember(backgroundBrightness) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToScale(backgroundBrightness, backgroundBrightness, backgroundBrightness, 1f)
            }
        )
    }
    val bgImageRequest = remember(context, bgFile, resolvedBgType, effects.effectiveAnimations) {
        if (bgFile != null && (resolvedBgType == CustomBackgroundType.IMAGE ||
                (resolvedBgType == CustomBackgroundType.GIF && Build.VERSION.SDK_INT < Build.VERSION_CODES.P))
        ) {
            ImageRequest.Builder(context)
                .data(bgFile)
                .crossfade(effects.effectiveAnimations)
                .allowRgb565(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        } else {
            null
        }
    }

    val activePreset = remember(bgFile, presetBackgroundId) {
        if (bgFile == null) {
            PresetBackgrounds.findById(presetBackgroundId) ?: PresetBackgrounds.defaultItem
        } else {
            null
        }
    }
    val canPlayAnimatedBg = effects.effectiveAnimations &&
        !effects.batterySaverMode &&
        !isOffGlass &&
        !pauseBackgroundAnimation
    val presetImageRequest = remember(context, activePreset, canPlayAnimatedBg, effects.effectiveAnimations) {
        val drawableId = when {
            activePreset == null -> null
            activePreset.mediaType == CustomBackgroundType.IMAGE -> activePreset.imageResId
            activePreset.mediaType == CustomBackgroundType.VIDEO && !canPlayAnimatedBg -> activePreset.thumbnailResId
            else -> null
        }
        drawableId?.let { resId ->
            ImageRequest.Builder(context)
                .data(resId)
                .crossfade(effects.effectiveAnimations)
                .allowRgb565(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }
    val customVideoPosterRequest = remember(context, bgFile, resolvedBgType, canPlayAnimatedBg) {
        if (bgFile != null && resolvedBgType == CustomBackgroundType.VIDEO && !canPlayAnimatedBg) {
            ImageRequest.Builder(context)
                .data(bgFile)
                .videoFrameMillis(500)
                .crossfade(false)
                .allowRgb565(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        } else {
            null
        }
    }

    val bgBlurModifier = if (backgroundBlur > 0.02f && !effects.batterySaverMode) {
        Modifier.blur((backgroundBlur * 30f).dp)
    } else Modifier

    val dimColor = remember(palette.isDark, backgroundDim) {
        if (palette.isDark) {
            Color.Black.copy(alpha = backgroundDim.coerceIn(0.08f, 0.88f))
        } else {
            Color.White.copy(alpha = (backgroundDim * 0.72f).coerceIn(0.05f, 0.75f))
        }
    }

    val shouldRecordBackdrop = (effects.effectiveBlurLevel > 0f || effects.effectiveRefractionLevel > 0f) &&
        !pauseBackgroundAnimation &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 0: Recorded live backdrop (image/GIF/video + animated color orbs) used for real card blur refraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (shouldRecordBackdrop) {
                        Modifier.drawWithContent {
                            backdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdropLayer)
                        }
                    } else {
                        Modifier
                    }
                )
                .background(bgGradientBrush)
        ) {
            if (bgFile != null) {
                when (resolvedBgType) {
                    CustomBackgroundType.VIDEO -> {
                        if (canPlayAnimatedBg) {
                            LoopingMutedVideoBackground(
                                videoUri = Uri.fromFile(bgFile),
                                shouldPlay = true,
                                brightness = backgroundBrightness,
                                lifecycleOwner = lifecycleOwner,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(bgBlurModifier)
                            )
                        } else if (customVideoPosterRequest != null) {
                            AsyncImage(
                                model = customVideoPosterRequest,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                colorFilter = brightnessFilter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(bgBlurModifier)
                            )
                        }
                    }
                    CustomBackgroundType.GIF -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            AnimatedGifBackground(
                                gifFile = bgFile,
                                shouldAnimate = canPlayAnimatedBg,
                                brightness = backgroundBrightness,
                                lifecycleOwner = lifecycleOwner,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(bgBlurModifier)
                            )
                        } else if (bgImageRequest != null) {
                            AsyncImage(
                                model = bgImageRequest,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                colorFilter = brightnessFilter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(bgBlurModifier)
                            )
                        }
                    }
                    else -> {
                        if (bgImageRequest != null) {
                            AsyncImage(
                                model = bgImageRequest,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                colorFilter = brightnessFilter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(bgBlurModifier)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dimColor)
                )
            } else if (activePreset != null) {
                if (activePreset.mediaType == CustomBackgroundType.VIDEO &&
                    activePreset.videoResId != null &&
                    canPlayAnimatedBg
                ) {
                    val rawUri = remember(context.packageName, activePreset.videoResId) {
                        PresetBackgrounds.buildRawResourceUri(context.packageName, activePreset.videoResId)
                    }
                    LoopingMutedVideoBackground(
                        videoUri = rawUri,
                        shouldPlay = true,
                        brightness = backgroundBrightness,
                        lifecycleOwner = lifecycleOwner,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(bgBlurModifier)
                    )
                } else if (presetImageRequest != null) {
                    AsyncImage(
                        model = presetImageRequest,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = brightnessFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(bgBlurModifier)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dimColor)
                )
            }

            if (effects.effectiveDynamicBg && !isOffGlass) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val drift = driftValue
                    val phase = driftPhaseValue
                    val orbA = animatedOrbAState.value
                    val orbB = animatedOrbBState.value
                    val orbC = animatedOrbCState.value
                    val orbD = animatedOrbDState.value
                    val w = size.width
                    val h = size.height

                    // Layer 1: Primary top-left organic pool
                    val centerA = Offset(
                        w * (0.18f + drift * 0.26f + sin(phase) * 0.05f),
                        h * (0.14f + cos(phase * 0.8f) * 0.06f)
                    )
                    val radiusA = w * 0.86f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbA, orbA.copy(alpha = orbA.alpha * 0.32f), Color.Transparent),
                            center = centerA,
                            radius = radiusA
                        ),
                        center = centerA,
                        radius = radiusA
                    )

                    // Layer 2: Secondary bottom-right organic pool
                    val centerB = Offset(
                        w * (0.84f - drift * 0.22f + cos(phase) * 0.04f),
                        h * (0.76f - sin(phase * 0.7f) * 0.07f)
                    )
                    val radiusB = w * 0.88f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbB, orbB.copy(alpha = orbB.alpha * 0.28f), Color.Transparent),
                            center = centerB,
                            radius = radiusB
                        ),
                        center = centerB,
                        radius = radiusB
                    )

                    // Layer 3 & 4: Soft atmospheric chromatic bridges (BALANCED / FULL)
                    if (glassMode != LiquidGlassMode.LIGHT) {
                        val centerC = Offset(
                            w * (0.68f - drift * 0.34f + sin(phase + 1.2f) * 0.08f),
                            h * (0.36f + cos(phase * 0.9f) * 0.10f)
                        )
                        val radiusC = w * 0.72f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(orbC, Color.Transparent),
                                center = centerC,
                                radius = radiusC
                            ),
                            center = centerC,
                            radius = radiusC
                        )

                        if (isFullGlass) {
                            val centerD = Offset(
                                w * (0.28f + drift * 0.28f + cos(phase + 2.1f) * 0.07f),
                                h * (0.68f + sin(phase * 0.6f) * 0.09f)
                            )
                            val radiusD = w * 0.76f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(orbD, Color.Transparent),
                                    center = centerD,
                                    radius = radiusD
                                ),
                                center = centerD,
                                radius = radiusD
                            )
                        }
                    }

                    // Gentle vertical depth wash to preserve UI legibility over vibrant covers
                    if (palette.isDark) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.06f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.22f)
                                )
                            )
                        )
                    }
                }
            }
        }

        CompositionLocalProvider(LocalLumaBackdropLayer provides backdropLayer) {
            content()
        }
    }
}

@Composable
internal fun LoopingMutedVideoBackground(
    videoUri: Uri,
    shouldPlay: Boolean,
    brightness: Float,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriKey = remember(videoUri) { videoUri.toString() }
    var videoWidth by remember(uriKey) { mutableStateOf(0) }
    var videoHeight by remember(uriKey) { mutableStateOf(0) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    val exoPlayer = remember(uriKey) {
        val noFocusAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(noFocusAttributes, false)
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ALL
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = shouldPlay
        }
    }

    fun applyCenterCropTransform(tv: TextureView, vW: Int, vH: Int) {
        if (vW <= 0 || vH <= 0 || tv.width <= 0 || tv.height <= 0) return
        val viewW = tv.width.toFloat()
        val viewH = tv.height.toFloat()
        val sx = viewW / vW.toFloat()
        val sy = viewH / vH.toFloat()
        val maxScale = maxOf(sx, sy)
        val scaleX = (vW * maxScale) / viewW
        val scaleY = (vH * maxScale) / viewH
        val matrix = AndroidMatrix().apply {
            setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
        }
        tv.setTransform(matrix)
    }

    val latestShouldPlay by rememberUpdatedState(shouldPlay)

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
                textureViewRef?.let { tv ->
                    applyCenterCropTransform(tv, videoSize.width, videoSize.height)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            runCatching {
                exoPlayer.pause()
                exoPlayer.stop()
            }
            exoPlayer.clearVideoTextureView(textureViewRef)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer, shouldPlay) {
        exoPlayer.playWhenReady = shouldPlay
        if (shouldPlay && !exoPlayer.isPlaying) {
            exoPlayer.play()
        } else if (!shouldPlay && exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> {
                    val play = latestShouldPlay
                    exoPlayer.playWhenReady = play
                    if (play) exoPlayer.play()
                }
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.playWhenReady = false
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    textureViewRef = this
                    exoPlayer.setVideoTextureView(this)
                    addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                        (v as? TextureView)?.let { tv ->
                            applyCenterCropTransform(tv, videoWidth, videoHeight)
                        }
                    }
                }
            },
            update = { tv ->
                if (textureViewRef !== tv) {
                    textureViewRef = tv
                    exoPlayer.setVideoTextureView(tv)
                }
                applyCenterCropTransform(tv, videoWidth, videoHeight)
            },
            modifier = Modifier.fillMaxSize()
        )
        if (brightness < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.65f)))
            )
        } else if (brightness > 1.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = ((brightness - 1f) * 0.55f).coerceIn(0f, 0.35f)))
            )
        }
    }
}

@Composable
private fun AnimatedGifBackground(
    gifFile: File,
    shouldAnimate: Boolean,
    brightness: Float,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return

    val animatedDrawable = remember(gifFile.absolutePath, gifFile.lastModified()) {
        runCatching {
            val source = ImageDecoder.createSource(gifFile)
            ImageDecoder.decodeDrawable(source)
        }.getOrNull()
    }

    DisposableEffect(lifecycleOwner, animatedDrawable, shouldAnimate) {
        val anim = animatedDrawable as? AnimatedImageDrawable
        if (shouldAnimate) anim?.start() else anim?.stop()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> if (shouldAnimate) anim?.start()
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> anim?.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            anim?.stop()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier) {
        if (animatedDrawable != null) {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setImageDrawable(animatedDrawable)
                        val anim = animatedDrawable as? AnimatedImageDrawable
                        if (shouldAnimate) anim?.start() else anim?.stop()
                    }
                },
                update = { iv ->
                    if (iv.drawable !== animatedDrawable) {
                        iv.setImageDrawable(animatedDrawable)
                    }
                    val anim = animatedDrawable as? AnimatedImageDrawable
                    if (shouldAnimate) anim?.start() else anim?.stop()
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        if (brightness < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.65f)))
            )
        } else if (brightness > 1.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = ((brightness - 1f) * 0.55f).coerceIn(0f, 0.35f)))
            )
        }
    }
}

/**
 * Centralized optical Liquid Glass effect helper.
 * - API 31+ (Android 12+): Hardware-accelerated RenderEffect blur with MIRROR edge mode
 *   so rounded glass corners never show dark halos or hard rectangular seams.
 * - API 33+ (Android 13+): Optional subtle AGSL rounded-box lens refraction chained with
 *   blur in FULL mode for authentic iOS-inspired optical depth.
 */
private object LiquidGlassShaderSupport {
    /**
     * Thin animated perimeter Google-RGB shader (API 33+).
     * Traces exact rounded-rectangle arc length with a crisp core line and ultra-tight halo
     * so >90% of the card interior remains pure, unobstructed glass.
     */
    const val CARD_OPTICAL_GLOW_AGSL = """
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uLineWidth;
        uniform float uHaloWidth;
        uniform float uPhase;
        uniform float uIntensity;
        uniform float3 uC0;
        uniform float3 uC1;
        uniform float3 uC2;
        uniform float3 uC3;

        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
        }

        float roundBoxPerimeterParam(float2 p, float2 halfSize, float r) {
            float hx = max(halfSize.x - r, 0.0);
            float hy = max(halfSize.y - r, 0.0);
            float arc = 1.5707963 * r;
            float perim = 4.0 * hx + 4.0 * hy + 4.0 * arc;
            if (perim <= 0.001) return 0.0;

            float ex = abs(p.x) - hx;
            float ey = abs(p.y) - hy;
            float s = 0.0;

            if (ex > 0.0 && ey > 0.0) {
                if (p.x >= 0.0 && p.y < 0.0) {
                    float a = atan(p.y + hy, p.x - hx);
                    s = 2.0 * hx + (a + 1.5707963) * r;
                } else if (p.x >= 0.0 && p.y >= 0.0) {
                    float a = atan(p.y - hy, p.x - hx);
                    s = 2.0 * hx + arc + 2.0 * hy + a * r;
                } else if (p.x < 0.0 && p.y >= 0.0) {
                    float a = atan(p.y - hy, p.x + hx);
                    s = 4.0 * hx + 2.0 * arc + 2.0 * hy + (a - 1.5707963) * r;
                } else {
                    float a = atan(p.y + hy, p.x + hx);
                    s = 4.0 * hx + 3.0 * arc + 4.0 * hy + (a + 3.1415926) * r;
                }
            } else if (ex > ey) {
                if (p.x >= 0.0) {
                    s = 2.0 * hx + arc + clamp(p.y + hy, 0.0, 2.0 * hy);
                } else {
                    s = 4.0 * hx + 3.0 * arc + 2.0 * hy + clamp(hy - p.y, 0.0, 2.0 * hy);
                }
            } else {
                if (p.y < 0.0) {
                    s = clamp(p.x + hx, 0.0, 2.0 * hx);
                } else {
                    s = 2.0 * hx + 2.0 * arc + 2.0 * hy + clamp(hx - p.x, 0.0, 2.0 * hx);
                }
            }
            return fract(s / perim);
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = max(uSize * 0.5, float2(1.0));
            float2 p = fragCoord - halfSize;
            float r = clamp(uRadius, 1.0, min(halfSize.x, halfSize.y));
            float dist = sdRoundBox(p, halfSize, r);

            // Center line just inside the rounded boundary so it stays razor crisp after shape clipping
            float lineDist = abs(dist + uLineWidth * 0.58);
            // Fixed smoothstep ordering (edge0 < edge1 guaranteed by AGSL/GLSL spec)
            float core = 1.0 - smoothstep(uLineWidth * 0.12, uLineWidth * 0.92, lineDist);
            float tightHalo = exp(-lineDist / max(uHaloWidth * 0.42, 1.8)) * 0.34;
            float hardCut = 1.0 - smoothstep(max(uHaloWidth * 0.35, uLineWidth * 1.6), max(uHaloWidth * 1.45, uLineWidth * 4.2), lineDist);
            float alpha = clamp((core * 0.95 + tightHalo * hardCut) * uIntensity, 0.0, 0.98);
            if (alpha <= 0.002) {
                return half4(half(0.0));
            }

            float t = roundBoxPerimeterParam(p, halfSize, r);
            float ang = t * 6.2831853 - uPhase;
            float s0 = pow(max(0.5 + 0.5 * cos(ang), 0.0), 2.1);
            float s1 = pow(max(0.5 + 0.5 * cos(ang - 1.5707963), 0.0), 2.1);
            float s2 = pow(max(0.5 + 0.5 * cos(ang - 3.1415926), 0.0), 2.1);
            float s3 = pow(max(0.5 + 0.5 * cos(ang - 4.7123890), 0.0), 2.1);
            float wSum = max(s0 + s1 + s2 + s3, 0.001);
            float3 col = (uC0 * s0 + uC1 * s1 + uC2 * s2 + uC3 * s3) / wSum;

            // Delicate specular highlight traveling along the crisp RGB filament
            float spark = pow(max(0.5 + 0.5 * cos(ang * 2.0), 0.0), 6.0) * core * 0.24;
            float3 outRgb = mix(col, float3(1.0), spark);
            return half4(half3(clamp(outRgb * alpha, float3(0.0), float3(1.0))), half(alpha));
        }
    """

    /**
     * Optical Liquid Glass 2.0 lens refraction shader (API 33+).
     * True convex-meniscus rounded-rect lens inspired by curved mobile glass docks:
     * - Clean readable center with subtle optical dome magnification
     * - Noticeable curved edge displacement compressing lines near the rounded perimeter
     * - Subtle physical chromatic dispersion confined strictly to the meniscus bevel
     * - Strictly independent refraction / reflection / lighting uniforms
     */
    private const val REFRACTION_AGSL = """
        uniform shader content;
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uRefraction;
        uniform float uReflection;
        uniform float uLighting;
        uniform float uSpecularShift;
        uniform float3 uWarmTint;

        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = max(uSize * 0.5, float2(1.0));
            float2 p = fragCoord - halfSize;
            float r = clamp(uRadius, 1.0, min(halfSize.x, halfSize.y));
            float dist = sdRoundBox(p, halfSize, r);

            // Full-surface optical refraction (center dome + progressive cushion + curved bezel meniscus)
            float2 normP = p / max(halfSize, float2(1.0));
            float radialLen = length(normP);
            float radial2 = clamp(dot(normP, normP), 0.0, 2.0);
            float edgeProx = clamp(1.0 - abs(dist) / max(min(halfSize.x, halfSize.y), 1.0), 0.0, 1.0);

            // Smooth curved meniscus band extending further inward so transition from center to bezel is continuous
            float rimWidth = clamp(min(halfSize.x, halfSize.y) * 0.78, 18.0, 76.0);
            float rimT = clamp(smoothstep(-rimWidth, 0.0, dist), 0.0, 1.0);
            float lensCurve = rimT * rimT * (3.0 - 2.0 * rimT);
            float steepLip = pow(rimT, 3.0);

            // Analytic SDF gradient gives smooth outward surface normal around straight & curved edges
            float eps = 1.5;
            float dx = sdRoundBox(p + float2(eps, 0.0), halfSize, r) - sdRoundBox(p - float2(eps, 0.0), halfSize, r);
            float dy = sdRoundBox(p + float2(0.0, eps), halfSize, r) - sdRoundBox(p - float2(0.0, eps), halfSize, r);
            float2 grad = float2(dx, dy);
            float gLen = length(grad);
            float2 normal = gLen > 0.001 ? (grad / gLen) : float2(0.0);

            // Continuous full-surface lens displacement:
            // 1) Central convex dome bends backdrop subtly across the ENTIRE interior (no flat dead zone)
            // 2) Progressive cushion wave blends interior curvature seamlessly into the outer meniscus
            // 3) Steep bezel meniscus visibly compresses straight lines around rounded edges
            float domeProfile = (0.32 + 0.68 * smoothstep(0.0, 1.15, radialLen));
            float2 fullSurfaceDisp = normP * (domeProfile * (0.28 + 0.22 * radial2) * uRefraction * 0.42);
            float2 subtleWave = float2(
                sin(normP.y * 2.2) * (1.0 - 0.35 * rimT),
                cos(normP.x * 2.2) * (1.0 - 0.35 * rimT)
            ) * (uRefraction * 0.065);
            float2 rimDisp = normal * ((lensCurve * 0.62 + steepLip * 0.88) * uRefraction);
            float2 totalDisp = fullSurfaceDisp + subtleWave + rimDisp;

            // Subtle physical chromatic dispersion: faint on dome curvature, clearer along meniscus bezel (0 when uRefraction == 0)
            float chromaMag = clamp(uRefraction * 0.17, 0.0, 3.6) * (0.14 + 0.48 * lensCurve + 0.62 * steepLip);
            float2 chromaDir = gLen > 0.001 ? mix(normP / max(radialLen, 0.001), normal, 0.72) : normP;
            float2 chromaShift = chromaDir * chromaMag;

            float2 maxCoord = max(uSize - float2(0.5), float2(0.5));
            float2 posR = clamp(fragCoord - totalDisp - chromaShift, float2(0.5), maxCoord);
            float2 posG = clamp(fragCoord - totalDisp, float2(0.5), maxCoord);
            float2 posB = clamp(fragCoord - totalDisp + chromaShift, float2(0.5), maxCoord);

            half4 cR = content.eval(posR);
            half4 cG = content.eval(posG);
            half4 cB = content.eval(posB);

            half3 rgb = half3(cR.r, cG.g, cB.b);

            // Independent Fresnel edge sheen (warm silver-gold optical glass)
            float fresnel = pow(max(rimT, 0.0), 2.3) * 0.19 * uLighting;
            float innerBevel = smoothstep(-max(rimWidth * 0.24, 3.0), -1.0, dist) * (1.0 - smoothstep(-0.5, 0.5, dist));
            float3 bevelGlow = mix(float3(1.0), uWarmTint, 0.38) * (innerBevel * 0.15 * uLighting);

            // Subtle full-surface caustic sheen + diagonal specular reflection sweep
            float2 uv = fragCoord / max(uSize, float2(1.0));
            float diag = (uv.x * 0.62 + uv.y * 0.56) - uSpecularShift;
            float specBand = exp(-diag * diag * 13.5) * (0.056 + 0.088 * rimT + 0.025 * edgeProx) * uReflection;
            float topCaustic = exp(-max(uv.y, 0.0) * 6.8) * 0.10 * (0.42 + 0.58 * rimT) * uReflection;
            float bottomRimBounce = exp(-max(1.0 - uv.y, 0.0) * 8.6) * 0.05 * rimT * uLighting;

            rgb += half3(half(fresnel + specBand + topCaustic + bottomRimBounce));
            rgb += half3(half(bevelGlow.r), half(bevelGlow.g), half(bevelGlow.b));
            return half4(clamp(rgb, half3(half(0.0)), half3(half(1.0))), cG.a);
        }
    """

    private data class EffectKey(
        val blurPxInt: Int,
        val widthBucket: Int,
        val heightBucket: Int,
        val radiusInt: Int,
        val refractionBucket: Int,
        val reflectionBucket: Int,
        val lightingBucket: Int,
        val shiftBucket: Int
    )

    private val effectCache = object : LinkedHashMap<EffectKey, androidx.compose.ui.graphics.RenderEffect>(48, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<EffectKey, androidx.compose.ui.graphics.RenderEffect>?
        ): Boolean = size > 48
    }

    fun buildComposeRenderEffect(
        blurPx: Float,
        widthPx: Float,
        heightPx: Float,
        radiusPx: Float,
        enableRefraction: Boolean,
        refractionStrength: Float = 0.78f,
        reflectionIntensity: Float = 0.82f,
        lightingIntensity: Float = 0.82f,
        specularShift: Float = 0.40f
    ): androidx.compose.ui.graphics.RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val wantBlur = blurPx >= 0.75f
        val safeRefr = refractionStrength.coerceIn(0f, 1.35f)
        val safeRefl = reflectionIntensity.coerceIn(0f, 1.3f)
        val safeLight = lightingIntensity.coerceIn(0f, 1.3f)

        val refractionPx = if (enableRefraction &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            safeRefr > 0.01f &&
            widthPx > 4f && heightPx > 4f
        ) {
            // Calibrated real convex-lens pixel displacement visibly curving edges like curved glass
            val baseSpan = (minOf(widthPx, heightPx) * 0.145f).coerceIn(14f, 34f)
            (baseSpan * safeRefr).coerceIn(1.5f, 40f)
        } else 0f

        val useOpticalShader = enableRefraction &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            widthPx > 4f && heightPx > 4f &&
            (refractionPx > 0.5f || safeRefl > 0.02f || safeLight > 0.02f)

        if (!wantBlur && !useOpticalShader) return null

        val qBlur = if (wantBlur) blurPx.toInt().coerceAtLeast(1) else 0
        val qW = if (useOpticalShader) ((widthPx.toInt() + 1) / 2) * 2 else 0
        val qH = if (useOpticalShader) ((heightPx.toInt() + 1) / 2) * 2 else 0
        val qR = if (useOpticalShader) radiusPx.toInt().coerceAtLeast(1) else 0
        val qRefr = if (useOpticalShader) (refractionPx * 2f).toInt() else 0
        val qRefl = if (useOpticalShader) (safeRefl * 20f).toInt() else 0
        val qLight = if (useOpticalShader) (safeLight * 20f).toInt() else 0
        val qShift = if (useOpticalShader) (specularShift * 100f).toInt() else 0

        val key = EffectKey(qBlur, qW, qH, qR, qRefr, qRefl, qLight, qShift)
        return synchronized(effectCache) {
            effectCache[key]?.let { return@synchronized it }
            val created = runCatching {
                val blurEffect = if (wantBlur) {
                    // TileMode.CLAMP avoids flipped mirror seam strips when cards cross layer edges
                    AndroidRenderEffect.createBlurEffect(
                        qBlur.toFloat(),
                        qBlur.toFloat(),
                        AndroidShader.TileMode.CLAMP
                    )
                } else null
                if (useOpticalShader) {
                    // Isolated RuntimeShader instance per cache entry eliminates shared mutable uniform state
                    val shader = RuntimeShader(REFRACTION_AGSL).apply {
                        setFloatUniform("uSize", qW.toFloat().coerceAtLeast(4f), qH.toFloat().coerceAtLeast(4f))
                        setFloatUniform("uRadius", qR.toFloat().coerceAtLeast(1f))
                        setFloatUniform("uRefraction", refractionPx)
                        setFloatUniform("uReflection", safeRefl)
                        setFloatUniform("uLighting", safeLight)
                        setFloatUniform("uSpecularShift", specularShift)
                        // Subtle Aureo warm gold-silver tint (#F5D38A)
                        setFloatUniform("uWarmTint", 0.96f, 0.83f, 0.54f)
                    }
                    val refractEffect = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
                    if (blurEffect != null) {
                        // Gentle blur inner -> sharp meniscus lens outer so curved edge refraction stays crisp
                        AndroidRenderEffect.createChainEffect(refractEffect, blurEffect).asComposeRenderEffect()
                    } else {
                        // Pure crisp optical refraction with zero blur when user sets blur = 0%
                        refractEffect.asComposeRenderEffect()
                    }
                } else {
                    blurEffect?.asComposeRenderEffect()
                }
            }.getOrNull() ?: return@synchronized null
            effectCache[key] = created
            created
        }
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    strong: Boolean = false,
    tier: LumaGlassTier = LumaGlassTier.CARD,
    opticalProfile: LiquidGlassOpticalProfile = LiquidGlassProfiles.forTier(tier),
    useContentBackdrop: Boolean = (tier == LumaGlassTier.DOCK || tier == LumaGlassTier.MODAL),
    enableBackdropBlur: Boolean = (tier == LumaGlassTier.DOCK || tier == LumaGlassTier.MODAL || tier == LumaGlassTier.CARD || strong),
    borderColors: List<Color>? = null,
    ambientTintColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val density = LocalDensity.current
    val glassMode = effects.effectiveGlassMode

    val isOff = glassMode == LiquidGlassMode.OFF
    val isLight = glassMode == LiquidGlassMode.LIGHT
    val isFull = glassMode == LiquidGlassMode.FULL

    val backdropLayer = if (!enableBackdropBlur || isOff || isLight) {
        null
    } else if (useContentBackdrop) {
        LocalLumaContentLayer.current ?: LocalLumaBackdropLayer.current
    } else {
        LocalLumaBackdropLayer.current
    }

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val blurDp = remember(tier, effects.effectiveBlurLevel, strong, opticalProfile.blurScale) {
        val base = if (strong && tier == LumaGlassTier.CARD) tier.baseBlurDp + 2f else tier.baseBlurDp
        // Slightly lighter blur on optical lenses keeps underlying artwork edges recognizable so refraction pops
        val lensClarityScale = if (tier == LumaGlassTier.DOCK || tier == LumaGlassTier.MODAL) 0.42f else 0.72f
        (base * lensClarityScale * effects.effectiveBlurLevel * opticalProfile.blurScale).coerceAtLeast(0f)
    }
    // Independent refraction, reflection, and lighting driven by user Settings (0f disables each independently)
    val effectiveRefraction = (opticalProfile.refractionStrength * effects.effectiveRefractionLevel).coerceIn(0f, 1.35f)
    val effectiveReflection = (opticalProfile.reflectionIntensity * effects.effectiveReflectionLevel).coerceIn(0f, 1.3f)
    val effectiveLighting = (opticalProfile.lightingIntensity * effects.effectiveLightingLevel).coerceIn(0f, 1.3f)
    val canRealOpticalShader = enableBackdropBlur &&
        backdropLayer != null &&
        !isOff && !isLight &&
        (effectiveRefraction > 0.02f || effectiveReflection > 0.02f || effectiveLighting > 0.02f) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val canRealBlur = enableBackdropBlur &&
        backdropLayer != null &&
        !isOff && !isLight &&
        (blurDp >= 0.9f || canRealOpticalShader) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val bounceAccent = ambientTintColor ?: AureoPalette.GoldRich

    val bgBrush = remember(palette, strong, tier, glassMode, canRealBlur, bounceAccent, opticalProfile.surfaceOpacity) {
        if (isOff) {
            val solid = if (palette.isDark) {
                palette.backgroundMid.copy(alpha = (0.78f + palette.cardOpacity * 0.16f).coerceIn(0.76f, 0.96f))
            } else {
                Color.White.copy(alpha = (0.86f + palette.cardOpacity * 0.10f).coerceIn(0.84f, 0.97f))
            }
            Brush.verticalGradient(colors = listOf(solid, solid))
        } else {
            // Optical Gold Liquid Glass: crystal-clear translucent center revealing refracted backdrop behind it
            val modeFactor = if (canRealBlur) {
                if (isFull) 0.42f else 0.56f
            } else {
                if (isLight) 0.78f else 0.88f
            }
            val glassFactor = modeFactor * opticalProfile.surfaceOpacity.coerceIn(0.25f, 1.2f)
            val topAlphaBoost = if (strong) 0.04f else tier.frostAlphaBoost * 0.50f
            val baseAlpha = (palette.glassSurface.alpha * glassFactor + topAlphaBoost)
                .coerceIn(if (palette.isDark) 0.06f else 0.24f, if (palette.isDark) 0.60f else 0.84f)
            val midAlpha = (baseAlpha * 0.66f)
                .coerceIn(if (palette.isDark) 0.04f else 0.18f, if (palette.isDark) 0.50f else 0.76f)
            val bottomAlpha = (baseAlpha * 0.86f)
                .coerceIn(if (palette.isDark) 0.05f else 0.20f, if (palette.isDark) 0.56f else 0.80f)
            val topTint = lerp(
                if (strong) palette.glassSurfaceStrong else palette.glassSurface,
                Color.White,
                if (isFull) 0.06f else 0.03f
            ).copy(alpha = baseAlpha)
            val midTint = palette.glassSurface.copy(alpha = midAlpha)
            val bottomTint = lerp(palette.glassSurface, bounceAccent, if (isFull) 0.09f else 0.05f)
                .copy(alpha = bottomAlpha)
            Brush.verticalGradient(colors = listOf(topTint, midTint, bottomTint))
        }
    }

    val specularBrush = remember(palette, effects.effectiveLighting, glassMode, bounceAccent, effectiveReflection) {
        if (!isOff && effects.effectiveLighting && effectiveReflection > 0.02f) {
            val topWhiteAlpha = (when {
                isFull && palette.isDark -> 0.20f
                isFull && !palette.isDark -> 0.48f
                palette.isDark -> 0.12f
                else -> 0.30f
            } * effectiveReflection).coerceIn(0f, 0.65f)
            val bottomBounceAlpha = (when {
                isFull && palette.isDark -> 0.11f
                isFull && !palette.isDark -> 0.18f
                else -> 0.05f
            } * effectiveReflection).coerceIn(0f, 0.32f)
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = topWhiteAlpha),
                    Color.White.copy(alpha = topWhiteAlpha * 0.24f),
                    Color.Transparent,
                    Color.Transparent,
                    bounceAccent.copy(alpha = bottomBounceAlpha)
                )
            )
        } else {
            null
        }
    }

    // Aureo optical silver-gold hairline rim driven by independent lighting level
    val borderStroke = remember(palette, effects.effectiveLighting, borderColors, glassMode, bounceAccent, effectiveLighting) {
        if (borderColors != null && borderColors.size >= 2) {
            BorderStroke(
                width = if (isFull) 1.35.dp else 1.15.dp,
                brush = Brush.linearGradient(colors = borderColors)
            )
        } else if (isOff) {
            BorderStroke(
                width = 0.75.dp,
                color = palette.glassSubtleBorder.copy(alpha = 0.50f)
            )
        } else {
            val light = effectiveLighting.coerceIn(0f, 1.3f)
            val topRimAlpha = (if (effects.effectiveLighting) {
                if (isFull) (if (palette.isDark) 0.52f else 0.85f) else (if (palette.isDark) 0.34f else 0.68f)
            } else 0.18f) * light.coerceAtLeast(0.16f)
            val goldHint = AureoPalette.GoldLight.copy(alpha = ((if (isFull) 0.40f else 0.24f) * light).coerceIn(0f, 0.62f))
            val midFadeAlpha = (if (palette.isDark) 0.06f else 0.14f) * light.coerceAtLeast(0.35f)
            val bottomRimAlpha = (if (effects.effectiveLighting) {
                if (isFull) (if (palette.isDark) 0.32f else 0.42f) else (if (palette.isDark) 0.18f else 0.28f)
            } else 0.08f) * light
            BorderStroke(
                width = if (isFull) 1.05.dp else 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = topRimAlpha.coerceIn(0f, 0.92f)),
                        goldHint,
                        palette.glassSubtleBorder.copy(alpha = midFadeAlpha.coerceIn(0f, 0.30f)),
                        bounceAccent.copy(alpha = bottomRimAlpha.coerceIn(0f, 0.56f)),
                        AureoPalette.GoldLight.copy(alpha = (bottomRimAlpha * 0.78f).coerceIn(0f, 0.44f))
                    )
                )
            )
        }
    }

    val shadowElevation = if (!isOff && !isLight && effects.effectiveLighting && tier.shadowDp > 0f) {
        val scale = if (isFull) 1.05f else 0.65f
        (tier.shadowDp * scale * (if (palette.isDark) 0.90f else 0.55f)).dp
    } else 0.dp

    val interactionSource = if (onClick != null && effects.effectiveAnimations) {
        remember { MutableInteractionSource() }
    } else null
    val isPressed = interactionSource?.collectIsPressedAsState()?.value ?: false
    val pressScaleState = if (interactionSource != null) {
        animateFloatAsState(
            targetValue = if (isPressed) 0.968f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "card_press_scale"
        )
    } else null
    val pressGlowState = if (interactionSource != null && !isOff && effects.effectiveLighting) {
        animateFloatAsState(
            targetValue = if (isPressed) 1f else 0f,
            animationSpec = tween(durationMillis = if (isPressed) 90 else 280),
            label = "card_press_glow"
        )
    } else null

    var rootPosX by remember { mutableFloatStateOf(0f) }
    var rootPosY by remember { mutableFloatStateOf(0f) }
    var boxWidthPx by remember { mutableFloatStateOf(0f) }
    var boxHeightPx by remember { mutableFloatStateOf(0f) }

    val blurPx = with(density) { blurDp.dp.toPx() }
    val radiusPx = with(density) { cornerRadius.toPx() }
    val qBlurPx = blurPx.toInt().toFloat()
    val qWidthPx = if (canRealOpticalShader) (((boxWidthPx.toInt() + 1) / 2) * 2).toFloat() else 0f
    val qHeightPx = if (canRealOpticalShader) (((boxHeightPx.toInt() + 1) / 2) * 2).toFloat() else 0f
    val glassRenderEffect = remember(
        canRealBlur,
        canRealOpticalShader,
        qBlurPx,
        qWidthPx,
        qHeightPx,
        radiusPx.toInt(),
        effectiveRefraction,
        effectiveReflection,
        effectiveLighting
    ) {
        if (!canRealBlur) {
            null
        } else {
            LiquidGlassShaderSupport.buildComposeRenderEffect(
                blurPx = qBlurPx,
                widthPx = qWidthPx,
                heightPx = qHeightPx,
                radiusPx = radiusPx,
                enableRefraction = canRealOpticalShader,
                refractionStrength = effectiveRefraction,
                reflectionIntensity = effectiveReflection,
                lightingIntensity = effectiveLighting
            )
        }
    }

    Box(
        modifier = modifier
            .then(
                if (pressScaleState != null) {
                    Modifier.graphicsLayer {
                        val s = pressScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                } else Modifier
            )
            .then(
                if (canRealBlur) {
                    Modifier.onGloballyPositioned { coords ->
                        val p = coords.positionInRoot()
                        if (abs(rootPosX - p.x) >= 0.5f) rootPosX = p.x
                        if (abs(rootPosY - p.y) >= 0.5f) rootPosY = p.y
                        if (canRealOpticalShader) {
                            val w = coords.size.width.toFloat()
                            val h = coords.size.height.toFloat()
                            if (abs(boxWidthPx - w) >= 1f) boxWidthPx = w
                            if (abs(boxHeightPx - h) >= 1f) boxHeightPx = h
                        }
                    }
                } else Modifier
            )
            .then(
                if (shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        ambientColor = palette.accentGlow,
                        spotColor = palette.accentGlow
                    )
                } else Modifier
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    if (interactionSource != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else {
                        Modifier.clickable(onClick = onClick)
                    }
                } else Modifier
            )
    ) {
        // Layer 0 (Bottom): Real hardware-blurred & subtly refracted live content behind the glass
        if (canRealBlur && backdropLayer != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (glassRenderEffect != null) {
                            Modifier.graphicsLayer {
                                renderEffect = glassRenderEffect
                                clip = true
                            }
                        } else {
                            Modifier.blur(blurDp.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                        }
                    )
            ) {
                if (backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                    translate(left = -rootPosX, top = -rootPosY) {
                        drawLayer(backdropLayer)
                    }
                }
            }
        }

        // Layer 1 & 2 (Middle): Cached reflective surface veil + curved diagonal mirror sheen + soft ambient edge light
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val drawLighting = !isOff && effects.effectiveLighting
                    val sheenCenter = Offset(size.width * 0.22f, size.height * 0.08f)
                    val sheenR = (maxOf(size.width, size.height) * 0.85f).coerceAtLeast(1f)
                    val sheenBrush = if (drawLighting) {
                        Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = if (isFull) (if (palette.isDark) 0.14f else 0.34f) else 0.08f),
                                0.45f to Color.White.copy(alpha = if (isFull) (if (palette.isDark) 0.045f else 0.12f) else 0.02f),
                                1.0f to Color.Transparent
                            ),
                            center = sheenCenter,
                            radius = sheenR
                        )
                    } else null
                    val counterCenter = Offset(size.width * 0.88f, size.height * 0.96f)
                    val counterR = (maxOf(size.width, size.height) * 0.65f).coerceAtLeast(1f)
                    val counterBrush = if (drawLighting) {
                        Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to bounceAccent.copy(alpha = if (isFull) (if (palette.isDark) 0.12f else 0.16f) else 0.05f),
                                0.55f to bounceAccent.copy(alpha = 0.03f),
                                1.0f to Color.Transparent
                            ),
                            center = counterCenter,
                            radius = counterR
                        )
                    } else null
                    val pressCenter = Offset(size.width * 0.5f, size.height * 0.35f)
                    val pressR = (maxOf(size.width, size.height) * 0.72f).coerceAtLeast(1f)

                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        if (specularBrush != null) {
                            drawRect(brush = specularBrush)
                        }
                        if (sheenBrush != null) {
                            drawCircle(brush = sheenBrush, center = sheenCenter, radius = sheenR)
                        }
                        if (counterBrush != null) {
                            drawCircle(brush = counterBrush, center = counterCenter, radius = counterR)
                        }
                        val pGlow = pressGlowState?.value ?: 0f
                        if (pGlow > 0.01f) {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = (if (palette.isDark) 0.20f else 0.36f) * pGlow),
                                        bounceAccent.copy(alpha = 0.14f * pGlow),
                                        Color.Transparent
                                    ),
                                    center = pressCenter,
                                    radius = pressR
                                )
                            )
                        }
                    }
                }
                .border(borderStroke, shape)
        )

        // Layer 3 (Top): Crisp foreground content
        content()
    }
}

@Composable
fun LumaLogoMark(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.aureo_logo_official),
        contentDescription = "Aureo Player",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

private val FallbackArtPalettes = listOf(
    Color(0xFF1E40AF) to Color(0xFF38BDF8),
    Color(0xFF4338CA) to Color(0xFF818CF8),
    Color(0xFF6D28D9) to Color(0xFFC084FC),
    Color(0xFF0F766E) to Color(0xFF34D399),
    Color(0xFF9D174D) to Color(0xFFF472B6),
    Color(0xFF1D4ED8) to Color(0xFF60A5FA),
    Color(0xFFB45309) to Color(0xFFFBBF24)
)

@Composable
fun ArtworkThumbnail(
    artUri: Uri?,
    title: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    targetSizeDp: Dp = 72.dp,
    enableCrossfade: Boolean = false
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val targetPx = remember(density, targetSizeDp) {
        with(density) { targetSizeDp.roundToPx().coerceAtLeast(64) }
    }
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val (fallbackBrush, borderColor) = remember(title, palette) {
        val hash = abs(title.ifBlank { "Luma" }.hashCode())
        val (c1, c2) = FallbackArtPalettes[hash % FallbackArtPalettes.size]
        val brush = Brush.linearGradient(
            colors = listOf(c1.copy(alpha = 0.85f), c2.copy(alpha = 0.78f))
        )
        brush to palette.glassHighlightBorder.copy(alpha = 0.35f)
    }

    val imageRequest = remember(context, artUri, targetPx, enableCrossfade, effects.effectiveAnimations) {
        artUri?.let {
            ImageRequest.Builder(context)
                .data(it)
                .size(targetPx)
                .scale(Scale.FILL)
                .allowRgb565(true)
                .crossfade(enableCrossfade && effects.effectiveAnimations)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fallbackBrush)
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (imageRequest != null) {
            AsyncImage(
                model = imageRequest,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.78f, size.height * 0.22f)
                )
            }
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = title,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    dynamicPalette: DynamicArtworkPalette? = null,
    onPrevious: (() -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    if (playbackState.currentMediaId == null) return

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    val animDuration = effects.duration(260)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .lumaRgbGlowBorder(
                enabled = true,
                cornerRadius = 20.dp,
                borderWidth = 1.8.dp,
                glowSpread = 5.5.dp,
                dynamicPalette = dynamicPalette,
                animate = playbackState.isPlaying,
                alphaMultiplier = if (playbackState.isPlaying) 0.96f else 0.40f
            )
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(playbackState.currentMediaId, onPrevious != null) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDragEnd = {
                            val absX = abs(dragAccumX)
                            val absY = abs(dragAccumY)
                            if (absY > absX && dragAccumY < -42f) {
                                haptics.impact()
                                onOpenPlayer()
                            } else if (absX > absY) {
                                if (dragAccumX < -64f) {
                                    haptics.tick()
                                    onNext()
                                } else if (dragAccumX > 64f && onPrevious != null) {
                                    haptics.tick()
                                    onPrevious()
                                }
                            }
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDragCancel = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDrag = { _, dragAmount ->
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                        }
                    )
                },
            cornerRadius = 20.dp,
            strong = true,
            tier = LumaGlassTier.DOCK,
            opticalProfile = LiquidGlassProfiles.OPTICAL.copy(
                refractionStrength = 0.86f,
                blurScale = 0.72f,
                surfaceOpacity = 0.56f,
                reflectionIntensity = 0.90f,
                lightingIntensity = 0.88f
            ),
            ambientTintColor = AureoPalette.GoldRich,
            useContentBackdrop = true,
            onClick = {
                haptics.tick()
                onOpenPlayer()
            }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = Triple(
                            playbackState.currentMediaId,
                            playbackState.currentTitle,
                            playbackState.currentArtUri
                        ),
                        transitionSpec = {
                            if (!effects.effectiveAnimations) {
                                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                            } else {
                                (slideInHorizontally(tween(animDuration)) { it / 5 } + fadeIn(tween(animDuration)))
                                    .togetherWith(
                                        slideOutHorizontally(tween(animDuration)) { -it / 5 } + fadeOut(tween(animDuration / 2))
                                    )
                            }
                        },
                        label = "mini_track_transition",
                        modifier = Modifier.weight(1f)
                    ) { (_, title, artUri) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ArtworkThumbnail(
                                artUri = artUri,
                                title = title,
                                modifier = Modifier.size(44.dp),
                                cornerRadius = 11.dp,
                                targetSizeDp = 44.dp
                            )
                            Spacer(modifier = Modifier.width(11.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title.ifBlank { "Sin título" },
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (playbackState.videoMinimizedToAudio) {
                                        "${playbackState.currentSubtitle} · Audio"
                                    } else {
                                        playbackState.currentSubtitle.ifBlank { "Aureo Player" }
                                    },
                                    color = palette.textSecondary.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (playbackState.isPlaying) {
                        MiniEqualizerIndicator(
                            isPlaying = true,
                            accentColor = AureoPalette.GoldLight,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }

                    val ringBrush = remember(playbackState.isPlaying, palette.isDark) {
                        if (playbackState.isPlaying) {
                            Brush.sweepGradient(
                                listOf(
                                    AureoPalette.GoogleBlue.copy(alpha = 0.84f),
                                    AureoPalette.Cyan.copy(alpha = 0.84f),
                                    AureoPalette.GoldLight.copy(alpha = 0.86f),
                                    AureoPalette.GoogleRed.copy(alpha = 0.56f),
                                    AureoPalette.GoogleBlue.copy(alpha = 0.84f)
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (palette.isDark) 0.34f else 0.65f),
                                    Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.35f)
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(
                                if (palette.isDark) Color.White.copy(alpha = 0.10f)
                                else Color.White.copy(alpha = 0.70f)
                            )
                            .border(
                                width = 1.dp,
                                brush = ringBrush,
                                shape = RoundedCornerShape(19.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                haptics.tick()
                                onTogglePlayPause()
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            AnimatedContent(
                                targetState = playbackState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(tween(effects.duration(160)), initialScale = 0.75f) + fadeIn(tween(effects.duration(140))))
                                        .togetherWith(scaleOut(tween(effects.duration(120))) + fadeOut(tween(effects.duration(120))))
                                },
                                label = "mini_play_icon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pausar" else "Reproducir",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = {
                            haptics.tick()
                            onNext()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Siguiente",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                MiniPlayerProgressTrack(
                    progressFlow = progressFlow,
                    fallbackDurationMs = playbackState.durationMs,
                    accentStart = dynamicPalette?.takeIf { it.hasArtwork }?.secondary ?: AureoPalette.GoldRich,
                    accentEnd = dynamicPalette?.takeIf { it.hasArtwork }?.primary ?: AureoPalette.GoldLight
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerProgressTrack(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    accentStart: Color = AureoPalette.Cyan,
    accentEnd: Color = AureoPalette.GoldLight
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val progress by progressFlow.collectAsState()
    val dur = progress.durationMs.takeIf { it > 0L } ?: fallbackDurationMs
    val targetProgress = if (dur > 0L) {
        (progress.positionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val smoothProgressState = animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = if (effects.effectiveAnimations) 220 else 1),
        label = "mini_player_progress"
    )
    val progressBrush = remember(accentStart, accentEnd) {
        Brush.horizontalGradient(listOf(accentStart, accentEnd))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 7.dp)
            .height(2.5.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.28f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    scaleX = smoothProgressState.value
                }
                .background(progressBrush)
        )
    }
}

enum class BottomNavTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Inicio", Icons.Rounded.Home),
    MUSIC("music", "Biblioteca", Icons.Rounded.LibraryMusic),
    VIDEOS("videos", "Vídeos", Icons.Rounded.VideoLibrary),
    PLAYLISTS("playlists", "Playlists", Icons.Rounded.QueueMusic),
    SETTINGS("settings", "Más", Icons.Rounded.MoreHoriz)
}

/**
 * Exactly 3 primary dock tabs: Biblioteca, Vídeos, Más.
 * Home and Playlists remain reachable via the side drawer and navigation routes.
 */
val AUREO_DOCK_TABS: List<BottomNavTab> = listOf(
    BottomNavTab.MUSIC,
    BottomNavTab.VIDEOS,
    BottomNavTab.SETTINGS
)

/**
 * Shared dark obsidian/graphite Gold Liquid Glass surface for dialogs, menus,
 * overlays, and confirmation panels requiring crisp readability and contrast.
 */
@Composable
fun AureoGlassDialogSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLumaPalette.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val bgBrush = remember(palette.isDark) {
        if (palette.isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xF0161410),
                    Color(0xF20D0C09)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xF5FFFFFF),
                    Color(0xF2F3EFE6)
                )
            )
        }
    }
    val borderBrush = remember(palette.isDark) {
        Brush.linearGradient(
            listOf(
                AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.56f else 0.72f),
                AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.34f else 0.45f),
                Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.55f),
                AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.40f else 0.50f)
            )
        )
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = AureoPalette.GoldRich.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.15.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun LiquidGlassBottomNav(
    currentRoute: String,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val density = LocalDensity.current
    val tabs = AUREO_DOCK_TABS
    val selectedIndex = when {
        currentRoute == BottomNavTab.MUSIC.route -> 0
        currentRoute == BottomNavTab.VIDEOS.route -> 1
        currentRoute == BottomNavTab.SETTINGS.route || currentRoute.startsWith("settings/") -> 2
        else -> -1
    }
    val activeTint = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary
    val inactiveTint = if (palette.isDark) Color(0xFFB5BFC9) else palette.textSecondary.copy(alpha = 0.85f)

    val glassMode = effects.effectiveGlassMode
    val isOff = glassMode == LiquidGlassMode.OFF
    val isLight = glassMode == LiquidGlassMode.LIGHT
    val isFull = glassMode == LiquidGlassMode.FULL
    val contentLayer = if (!isOff && !isLight) {
        LocalLumaContentLayer.current ?: LocalLumaBackdropLayer.current
    } else null
    val dockRefractionStrength = (1.0f * effects.effectiveRefractionLevel).coerceIn(0f, 1.3f)
    val dockRefl = (0.90f * effects.effectiveReflectionLevel).coerceIn(0f, 1.3f)
    val dockLight = (0.92f * effects.effectiveLightingLevel).coerceIn(0f, 1.3f)
    val canRealOpticalShader = contentLayer != null &&
        !isOff && !isLight &&
        (dockRefractionStrength > 0.02f || dockRefl > 0.02f || dockLight > 0.02f) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val blurDp = remember(effects.effectiveBlurLevel) {
        (LumaGlassTier.DOCK.baseBlurDp * 0.34f * effects.effectiveBlurLevel).coerceAtLeast(0f)
    }
    val canRealBlur = contentLayer != null &&
        !isOff && !isLight &&
        (blurDp >= 0.9f || canRealOpticalShader) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    var rootPosX by remember { mutableFloatStateOf(0f) }
    var rootPosY by remember { mutableFloatStateOf(0f) }
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var barHeightPx by remember { mutableFloatStateOf(0f) }
    val blurPx = with(density) { blurDp.dp.toPx() }
    val dockRadiusPx = with(density) { 20.dp.toPx() }

    val dockRenderEffect = remember(
        canRealBlur,
        canRealOpticalShader,
        blurPx,
        barWidthPx,
        barHeightPx,
        dockRadiusPx,
        dockRefractionStrength,
        dockRefl,
        dockLight
    ) {
        if (!canRealBlur) null
        else LiquidGlassShaderSupport.buildComposeRenderEffect(
            blurPx = blurPx,
            widthPx = barWidthPx,
            heightPx = barHeightPx,
            radiusPx = dockRadiusPx,
            enableRefraction = canRealOpticalShader,
            refractionStrength = dockRefractionStrength,
            reflectionIntensity = dockRefl,
            lightingIntensity = dockLight
        )
    }

    val dockVeilBrush = remember(palette.isDark, glassMode, canRealBlur) {
        if (isOff) {
            val solid = if (palette.isDark) AureoPalette.Obsidian else Color(0xFFF5F7FB)
            Brush.verticalGradient(listOf(solid, solid))
        } else if (palette.isDark) {
            val topA = if (canRealBlur) (if (isFull) 0.44f else 0.54f) else 0.86f
            val botA = if (canRealBlur) (if (isFull) 0.70f else 0.80f) else 0.95f
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF14120E).copy(alpha = topA),
                    Color(0xFF060608).copy(alpha = botA)
                )
            )
        } else {
            val topA = if (canRealBlur) (if (isFull) 0.58f else 0.68f) else 0.88f
            val botA = if (canRealBlur) (if (isFull) 0.78f else 0.86f) else 0.95f
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topA),
                    Color(0xFFEAF0F7).copy(alpha = botA)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (canRealBlur) {
                    Modifier.onGloballyPositioned { coords ->
                        val p = coords.positionInRoot()
                        if (abs(rootPosX - p.x) >= 0.5f) rootPosX = p.x
                        if (abs(rootPosY - p.y) >= 0.5f) rootPosY = p.y
                        val w = coords.size.width.toFloat()
                        val h = coords.size.height.toFloat()
                        if (abs(barWidthPx - w) >= 1f) barWidthPx = w
                        if (abs(barHeightPx - h) >= 1f) barHeightPx = h
                    }
                } else Modifier
            )
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        if (canRealBlur && contentLayer != null) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (dockRenderEffect != null) {
                            Modifier.graphicsLayer {
                                renderEffect = dockRenderEffect
                                clip = true
                            }
                        } else {
                            Modifier.blur(blurDp.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                        }
                    )
            ) {
                if (contentLayer.size.width > 0 && contentLayer.size.height > 0) {
                    translate(left = -rootPosX, top = -rootPosY) {
                        drawLayer(contentLayer)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(dockVeilBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.38f else 0.44f),
                            Color.White.copy(alpha = if (palette.isDark) 0.44f else 0.88f),
                            AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.48f else 0.52f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == selectedIndex
                val iconScale by animateFloatAsState(
                    targetValue = if (selected && effects.effectiveAnimations) 1.09f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_icon_scale_$idx"
                )
                val itemColor by animateColorAsState(
                    targetValue = if (selected) activeTint else inactiveTint,
                    animationSpec = tween(effects.duration(180)),
                    label = "nav_tint_$idx"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptics.tick()
                            onSelectTab(tab)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = itemColor,
                        modifier = Modifier
                            .size(27.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = itemColor,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Lightweight static playing-state bar glyph (replaces continuous infinite-transition
 * waveform bars inside list rows and mini-player to eliminate idle GPU/CPU frames).
 */
@Composable
fun MiniEqualizerIndicator(
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val barHeights = remember(isPlaying) {
        if (isPlaying) floatArrayOf(0.58f, 0.96f, 0.72f, 0.44f)
        else floatArrayOf(0.30f, 0.48f, 0.36f, 0.28f)
    }

    Canvas(modifier = modifier.size(width = 18.dp, height = 16.dp)) {
        val count = barHeights.size
        val barW = (size.width / count) * 0.58f
        val gap = (size.width / count) * 0.42f
        val alpha = if (isPlaying) 1f else 0.55f
        for (i in 0 until count) {
            val h = (size.height * barHeights[i]).coerceAtLeast(3f)
            val x = i * (barW + gap) + gap / 2f
            drawRoundRect(
                color = accentColor.copy(alpha = alpha),
                topLeft = Offset(x, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
fun RotaryKnobControl(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val glassMode = effects.effectiveGlassMode
    val cyanAccent = Color(0xFF66E7FF)
    val violetAccent = Color(0xFFA07BFF)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = change.position.x - cx
                        val dy = change.position.y - cy
                        var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        deg = (deg + 450f) % 360f
                        val normalized = when {
                            deg >= 225f -> (deg - 225f) / 270f
                            deg <= 135f -> (deg + 135f) / 270f
                            else -> if (deg < 180f) 1f else 0f
                        }.coerceIn(0f, 1f)
                        onValueChange(normalized)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8.5.dp.toPx()
                val arcSize = Size(size.width - stroke * 1.4f, size.height - stroke * 1.4f)
                val topLeft = Offset((size.width - arcSize.width) / 2f, (size.height - arcSize.height) / 2f)
                val sweepDeg = 270f * value.coerceIn(0f, 1f)

                drawArc(
                    color = if (palette.isDark) Color.White.copy(alpha = 0.12f) else palette.glassSubtleBorder,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (value > 0.01f) {
                    if (glassMode == LiquidGlassMode.FULL) {
                        drawArc(
                            color = cyanAccent.copy(alpha = 0.28f),
                            startAngle = 135f,
                            sweepAngle = sweepDeg,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke * 1.65f, cap = StrokeCap.Round)
                        )
                    }
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(cyanAccent, palette.accentPrimary, violetAccent, cyanAccent)
                        ),
                        startAngle = 135f,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                val knobRadius = size.minDimension * 0.34f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            lerp(palette.glassSurfaceStrong, Color.White, 0.10f),
                            palette.backgroundMid.copy(alpha = 0.92f)
                        ),
                        center = Offset(center.x - knobRadius * 0.25f, center.y - knobRadius * 0.28f),
                        radius = knobRadius * 1.45f
                    ),
                    radius = knobRadius
                )
                if (glassMode != LiquidGlassMode.OFF) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.62f else 0.85f),
                                cyanAccent.copy(alpha = 0.36f),
                                violetAccent.copy(alpha = 0.34f)
                            )
                        ),
                        radius = knobRadius,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
                val indicatorAngle = Math.toRadians((135f + 270f * value).toDouble())
                val ix = center.x + (knobRadius * 0.66f * cos(indicatorAngle)).toFloat()
                val iy = center.y + (knobRadius * 0.66f * sin(indicatorAngle)).toFloat()
                if (glassMode == LiquidGlassMode.FULL) {
                    drawCircle(
                        color = cyanAccent.copy(alpha = 0.45f),
                        radius = 7.dp.toPx(),
                        center = Offset(ix, iy)
                    )
                }
                drawCircle(
                    color = Color.White,
                    radius = 3.8.dp.toPx(),
                    center = Offset(ix, iy)
                )
            }
            Text(
                text = "${(value * 100).toInt()}%",
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
