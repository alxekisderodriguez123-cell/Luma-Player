package com.xanderai.lumaplayer.ui.components

import android.graphics.ImageDecoder
import android.graphics.LinearGradient as AndroidLinearGradient
import android.graphics.Matrix as AndroidMatrix
import android.graphics.Paint as AndroidPaint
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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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
import coil.size.Scale
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.VisualizerMode
import com.xanderai.lumaplayer.playback.AudioVisualizerFrame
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
    DOCK(baseBlurDp = 28f, frostAlphaBoost = 0.08f, shadowDp = 16f),
    MODAL(baseBlurDp = 34f, frostAlphaBoost = 0.12f, shadowDp = 22f)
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
 * Integrated optical luminous aura that follows each card/button's real rounded shape.
 * - API 33+ (Android 13+): Real AGSL RuntimeShader computing an organic exponential SDF light field
 *   clipped strictly inside the card silhouette with drifting multi-lobe chromatic highlights.
 * - API 26-32 fallback: Soft multi-stop radial ambient light pools clipped to RoundedCornerShape
 *   (no rigid rectangular Canvas stroke frames).
 */
@Composable
fun Modifier.lumaRgbGlowBorder(
    enabled: Boolean = true,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 2.dp,
    glowSpread: Dp = 10.dp,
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

    val hasArt = dynamicPalette?.hasArtwork == true
    val rawC0 = if (hasArt) dynamicPalette!!.secondary else lerp(palette.accentSecondary, Color(0xFF00E5FF), 0.72f)
    val rawC1 = if (hasArt) dynamicPalette!!.primary else Color(0xFF4285F4)
    val rawC2 = if (hasArt) dynamicPalette!!.accent else Color(0xFFC05CFF)
    val rawC3 = if (hasArt) dynamicPalette!!.complementary else Color(0xFFFF4D8D)

    val temperTarget = if (palette.isDark) Color(0xFFEAF4FF) else Color.White
    val temperRatio = if (palette.isDark) 0.04f else 0.10f
    val c0 by animateColorAsState(lerp(rawC0, temperTarget, temperRatio), tween(effects.duration(950)), label = "rgb_c0")
    val c1 by animateColorAsState(lerp(rawC1, temperTarget, temperRatio * 0.7f), tween(effects.duration(950)), label = "rgb_c1")
    val c2 by animateColorAsState(lerp(rawC2, temperTarget, temperRatio * 0.85f), tween(effects.duration(950)), label = "rgb_c2")
    val c3 by animateColorAsState(lerp(rawC3, temperTarget, temperRatio * 0.9f), tween(effects.duration(950)), label = "rgb_c3")

    val shouldAnimate = animate && !isLight && effects.effectiveAnimations && !effects.batterySaverMode
    val phaseRad = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "luma_card_optical_glow")
        val baseCycle = if (isFull) 7600f else 11200f
        val cycleMs = (baseCycle / effects.transitionSpeed.coerceIn(0.6f, 1.5f)).toInt().coerceIn(4600, 15000)
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "card_glow_phase"
        ).value
    } else {
        0.55f
    }

    val motionGain = when (glassMode) {
        LiquidGlassMode.FULL -> 1.08f
        LiquidGlassMode.BALANCED -> 0.80f
        LiquidGlassMode.LIGHT -> 0.48f
        LiquidGlassMode.OFF -> 0f
    }
    val intensity = (alphaMultiplier.coerceIn(0f, 1.25f) * motionGain * (if (palette.isDark) 1.02f else 0.80f)).coerceIn(0f, 1.25f)
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val cardGlowShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LiquidGlassShaderSupport.CARD_OPTICAL_GLOW_AGSL) }.getOrNull()
        } else null
    }

    return this
        .clip(shape)
        .drawWithCache {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val rPx = cornerRadius.toPx().coerceAtLeast(1f)
            val falloffPx = glowSpread.toPx().coerceAtLeast(10f) * 1.65f

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && cardGlowShader != null) {
                val brush = ShaderBrush(cardGlowShader)
                onDrawWithContent {
                    drawContent()
                    cardGlowShader.setFloatUniform("uSize", w, h)
                    cardGlowShader.setFloatUniform("uRadius", rPx)
                    cardGlowShader.setFloatUniform("uFalloff", falloffPx)
                    cardGlowShader.setFloatUniform("uPhase", phaseRad)
                    cardGlowShader.setFloatUniform("uIntensity", intensity)
                    cardGlowShader.setFloatUniform("uC0", c0.red, c0.green, c0.blue)
                    cardGlowShader.setFloatUniform("uC1", c1.red, c1.green, c1.blue)
                    cardGlowShader.setFloatUniform("uC2", c2.red, c2.green, c2.blue)
                    cardGlowShader.setFloatUniform("uC3", c3.red, c3.green, c3.blue)
                    drawRect(brush = brush)
                }
            } else {
                // Pre-API 33 fallback: organic overlapping radial light blooms clipped inside the rounded card
                onDrawWithContent {
                    drawContent()
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    val orbitX = w * 0.46f
                    val orbitY = h * 0.44f
                    val r0 = (minOf(w, h) * 0.92f).coerceAtLeast(88f)
                    val bloomA = (0.38f * intensity).coerceIn(0f, 0.62f)

                    val p0 = Offset(cx + cos(phaseRad) * orbitX, cy + sin(phaseRad) * orbitY)
                    val p1 = Offset(cx + cos(phaseRad + 1.57f) * orbitX, cy + sin(phaseRad + 1.57f) * orbitY)
                    val p2 = Offset(cx + cos(phaseRad + 3.14f) * orbitX, cy + sin(phaseRad + 3.14f) * orbitY)
                    val p3 = Offset(cx + cos(phaseRad + 4.71f) * orbitX, cy + sin(phaseRad + 4.71f) * orbitY)

                    val pools = listOf(
                        Triple(c0, p0, 1.0f),
                        Triple(c1, p1, 0.94f),
                        Triple(c2, p2, 0.90f),
                        Triple(c3, p3, 0.86f)
                    )
                    pools.forEach { (col, center, mul) ->
                        val a = (bloomA * mul).coerceIn(0f, 0.62f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to col.copy(alpha = a),
                                    0.42f to col.copy(alpha = a * 0.48f),
                                    0.78f to col.copy(alpha = a * 0.12f),
                                    1.0f to Color.Transparent
                                ),
                                center = center,
                                radius = r0
                            ),
                            radius = r0,
                            center = center
                        )
                    }
                }
            }
        }
}

