package com.xanderai.lumaplayer.studio.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.VideoItem
import java.util.Locale
import com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioExportConfig
import com.xanderai.lumaplayer.studio.model.StudioExportFps
import com.xanderai.lumaplayer.studio.model.StudioExportQuality
import com.xanderai.lumaplayer.studio.model.StudioExportResolution
import com.xanderai.lumaplayer.studio.model.StudioExportState
import com.xanderai.lumaplayer.studio.model.StudioFilterPreset
import com.xanderai.lumaplayer.studio.model.StudioTimelineMath
import com.xanderai.lumaplayer.studio.model.StudioVisualAdjustments
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.screens.AureoCyan
import com.xanderai.lumaplayer.ui.screens.AureoGoldLight
import com.xanderai.lumaplayer.ui.screens.AureoGoldRich
import com.xanderai.lumaplayer.ui.screens.AureoMint
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlin.math.roundToInt

internal fun formatStudioSpeed(speed: Float): String {
    val rounded = (speed * 100f).roundToInt() / 100f
    return if (kotlin.math.abs(rounded * 10f - (rounded * 10f).roundToInt()) < 0.01f) {
        String.format(Locale.US, "%.1fx", rounded)
    } else {
        String.format(Locale.US, "%.2fx", rounded)
    }
}

