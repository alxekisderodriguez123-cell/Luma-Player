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
import coil.request.videoFrameMillis
import coil.size.Scale
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.PresetBackgrounds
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
    DOCK(baseBlurDp = 32f, frostAlphaBoost = 0.06f, shadowDp = 16f),
    MODAL(baseBlurDp = 36f, frostAlphaBoost = 0.10f, shadowDp = 22f)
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
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> {
                    exoPlayer.playWhenReady = shouldPlay
                    if (shouldPlay) exoPlayer.play()
                }
                Lifecycle.Event.ON_PAUSE,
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
            float core = smoothstep(uLineWidth * 0.92, uLineWidth * 0.12, lineDist);
            float tightHalo = exp(-lineDist / max(uHaloWidth * 0.42, 1.8)) * 0.34;
            float hardCut = smoothstep(max(uHaloWidth * 1.45, uLineWidth * 4.2), max(uHaloWidth * 0.35, uLineWidth * 1.6), lineDist);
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
                            accentColor = Color(0xFF67D8BC),
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }

                    val ringBrush = remember(playbackState.isPlaying, palette.isDark) {
                        if (playbackState.isPlaying) {
                            Brush.sweepGradient(
                                listOf(
                                    Color(0xFF67D8BC).copy(alpha = 0.82f),
                                    Color(0xFFEBD2A0).copy(alpha = 0.78f),
                                    Color(0xFFFFFFFF).copy(alpha = 0.55f),
                                    Color(0xFF67D8BC).copy(alpha = 0.82f)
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
                    accentStart = dynamicPalette?.takeIf { it.hasArtwork }?.secondary ?: Color(0xFF67D8BC),
                    accentEnd = dynamicPalette?.takeIf { it.hasArtwork }?.primary ?: Color(0xFFEBD2A0)
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerProgressTrack(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    accentStart: Color = Color(0xFF67D8BC),
    accentEnd: Color = Color(0xFFEBD2A0)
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
    val density = LocalDensity.current
    val tabs = BottomNavTab.entries
    val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val activeTint = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    val inactiveTint = if (palette.isDark) Color(0xFF9FB4BA) else palette.textSecondary.copy(alpha = 0.85f)

    val glassMode = effects.effectiveGlassMode
    val isOff = glassMode == LiquidGlassMode.OFF
    val isLight = glassMode == LiquidGlassMode.LIGHT
    val isFull = glassMode == LiquidGlassMode.FULL
    val contentLayer = if (!isOff && !isLight) {
        LocalLumaContentLayer.current ?: LocalLumaBackdropLayer.current
    } else null
    val blurDp = remember(effects.effectiveBlurLevel) {
        (LumaGlassTier.DOCK.baseBlurDp * effects.effectiveBlurLevel).coerceAtLeast(0f)
    }
    val canRealBlur = contentLayer != null &&
        !isOff && !isLight &&
        blurDp >= 1f &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    var rootPosX by remember { mutableFloatStateOf(0f) }
    var rootPosY by remember { mutableFloatStateOf(0f) }
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var barHeightPx by remember { mutableFloatStateOf(0f) }
    val blurPx = with(density) { blurDp.dp.toPx() }

    val dockRenderEffect = remember(canRealBlur, blurPx, barWidthPx, barHeightPx, isFull) {
        if (!canRealBlur) null
        else LiquidGlassShaderSupport.buildComposeRenderEffect(
            blurPx = blurPx,
            widthPx = barWidthPx,
            heightPx = barHeightPx,
            radiusPx = 4f,
            enableRefraction = false
        )
    }

    val dockVeilBrush = remember(palette.isDark, glassMode, canRealBlur) {
        if (isOff) {
            val solid = if (palette.isDark) Color(0xFF0A1820) else Color(0xFFF3F8FA)
            Brush.verticalGradient(listOf(solid, solid))
        } else if (palette.isDark) {
            val topA = if (canRealBlur) (if (isFull) 0.56f else 0.66f) else 0.84f
            val botA = if (canRealBlur) (if (isFull) 0.70f else 0.78f) else 0.92f
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0D202A).copy(alpha = topA),
                    Color(0xFF07131B).copy(alpha = botA)
                )
            )
        } else {
            val topA = if (canRealBlur) (if (isFull) 0.64f else 0.74f) else 0.88f
            val botA = if (canRealBlur) (if (isFull) 0.76f else 0.84f) else 0.94f
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topA),
                    Color(0xFFEAF3F6).copy(alpha = botA)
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
                        if (rootPosX != p.x) rootPosX = p.x
                        if (rootPosY != p.y) rootPosY = p.y
                        val w = coords.size.width.toFloat()
                        val h = coords.size.height.toFloat()
                        if (barWidthPx != w) barWidthPx = w
                        if (barHeightPx != h) barHeightPx = h
                    }
                } else Modifier
            )
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        // Real hardware-blurred live scrolling content + wallpaper behind the dock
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

        // Translucent dark teal-slate frosted veil + crisp top specular hairline
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(dockVeilBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.72f),
                            Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.56f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == selectedIndex
                val iconScale by animateFloatAsState(
                    targetValue = if (selected && effects.effectiveAnimations) 1.07f else 1f,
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
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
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
                            .size(23.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = itemColor,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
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