/**
 * Organic ambient RGB perimeter illumination inspired by Google's 4 colors
 * (blue, red, yellow, green) gently harmonized with the active song's palette.
 * - API 33+ (Android 13+): Full-screen AGSL RuntimeShader generating a continuous,
 *   irregularly breathing exponential light field with zero hard/rectangular edges.
 * - API 26-32 fallback: 6 wide overlapping soft radial light clouds drifting around
 *   the screen edges (never rigid rectangular strokes).
 */
@Composable
fun GoogleRgbEdgeHalo(
    dynamicPalette: DynamicArtworkPalette? = null,
    isPlaying: Boolean = false,
    cornerRadius: Dp = 28.dp,
    audioEnergy: Float = 0f,
    modifier: Modifier = Modifier
) {
    val effects = LocalLumaEffects.current
    val palette = LocalLumaPalette.current
    val glassMode = effects.effectiveGlassMode
    if (glassMode == LiquidGlassMode.OFF || !effects.effectiveLighting) return

    // Progressive smooth fade driven exclusively by active Media3 playback session
    val fadeSpec = if (isPlaying) {
        tween<Float>(durationMillis = effects.duration(520), easing = FastOutSlowInEasing)
    } else {
        tween<Float>(durationMillis = effects.duration(620), easing = FastOutSlowInEasing)
    }
    val activeVisibility by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = fadeSpec,
        label = "edge_halo_visibility"
    )

    // Strictly zero rendering, shader work, or infinite animation loops when paused/stopped
    if (!isPlaying && activeVisibility <= 0.002f) return

    val isFull = glassMode == LiquidGlassMode.FULL
    val isLight = glassMode == LiquidGlassMode.LIGHT

    val gBlue = Color(0xFF4285F4)
    val gRed = Color(0xFFEA4335)
    val gYellow = Color(0xFFFBBC05)
    val gGreen = Color(0xFF34A853)

    val hasArt = dynamicPalette?.hasArtwork == true && effects.effectiveDynamicColors
    val blendRatio = if (hasArt) 0.24f else 0f
    val c0 by animateColorAsState(
        if (hasArt) lerp(gBlue, dynamicPalette!!.primary, blendRatio) else gBlue,
        tween(effects.duration(1300)),
        label = "edge_rgb_0"
    )
    val c1 by animateColorAsState(
        if (hasArt) lerp(gRed, dynamicPalette!!.complementary, blendRatio) else gRed,
        tween(effects.duration(1300)),
        label = "edge_rgb_1"
    )
    val c2 by animateColorAsState(
        if (hasArt) lerp(gYellow, dynamicPalette!!.accent, blendRatio * 0.8f) else gYellow,
        tween(effects.duration(1300)),
        label = "edge_rgb_2"
    )
    val c3 by animateColorAsState(
        if (hasArt) lerp(gGreen, dynamicPalette!!.secondary, blendRatio) else gGreen,
        tween(effects.duration(1300)),
        label = "edge_rgb_3"
    )

    val shouldAnimate = !isLight && effects.effectiveAnimations && !effects.batterySaverMode
    val phaseRad = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "google_edge_halo_agsl")
        val baseCycle = if (isFull) 11000f else 16500f
        val playingFactor = if (isPlaying) 0.86f else 1.18f
        val cycleMs = ((baseCycle * playingFactor) / effects.transitionSpeed.coerceIn(0.6f, 1.5f))
            .toInt().coerceIn(7000, 22000)
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "edge_halo_phase"
        ).value
    } else {
        0.42f
    }

    val smoothAudioPulse by animateFloatAsState(
        targetValue = if (isPlaying) audioEnergy.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "edge_audio_pulse"
    )

    val modeGain = when (glassMode) {
        LiquidGlassMode.FULL -> 0.96f
        LiquidGlassMode.BALANCED -> 0.64f
        LiquidGlassMode.LIGHT -> 0.30f
        LiquidGlassMode.OFF -> 0f
    }
    val audioBoost = if (isFull) smoothAudioPulse * 0.22f else 0f
    val intensity = ((modeGain + audioBoost) * (if (palette.isDark) 1.0f else 0.68f) * activeVisibility).coerceIn(0f, 1.15f)

    val haloShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LiquidGlassShaderSupport.AMBIENT_EDGE_HALO_AGSL) }.getOrNull()
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val rPx = cornerRadius.toPx().coerceAtLeast(8f)
                val reachPx = if (isFull) 110.dp.toPx() else if (isLight) 42.dp.toPx() else 74.dp.toPx()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && haloShader != null) {
                    val brush = ShaderBrush(haloShader)
                    onDrawWithContent {
                        drawContent()
                        haloShader.setFloatUniform("uSize", w, h)
                        haloShader.setFloatUniform("uRadius", rPx)
                        haloShader.setFloatUniform("uReach", reachPx)
                        haloShader.setFloatUniform("uPhase", phaseRad)
                        haloShader.setFloatUniform("uIntensity", intensity)
                        haloShader.setFloatUniform("uC0", c0.red, c0.green, c0.blue)
                        haloShader.setFloatUniform("uC1", c1.red, c1.green, c1.blue)
                        haloShader.setFloatUniform("uC2", c2.red, c2.green, c2.blue)
                        haloShader.setFloatUniform("uC3", c3.red, c3.green, c3.blue)
                        drawRect(brush = brush)
                    }
                } else {
                    // Pre-API 33 fallback: 6 wide ultra-soft radial gradient light pools hugging screen edges
                    onDrawWithContent {
                        drawContent()
                        val cloudR = minOf(w, h) * (if (isLight) 0.34f else 0.48f)
                        val baseAlpha = 0.22f * intensity
                        val clouds = listOf(
                            Triple(c0, Offset(w * (0.18f + 0.16f * cos(phaseRad)), h * (0.03f + 0.04f * sin(phaseRad))), 1.0f),
                            Triple(c1, Offset(w * (0.86f + 0.10f * sin(phaseRad)), h * (0.14f + 0.16f * cos(phaseRad))), 0.92f),
                            Triple(c2, Offset(w * (0.94f - 0.06f * cos(phaseRad)), h * (0.68f + 0.14f * sin(phaseRad))), 0.88f),
                            Triple(c3, Offset(w * (0.68f - 0.18f * cos(phaseRad)), h * (0.98f - 0.03f * sin(phaseRad))), 0.95f),
                            Triple(c0, Offset(w * (0.14f + 0.10f * sin(phaseRad)), h * (0.86f - 0.14f * cos(phaseRad))), 0.86f),
                            Triple(c1, Offset(w * (0.02f + 0.04f * cos(phaseRad)), h * (0.42f + 0.16f * sin(phaseRad))), 0.80f)
                        )
                        clouds.forEach { (col, center, mul) ->
                            val a = (baseAlpha * mul).coerceIn(0f, 0.34f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to col.copy(alpha = a),
                                        0.38f to col.copy(alpha = a * 0.46f),
                                        0.72f to col.copy(alpha = a * 0.12f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = center,
                                    radius = cloudR
                                ),
                                center = center,
                                radius = cloudR
                            )
                        }
                    }
                }
            }
    )
}