@Composable
internal fun StudioClipsPanel(
    selectedClip: StudioClip?,
    clipIndex: Int,
    totalClips: Int,
    canSplitAtPlayhead: Boolean,
    onAddClipFromLibrary: () -> Unit,
    onAddClipFromFile: () -> Unit,
    onUpdateTrim: (Long, Long) -> Unit,
    onSplitAtPlayhead: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onRemoveClipFromTimeline: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioActionPill(
                label = "+ Biblioteca",
                icon = Icons.Rounded.Add,
                tint = AureoGoldLight,
                enabled = true,
                onClick = onAddClipFromLibrary
            )
            StudioActionPill(
                label = "+ Archivo",
                icon = Icons.Rounded.FolderOpen,
                tint = AureoCyan,
                enabled = true,
                onClick = onAddClipFromFile
            )
            if (selectedClip != null) {
                StudioActionPill(
                    label = "Dividir aquí",
                    icon = Icons.Rounded.ContentCut,
                    tint = if (canSplitAtPlayhead) AureoMint else palette.textMuted,
                    enabled = canSplitAtPlayhead,
                    onClick = onSplitAtPlayhead
                )
                if (clipIndex > 0) {
                    StudioActionPill(
                        label = "Mover izq.",
                        icon = Icons.Rounded.ChevronLeft,
                        tint = palette.textPrimary,
                        enabled = true,
                        onClick = { onMoveClip(-1) }
                    )
                }
                if (clipIndex < totalClips - 1) {
                    StudioActionPill(
                        label = "Mover der.",
                        icon = Icons.Rounded.ChevronRight,
                        tint = palette.textPrimary,
                        enabled = true,
                        onClick = { onMoveClip(1) }
                    )
                }
                StudioActionPill(
                    label = "Quitar de línea",
                    icon = Icons.Rounded.Delete,
                    tint = Color(0xFFFF7B7B),
                    enabled = true,
                    onClick = onRemoveClipFromTimeline
                )
            }
        }

        if (selectedClip == null) {
            Text(
                text = "Añade un clip de vídeo para comenzar a recortar, dividir o reordenar tu proyecto.",
                color = palette.textSecondary,
                fontSize = 12.sp
            )
        } else {
            val maxDur = selectedClip.sourceDurationMs.coerceAtLeast(500L)
            Text(
                text = "Clip ${clipIndex + 1}/$totalClips: ${selectedClip.title} · Duración útil ${formatDuration(selectedClip.effectiveDurationMs)}",
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            StudioSliderRow(
                label = "Inicio (${formatDuration(selectedClip.safeTrimStartMs)})",
                value = selectedClip.safeTrimStartMs.toFloat(),
                range = 0f..(selectedClip.safeTrimEndMs - 250L).coerceAtLeast(0L).toFloat(),
                onValueChange = { newStart ->
                    val clampedStart = newStart.toLong().coerceIn(0L, (selectedClip.safeTrimEndMs - 250L).coerceAtLeast(0L))
                    onUpdateTrim(clampedStart, selectedClip.safeTrimEndMs)
                }
            )
            StudioSliderRow(
                label = "Fin (${formatDuration(selectedClip.safeTrimEndMs)})",
                value = selectedClip.safeTrimEndMs.toFloat(),
                range = (selectedClip.safeTrimStartMs + 250L).coerceAtMost(maxDur).toFloat()..maxDur.toFloat(),
                onValueChange = { newEnd ->
                    val clampedEnd = newEnd.toLong().coerceIn(
                        (selectedClip.safeTrimStartMs + 250L).coerceAtMost(maxDur),
                        maxDur
                    )
                    onUpdateTrim(selectedClip.safeTrimStartMs, clampedEnd)
                }
            )
            Text(
                text = "Quitar un clip solo lo elimina del proyecto; tu vídeo original en el teléfono permanece intacto.",
                color = palette.textMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
internal fun StudioAudioPanel(
    selectedClip: StudioClip?,
    audioTrack: StudioAudioTrackItem?,
    totalTimelineDurationMs: Long,
    onSetClipAudio: (volume: Float, muted: Boolean) -> Unit,
    onPickMusicFromLibrary: () -> Unit,
    onPickMusicFromFile: () -> Unit,
    onUpdateMusicTrack: (StudioAudioTrackItem?) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Original video audio controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.glassSurface.copy(alpha = 0.55f))
                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audio original del clip",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (selectedClip != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudioMiniChip(
                            text = if (selectedClip.originalMuted) "Silenciado" else "Activo",
                            icon = if (selectedClip.originalMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            selected = !selectedClip.originalMuted,
                            accent = AureoCyan
                        ) {
                            onSetClipAudio(selectedClip.originalVolume, !selectedClip.originalMuted)
                        }
                        StudioMiniChip(
                            text = "Restaurar",
                            icon = Icons.Rounded.Restore,
                            selected = false,
                            accent = AureoGoldLight
                        ) {
                            onSetClipAudio(1f, false)
                        }
                    }
                }
            }
            if (selectedClip != null) {
                StudioSliderRow(
                    label = "Volumen original (${(selectedClip.originalVolume * 100).roundToInt()}%)",
                    value = if (selectedClip.originalMuted) 0f else selectedClip.originalVolume,
                    range = 0f..1.5f,
                    onValueChange = { vol -> onSetClipAudio(vol, vol <= 0.01f) }
                )
            } else {
                Text("Selecciona un clip para ajustar su audio.", color = palette.textMuted, fontSize = 11.sp)
            }
        }

        // Background music controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.glassSurface.copy(alpha = 0.55f))
                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Música de Aureo Player",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioMiniChip("Biblioteca", Icons.Rounded.MusicNote, false, AureoGoldLight, onPickMusicFromLibrary)
                    StudioMiniChip("Archivo", Icons.Rounded.FolderOpen, false, AureoCyan, onPickMusicFromFile)
                }
            }

            if (audioTrack == null) {
                Text(
                    text = "Sin música de fondo añadida. Elige una canción de tu biblioteca o almacenamiento para mezclarla en vista previa y exportación.",
                    color = palette.textSecondary,
                    fontSize = 11.sp
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${audioTrack.title}${if (audioTrack.artist.isNotBlank()) " · ${audioTrack.artist}" else ""}",
                        color = AureoGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudioMiniChip(
                            text = if (audioTrack.muted) "Mute" else "Activa",
                            icon = if (audioTrack.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            selected = !audioTrack.muted,
                            accent = AureoMint
                        ) {
                            onUpdateMusicTrack(audioTrack.copy(muted = !audioTrack.muted))
                        }
                        StudioMiniChip("Quitar", Icons.Rounded.Delete, false, Color(0xFFFF7B7B)) {
                            onUpdateMusicTrack(null)
                        }
                    }
                }

                StudioSliderRow(
                    label = "Volumen música (${(audioTrack.volume * 100).roundToInt()}%)",
                    value = if (audioTrack.muted) 0f else audioTrack.volume,
                    range = 0f..1.5f,
                    onValueChange = { vol -> onUpdateMusicTrack(audioTrack.copy(volume = vol, muted = vol <= 0.01f)) }
                )

                val maxSongDur = audioTrack.sourceDurationMs.coerceAtLeast(1000L)
                StudioSliderRow(
                    label = "Recorte inicio (${formatDuration(audioTrack.safeTrimStartMs)})",
                    value = audioTrack.safeTrimStartMs.toFloat(),
                    range = 0f..(audioTrack.safeTrimEndMs - 500L).coerceAtLeast(0L).toFloat(),
                    onValueChange = { newS ->
                        val s = newS.toLong().coerceIn(0L, (audioTrack.safeTrimEndMs - 500L).coerceAtLeast(0L))
                        onUpdateMusicTrack(audioTrack.copy(trimStartMs = s))
                    }
                )
                StudioSliderRow(
                    label = "Recorte fin (${formatDuration(audioTrack.safeTrimEndMs)})",
                    value = audioTrack.safeTrimEndMs.toFloat(),
                    range = (audioTrack.safeTrimStartMs + 500L).coerceAtMost(maxSongDur).toFloat()..maxSongDur.toFloat(),
                    onValueChange = { newE ->
                        val e = newE.toLong().coerceIn((audioTrack.safeTrimStartMs + 500L).coerceAtMost(maxSongDur), maxSongDur)
                        onUpdateMusicTrack(audioTrack.copy(trimEndMs = e))
                    }
                )

                val maxOffset = totalTimelineDurationMs.coerceAtLeast(1000L)
                StudioSliderRow(
                    label = "Inicio en línea de tiempo (${formatDuration(audioTrack.timelineOffsetMs)})",
                    value = audioTrack.timelineOffsetMs.coerceIn(0L, maxOffset).toFloat(),
                    range = 0f..maxOffset.toFloat(),
                    onValueChange = { offset ->
                        onUpdateMusicTrack(audioTrack.copy(timelineOffsetMs = offset.toLong().coerceAtLeast(0L)))
                    }
                )
            }
        }
    }
}

