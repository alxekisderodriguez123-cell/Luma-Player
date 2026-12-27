package com.xanderai.lumaplayer.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette

enum class LiquidGlassSliderOrientation {
    VERTICAL,
    HORIZONTAL
}

/**
 * Reusable Aureo Liquid Glass capsule slider inspired by Android 15 / iOS Control Center
 * surfaces. Supports both VERTICAL (bottom-to-top fill) and HORIZONTAL (left-to-right fill)
 * orientations using a single shared touch, haptic, and animation implementation.
 */
@Composable
fun LiquidGlassSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    orientation: LiquidGlassSliderOrientation = LiquidGlassSliderOrientation.HORIZONTAL,
    label: String? = null,
    valueLabel: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    useRgbAccent: Boolean = false,
    verticalTrackHeight: Dp = 156.dp,
    horizontalTrackHeight: Dp = 32.dp
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val externalFraction = ((clampedValue - valueRange.start) / span).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(externalFraction) }
    var lastHapticEdge by remember { mutableStateOf(-1) }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var trackHeightPx by remember { mutableFloatStateOf(1f) }

    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValueRange by rememberUpdatedState(valueRange)
    val latestSpan by rememberUpdatedState(span)
    val latestEnabled by rememberUpdatedState(enabled)

    val displayedFraction = if (isDragging) dragFraction else externalFraction
    val animatedFraction by animateFloatAsState(
        targetValue = displayedFraction,
        animationSpec = if (isDragging || !effects.effectiveAnimations) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
        },
        label = "lg_slider_fraction"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isDragging && effects.effectiveAnimations) {
            if (orientation == LiquidGlassSliderOrientation.VERTICAL) 1.03f else 1.015f
        } else {
            1f
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "lg_slider_scale"
    )

    fun emitFraction(rawFraction: Float) {
        if (!latestEnabled) return
        val next = rawFraction.coerceIn(0f, 1f)
        dragFraction = next
        if ((next <= 0.005f && lastHapticEdge != 0) || (next >= 0.995f && lastHapticEdge != 1)) {
            haptics.tick()
            lastHapticEdge = if (next <= 0.005f) 0 else 1
        } else if (next in 0.05f..0.95f) {
            lastHapticEdge = -1
        }
        val mapped = latestValueRange.start + next * latestSpan
        latestOnValueChange(mapped.coerceIn(latestValueRange.start, latestValueRange.endInclusive))
    }

    val trackBaseBg = if (palette.isDark) {
        Color(0xFF101520).copy(alpha = if (enabled) 0.72f else 0.42f)
    } else {
        Color(0xFFDCE5F2).copy(alpha = if (enabled) 0.68f else 0.40f)
    }

    val outerBorderBrush = remember(palette.isDark, isDragging, enabled) {
        if (palette.isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDragging) 0.44f else 0.24f),
                    Color.White.copy(alpha = if (enabled) 0.08f else 0.04f),
                    AureoPalette.GoldLight.copy(alpha = if (isDragging) 0.28f else 0.10f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFF8CA3C4).copy(alpha = if (isDragging) 0.48f else 0.30f)
                )
            )
        }
    }

    val fillColors = remember(palette.isDark, useRgbAccent, palette.accentPrimary, enabled) {
        when {
            !enabled -> listOf(
                Color(0xFF5A6577).copy(alpha = 0.42f),
                Color(0xFF7A8699).copy(alpha = 0.48f)
            )
            useRgbAccent -> listOf(
                AureoPalette.GoogleBlue.copy(alpha = 0.90f),
                AureoPalette.Cyan.copy(alpha = 0.92f),
                AureoPalette.GoldRich.copy(alpha = 0.95f),
                AureoPalette.GoldLight
            )
            palette.isDark -> listOf(
                AureoPalette.Cyan.copy(alpha = 0.88f),
                lerp(AureoPalette.Cyan, AureoPalette.GoldRich, 0.52f).copy(alpha = 0.94f),
                AureoPalette.GoldLight
            )
            else -> listOf(
                palette.accentPrimary.copy(alpha = 0.88f),
                AureoPalette.GoldRich.copy(alpha = 0.92f),
                AureoPalette.GoldLight
            )
        }
    }

    val valueTint = when {
        !enabled -> palette.textMuted
        palette.isDark -> AureoPalette.GoldLight
        else -> palette.accentPrimary
    }

    val gestureModifier = Modifier
        .onSizeChanged { size ->
            trackWidthPx = size.width.toFloat().coerceAtLeast(1f)
            trackHeightPx = size.height.toFloat().coerceAtLeast(1f)
        }
        .pointerInput(orientation, enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures { offset ->
                val f = if (orientation == LiquidGlassSliderOrientation.VERTICAL) {
                    1f - (offset.y / trackHeightPx)
                } else {
                    offset.x / trackWidthPx
                }
                haptics.tick()
                emitFraction(f)
            }
        }
        .pointerInput(orientation, enabled) {
            if (!enabled) return@pointerInput
            detectDragGestures(
                onDragStart = { offset ->
                    isDragging = true
                    val f = if (orientation == LiquidGlassSliderOrientation.VERTICAL) {
                        1f - (offset.y / trackHeightPx)
                    } else {
                        offset.x / trackWidthPx
                    }
                    emitFraction(f)
                },
                onDragEnd = { isDragging = false },
                onDragCancel = { isDragging = false },
                onDrag = { change, _ ->
                    change.consume()
                    val f = if (orientation == LiquidGlassSliderOrientation.VERTICAL) {
                        1f - (change.position.y / trackHeightPx)
                    } else {
                        change.position.x / trackWidthPx
                    }
                    emitFraction(f)
                }
            )
        }

    if (orientation == LiquidGlassSliderOrientation.VERTICAL) {
        val capsuleShape = RoundedCornerShape(22.dp)
        Column(
            modifier = modifier.widthIn(min = 68.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Capsule surface (bottom -> top luminous fill)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 128.dp)
                    .height(verticalTrackHeight)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(capsuleShape)
                    .background(trackBaseBg)
                    .border(1.2.dp, outerBorderBrush, capsuleShape)
                    .then(gestureModifier)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val fillH = (h * animatedFraction).coerceIn(0f, h)
                    val topY = h - fillH

                    // Subtle vertical specular glass sheen along the left wall
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.34f),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = w * 0.42f
                        ),
                        size = size
                    )

                    if (fillH > 1.5f) {
                        val fillBrush = Brush.verticalGradient(
                            colors = fillColors.reversed(),
                            startY = 0f,
                            endY = h
                        )
                        drawRect(
                            brush = fillBrush,
                            topLeft = Offset(0f, topY),
                            size = Size(w, fillH)
                        )

                        // Soft specular glow band near the rising liquid level edge
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (enabled) 0.36f else 0.12f),
                                    Color.Transparent
                                ),
                                startY = topY,
                                endY = (topY + 18.dp.toPx()).coerceAtMost(h)
                            ),
                            topLeft = Offset(0f, topY),
                            size = Size(w, (18.dp.toPx()).coerceAtMost(fillH))
                        )

                        // Crisp pill handle integrated inside the rising edge
                        if (fillH >= 16.dp.toPx()) {
                            val handleW = (w * 0.40f).coerceIn(22.dp.toPx(), 42.dp.toPx())
                            val handleH = 3.5.dp.toPx()
                            drawRoundRect(
                                color = Color.White.copy(alpha = if (isDragging) 0.96f else 0.78f),
                                topLeft = Offset((w - handleW) / 2f, topY + 8.dp.toPx()),
                                size = Size(handleW, handleH),
                                cornerRadius = CornerRadius(handleH / 2f, handleH / 2f)
                            )
                        }
                    }
                }

                // Value readout near top inside capsule when space allows
                if (!valueLabel.isNullOrBlank()) {
                    val overFillTop = animatedFraction > 0.80f && enabled
                    Text(
                        text = valueLabel,
                        color = when {
                            overFillTop -> Color(0xFF0A0D12)
                            palette.isDark -> Color.White.copy(alpha = if (enabled) 0.92f else 0.56f)
                            else -> palette.textPrimary
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp, start = 4.dp, end = 4.dp)
                    )
                }

                // Integrated icon anchored at bottom inside capsule (iOS Control Center cue)
                if (icon != null) {
                    val overFillBottom = animatedFraction > 0.16f && enabled
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = when {
                            overFillBottom -> Color(0xFF0A0E16).copy(alpha = 0.86f)
                            palette.isDark -> Color.White.copy(alpha = if (enabled) 0.84f else 0.45f)
                            else -> palette.textSecondary
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .size(22.dp)
                    )
                }
            }

            if (!label.isNullOrBlank()) {
                Text(
                    text = label,
                    color = if (enabled) palette.textPrimary else palette.textMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        val capsuleShape = RoundedCornerShape(horizontalTrackHeight / 2f)
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (!label.isNullOrBlank() || !valueLabel.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = valueTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (!label.isNullOrBlank()) {
                            Text(
                                text = label,
                                color = if (enabled) palette.textPrimary else palette.textMuted,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!valueLabel.isNullOrBlank()) {
                        Text(
                            text = valueLabel,
                            color = valueTint,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            // Thick capsule horizontal Liquid Glass control (left -> right luminous fill)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(horizontalTrackHeight)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(capsuleShape)
                    .background(trackBaseBg)
                    .border(1.dp, outerBorderBrush, capsuleShape)
                    .then(gestureModifier)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val fillW = (w * animatedFraction).coerceIn(0f, w)

                    // Top subtle specular reflection across the glass bar
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.11f else 0.36f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = h * 0.50f
                        ),
                        size = size
                    )

                    if (fillW > 1.5f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = fillColors,
                                startX = 0f,
                                endX = w
                            ),
                            topLeft = Offset.Zero,
                            size = Size(fillW, h)
                        )

                        // Soft luminous specular highlight on top edge of fill
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (enabled) 0.30f else 0.10f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = h * 0.45f
                            ),
                            topLeft = Offset.Zero,
                            size = Size(fillW, h * 0.45f)
                        )

                        // Crisp vertical pill handle embedded inside leading fill edge
                        if (fillW >= 18.dp.toPx()) {
                            val handleW = 3.5.dp.toPx()
                            val handleH = (h * 0.52f).coerceIn(10.dp.toPx(), 18.dp.toPx())
                            drawRoundRect(
                                color = Color.White.copy(alpha = if (isDragging) 0.96f else 0.80f),
                                topLeft = Offset(fillW - 9.dp.toPx(), (h - handleH) / 2f),
                                size = Size(handleW, handleH),
                                cornerRadius = CornerRadius(handleW / 2f, handleW / 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}
