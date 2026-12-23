package com.xanderai.lumaplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xanderai.lumaplayer.data.backup.BackupUiState
import com.xanderai.lumaplayer.data.backup.RemoteBackupSummary
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.DuplicateGroup
import com.xanderai.lumaplayer.data.model.QueueBehavior
import com.xanderai.lumaplayer.data.model.VisualizerMode
import com.xanderai.lumaplayer.data.preferences.ConfigurationProfile
import com.xanderai.lumaplayer.data.repository.DuplicateDeletionGuard
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale

@Composable
internal fun SettingsVisualizerDialog(
    selectedMode: VisualizerMode,
    onSelectMode: (VisualizerMode) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modo de visualizador") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VisualizerMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectMode(mode) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(mode.label, fontWeight = FontWeight.Medium)
                        if (selectedMode == mode) Text("Activo")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
internal fun SettingsQueueBehaviorDialog(
    selectedBehavior: QueueBehavior,
    onSelectBehavior: (QueueBehavior) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comportamiento de la cola") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QueueBehavior.entries.forEach { behavior ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectBehavior(behavior) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(behavior.label, fontSize = 14.sp)
                        if (selectedBehavior == behavior) Text("✓")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
internal fun SettingsDeleteProfileDialog(
    profile: ConfigurationProfile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar perfil") },
        text = { Text("¿Deseas eliminar el perfil «${profile.name}»? Tus ajustes actuales no cambiarán.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar", color = Color(0xFFFF6B6B))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
internal fun SettingsExcludedFoldersDialog(
    excludedPaths: List<String>,
    onRemovePath: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Carpetas excluidas") },
        text = {
            if (excludedPaths.isEmpty()) {
                Text("No hay carpetas excluidas. Puedes excluir una carpeta desde el menú de cualquier canción.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    excludedPaths.forEach { path ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = path,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onRemovePath(path) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Restaurar carpeta")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
internal fun SettingsAboutDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aureo Player") },
        text = {
            Text(
                "Reproductor multimedia personal local-first diseñado con estética Liquid Glass.\n\n" +
                    "Versión 1.0.0 · Ecosistema XanderAI.\n" +
                    "Sin publicidad, sin suscripciones y sin servidores externos: tu música y tus vídeos siempre permanecen en tu dispositivo."
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Aceptar") }
        }
    )
}

@Composable
internal fun SettingsRestorePickerDialog(
    backupState: BackupUiState,
    onSelectSummary: (RemoteBackupSummary) -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Copias en Google Drive") },
        text = {
            when {
                backupState.isLoadingBackups -> {
                    Text("Buscando copias disponibles en «Aureo Player Backups»…", fontSize = 13.sp)
                }
                backupState.availableBackups.isEmpty() -> {
                    Text(
                        "No se encontraron copias de seguridad en la carpeta «Aureo Player Backups» de tu Google Drive.",
                        fontSize = 13.sp
                    )
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        backupState.availableBackups.forEach { summary ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.glassSurface)
                                    .clickable { onSelectSummary(summary) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formatBackupDate(summary.createdAt),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${summary.totalSongs} canciones · ${formatBackupBytes(summary.totalBytes)} · ${summary.deviceName}",
                                        fontSize = 11.sp,
                                        color = palette.textMuted
                                    )
                                }
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = palette.accentSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onRefresh) { Text("Actualizar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
internal fun SettingsRestoreConfirmDialog(
    summary: RemoteBackupSummary,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restaurar copia de seguridad") },
        text = {
            Text(
                "Se restaurará la copia del ${formatBackupDate(summary.createdAt)} " +
                    "(${summary.totalSongs} canciones, ${formatBackupBytes(summary.totalBytes)}).\n\n" +
                    "Los archivos que ya existan de forma idéntica en este dispositivo se conservarán sin duplicar, y se recuperarán playlists, favoritos, historial y configuración."
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Restaurar ahora", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
internal fun SettingsUnlinkConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Desvincular cuenta de Google") },
        text = {
            Text("Se cerrará la sesión de Google y se pausará la sincronización automática. Toda tu música, playlists, favoritos y ajustes locales permanecerán en tu dispositivo.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Desvincular", color = palette.danger, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
internal fun SettingsFailedTracksDialog(
    backupState: BackupUiState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Archivos pendientes o con error") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (backupState.failedTrackMessages.isEmpty()) {
                    Text("Hay ${backupState.pendingOrFailedCount} archivo(s) pausados pendientes de reanudar.", fontSize = 13.sp)
                } else {
                    backupState.failedTrackMessages.forEach { msg ->
                        Text("• $msg", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
internal fun DuplicatesManagerDialog(
    duplicates: List<DuplicateGroup>,
    liveLibrary: List<AudioTrack> = emptyList(),
    onDismiss: () -> Unit,
    onConfirmDelete: (List<AudioTrack>) -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    var selectedIds by remember(duplicates) { mutableStateOf(setOf<Long>()) }
    var showConfirmAlert by remember { mutableStateOf(false) }

    val effectiveLiveTracks = remember(liveLibrary, duplicates) {
        if (liveLibrary.isNotEmpty()) liveLibrary else duplicates.flatMap { it.tracks }
    }
    val allTracksById = remember(duplicates) {
        duplicates.flatMap { it.tracks }.associateBy { it.id }
    }
    val selectedTracks = remember(selectedIds, allTracksById) {
        selectedIds.mapNotNull { allTracksById[it] }
    }
    val deletionPlan = remember(duplicates, selectedTracks, effectiveLiveTracks) {
        DuplicateDeletionGuard.buildSafePlan(
            groups = duplicates,
            requestedTracks = selectedTracks,
            liveLibrary = effectiveLiveTracks
        )
    }
    val totalSelectedBytes = remember(deletionPlan.tracksToDelete) {
        deletionPlan.tracksToDelete.sumOf { it.sizeBytes.coerceAtLeast(0L) }
    }
    val blockedCount = deletionPlan.blockedGroupSignatures.size
    val mismatchCount = deletionPlan.mismatchedIds.size

    val configuration = LocalConfiguration.current
    val isCompactLayout = configuration.screenWidthDp < 410 || configuration.fontScale > 1.15f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.backgroundTop.copy(alpha = 0.99f),
                            palette.backgroundBottom.copy(alpha = 1f)
                        )
                    )
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                DuplicatesTopHeader(
                    duplicatesCount = duplicates.size,
                    hasSelection = selectedIds.isNotEmpty(),
                    onClearSelection = { selectedIds = emptySet() },
                    onDismiss = onDismiss
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.glassSubtleBorder.copy(alpha = 0.55f))
                )

                if (duplicates.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se detectaron canciones duplicadas en tu biblioteca.",
                            color = palette.textSecondary,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = duplicates,
                            key = { "dup_group_${it.signature}" }
                        ) { group ->
                            DuplicateGroupCard(
                                group = group,
                                selectedIds = selectedIds,
                                isGroupBlocked = group.signature in deletionPlan.blockedGroupSignatures,
                                haptics = haptics,
                                onToggleTrack = { trackId, checked ->
                                    selectedIds = if (checked) {
                                        selectedIds + trackId
                                    } else {
                                        selectedIds - trackId
                                    }
                                }
                            )
                        }
                    }

                    DuplicatesBottomBar(
                        isCompactLayout = isCompactLayout,
                        hasSelection = selectedTracks.isNotEmpty(),
                        blockedCount = blockedCount,
                        mismatchCount = mismatchCount,
                        deleteCount = deletionPlan.tracksToDelete.size,
                        keepCount = deletionPlan.tracksToKeep.size,
                        totalSelectedBytes = totalSelectedBytes,
                        canExecute = deletionPlan.canExecute,
                        haptics = haptics,
                        onDeleteClick = {
                            if (deletionPlan.canExecute) {
                                showConfirmAlert = true
                            }
                        }
                    )
                }
            }
        }
    }

    if (showConfirmAlert && deletionPlan.canExecute) {
        DuplicatesConfirmDeleteAlert(
            tracksToDelete = deletionPlan.tracksToDelete,
            tracksToKeep = deletionPlan.tracksToKeep,
            totalSelectedBytes = totalSelectedBytes,
            onDismiss = { showConfirmAlert = false },
            onConfirm = {
                showConfirmAlert = false
                onConfirmDelete(deletionPlan.tracksToDelete)
            }
        )
    }
}

@Composable
private fun DuplicatesTopHeader(
    duplicatesCount: Int,
    hasSelection: Boolean,
    onClearSelection: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Cerrar",
                tint = palette.textPrimary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Canciones duplicadas",
                color = palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (duplicatesCount == 0) {
                    "Sin grupos detectados"
                } else {
                    "$duplicatesCount grupo(s) · mínimo 1 copia protegida por grupo"
                },
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (hasSelection) {
            TextButton(onClick = onClearSelection) {
                Text("Limpiar", color = palette.accentSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateGroup,
    selectedIds: Set<Long>,
    isGroupBlocked: Boolean,
    haptics: LumaHapticsController,
    onToggleTrack: (Long, Boolean) -> Unit
) {
    val palette = LocalLumaPalette.current
    val first = group.tracks.first()
    val allInGroupSelected = group.tracks.isNotEmpty() && group.tracks.all { it.id in selectedIds }
    val bestBitrate = group.tracks.maxOfOrNull { it.bitrateKbps } ?: 0
    val distinctBitrates = group.tracks.map { it.bitrateKbps }.distinct().size > 1
    val newestMod = group.tracks.maxOfOrNull { it.dateModifiedSec } ?: 0L
    val distinctDates = group.tracks.map { it.dateModifiedSec }.distinct().size > 1

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        tier = LumaGlassTier.CARD,
        enableBackdropBlur = false,
        borderColors = if (isGroupBlocked || allInGroupSelected) {
            listOf(
                Color(0xFFFF6B6B).copy(alpha = 0.90f),
                Color(0xFFFFB27D).copy(alpha = 0.65f)
            )
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = first.title.ifBlank { "Sin título" },
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${first.artist.ifBlank { "Artista desconocido" }} · ${group.tracks.size} copias · ${formatDuration(first.durationMs)}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isGroupBlocked || allInGroupSelected) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFF6B6B).copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFFFB27D),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Protección activa: debes conservar al menos 1 copia de este grupo.",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            group.tracks.forEach { track ->
                DuplicateTrackRow(
                    track = track,
                    isChecked = track.id in selectedIds,
                    isHighestBitrate = distinctBitrates && track.bitrateKbps > 0 && track.bitrateKbps == bestBitrate,
                    isNewest = distinctDates && track.dateModifiedSec > 0L && track.dateModifiedSec == newestMod,
                    haptics = haptics,
                    onToggle = { checked -> onToggleTrack(track.id, checked) }
                )
            }
        }
    }
}

@Composable
private fun DuplicateTrackRow(
    track: AudioTrack,
    isChecked: Boolean,
    isHighestBitrate: Boolean,
    isNewest: Boolean,
    haptics: LumaHapticsController,
    onToggle: (Boolean) -> Unit
) {
    val palette = LocalLumaPalette.current
    val statusText = if (isChecked) "Se eliminará" else "Se conservará"
    val statusColor = if (isChecked) Color(0xFFFF7A7A) else Color(0xFF4ADE80)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isChecked) Color(0xFFFF6B6B).copy(alpha = 0.13f)
                else palette.glassSurface
            )
            .border(
                width = 1.dp,
                color = if (isChecked) Color(0xFFFF6B6B).copy(alpha = 0.55f) else palette.glassSubtleBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable {
                haptics.tick()
                onToggle(!isChecked)
            }
            .padding(start = 2.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { checked ->
                haptics.tick()
                onToggle(checked)
            },
            modifier = Modifier.size(40.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFFFF6B6B),
                checkmarkColor = Color.White,
                uncheckedColor = palette.textMuted
            )
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = buildString {
                    append(track.title.ifBlank { "Sin título" })
                    if (track.album.isNotBlank()) {
                        append(" · ")
                        append(track.album)
                    }
                },
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isHighestBitrate || isNewest) {
                    val hint = buildString {
                        if (isHighestBitrate) append("Mayor calidad")
                        if (isHighestBitrate && isNewest) append(" · ")
                        if (isNewest) append("Más reciente")
                    }
                    Text(
                        text = hint,
                        color = palette.accentSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            val metaLine = buildString {
                append(formatDuration(track.durationMs))
                append(" · ")
                append(formatBackupBytes(track.sizeBytes))
                if (track.bitrateKbps > 0) {
                    append(" · ")
                    append("${track.bitrateKbps} kbps")
                }
                if (track.mimeType.isNotBlank()) {
                    append(" · ")
                    append(track.mimeType.substringAfterLast('/').uppercase(Locale.ROOT))
                }
            }
            Text(
                text = metaLine,
                color = palette.textSecondary,
                fontSize = 11.5.sp
            )
            if (track.dateModifiedSec > 0L) {
                Text(
                    text = "Modificado: ${formatBackupDate(track.dateModifiedSec * 1000L)}",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
            }
            Text(
                text = track.filePath.ifBlank { track.contentUri.toString() },
                color = palette.textMuted,
                fontSize = 11.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DuplicatesBottomBar(
    isCompactLayout: Boolean,
    hasSelection: Boolean,
    blockedCount: Int,
    mismatchCount: Int,
    deleteCount: Int,
    keepCount: Int,
    totalSelectedBytes: Long,
    canExecute: Boolean,
    haptics: LumaHapticsController,
    onDeleteClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.backgroundBottom.copy(alpha = 0.98f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.glassSubtleBorder.copy(alpha = 0.7f))
        )
        val summaryTitle = when {
            !hasSelection -> "Ningún archivo seleccionado"
            blockedCount > 0 -> "Selección bloqueada por seguridad"
            mismatchCount > 0 -> "Biblioteca cambió · revisa selección"
            else -> "$deleteCount se eliminarán · $keepCount se conservarán"
        }
        val summarySubtitle = when {
            !hasSelection -> "Marca solo las copias que quieras borrar"
            blockedCount > 0 -> "Deja al menos 1 copia sin marcar en $blockedCount grupo(s)"
            mismatchCount > 0 -> "$mismatchCount archivo(s) no coinciden con la biblioteca actual"
            else -> "Liberará aprox. ${formatBackupBytes(totalSelectedBytes)}"
        }
        val deleteLabel = if (!canExecute) "Eliminar" else "Eliminar ($deleteCount)"
        val summaryColor = if (blockedCount > 0 || mismatchCount > 0) {
            Color(0xFFFFB27D)
        } else {
            palette.textPrimary
        }

        val buttonColors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFD94A4A),
            contentColor = Color.White,
            disabledContainerColor = palette.glassSurface,
            disabledContentColor = palette.textMuted
        )

        if (isCompactLayout) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = summaryTitle,
                        color = summaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summarySubtitle,
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        haptics.impact()
                        onDeleteClick()
                    },
                    enabled = canExecute,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = buttonColors
                ) {
                    Text(
                        text = deleteLabel,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = summaryTitle,
                        color = summaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summarySubtitle,
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        haptics.impact()
                        onDeleteClick()
                    },
                    enabled = canExecute,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = buttonColors
                ) {
                    Text(
                        text = deleteLabel,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicatesConfirmDeleteAlert(
    tracksToDelete: List<AudioTrack>,
    tracksToKeep: List<AudioTrack>,
    totalSelectedBytes: Long,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val deletePreview = remember(tracksToDelete) {
        tracksToDelete.take(4).joinToString("\n") { t ->
            val loc = t.filePath.ifBlank { t.contentUri.lastPathSegment.orEmpty() }
            "• ${t.title.ifBlank { "Sin título" }} (${loc.substringAfterLast('/')})"
        }
    }
    val keepPreview = remember(tracksToKeep) {
        tracksToKeep.take(4).joinToString("\n") { t ->
            val loc = t.filePath.ifBlank { t.contentUri.lastPathSegment.orEmpty() }
            "• ${t.title.ifBlank { "Sin título" }} (${loc.substringAfterLast('/')})"
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar eliminación segura") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Se eliminarán definitivamente ${tracksToDelete.size} archivo(s) (${formatBackupBytes(totalSelectedBytes)}) y se limpiarán sus referencias en playlists, favoritos e historial."
                )
                Text(
                    text = "Se eliminará:\n$deletePreview" +
                        if (tracksToDelete.size > 4) "\n… y ${tracksToDelete.size - 4} más" else "",
                    color = Color(0xFFFF7A7A),
                    fontSize = 12.sp
                )
                Text(
                    text = "Se conservará:\n$keepPreview" +
                        if (tracksToKeep.size > 4) "\n… y ${tracksToKeep.size - 4} más" else "",
                    color = Color(0xFF4ADE80),
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar definitivamente", color = Color(0xFFFF6B6B))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