@Composable
internal fun StudioAdjustmentsPanel(
    adjustments: StudioVisualAdjustments,
    onChange: (StudioVisualAdjustments) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ajustes de imagen en vivo",
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            StudioMiniChip("Restablecer", Icons.Rounded.Restore, false, AureoGoldLight) {
                onChange(adjustments.copy(brightness = 0f, contrast = 1f, saturation = 1f, temperature = 0f))
            }
        }
        StudioSliderRow(
            label = "Brillo (${(adjustments.brightness * 100).roundToInt()})",
            value = adjustments.brightness,
            range = -0.35f..0.35f,
            onValueChange = { onChange(adjustments.copy(brightness = it)) }
        )
        StudioSliderRow(
            label = "Contraste (${String.format(Locale.US, "%.2fx", adjustments.contrast)})",
            value = adjustments.contrast,
            range = 0.6f..1.65f,
            onValueChange = { onChange(adjustments.copy(contrast = it)) }
        )
        StudioSliderRow(
            label = "Saturación (${String.format(Locale.US, "%.2fx", adjustments.saturation)})",
            value = adjustments.saturation,
            range = 0f..1.9f,
            onValueChange = { onChange(adjustments.copy(saturation = it)) }
        )
        StudioSliderRow(
            label = "Temperatura (${(adjustments.temperature * 100).roundToInt()})",
            value = adjustments.temperature,
            range = -1f..1f,
            onValueChange = { onChange(adjustments.copy(temperature = it)) }
        )
    }
}