@Composable
fun LumaBackdrop(
    customBackgroundPath: String? = null,
    customBackgroundType: CustomBackgroundType = CustomBackgroundType.NONE,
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
        !isOffGlass &&
        glassMode != LiquidGlassMode.LIGHT

    val transition = rememberInfiniteTransition(label = "luma_waves")
    val driftState = transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animateBackdrop) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isFullGlass) 16000 else 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    val driftPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animateBackdrop && isFullGlass) (2f * PI.toFloat()) else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_phase"
    )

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

    val shouldRecordBackdrop = effects.effectiveBlurLevel > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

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
                        LoopingMutedVideoBackground(
                            videoFile = bgFile,
                            shouldPlay = effects.effectiveAnimations && !effects.batterySaverMode,
                            brightness = backgroundBrightness,
                            lifecycleOwner = lifecycleOwner,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(bgBlurModifier)
                        )
                    }
                    CustomBackgroundType.GIF -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            AnimatedGifBackground(
                                gifFile = bgFile,
                                shouldAnimate = effects.effectiveAnimations && !effects.batterySaverMode,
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
            }

            if (effects.effectiveDynamicBg && !isOffGlass) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val drift = driftState.value
                    val phase = driftPhaseState.value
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
private fun LoopingMutedVideoBackground(
    videoFile: File,
    shouldPlay: Boolean,
    brightness: Float,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var videoWidth by remember(videoFile.absolutePath) { mutableStateOf(0) }
    var videoHeight by remember(videoFile.absolutePath) { mutableStateOf(0) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    val exoPlayer = remember(videoFile.absolutePath) {
        val noFocusAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(noFocusAttributes, false)
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ALL
            setMediaItem(MediaItem.fromUri(Uri.fromFile(videoFile)))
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

    DisposableEffect(lifecycleOwner, exoPlayer, shouldPlay) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    exoPlayer.playWhenReady = shouldPlay
                    if (shouldPlay) exoPlayer.play()
                }
                Lifecycle.Event.ON_STOP -> {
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
                textureViewRef = tv
                exoPlayer.setVideoTextureView(tv)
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
                Lifecycle.Event.ON_START -> if (shouldAnimate) anim?.start()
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
     * Full-screen organic ambient RGB edge glow shader (API 33+).
     * Produces irregular diffused light lobes around all four edges & corners with smooth
     * exponential decay and continuous 4-color Google harmonic blending — never rigid stripes.
     */
    const val AMBIENT_EDGE_HALO_AGSL = """
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uReach;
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

        half4 main(float2 fragCoord) {
            float2 halfSize = max(uSize * 0.5, float2(1.0));
            float2 p = fragCoord - halfSize;
            float r = clamp(uRadius, 4.0, min(halfSize.x, halfSize.y) * 0.45);
            float dist = sdRoundBox(p, halfSize, r);
            // Inside distance from screen edge (>= 0)
            float edgeDepth = max(-dist, 0.0);

            // Angular coordinate for organic flowing lobes & continuous color mixing
            float ang = atan(p.y / max(halfSize.y, 1.0), p.x / max(halfSize.x, 1.0));

            // Multi-harmonic organic wave modulation so light pools irregularly along sides & corners
            float lobeA = 0.5 + 0.5 * sin(ang * 2.0 + uPhase * 1.0);
            float lobeB = 0.5 + 0.5 * sin(ang * 3.0 - uPhase * 1.0 + 1.15);
            float lobeC = 0.5 + 0.5 * cos(ang * 5.0 + uPhase * 1.0 - 0.7);
            float organicReach = uReach * (0.48 + 0.44 * lobeA + 0.28 * lobeB + 0.16 * lobeC);

            // Smooth exponential falloff fading naturally toward interior — zero hard border line
            float normDepth = edgeDepth / max(organicReach, 1.0);
            float ambientField = exp(-normDepth * 2.55);
            float innerBloom = exp(-normDepth * 5.2) * (0.45 + 0.55 * lobeB);

            // Seamless 4-tone harmonic blend (Google blue, red, yellow, green) flowing around perimeter
            float s0 = 0.5 + 0.5 * cos(ang - uPhase);
            float s1 = 0.5 + 0.5 * cos(ang - uPhase - 1.5707963);
            float s2 = 0.5 + 0.5 * cos(ang - uPhase - 3.1415926);
            float s3 = 0.5 + 0.5 * cos(ang - uPhase - 4.7123890);

            float w0 = pow(max(s0, 0.0), 1.7);
            float w1 = pow(max(s1, 0.0), 1.7);
            float w2 = pow(max(s2, 0.0), 1.7);
            float w3 = pow(max(s3, 0.0), 1.7);
            float wSum = max(w0 + w1 + w2 + w3, 0.001);
            float3 col = (uC0 * w0 + uC1 * w1 + uC2 * w2 + uC3 * w3) / wSum;

            // Gentle highlight crest near the outermost millimeter without forming a rigid stroke
            float softAlpha = (ambientField * 0.24 + innerBloom * 0.22) * uIntensity;
            softAlpha = clamp(softAlpha, 0.0, 0.48);

            // Slight luminous core shift toward white at peak intensity
            float3 finalCol = mix(col, float3(1.0), innerBloom * 0.24);
            return half4(half3(clamp(finalCol * softAlpha, float3(0.0), float3(1.0))), half(softAlpha));
        }
    """

    /**
     * Integrated per-card optical glow shader (API 33+).
     * Renders diffused light strictly inside each card's real rounded silhouette with zero rectangular frame.
     */
    const val CARD_OPTICAL_GLOW_AGSL = """
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uFalloff;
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

        half4 main(float2 fragCoord) {
            float2 halfSize = max(uSize * 0.5, float2(1.0));
            float2 p = fragCoord - halfSize;
            float r = clamp(uRadius, 1.0, min(halfSize.x, halfSize.y));
            float dist = sdRoundBox(p, halfSize, r);
            float depth = max(-dist, 0.0);

            float ang = atan(p.y / max(halfSize.y, 1.0), p.x / max(halfSize.x, 1.0));
            float lobe = 0.52 + 0.48 * sin(ang * 2.0 - uPhase);
            float gleam = pow(max(0.5 + 0.5 * cos(ang - uPhase), 0.0), 2.5);
            float gleam2 = pow(max(0.5 + 0.5 * cos(ang - uPhase + 2.55), 0.0), 2.9);

            // Rich organic inward optical diffusion + velvety mid-rim glow (never a harsh rectangular LED stripe)
            float diffuseIn = exp(-depth / max(uFalloff * (0.82 + 0.52 * lobe), 10.0));
            float midAura = exp(-depth / max(uFalloff * 0.28, 5.5));
            float edgeSheen = exp(-depth * 0.24);

            float s0 = pow(max(0.5 + 0.5 * cos(ang - uPhase), 0.0), 1.65);
            float s1 = pow(max(0.5 + 0.5 * cos(ang - uPhase - 1.5707963), 0.0), 1.65);
            float s2 = pow(max(0.5 + 0.5 * cos(ang - uPhase - 3.1415926), 0.0), 1.65);
            float s3 = pow(max(0.5 + 0.5 * cos(ang - uPhase - 4.7123890), 0.0), 1.65);
            float wSum = max(s0 + s1 + s2 + s3, 0.001);
            float3 col = (uC0 * s0 + uC1 * s1 + uC2 * s2 + uC3 * s3) / wSum;

            float alpha = (diffuseIn * 0.40 * (0.76 + 0.48 * lobe) + midAura * (0.34 + 0.28 * gleam) + edgeSheen * 0.16 * gleam2) * uIntensity;
            alpha = clamp(alpha, 0.0, 0.78);
            float3 outRgb = mix(col, float3(1.0), edgeSheen * gleam * 0.20);
            return half4(half3(clamp(outRgb * alpha, float3(0.0), float3(1.0))), half(alpha));
        }
    """

    /**
     * Polished reflective Liquid Glass 3.0 refraction shader (API 33+).
     * Combines curved meniscus lens distortion of real blurred content behind the glass,
     * subtle chromatic prism dispersion along the rounded bezel, true physical Fresnel edge
     * sheen, and a curved internal specular reflection band.
     */
    private const val REFRACTION_AGSL = """
        uniform shader content;
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uStrength;
        uniform float uSpecularShift;

        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = max(uSize * 0.5, float2(1.0));
            float2 p = fragCoord - halfSize;
            float r = clamp(uRadius, 1.0, min(halfSize.x, halfSize.y));
            float dist = sdRoundBox(p, halfSize, r);
            float rimWidth = clamp(r * 1.35, 16.0, 56.0);
            float edgeFactor = smoothstep(-rimWidth, 0.0, dist);
            float lensCurve = edgeFactor * edgeFactor;

            // Analytic gradient direction of rounded box for physically accurate curved edge refraction
            float eps = 1.5;
            float dx = sdRoundBox(p + float2(eps, 0.0), halfSize, r) - sdRoundBox(p - float2(eps, 0.0), halfSize, r);
            float dy = sdRoundBox(p + float2(0.0, eps), halfSize, r) - sdRoundBox(p - float2(0.0, eps), halfSize, r);
            float2 grad = float2(dx, dy);
            float gLen = length(grad);
            float2 normal = gLen > 0.001 ? (grad / gLen) : float2(0.0);

            // Real curved-lens distortion + chromatic RGB prism dispersion strictly at the meniscus
            float2 baseOffset = normal * (lensCurve * uStrength);
            float2 chromaShift = normal * (lensCurve * clamp(uStrength * 0.24, 0.6, 2.8));

            float2 posR = clamp(fragCoord - baseOffset - chromaShift, float2(0.0), uSize);
            float2 posG = clamp(fragCoord - baseOffset, float2(0.0), uSize);
            float2 posB = clamp(fragCoord - baseOffset + chromaShift, float2(0.0), uSize);

            half4 cR = content.eval(posR);
            half4 cG = content.eval(posG);
            half4 cB = content.eval(posB);

            // Physical Fresnel reflection factor: clear optically flat center, glossy reflective rim
            float fresnel = pow(max(edgeFactor, 0.0), 2.6) * 0.14;

            // Curved polished mirror specular sweep crossing the glass surface diagonally
            float2 uv = fragCoord / max(uSize, float2(1.0));
            float diag = (uv.x * 0.65 + uv.y * 0.55) - uSpecularShift;
            float specBand = exp(-diag * diag * 18.0) * (0.045 + 0.065 * edgeFactor);

            // Subtle upper meniscus caustic catching overhead light
            float topMeniscus = exp(-max(uv.y, 0.0) * 6.5) * 0.075 * (0.4 + 0.6 * edgeFactor);

            half3 rgb = half3(cR.r, cG.g, cB.b);
            rgb += half3(half(fresnel + specBand + topMeniscus));
            // Gentle cool optical glass tint along the deepest curved rim
            rgb += half3(half(0.0), half(edgeFactor * 0.022), half(edgeFactor * 0.048));
            return half4(clamp(rgb, half3(half(0.0)), half3(half(1.0))), cG.a);
        }
    """

    fun buildComposeRenderEffect(
        blurPx: Float,
        widthPx: Float,
        heightPx: Float,
        radiusPx: Float,
        enableRefraction: Boolean,
        specularShift: Float = 0.42f
    ): androidx.compose.ui.graphics.RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || blurPx < 0.75f) return null
        return runCatching {
            val blurEffect = AndroidRenderEffect.createBlurEffect(
                blurPx,
                blurPx,
                AndroidShader.TileMode.MIRROR
            )
            if (enableRefraction &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                widthPx > 4f && heightPx > 4f
            ) {
                val shader = RuntimeShader(REFRACTION_AGSL).apply {
                    setFloatUniform("uSize", widthPx, heightPx)
                    setFloatUniform("uRadius", radiusPx.coerceAtLeast(1f))
                    setFloatUniform("uStrength", (radiusPx * 0.22f).coerceIn(3.0f, 13.0f))
                    setFloatUniform("uSpecularShift", specularShift)
                }
                val refractEffect = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
                AndroidRenderEffect.createChainEffect(refractEffect, blurEffect).asComposeRenderEffect()
            } else {
                blurEffect.asComposeRenderEffect()
            }
        }.getOrNull()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    strong: Boolean = false,
    tier: LumaGlassTier = LumaGlassTier.CARD,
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
    val blurDp = remember(tier, effects.effectiveBlurLevel, strong) {
        val base = if (strong && tier == LumaGlassTier.CARD) tier.baseBlurDp + 6f else tier.baseBlurDp
        (base * effects.effectiveBlurLevel).coerceAtLeast(0f)
    }
    val canRealBlur = enableBackdropBlur &&
        backdropLayer != null &&
        !isOff && !isLight &&
        blurDp >= 1f &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val bounceAccent = ambientTintColor ?: palette.accentSecondary

    val bgBrush = remember(palette, strong, tier, glassMode, canRealBlur, bounceAccent) {
        if (isOff) {
            val solid = if (palette.isDark) {
                palette.backgroundMid.copy(alpha = (0.78f + palette.cardOpacity * 0.16f).coerceIn(0.76f, 0.96f))
            } else {
                Color.White.copy(alpha = (0.86f + palette.cardOpacity * 0.10f).coerceIn(0.84f, 0.97f))
            }
            Brush.verticalGradient(colors = listOf(solid, solid))
        } else {
            // Optical Liquid Glass 2.0: clearer luminous center, richer frosted rim depth
            val glassTranslucencyFactor = if (canRealBlur) {
                if (isFull) 0.50f else 0.66f
            } else {
                if (isLight) 0.82f else 0.94f
            }
            val topAlphaBoost = if (strong) 0.09f else tier.frostAlphaBoost * 0.85f
            val baseAlpha = (palette.glassSurface.alpha * glassTranslucencyFactor + topAlphaBoost)
                .coerceIn(if (palette.isDark) 0.10f else 0.28f, if (palette.isDark) 0.78f else 0.88f)
            val midAlpha = (baseAlpha * 0.78f)
                .coerceIn(if (palette.isDark) 0.07f else 0.22f, if (palette.isDark) 0.68f else 0.82f)
            val bottomAlpha = (palette.glassSurface.alpha * (glassTranslucencyFactor * 0.88f))
                .coerceIn(if (palette.isDark) 0.09f else 0.24f, if (palette.isDark) 0.74f else 0.86f)
            val topTint = lerp(
                if (strong) palette.glassSurfaceStrong else palette.glassSurface,
                Color.White,
                if (isFull) 0.06f else 0.03f
            ).copy(alpha = baseAlpha)
            val midTint = palette.glassSurface.copy(alpha = midAlpha)
            val bottomTint = lerp(palette.glassSurface, bounceAccent, if (isFull) 0.12f else 0.06f)
                .copy(alpha = bottomAlpha)
            Brush.verticalGradient(colors = listOf(topTint, midTint, bottomTint))
        }
    }

    val specularBrush = remember(palette, effects.effectiveLighting, glassMode, bounceAccent) {
        if (!isOff && effects.effectiveLighting) {
            val topWhiteAlpha = when {
                isFull && palette.isDark -> 0.24f
                isFull && !palette.isDark -> 0.54f
                palette.isDark -> 0.13f
                else -> 0.34f
            }
            val bottomBounceAlpha = when {
                isFull && palette.isDark -> 0.11f
                isFull && !palette.isDark -> 0.20f
                else -> 0.045f
            }
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = topWhiteAlpha),
                    Color.White.copy(alpha = topWhiteAlpha * 0.26f),
                    Color.Transparent,
                    Color.Transparent,
                    bounceAccent.copy(alpha = bottomBounceAlpha)
                )
            )
        } else {
            null
        }
    }

    // Chromatic optical rim: crisp specular top-left, transparent center, cool prism bottom-right
    val borderStroke = remember(palette, effects.effectiveLighting, borderColors, glassMode, bounceAccent) {
        if (borderColors != null && borderColors.size >= 2) {
            BorderStroke(
                width = if (isFull) 1.45.dp else 1.25.dp,
                brush = Brush.linearGradient(colors = borderColors)
            )
        } else if (isOff) {
            BorderStroke(
                width = 0.75.dp,
                color = palette.glassSubtleBorder.copy(alpha = 0.55f)
            )
        } else {
            val topRimAlpha = if (effects.effectiveLighting) {
                if (isFull) (if (palette.isDark) 0.56f else 0.85f) else (if (palette.isDark) 0.38f else 0.70f)
            } else 0.24f
            val cyanHint = Color(0xFF7CE8FF).copy(alpha = if (isFull && palette.isDark) 0.32f else 0.18f)
            val midFadeAlpha = if (palette.isDark) 0.08f else 0.15f
            val bottomRimAlpha = if (effects.effectiveLighting) {
                if (isFull) (if (palette.isDark) 0.34f else 0.44f) else (if (palette.isDark) 0.20f else 0.30f)
            } else 0.09f
            BorderStroke(
                width = if (isFull) 1.15.dp else 0.9.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = topRimAlpha),
                        cyanHint,
                        palette.glassSubtleBorder.copy(alpha = midFadeAlpha),
                        bounceAccent.copy(alpha = bottomRimAlpha),
                        Color(0xFFA97BFF).copy(alpha = bottomRimAlpha * 0.85f)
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
    val glassRenderEffect = remember(canRealBlur, blurPx, boxWidthPx, boxHeightPx, radiusPx, isFull) {
        if (!canRealBlur) {
            null
        } else {
            LiquidGlassShaderSupport.buildComposeRenderEffect(
                blurPx = blurPx,
                widthPx = boxWidthPx,
                heightPx = boxHeightPx,
                radiusPx = radiusPx,
                enableRefraction = isFull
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
                        if (rootPosX != p.x) rootPosX = p.x
                        if (rootPosY != p.y) rootPosY = p.y
                        val w = coords.size.width.toFloat()
                        val h = coords.size.height.toFloat()
                        if (boxWidthPx != w) boxWidthPx = w
                        if (boxHeightPx != h) boxHeightPx = h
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
                                clip = false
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

        // Layer 1 & 2 (Middle): Polished reflective surface veil + curved diagonal mirror sheen + soft ambient edge light
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(brush = bgBrush)
                    if (specularBrush != null) {
                        drawRect(brush = specularBrush)
                    }
                    // Reflective diagonal mirror highlight curving softly across polished glass (non-rectangular)
                    if (!isOff && effects.effectiveLighting) {
                        val sheenR = maxOf(size.width, size.height) * 0.85f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = if (isFull) (if (palette.isDark) 0.14f else 0.34f) else 0.08f),
                                    0.45f to Color.White.copy(alpha = if (isFull) (if (palette.isDark) 0.045f else 0.12f) else 0.02f),
                                    1.0f to Color.Transparent
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.08f),
                                radius = sheenR
                            ),
                            center = Offset(size.width * 0.22f, size.height * 0.08f),
                            radius = sheenR
                        )
                        // Subtle reflected chromatic counter-pool from lower-right edge
                        val counterR = maxOf(size.width, size.height) * 0.65f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to bounceAccent.copy(alpha = if (isFull) (if (palette.isDark) 0.12f else 0.16f) else 0.05f),
                                    0.55f to bounceAccent.copy(alpha = 0.03f),
                                    1.0f to Color.Transparent
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.96f),
                                radius = counterR
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.96f),
                            radius = counterR
                        )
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
                                center = Offset(size.width * 0.5f, size.height * 0.35f),
                                radius = maxOf(size.width, size.height) * 0.72f
                            )
                        )
                    }
                }
                .border(borderStroke, shape)
        )

        // Layer 3 (Top): Crisp foreground content
        content()
    }
}

