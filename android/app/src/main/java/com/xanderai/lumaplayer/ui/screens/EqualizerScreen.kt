package com.xanderai.lumaplayer.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.model.EqualizerState
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.playback.AudioVisualizerFrame
import com.xanderai.lumaplayer.playback.EqualizerPresets
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.RotaryKnobControl
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    state: EqualizerState,
    replayGainEnabled: Boolean = false,
    replayGainDb: Float? = null,
    onToggleReplayGain: ((Boolean) -> Unit)? = null,
    visualizerFrameFlow: StateFlow<AudioVisualizerFrame>? = null,
    isPlaying: Boolean = false,
    onBack: () -> Unit,
    onUpdateState: (EqualizerState) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val glassMode = effects.effectiveGlassMode
    var presetDropdownOpen by remember { mutableStateOf(false) }
    val activePresetInfo = EqualizerPresets.presetInfos[state.presetName]

    val cyanAccent = Color(0xFF66E7FF)
    val violetAccent = Color(0xFFA07BFF)

    // Real-time audio levels from AudioSpectrumSink (zero fake simulation)
    val liveFrame = if (visualizerFrameFlow != null) {
        visualizerFrameFlow.collectAsState().value
    } else {
        AudioVisualizerFrame()
    }
    val hasActiveSignal = isPlaying && visualizerFrameFlow != null && liveFrame.hasSignal

    val rawLeftLevel = if (hasActiveSignal) liveFrame.leftLevel.coerceIn(0f, 1f) else 0f
    val rawRightLevel = if (hasActiveSignal) liveFrame.rightLevel.coerceIn(0f, 1f) else 0f
    val rawLeftPeak = if (hasActiveSignal) liveFrame.leftPeak.coerceIn(0f, 1f) else 0f
    val rawRightPeak = if (hasActiveSignal) liveFrame.rightPeak.coerceIn(0f, 1f) else 0f

    val smoothLeft by animateFloatAsState(
        targetValue = rawLeftLevel,
        animationSpec = tween(durationMillis = if (!effects.effectiveAnimations) 1 else if (rawLeftLevel > 0.01f) 55 else 180),
        label = "eq_vu_left"
    )
    val smoothRight by animateFloatAsState(
        targetValue = rawRightLevel,
        animationSpec = tween(durationMillis = if (!effects.effectiveAnimations) 1 else if (rawRightLevel > 0.01f) 55 else 180),
        label = "eq_vu_right"
    )
    val smoothLeftPeak by animateFloatAsState(
        targetValue = rawLeftPeak,
        animationSpec = tween(durationMillis = if (!effects.effectiveAnimations) 1 else 140),
        label = "eq_vu_left_peak"
    )
    val smoothRightPeak by animateFloatAsState(
        targetValue = rawRightPeak,
        animationSpec = tween(durationMillis = if (!effects.effectiveAnimations) 1 else 140),
        label = "eq_vu_right_peak"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 124.dp)
    ) {
        // Header with Liquid Glass toggle enclosure
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(onBack) {
                    var totalDragY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDragY = 0f },
                        onDragCancel = { totalDragY = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            totalDragY += dragAmount
                            if (totalDragY > 110f) {
                                totalDragY = 0f
                                onBack()
                            }
                        }
                    )
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassCard(
                    cornerRadius = 14.dp,
                    tier = LumaGlassTier.ROW,
                    enableBackdropBlur = false,
                    onClick = {
                        haptics.tick()
                        onBack()
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Ecualizador",
                        color = palette.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            hasActiveSignal && liveFrame.hasStereoChannels -> "10 bandas · Estéreo L/R en vivo"
                            hasActiveSignal -> "10 bandas · Señal en vivo"
                            state.enabled -> "10 bandas · Activo"
                            else -> "Procesamiento en pausa"
                        },
                        color = if (state.enabled || hasActiveSignal) cyanAccent.copy(alpha = 0.85f) else palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LiquidGlassCard(
                cornerRadius = 20.dp,
                tier = LumaGlassTier.ROW,
                enableBackdropBlur = false,
                ambientTintColor = if (state.enabled) cyanAccent else null
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                ) {
                    Text(
                        text = if (state.enabled) "ON" else "OFF",
                        color = if (state.enabled) cyanAccent else palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = state.enabled,
                        onCheckedChange = {
                            haptics.impact()
                            onUpdateState(state.copy(enabled = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.accentPrimary.copy(alpha = 0.85f),
                            checkedBorderColor = cyanAccent.copy(alpha = 0.65f),
                            uncheckedThumbColor = palette.textMuted,
                            uncheckedTrackColor = palette.glassSubtleBorder.copy(alpha = 0.45f)
                        )
                    )
                }
            }
        }

        // Preset selector + Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    tier = LumaGlassTier.CARD,
                    ambientTintColor = cyanAccent,
                    onClick = {
                        haptics.tick()
                        presetDropdownOpen = true
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                cyanAccent.copy(alpha = 0.28f),
                                                violetAccent.copy(alpha = 0.28f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 0.8.dp,
                                        color = Color.White.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(11.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Equalizer,
                                    contentDescription = null,
                                    tint = cyanAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.presetName,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (activePresetInfo != null) {
                                    Text(
                                        text = activePresetInfo.bestFor,
                                        color = palette.textMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Seleccionar preajuste",
                            tint = palette.textSecondary
                        )
                    }
                }
                DropdownMenu(
                    expanded = presetDropdownOpen,
                    onDismissRequest = { presetDropdownOpen = false }
                ) {
                    EqualizerPresets.presets.forEach { (name, bands) ->
                        val info = EqualizerPresets.presetInfos[name]
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = name,
                                        fontWeight = if (name == state.presetName) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (info != null) {
                                        Text(
                                            text = info.description,
                                            fontSize = 11.sp,
                                            color = palette.textMuted
                                        )
                                    }
                                }
                            },
                            onClick = {
                                haptics.tick()
                                presetDropdownOpen = false
                                onUpdateState(state.copy(presetName = name, bandLevelsMb = bands))
                            }
                        )
                    }
                }
            }

            LiquidGlassCard(
                cornerRadius = 18.dp,
                tier = LumaGlassTier.CARD,
                ambientTintColor = violetAccent,
                onClick = {
                    haptics.impact()
                    onUpdateState(
                        state.copy(
                            presetName = "Normal",
                            bandLevelsMb = List(10) { 0 },
                            bassBoostStrength = 0,
                            virtualizerStrength = 0
                        )
                    )
                },
                modifier = Modifier.size(54.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Restablecer",
                        tint = palette.textPrimary
                    )
                }
            }
        }

        if (activePresetInfo != null) {
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 16.dp,
                tier = LumaGlassTier.ROW,
                enableBackdropBlur = false,
                ambientTintColor = palette.accentPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Perfil activo: ${activePresetInfo.name}",
                        color = cyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = activePresetInfo.description,
                        color = palette.textPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Ideal para: ${activePresetInfo.bestFor}",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Liquid Glass 2.0 Console: Left Segmented VU + 10-Band Faders + Right Segmented VU
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            cornerRadius = 26.dp,
            strong = true,
            tier = LumaGlassTier.DOCK,
            ambientTintColor = cyanAccent,
            borderColors = if (glassMode != LiquidGlassMode.OFF) {
                listOf(
                    Color.White.copy(alpha = if (palette.isDark) 0.52f else 0.78f),
                    cyanAccent.copy(alpha = if (state.enabled) 0.52f else 0.22f),
                    palette.glassSubtleBorder.copy(alpha = 0.16f),
                    violetAccent.copy(alpha = if (state.enabled) 0.48f else 0.20f)
                )
            } else null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 16.dp)
            ) {
                // Console top scale line
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (liveFrame.hasStereoChannels || !hasActiveSignal) "L · ESTÉREO" else "L · MONO",
                        color = cyanAccent.copy(alpha = if (hasActiveSignal || state.enabled) 0.85f else 0.4f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        text = "+15 dB  ·  0 dB  ·  -15 dB",
                        color = palette.textMuted,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (liveFrame.hasStereoChannels || !hasActiveSignal) "R · ESTÉREO" else "R · MONO",
                        color = violetAccent.copy(alpha = if (hasActiveSignal || state.enabled) 0.85f else 0.4f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Left Real-Time Stereo Segmented VU Meter with Peak Hold
                    VerticalSegmentedMeter(
                        level = smoothLeft,
                        peakLevel = smoothLeftPeak,
                        active = smoothLeft > 0.008f || smoothLeftPeak > 0.01f,
                        glassMode = glassMode,
                        label = "L",
                        accentLow = Color(0xFF34E4FF),
                        accentMid = Color(0xFF4F8CFF),
                        accentHigh = Color(0xFF9C6BFF),
                        modifier = Modifier.padding(top = 18.dp, end = 2.dp)
                    )

                    // 10-Band Optical Vertical Sliders
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        EqualizerPresets.bandFrequencies.forEachIndexed { idx, freqLabel ->
                            val mb = state.bandLevelsMb.getOrElse(idx) { 0 }
                            val norm = ((mb + 1500f) / 3000f).coerceIn(0f, 1f)
                            val bandFraction = idx.toFloat() / (EqualizerPresets.bandFrequencies.size - 1).coerceAtLeast(1)
                            val bandColor = lerp(cyanAccent, violetAccent, bandFraction)
                            VerticalBandFader(
                                label = freqLabel,
                                dbValue = mb / 100f,
                                normalizedValue = norm,
                                accentColor = bandColor,
                                enabled = state.enabled,
                                glassMode = glassMode,
                                onValueChange = { newNorm ->
                                    val newMb = ((newNorm * 3000f) - 1500f).toInt().coerceIn(-1500, 1500)
                                    val prevMb = state.bandLevelsMb.getOrElse(idx) { 0 }
                                    if (abs(newMb) < 60 && abs(prevMb) >= 60) {
                                        haptics.tick()
                                    }
                                    val updated = state.bandLevelsMb.toMutableList()
                                    updated[idx] = newMb
                                    onUpdateState(
                                        state.copy(
                                            presetName = "Personalizado",
                                            bandLevelsMb = updated
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Right Real-Time Stereo Segmented VU Meter with Peak Hold
                    VerticalSegmentedMeter(
                        level = smoothRight,
                        peakLevel = smoothRightPeak,
                        active = smoothRight > 0.008f || smoothRightPeak > 0.01f,
                        glassMode = glassMode,
                        label = "R",
                        accentLow = Color(0xFF4FD8FF),
                        accentMid = Color(0xFF7B70FF),
                        accentHigh = Color(0xFFFF6EC7),
                        modifier = Modifier.padding(top = 18.dp, start = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Rotary Knobs in a Liquid Glass 2.0 Surface
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            cornerRadius = 24.dp,
            tier = LumaGlassTier.CARD,
            ambientTintColor = violetAccent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RotaryKnobControl(
                    label = "Refuerzo de graves",
                    value = (state.bassBoostStrength / 1000f).coerceIn(0f, 1f),
                    onValueChange = { v ->
                        onUpdateState(state.copy(bassBoostStrength = (v * 1000).toInt()))
                    }
                )
                RotaryKnobControl(
                    label = "Efecto 3D",
                    value = (state.virtualizerStrength / 1000f).coerceIn(0f, 1f),
                    onValueChange = { v ->
                        onUpdateState(state.copy(virtualizerStrength = (v * 1000).toInt()))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Preset Selector Chips (Liquid Glass styling)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(EqualizerPresets.presets.keys.toList()) { presetName ->
                val selected = state.presetName == presetName
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        cyanAccent.copy(alpha = if (palette.isDark) 0.28f else 0.42f),
                                        violetAccent.copy(alpha = if (palette.isDark) 0.28f else 0.36f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.glassSurfaceStrong.copy(alpha = palette.glassSurface.alpha),
                                        palette.glassSurface.copy(alpha = (palette.glassSurface.alpha * 0.78f))
                                    )
                                )
                            }
                        )
                        .border(
                            width = if (selected) 1.25.dp else 0.85.dp,
                            brush = Brush.linearGradient(
                                colors = if (selected) {
                                    listOf(Color.White.copy(alpha = 0.75f), cyanAccent, violetAccent)
                                } else {
                                    listOf(
                                        Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.5f),
                                        palette.glassSubtleBorder.copy(alpha = 0.2f)
                                    )
                                }
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            haptics.tick()
                            val bands = EqualizerPresets.presets[presetName] ?: return@clickable
                            onUpdateState(state.copy(presetName = presetName, bandLevelsMb = bands))
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = presetName,
                        color = if (selected) Color.White else palette.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        if (onToggleReplayGain != null) {
            Spacer(modifier = Modifier.height(16.dp))
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 20.dp,
                tier = LumaGlassTier.CARD,
                enableBackdropBlur = false,
                ambientTintColor = if (replayGainEnabled) cyanAccent else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Normalización ReplayGain",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val gainLabel = when {
                            !replayGainEnabled -> "Desactivada"
                            replayGainDb != null -> "Etiqueta detectada: ${String.format(Locale.US, "%+.1f", replayGainDb)} dB"
                            else -> "Activa (sin etiqueta en la pista actual)"
                        }
                        Text(
                            text = gainLabel,
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = replayGainEnabled,
                        onCheckedChange = {
                            haptics.tick()
                            onToggleReplayGain(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.accentPrimary,
                            checkedBorderColor = cyanAccent.copy(alpha = 0.55f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalSegmentedMeter(
    level: Float,
    peakLevel: Float,
    active: Boolean,
    glassMode: LiquidGlassMode,
    label: String,
    accentLow: Color,
    accentMid: Color,
    accentHigh: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val segments = when (glassMode) {
        LiquidGlassMode.FULL -> 18
        LiquidGlassMode.BALANCED -> 14
        LiquidGlassMode.LIGHT -> 10
        LiquidGlassMode.OFF -> 8
    }
    val litCount = if (active) (level.coerceIn(0f, 1f) * segments).roundToInt() else 0
    val peakIdx = if (active && peakLevel > 0.03f) {
        ((peakLevel.coerceIn(0f, 1f) * (segments - 1)).roundToInt()).coerceIn(0, segments - 1)
    } else -1

    Column(
        modifier = modifier.width(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .width(12.dp)
                .height(186.dp)
        ) {
            val w = size.width
            val h = size.height
            val trackRadius = CornerRadius(w / 2f, w / 2f)

            // Recessed translucent meter housing
            drawRoundRect(
                color = if (palette.isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.30f),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = trackRadius
            )
            if (glassMode != LiquidGlassMode.OFF) {
                drawRoundRect(
                    color = Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.38f),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = trackRadius,
                    style = Stroke(width = 0.75.dp.toPx())
                )
            }

            val pad = 3.dp.toPx()
            val usableH = (h - pad * 2f).coerceAtLeast(10f)
            val gap = 2.dp.toPx()
            val segH = ((usableH - gap * (segments - 1)) / segments).coerceAtLeast(2f)
            val segW = (w - pad * 1.4f).coerceAtLeast(4f)
            val segX = (w - segW) / 2f

            for (i in 0 until segments) {
                val frac = i.toFloat() / (segments - 1).coerceAtLeast(1)
                val y = h - pad - segH - i * (segH + gap)
                val isLit = i < litCount
                val isPeakCap = (i == peakIdx)
                val segColor = when {
                    frac < 0.5f -> lerp(accentLow, accentMid, frac * 2f)
                    else -> lerp(accentMid, accentHigh, (frac - 0.5f) * 2f)
                }

                if (isLit) {
                    if (glassMode == LiquidGlassMode.FULL) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(segColor.copy(alpha = 0.36f), Color.Transparent),
                                center = Offset(w / 2f, y + segH / 2f),
                                radius = w * 0.95f
                            ),
                            radius = w * 0.95f,
                            center = Offset(w / 2f, y + segH / 2f)
                        )
                    }
                    drawRoundRect(
                        color = segColor.copy(alpha = 0.96f),
                        topLeft = Offset(segX, y),
                        size = Size(segW, segH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                    if (glassMode != LiquidGlassMode.OFF) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.42f),
                            topLeft = Offset(segX, y),
                            size = Size(segW, segH * 0.36f),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                        )
                    }
                } else if (isPeakCap) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.92f),
                        topLeft = Offset(segX, y),
                        size = Size(segW, segH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                } else {
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.22f),
                        topLeft = Offset(segX, y),
                        size = Size(segW, segH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = if (active && litCount > 0) accentLow else palette.textMuted,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VerticalBandFader(
    label: String,
    dbValue: Float,
    normalizedValue: Float,
    accentColor: Color,
    enabled: Boolean,
    glassMode: LiquidGlassMode,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    var isDragging by remember { mutableStateOf(false) }

    val dbText = remember(dbValue) {
        when {
            abs(dbValue) < 0.05f -> "0"
            dbValue > 0f -> String.format(Locale.US, "+%.0f", dbValue)
            else -> String.format(Locale.US, "%.0f", dbValue)
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dbText,
            color = when {
                !enabled -> palette.textMuted.copy(alpha = 0.5f)
                isDragging -> Color.White
                abs(dbValue) >= 0.5f -> accentColor
                else -> palette.textMuted
            },
            fontSize = 8.5.sp,
            fontWeight = if (isDragging || abs(dbValue) >= 0.5f) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .height(186.dp)
                .width(26.dp)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val next = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                        onValueChange(next)
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectVerticalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val next = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                            onValueChange(next)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackW = 6.dp.toPx()
                val cx = size.width / 2f
                val pad = 11.dp.toPx()
                val trackH = size.height - pad * 2f
                val centerY = pad + trackH / 2f

                // Recessed glass channel
                drawRoundRect(
                    color = if (palette.isDark) Color.Black.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(cx - trackW / 2f, pad),
                    size = Size(trackW, trackH),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )
                if (glassMode != LiquidGlassMode.OFF) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.42f),
                        topLeft = Offset(cx - trackW / 2f, pad),
                        size = Size(trackW, trackH),
                        cornerRadius = CornerRadius(trackW / 2f, trackW / 2f),
                        style = Stroke(width = 0.75.dp.toPx())
                    )
                }

                // Subtle 0 dB center calibration mark
                drawLine(
                    color = Color.White.copy(alpha = if (palette.isDark) 0.28f else 0.55f),
                    start = Offset(cx - trackW * 1.15f, centerY),
                    end = Offset(cx + trackW * 1.15f, centerY),
                    strokeWidth = 1.dp.toPx()
                )

                val thumbY = pad + trackH * (1f - normalizedValue)
                val fillTop = minOf(thumbY, centerY)
                val fillH = abs(centerY - thumbY).coerceAtLeast(2f)

                // Active luminous fill extending from 0 dB center
                if (enabled) {
                    if (glassMode == LiquidGlassMode.FULL) {
                        drawRoundRect(
                            color = accentColor.copy(alpha = if (isDragging) 0.45f else 0.28f),
                            topLeft = Offset(cx - trackW, fillTop),
                            size = Size(trackW * 2f, fillH),
                            cornerRadius = CornerRadius(trackW, trackW)
                        )
                    }
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lerp(accentColor, Color.White, 0.28f),
                                accentColor,
                                lerp(accentColor, palette.accentPrimary, 0.45f)
                            )
                        ),
                        topLeft = Offset(cx - trackW / 2f, fillTop),
                        size = Size(trackW, fillH),
                        cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                    )
                }

                // Tactile optical glass thumb
                val thumbR = (if (isDragging) 8.2.dp else 7.dp).toPx()
                if (enabled && glassMode != LiquidGlassMode.OFF) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (isDragging) 0.65f else 0.42f),
                                Color.Transparent
                            ),
                            center = Offset(cx, thumbY),
                            radius = thumbR * 2.0f
                        ),
                        radius = thumbR * 2.0f,
                        center = Offset(cx, thumbY)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (enabled) {
                            listOf(Color.White, lerp(Color.White, accentColor, 0.35f))
                        } else {
                            listOf(palette.textMuted, palette.textMuted.copy(alpha = 0.7f))
                        },
                        center = Offset(cx - thumbR * 0.22f, thumbY - thumbR * 0.25f),
                        radius = thumbR * 1.2f
                    ),
                    radius = thumbR,
                    center = Offset(cx, thumbY)
                )
                drawCircle(
                    color = if (enabled) Color.White.copy(alpha = 0.92f) else palette.glassSubtleBorder,
                    radius = thumbR,
                    center = Offset(cx, thumbY),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (isDragging) Color.White else palette.textMuted,
            fontSize = 9.5.sp,
            fontWeight = if (isDragging) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