@Composable
internal fun StudioFiltersPanel(
    selectedFilter: StudioFilterPreset,
    onSelectFilter: (StudioFilterPreset) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Filtros sincronizados con vista previa y exportación",
            color = palette.textSecondary,
            fontSize = 12.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioFilterPreset.entries.forEach { preset ->
                val active = preset == selectedFilter
                Column(
                    modifier = Modifier
                        .width(92.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (active) AureoGoldRich.copy(alpha = 0.25f)
                            else palette.glassSurface.copy(alpha = 0.7f)
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) AureoGoldLight else palette.glassSubtleBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectFilter(preset) }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = preset.label,
                        color = if (active) AureoGoldLight else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun StudioSpeedPanel(
    selectedClip: StudioClip?,
    onSetClipSpeed: (Float, applyToAll: Boolean) -> Unit
) {
    val palette = LocalLumaPalette.current
    var applyAll by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedClip?.let { "Velocidad del clip (${formatStudioSpeed(it.safeSpeed)})" }
                    ?: "Selecciona un clip para cambiar la velocidad",
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Todos", color = palette.textSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(checked = applyAll, onCheckedChange = { applyAll = it })
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioTimelineMath.SPEED_OPTIONS.forEach { spd ->
                val isSelected = selectedClip != null && kotlin.math.abs(selectedClip.safeSpeed - spd) < 0.02f
                val label = formatStudioSpeed(spd)
                val tag = when {
                    spd < 1f -> "Lenta $label"
                    spd == 1f -> "Normal 1.0x"
                    else -> "Rápida $label"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AureoGoldRich.copy(alpha = 0.25f) else palette.glassSurface)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) AureoGoldLight else palette.glassSubtleBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = selectedClip != null) {
                            onSetClipSpeed(spd, applyAll)
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = tag,
                        color = if (isSelected) AureoGoldLight else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
internal fun StudioExportDialog(
    exportConfig: StudioExportConfig,
    exportState: StudioExportState,
    totalDurationMs: Long,
    onUpdateConfig: (StudioExportConfig) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onResetAndClose: () -> Unit,
    onOpenInVideos: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = {
            if (exportState !is StudioExportState.Exporting) {
                onResetAndClose()
            }
        },
        title = {
            Text(
                text = when (exportState) {
                    is StudioExportState.Exporting -> "Exportando MP4..."
                    is StudioExportState.Completed -> "Exportación completada"
                    is StudioExportState.Error -> "Error al exportar"
                    is StudioExportState.Cancelled -> "Exportación cancelada"
                    else -> "Exportar vídeo MP4"
                }
            )
        },
        text = {
            when (exportState) {
                is StudioExportState.Idle -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Duración total: ${formatDuration(totalDurationMs)} · Destino: Movies/AureoStudio",
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )

                        Text("Resolución", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioExportResolution.entries.forEach { res ->
                                val active = exportConfig.resolution == res
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AureoGoldRich.copy(alpha = 0.25f) else palette.glassSurface)
                                        .border(1.dp, if (active) AureoGoldLight else palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                        .clickable { onUpdateConfig(exportConfig.copy(resolution = res)) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(res.label, color = if (active) AureoGoldLight else palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("Fotogramas (FPS)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioExportFps.entries.forEach { fps ->
                                val active = exportConfig.fps == fps
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AureoGoldRich.copy(alpha = 0.25f) else palette.glassSurface)
                                        .border(1.dp, if (active) AureoGoldLight else palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                        .clickable { onUpdateConfig(exportConfig.copy(fps = fps)) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(fps.label, color = if (active) AureoGoldLight else palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("Calidad / Bitrate", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioExportQuality.entries.forEach { q ->
                                val active = exportConfig.quality == q
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AureoGoldRich.copy(alpha = 0.25f) else palette.glassSurface)
                                        .border(1.dp, if (active) AureoGoldLight else palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                        .clickable { onUpdateConfig(exportConfig.copy(quality = q)) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(q.label, color = if (active) AureoGoldLight else palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Conservar orientación vertical/horizontal", fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Switch(
                                checked = exportConfig.matchSourceOrientation,
                                onCheckedChange = { onUpdateConfig(exportConfig.copy(matchSourceOrientation = it)) }
                            )
                        }
                    }
                }
                is StudioExportState.Exporting -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(exportState.stageLabel, fontSize = 13.sp, color = palette.textPrimary)
                        LinearProgressIndicator(
                            progress = { exportState.progress.coerceIn(0f, 1f) },
                            color = AureoGoldLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "${(exportState.progress * 100).toInt()}% · ${exportState.outputName}",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                is StudioExportState.Completed -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AureoMint)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = exportState.displayName,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        val mb = exportState.fileSizeBytes / (1024f * 1024f)
                        Text(
                            text = "Guardado localmente en Movies/AureoStudio (${String.format(Locale.US, "%.1f", mb)} MB).",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                is StudioExportState.Error -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = palette.danger)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(exportState.message, fontSize = 13.sp, color = palette.textPrimary)
                    }
                }
                is StudioExportState.Cancelled -> {
                    Text("La exportación se canceló sin dejar archivos rotos.", fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            when (exportState) {
                is StudioExportState.Idle -> {
                    TextButton(onClick = onStartExport) {
                        Text("Exportar MP4", color = AureoGoldLight, fontWeight = FontWeight.Bold)
                    }
                }
                is StudioExportState.Exporting -> {
                    TextButton(onClick = onCancelExport) {
                        Text("Cancelar", color = palette.danger, fontWeight = FontWeight.SemiBold)
                    }
                }
                is StudioExportState.Completed -> {
                    Row {
                        TextButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, exportState.outputUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartir vídeo"))
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compartir")
                        }
                        TextButton(onClick = onOpenInVideos) {
                            Text("Ver en Vídeos", color = AureoGoldLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                is StudioExportState.Error, is StudioExportState.Cancelled -> {
                    TextButton(onClick = onStartExport) {
                        Text("Reintentar", color = AureoGoldLight)
                    }
                }
            }
        },
        dismissButton = {
            if (exportState !is StudioExportState.Exporting) {
                TextButton(onClick = onResetAndClose) {
                    Text("Cerrar")
                }
            }
        }
    )
}

@Composable
internal fun StudioVideoLibraryPickerDialog(
    videos: List<VideoItem>,
    onDismiss: () -> Unit,
    onSelectVideo: (VideoItem) -> Unit,
    onOpenExternalDocument: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(videos, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) videos else videos.filter {
            it.title.lowercase().contains(q) || it.folderName.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elegir vídeo de biblioteca") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar vídeo...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        text = "No hay vídeos coincidentes en la biblioteca.",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.id }) { video ->
                            val req = remember(context, video.contentUri) {
                                ImageRequest.Builder(context)
                                    .data(video.contentUri)
                                    .size(140)
                                    .build()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurface.copy(alpha = 0.6f))
                                    .clickable { onSelectVideo(video) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0E141D)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = req,
                                        contentDescription = video.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = video.title,
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatDuration(video.durationMs)} · ${video.folderName}",
                                        color = palette.textMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenExternalDocument) {
                Text("Otro archivo...", color = AureoCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
internal fun StudioAudioPickerDialog(
    tracks: List<AudioTrack>,
    onDismiss: () -> Unit,
    onSelectTrack: (AudioTrack) -> Unit,
    onOpenExternalAudio: () -> Unit
) {
    val palette = LocalLumaPalette.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(tracks, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) tracks else tracks.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Música de Aureo Player") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar canción o artista...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        text = "No se encontraron canciones disponibles.",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.id }) { track ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurface.copy(alpha = 0.6f))
                                    .clickable { onSelectTrack(track) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkThumbnail(
                                    artUri = track.albumArtUri,
                                    title = track.title,
                                    modifier = Modifier.size(40.dp),
                                    cornerRadius = 8.dp,
                                    targetSizeDp = 44.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist.ifBlank { "Desconocido" }} · ${formatDuration(track.durationMs)}",
                                        color = palette.textMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenExternalAudio) {
                Text("Otro audio...", color = AureoCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun StudioSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AureoGoldLight,
                activeTrackColor = AureoGoldRich,
                inactiveTrackColor = palette.glassSubtleBorder
            ),
            modifier = Modifier.height(30.dp)
        )
    }
}

@Composable
private fun StudioActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glassSurface.copy(alpha = if (enabled) 0.78f else 0.35f))
            .border(1.dp, tint.copy(alpha = if (enabled) 0.48f else 0.20f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StudioMiniChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else palette.glassSurface)
            .border(1.dp, if (selected) accent else palette.glassSubtleBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = if (selected) accent else palette.textSecondary, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, color = if (selected) accent else palette.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}