@Composable
fun LumaLogoMark(size: Dp = 32.dp) {
    val palette = LocalLumaPalette.current
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val ringRadius = w * 0.44f

        // Outer Liquid Glass spectral RGB halo ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF64E7FF),
                    Color(0xFF4F8CFF),
                    Color(0xFFA66BFF),
                    Color(0xFFFF6EC7),
                    Color(0xFF64E7FF)
                ),
                center = center
            ),
            radius = ringRadius,
            center = center,
            style = Stroke(width = (w * 0.065f).coerceAtLeast(1.8f))
        )

        // Subtle inner frosted disc
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.45f),
                    palette.accentSecondary.copy(alpha = 0.12f),
                    Color.Transparent
                )
            ),
            radius = w * 0.38f,
            center = center
        )

        // Acoustic side arcs
        val arcStroke = (w * 0.052f).coerceAtLeast(1.4f)
        drawArc(
            color = Color(0xFF7BE8FF).copy(alpha = 0.90f),
            startAngle = 148f,
            sweepAngle = 64f,
            useCenter = false,
            topLeft = Offset(w * 0.17f, h * 0.23f),
            size = Size(w * 0.22f, h * 0.54f),
            style = Stroke(width = arcStroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFC084FC).copy(alpha = 0.90f),
            startAngle = -32f,
            sweepAngle = 64f,
            useCenter = false,
            topLeft = Offset(w * 0.61f, h * 0.23f),
            size = Size(w * 0.22f, h * 0.54f),
            style = Stroke(width = arcStroke, cap = StrokeCap.Round)
        )

        // Luminous Liquid Glass play prism
        val prismPath = Path().apply {
            moveTo(w * 0.36f, h * 0.27f)
            lineTo(w * 0.72f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.73f)
            close()
        }
        drawPath(
            path = prismPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF8DF1FF), palette.accentPrimary, Color(0xFFB26EFF))
            )
        )
        val facetPath = Path().apply {
            moveTo(w * 0.37f, h * 0.29f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.37f, h * 0.51f)
            close()
        }
        drawPath(
            path = facetPath,
            color = Color.White.copy(alpha = 0.28f)
        )
        drawPath(
            path = prismPath,
            color = Color.White.copy(alpha = 0.84f),
            style = Stroke(width = (w * 0.042f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )
    }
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
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .lumaRgbGlowBorder(
                enabled = true,
                cornerRadius = 24.dp,
                borderWidth = 2.dp,
                glowSpread = 14.dp,
                dynamicPalette = dynamicPalette,
                animate = playbackState.isPlaying,
                alphaMultiplier = if (playbackState.isPlaying) 1.08f else 0.68f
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
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.DOCK,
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
                        .padding(horizontal = 13.dp, vertical = 11.dp),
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
                                modifier = Modifier.size(48.dp),
                                cornerRadius = 13.dp,
                                targetSizeDp = 48.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title.ifBlank { "Sin título" },
                                    color = palette.textPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (playbackState.videoMinimizedToAudio) {
                                        "${playbackState.currentSubtitle} · Audio en segundo plano"
                                    } else {
                                        playbackState.currentSubtitle.ifBlank { "Aureo Player" }
                                    },
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (playbackState.isPlaying) {
                        MiniEqualizerIndicator(
                            isPlaying = true,
                            accentColor = dynamicPalette?.takeIf { it.hasArtwork }?.secondary ?: palette.accentSecondary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        (dynamicPalette?.takeIf { it.hasArtwork }?.secondary ?: Color(0xFF66ECFF)).copy(alpha = 0.34f),
                                        (dynamicPalette?.takeIf { it.hasArtwork }?.primary ?: Color(0xFF4B89FF)).copy(alpha = 0.28f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = if (playbackState.isPlaying) 0.55f else 0.30f),
                                shape = RoundedCornerShape(20.dp)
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
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        onClick = {
                            haptics.tick()
                            onNext()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Siguiente",
                            tint = palette.textSecondary
                        )
                    }
                }

                MiniPlayerProgressTrack(
                    progressFlow = progressFlow,
                    fallbackDurationMs = playbackState.durationMs,
                    accentStart = dynamicPalette?.takeIf { it.hasArtwork }?.secondary ?: Color(0xFF66ECFF),
                    accentEnd = dynamicPalette?.takeIf { it.hasArtwork }?.primary ?: palette.accentPrimary
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerProgressTrack(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    accentStart: Color = Color(0xFF66ECFF),
    accentEnd: Color = Color(0xFF8C6BFF)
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
        Brush.horizontalGradient(listOf(accentStart, accentEnd, Color(0xFFE0F8FF)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 8.dp)
            .height(5.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.28f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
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
    MUSIC("music", "Música", Icons.Rounded.LibraryMusic),
    VIDEOS("videos", "Vídeos", Icons.Rounded.VideoLibrary),
    PLAYLISTS("playlists", "Playlists", Icons.Rounded.QueueMusic),
    SETTINGS("settings", "Ajustes", Icons.Rounded.Settings)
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
    val tabs = BottomNavTab.entries
    val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        cornerRadius = 28.dp,
        strong = true,
        tier = LumaGlassTier.DOCK,
        useContentBackdrop = true
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val indicatorOffsetState = animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = if (effects.effectiveAnimations) {
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                } else tween(1),
                label = "nav_indicator_offset"
            )
            val pillShape = remember { RoundedCornerShape(20.dp) }
            val pillBrush = remember(palette.accentSecondary, palette.accentPrimary) {
                Brush.verticalGradient(
                    colors = listOf(
                        palette.accentSecondary.copy(alpha = 0.28f),
                        palette.accentPrimary.copy(alpha = 0.18f)
                    )
                )
            }

            // Sliding Liquid Glass selection pill (layout-deferred offset)
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorOffsetState.value.roundToPx(), 0) }
                    .width(tabWidth)
                    .height(50.dp)
                    .padding(horizontal = 2.dp)
                    .clip(pillShape)
                    .background(pillBrush)
                    .border(
                        width = 1.dp,
                        color = palette.glassHighlightBorder.copy(alpha = 0.45f),
                        shape = pillShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val selected = idx == selectedIndex
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && effects.effectiveAnimations) 1.14f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_icon_scale_$idx"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(20.dp))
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
                            tint = if (selected) palette.accentSecondary else palette.textMuted,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (selected) palette.textPrimary else palette.textMuted,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniEqualizerIndicator(
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val effects = LocalLumaEffects.current
    val transition = rememberInfiniteTransition(label = "mini_eq")
    val bar0 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq0"
    )
    val bar1 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(510, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(370, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(460, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    Canvas(modifier = modifier.size(width = 18.dp, height = 16.dp)) {
        val bars = if (isPlaying && effects.effectiveAnimations) {
            floatArrayOf(bar0, bar1, bar2, bar3)
        } else if (isPlaying) {
            floatArrayOf(0.55f, 0.95f, 0.7f, 0.45f)
        } else {
            floatArrayOf(0.30f, 0.50f, 0.38f, 0.28f)
        }
        val count = bars.size
        val barW = (size.width / count) * 0.58f
        val gap = (size.width / count) * 0.42f
        for (i in 0 until count) {
            val h = (size.height * bars[i]).coerceAtLeast(3f)
            val x = i * (barW + gap) + gap / 2f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(x, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
fun AudioVisualizerCanvas(
    frame: AudioVisualizerFrame,
    mode: VisualizerMode,
    isPlaying: Boolean,
    dynamicColors: List<Color>? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val wavePath = remember { Path() }
    val waveGlowPath = remember { Path() }

    val colorA = dynamicColors?.getOrNull(0) ?: palette.accentSecondary
    val colorB = dynamicColors?.getOrNull(1) ?: palette.accentPrimary
    val colorC = dynamicColors?.getOrNull(2) ?: Color(0xFF9C6BFF)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bands = frame.spectrumBands
        val wave = frame.waveformSamples

        when (mode) {
            VisualizerMode.SPECTRUM -> {
                val count = bands.size
                val barW = (w / count) * 0.58f
                val gap = (w / count) * 0.42f
                val centerY = h * 0.52f
                for (i in 0 until count) {
                    val amp = if (isPlaying) bands[i].coerceAtLeast(0.05f) else 0.04f
                    val barH = amp * h * 0.84f
                    val x = i * (barW + gap) + gap / 2f
                    val frac = i.toFloat() / count
                    val color = if (frac < 0.5f) {
                        lerpColor(colorA, colorB, frac * 2f)
                    } else {
                        lerpColor(colorB, colorC, (frac - 0.5f) * 2f)
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, centerY - barH / 2f),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            VisualizerMode.BARS -> {
                val count = 24
                val barW = (w / count) * 0.65f
                val gap = (w / count) * 0.35f
                for (i in 0 until count) {
                    val srcIdx = (i * bands.size / count).coerceIn(0, bands.lastIndex)
                    val amp = if (isPlaying) bands[srcIdx].coerceAtLeast(0.05f) else 0.04f
                    val barH = amp * h * 0.9f
                    val x = i * (barW + gap) + gap / 2f
                    val topY = h - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(colorA, colorB)
                        ),
                        topLeft = Offset(x, topY),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                    if (isPlaying && amp > 0.12f) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.72f),
                            topLeft = Offset(x, (topY - 5f).coerceAtLeast(0f)),
                            size = Size(barW, 2.5f),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                    }
                }
            }

            VisualizerMode.WAVEFORM -> {
                wavePath.reset()
                val midY = h / 2f
                val step = w / (wave.size - 1).coerceAtLeast(1)
                for (i in wave.indices) {
                    val sample = if (isPlaying) wave[i] else 0f
                    val x = i * step
                    val y = midY + sample * (h * 0.42f)
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        listOf(colorA, colorB, colorC)
                    ),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            VisualizerMode.CIRCULAR -> {
                val cx = w / 2f
                val cy = h / 2f
                val baseRadius = minOf(w, h) * 0.28f
                val pulse = if (isPlaying) (frame.bassEnergy * 5f + frame.energy * 3f) else 0f
                drawCircle(
                    color = colorA.copy(alpha = 0.45f),
                    radius = baseRadius + pulse,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.2f)
                )
                val count = bands.size
                for (i in 0 until count) {
                    val angle = (2.0 * PI * i / count) - PI / 2.0
                    val amp = if (isPlaying) bands[i].coerceAtLeast(0.05f) else 0.04f
                    val len = amp * minOf(w, h) * 0.22f
                    val startX = cx + ((baseRadius + pulse) * cos(angle)).toFloat()
                    val startY = cy + ((baseRadius + pulse) * sin(angle)).toFloat()
                    val endX = cx + ((baseRadius + pulse + len) * cos(angle)).toFloat()
                    val endY = cy + ((baseRadius + pulse + len) * sin(angle)).toFloat()
                    drawLine(
                        color = lerpColor(colorA, colorC, i.toFloat() / count),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            VisualizerMode.ANIMATED_WAVES -> {
                val midY = h * 0.54f
                val points = 40
                val stepX = w / (points - 1).coerceAtLeast(1)
                val layers = listOf(
                    Triple(0, colorA.copy(alpha = 0.92f), 4.5f),
                    Triple(10, colorB.copy(alpha = 0.72f), 3.2f),
                    Triple(20, colorC.copy(alpha = 0.58f), 2.4f)
                )
                layers.forEach { (bandOffset, strokeColor, strokeW) ->
                    waveGlowPath.reset()
                    for (i in 0 until points) {
                        val t = i.toFloat() / (points - 1)
                        val bandIdx = ((i * (bands.size - 1) / points) + bandOffset) % bands.size
                        val bandAmp = if (isPlaying) bands[bandIdx] else 0.02f
                        val waveSample = if (isPlaying) wave[(i * wave.size / points).coerceIn(0, wave.lastIndex)] else 0f
                        val envelope = sin(t * PI).toFloat()
                        val displacement = (bandAmp * 0.72f + waveSample * 0.35f) * h * 0.44f * envelope
                        val y = midY + sin(t * PI * (3 + bandOffset * 0.1f)).toFloat() * displacement
                        val x = i * stepX
                        if (i == 0) waveGlowPath.moveTo(x, y) else waveGlowPath.lineTo(x, y)
                    }
                    drawPath(
                        path = waveGlowPath,
                        color = strokeColor,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }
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
