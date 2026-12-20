package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xanderai.lumaplayer.data.model.AudioBlacklistEntry
import com.xanderai.lumaplayer.data.model.AudioTechnicalInfo
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.AudiobookBookmark
import com.xanderai.lumaplayer.data.model.BatchMetadataUpdate
import com.xanderai.lumaplayer.data.model.BlacklistTargetType
import com.xanderai.lumaplayer.data.model.CustomTag
import com.xanderai.lumaplayer.data.model.DEFAULT_TAG_COLORS
import com.xanderai.lumaplayer.data.model.HomeSectionId
import com.xanderai.lumaplayer.data.model.PlayEventRecord
import com.xanderai.lumaplayer.data.model.QuickActionId
import com.xanderai.lumaplayer.data.model.ShuffleConfig
import com.xanderai.lumaplayer.data.model.ShuffleMode
import com.xanderai.lumaplayer.data.model.SmartMatchMode
import com.xanderai.lumaplayer.data.model.SmartPlaylist
import com.xanderai.lumaplayer.data.model.SmartRule
import com.xanderai.lumaplayer.data.model.SmartRuleField
import com.xanderai.lumaplayer.data.model.SmartRuleOperator
import com.xanderai.lumaplayer.data.model.StatsPeriod
import com.xanderai.lumaplayer.data.model.TrackPlayStats
import com.xanderai.lumaplayer.data.repository.ListeningStatsEngine
import com.xanderai.lumaplayer.data.repository.SmartPlaylistEngine
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatListenTotal(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return when {
        hours > 0L -> "${hours}h ${mins}m"
        mins > 0L -> "${mins}m ${secs}s"
        else -> "${secs}s"
    }
}

private fun formatShortDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Nunca"
    return runCatching {
        SimpleDateFormat("d MMM HH:mm", Locale("es", "ES")).format(Date(epochMs))
    }.getOrDefault("—")
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "No disponible"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) String.format(Locale.US, "%.2f MB", mb)
    else String.format(Locale.US, "%.0f KB", bytes / 1024.0)
}

@Composable
private fun ExpansionHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(onClick = {
                haptics.tick()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = palette.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        trailing()
    }
}

// =============================================================================
// 1. ETIQUETAS MUSICALES PERSONALIZADAS
// =============================================================================

@Composable
fun TagsManagerScreen(
    tags: List<CustomTag>,
    allTracks: List<AudioTrack>,
    trackTagIdsMap: Map<Long, Set<Long>>,
    onBack: () -> Unit,
    onCreateTag: (String, Long) -> Unit,
    onUpdateTag: (CustomTag) -> Unit,
    onDeleteTag: (Long) -> Unit,
    onPlayTracks: (List<AudioTrack>, Int) -> Unit,
    onShuffleTracks: (List<AudioTrack>) -> Unit,
    onOpenAssignTracks: (List<AudioTrack>) -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    var selectedTagId by remember { mutableStateOf<Long?>(null) }
    var editingTag by remember { mutableStateOf<CustomTag?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var tagToDelete by remember { mutableStateOf<CustomTag?>(null) }

    val selectedTag = tags.find { it.id == selectedTagId }
    val matchingTracks = remember(selectedTagId, allTracks, trackTagIdsMap) {
        if (selectedTagId == null) emptyList()
        else allTracks.filter { trackTagIdsMap[it.id]?.contains(selectedTagId) == true }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ExpansionHeader(
            title = if (selectedTag != null) selectedTag.name else "Etiquetas",
            subtitle = if (selectedTag != null) {
                "${matchingTracks.size} canciones asociadas"
            } else {
                "${tags.size} etiquetas · independientes del género del archivo"
            },
            onBack = {
                if (selectedTag != null) selectedTagId = null else onBack()
            },
            trailing = {
                if (selectedTag == null) {
                    IconButton(onClick = {
                        haptics.tick()
                        showCreateDialog = true
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Nueva etiqueta", tint = palette.accentSecondary)
                    }
                } else {
                    Row {
                        IconButton(onClick = {
                            haptics.tick()
                            editingTag = selectedTag
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar etiqueta", tint = palette.textPrimary)
                        }
                        IconButton(onClick = {
                            haptics.impact()
                            tagToDelete = selectedTag
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar etiqueta", tint = palette.danger)
                        }
                    }
                }
            }
        )

        if (selectedTag == null) {
            if (tags.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Label, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(48.dp))
                        Text(
                            text = "Aún no has creado etiquetas",
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Organiza canciones con Gym, Nostalgia, Anime, Relax, Noche o lo que quieras sin alterar tus archivos.",
                            color = palette.textSecondary,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Crear primera etiqueta")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tags, key = { it.id }) { tag ->
                        val count = allTracks.count { trackTagIdsMap[it.id]?.contains(tag.id) == true }
                        val tagColor = Color(tag.colorHex)
                        LiquidGlassCard(
                            cornerRadius = 18.dp,
                            tier = LumaGlassTier.ROW,
                            enableBackdropBlur = false,
                            onClick = {
                                haptics.tick()
                                selectedTagId = tag.id
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(tagColor.copy(alpha = 0.22f))
                                        .border(1.dp, tagColor.copy(alpha = 0.7f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Label, contentDescription = null, tint = tagColor, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tag.name,
                                        color = palette.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$count ${if (count == 1) "canción" else "canciones"}",
                                        color = palette.textMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                IconButton(onClick = { editingTag = tag }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = palette.textMuted, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { tagToDelete = tag }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = palette.danger.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (matchingTracks.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptics.impact()
                            onPlayTracks(matchingTracks, 0)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reproducir")
                    }
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        tier = LumaGlassTier.ROW,
                        enableBackdropBlur = false,
                        onClick = {
                            haptics.impact()
                            onShuffleTracks(matchingTracks)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Aleatorio", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (matchingTracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay canciones con esta etiqueta todavía. Puedes asignarla desde el menú de cualquier canción o con selección múltiple en Música.",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchingTracks, key = { it.id }) { track ->
                        LiquidGlassCard(
                            cornerRadius = 14.dp,
                            tier = LumaGlassTier.ROW,
                            enableBackdropBlur = false,
                            onClick = {
                                val idx = matchingTracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
                                onPlayTracks(matchingTracks, idx)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkThumbnail(
                                    artUri = track.albumArtUri,
                                    title = track.title,
                                    modifier = Modifier.size(44.dp),
                                    cornerRadius = 10.dp,
                                    targetSizeDp = 44.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${track.artist} · ${formatDuration(track.durationMs)}", color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onOpenAssignTracks(listOf(track)) }) {
                                    Icon(Icons.Rounded.Label, contentDescription = "Editar etiquetas", tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingTag != null) {
        val current = editingTag
        var name by remember(current) { mutableStateOf(current?.name.orEmpty()) }
        var colorHex by remember(current) { mutableLongStateOf(current?.colorHex ?: DEFAULT_TAG_COLORS.first()) }
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingTag = null
            },
            title = { Text(if (current == null) "Nueva etiqueta" else "Editar etiqueta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("Nombre (ej. Gym, Anime, Relax)") }
                    )
                    Text("Color", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DEFAULT_TAG_COLORS.forEach { hex ->
                            val selected = colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = name.trim()
                        if (trimmed.isNotEmpty()) {
                            if (current == null) onCreateTag(trimmed, colorHex)
                            else onUpdateTag(current.copy(name = trimmed, colorHex = colorHex))
                            showCreateDialog = false
                            editingTag = null
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    editingTag = null
                }) { Text("Cancelar") }
            }
        )
    }

    if (tagToDelete != null) {
        val t = tagToDelete!!
        AlertDialog(
            onDismissRequest = { tagToDelete = null },
            title = { Text("Eliminar etiqueta") },
            text = { Text("Se eliminará «${t.name}» de la biblioteca. Tus archivos de música no se verán afectados.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTag(t.id)
                    if (selectedTagId == t.id) selectedTagId = null
                    tagToDelete = null
                }) { Text("Eliminar", color = palette.danger) }
            },
            dismissButton = {
                TextButton(onClick = { tagToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun AssignTagsDialog(
    tracks: List<AudioTrack>,
    allTags: List<CustomTag>,
    trackTagIdsMap: Map<Long, Set<Long>>,
    onDismiss: () -> Unit,
    onCreateTag: (String, Long) -> Unit,
    onSave: (List<Long>, Set<Long>) -> Unit
) {
    val palette = LocalLumaPalette.current
    val initialSelected = remember(tracks, trackTagIdsMap) {
        if (tracks.size == 1) trackTagIdsMap[tracks.first().id].orEmpty()
        else {
            val sets = tracks.map { trackTagIdsMap[it.id].orEmpty() }
            if (sets.isEmpty()) emptySet() else sets.reduce { acc, s -> acc.intersect(s) }
        }
    }
    var selectedTagIds by remember(tracks) { mutableStateOf(initialSelected) }
    var newTagName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (tracks.size == 1) "Etiquetas de la canción"
                else "Etiquetar ${tracks.size} canciones"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it },
                        singleLine = true,
                        label = { Text("Crear nueva") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val trimmed = newTagName.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateTag(trimmed, DEFAULT_TAG_COLORS[allTags.size % DEFAULT_TAG_COLORS.size])
                            newTagName = ""
                        }
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Añadir etiqueta", tint = palette.accentPrimary)
                    }
                }
                if (allTags.isEmpty()) {
                    Text("Crea tu primera etiqueta arriba.", fontSize = 12.sp, color = palette.textMuted)
                } else {
                    allTags.forEach { tag ->
                        val checked = tag.id in selectedTagIds
                        val color = Color(tag.colorHex)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (checked) color.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable {
                                    selectedTagIds = if (checked) selectedTagIds - tag.id else selectedTagIds + tag.id
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedTagIds = if (checked) selectedTagIds - tag.id else selectedTagIds + tag.id
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(tag.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(tracks.map { it.id }, selectedTagIds)
                onDismiss()
            }) { Text("Aplicar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// =============================================================================
// 2. LISTAS INTELIGENTES
// =============================================================================

@Composable
fun SmartPlaylistsScreen(
    smartPlaylists: List<SmartPlaylist>,
    allTracks: List<AudioTrack>,
    tags: List<CustomTag>,
    trackTagIdsMap: Map<Long, Set<Long>>,
    trackStatsMap: Map<Long, TrackPlayStats>,
    onBack: () -> Unit,
    onCreateSmartPlaylist: (String, SmartMatchMode, List<SmartRule>) -> Unit,
    onUpdateSmartPlaylist: (SmartPlaylist) -> Unit,
    onDeleteSmartPlaylist: (Long) -> Unit,
    onPlayTracks: (List<AudioTrack>, Int) -> Unit,
    onShuffleTracks: (List<AudioTrack>) -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val tagsById = remember(tags) { tags.associateBy { it.id } }

    var editingPlaylist by remember { mutableStateOf<SmartPlaylist?>(null) }
    var showCreator by remember { mutableStateOf(false) }
    var selectedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var toDelete by remember { mutableStateOf<SmartPlaylist?>(null) }

    val selectedPlaylist = smartPlaylists.find { it.id == selectedPlaylistId }
    val selectedMatches = remember(selectedPlaylist, allTracks, trackTagIdsMap, tagsById, trackStatsMap) {
        if (selectedPlaylist == null) emptyList()
        else SmartPlaylistEngine.evaluate(selectedPlaylist, allTracks, trackTagIdsMap, tagsById, trackStatsMap)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ExpansionHeader(
            title = selectedPlaylist?.name ?: "Listas inteligentes",
            subtitle = if (selectedPlaylist != null) {
                "${selectedMatches.size} coincidencias · actualización en vivo"
            } else {
                "Reglas automáticas sin IA ni servicios externos"
            },
            onBack = {
                if (selectedPlaylist != null) selectedPlaylistId = null else onBack()
            },
            trailing = {
                if (selectedPlaylist == null) {
                    IconButton(onClick = {
                        haptics.tick()
                        showCreator = true
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Nueva lista inteligente", tint = palette.accentSecondary)
                    }
                } else {
                    Row {
                        IconButton(onClick = { editingPlaylist = selectedPlaylist }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar reglas", tint = palette.textPrimary)
                        }
                        IconButton(onClick = { toDelete = selectedPlaylist }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = palette.danger)
                        }
                    }
                }
            }
        )

        if (selectedPlaylist == null) {
            if (smartPlaylists.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(48.dp))
                        Text("Crea listas automáticas", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Combina artista, álbum, género, año, duración, etiquetas, fecha o reproducciones con reglas Todas / Cualquiera.",
                            color = palette.textSecondary,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = { showCreator = true },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Crear lista inteligente")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(smartPlaylists, key = { it.id }) { pl ->
                        val matches = SmartPlaylistEngine.evaluate(pl, allTracks, trackTagIdsMap, tagsById, trackStatsMap)
                        LiquidGlassCard(
                            cornerRadius = 18.dp,
                            tier = LumaGlassTier.ROW,
                            enableBackdropBlur = false,
                            onClick = {
                                haptics.tick()
                                selectedPlaylistId = pl.id
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.accentPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${matches.size} canciones · ${pl.rules.size} reglas (${if (pl.matchMode == SmartMatchMode.ALL) "Todas" else "Cualquiera"})",
                                        color = palette.textMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (matches.isNotEmpty()) onPlayTracks(matches, 0)
                                    }
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Reproducir", tint = palette.accentSecondary)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (selectedMatches.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onPlayTracks(selectedMatches, 0) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reproducir")
                    }
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        tier = LumaGlassTier.ROW,
                        enableBackdropBlur = false,
                        onClick = { onShuffleTracks(selectedMatches) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Aleatorio", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedMatches, key = { it.id }) { track ->
                    LiquidGlassCard(
                        cornerRadius = 14.dp,
                        tier = LumaGlassTier.ROW,
                        enableBackdropBlur = false,
                        onClick = {
                            val idx = selectedMatches.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
                            onPlayTracks(selectedMatches, idx)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ArtworkThumbnail(track.albumArtUri, track.title, Modifier.size(44.dp), 10.dp, 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} · ${track.album}", color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreator || editingPlaylist != null) {
        SmartPlaylistEditorDialog(
            initial = editingPlaylist,
            allTracks = allTracks,
            tagsById = tagsById,
            trackTagIdsMap = trackTagIdsMap,
            trackStatsMap = trackStatsMap,
            onDismiss = {
                showCreator = false
                editingPlaylist = null
            },
            onSave = { name, matchMode, rules ->
                val current = editingPlaylist
                if (current == null) onCreateSmartPlaylist(name, matchMode, rules)
                else onUpdateSmartPlaylist(current.copy(name = name, matchMode = matchMode, rules = rules))
                showCreator = false
                editingPlaylist = null
            }
        )
    }

    if (toDelete != null) {
        val pl = toDelete!!
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Eliminar lista inteligente") },
            text = { Text("Se eliminará «${pl.name}». Tus canciones seguirán intactas.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSmartPlaylist(pl.id)
                    if (selectedPlaylistId == pl.id) selectedPlaylistId = null
                    toDelete = null
                }) { Text("Eliminar", color = palette.danger) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SmartPlaylistEditorDialog(
    initial: SmartPlaylist?,
    allTracks: List<AudioTrack>,
    tagsById: Map<Long, CustomTag>,
    trackTagIdsMap: Map<Long, Set<Long>>,
    trackStatsMap: Map<Long, TrackPlayStats>,
    onDismiss: () -> Unit,
    onSave: (String, SmartMatchMode, List<SmartRule>) -> Unit
) {
    val palette = LocalLumaPalette.current
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var matchMode by remember(initial) { mutableStateOf(initial?.matchMode ?: SmartMatchMode.ALL) }
    val rules = remember(initial) {
        mutableStateListOf<SmartRule>().apply {
            if (initial != null && initial.rules.isNotEmpty()) addAll(initial.rules)
            else add(SmartRule(SmartRuleField.ARTIST, SmartRuleOperator.CONTAINS, ""))
        }
    }

    val previewCount = remember(name, matchMode, rules.toList(), allTracks, trackTagIdsMap, trackStatsMap) {
        val probe = SmartPlaylist(0L, name, matchMode, rules.toList())
        SmartPlaylistEngine.evaluate(probe, allTracks, trackTagIdsMap, tagsById, trackStatsMap).size
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) "Nueva lista inteligente" else "Editar lista inteligente",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmartMatchMode.entries.forEach { mode ->
                        val active = matchMode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) palette.accentPrimary.copy(alpha = 0.25f) else palette.glassSurface)
                                .border(1.dp, if (active) palette.accentSecondary else palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                .clickable { matchMode = mode }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (mode == SmartMatchMode.ALL) "Todas (Y)" else "Cualquiera (O)",
                                color = if (active) palette.textPrimary else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Text(
                    text = "Vista previa: $previewCount canciones coinciden",
                    color = palette.accentSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rules.forEachIndexed { idx, rule ->
                        var fieldMenuOpen by remember(idx) { mutableStateOf(false) }
                        var opMenuOpen by remember(idx) { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.glassSurface)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(8.dp))
                                            .clickable { fieldMenuOpen = true }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(rule.field.label, color = palette.textPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(expanded = fieldMenuOpen, onDismissRequest = { fieldMenuOpen = false }) {
                                        SmartRuleField.entries.forEach { f ->
                                            DropdownMenuItem(
                                                text = { Text(f.label) },
                                                onClick = {
                                                    fieldMenuOpen = false
                                                    rules[idx] = rule.copy(
                                                        field = f,
                                                        operator = if (f.isNumeric) SmartRuleOperator.GREATER_OR_EQUAL else SmartRuleOperator.CONTAINS
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(8.dp))
                                            .clickable { opMenuOpen = true }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(rule.operator.label, color = palette.textPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(expanded = opMenuOpen, onDismissRequest = { opMenuOpen = false }) {
                                        SmartRuleOperator.entries.forEach { op ->
                                            DropdownMenuItem(
                                                text = { Text(op.label) },
                                                onClick = {
                                                    opMenuOpen = false
                                                    rules[idx] = rule.copy(operator = op)
                                                }
                                            )
                                        }
                                    }
                                }
                                if (rules.size > 1) {
                                    IconButton(
                                        onClick = { rules.removeAt(idx) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Quitar regla", tint = palette.danger, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = rule.value,
                                onValueChange = { rules[idx] = rule.copy(value = it) },
                                singleLine = true,
                                label = { Text(if (rule.field.isNumeric) "Número" else "Texto / valor") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    TextButton(onClick = {
                        rules.add(SmartRule(SmartRuleField.GENRE, SmartRuleOperator.CONTAINS, ""))
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Añadir condición")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmed = name.trim()
                            if (trimmed.isNotEmpty() && rules.isNotEmpty()) {
                                onSave(trimmed, matchMode, rules.toList())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

// =============================================================================
// 3. ESTADÍSTICAS PERSONALES AVANZADAS
// =============================================================================

@Composable
fun ListeningStatsScreen(
    allTracks: List<AudioTrack>,
    playEvents: List<PlayEventRecord>,
    onBack: () -> Unit,
    onPlayTracks: (List<AudioTrack>, Int) -> Unit,
    onClearStats: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    var period by remember { mutableStateOf(StatsPeriod.WEEK) }
    var tab by remember { mutableStateOf("RESUMEN") }
    var confirmClear by remember { mutableStateOf(false) }

    val summary = remember(period, allTracks, playEvents) {
        ListeningStatsEngine.buildSummary(period, allTracks, playEvents)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ExpansionHeader(
            title = "Estadísticas",
            subtitle = "Datos reales locales · YouTube separado",
            onBack = onBack,
            trailing = {
                if (playEvents.isNotEmpty()) {
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Reiniciar historial", tint = palette.danger.copy(alpha = 0.85f))
                    }
                }
            }
        )

        // Period selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(StatsPeriod.entries) { p ->
                val active = period == p
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) palette.accentPrimary.copy(alpha = 0.25f) else palette.glassSurface)
                        .border(1.dp, if (active) palette.accentSecondary else palette.glassSubtleBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.tick()
                            period = p
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(p.label, color = if (active) palette.textPrimary else palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Sub-tabs
        val tabs = listOf("RESUMEN" to "Resumen", "ARTISTAS" to "Artistas", "HISTORIAL" to "Historial", "ONLINE" to "YouTube")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { (key, label) ->
                val active = tab == key
                Text(
                    text = label,
                    color = if (active) palette.accentSecondary else palette.textMuted,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { tab = key }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tab) {
                "RESUMEN" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatMetricCard("Tiempo local", formatListenTotal(summary.totalLocalListenMs), "${summary.totalLocalPlays} reproduc.", Modifier.weight(1f))
                            StatMetricCard("YouTube", formatListenTotal(summary.totalOnlineListenMs), "${summary.totalOnlinePlays} sesiones", Modifier.weight(1f))
                        }
                    }
                    item {
                        Text("Canciones más escuchadas", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (summary.topTracks.isEmpty()) {
                        item {
                            EmptyStatsHint("Todavía no hay escuchas locales en este periodo. Reproduce música y se registrarán automáticamente.")
                        }
                    } else {
                        items(summary.topTracks.take(12), key = { "top_${it.track.id}" }) { stat ->
                            LiquidGlassCard(
                                cornerRadius = 14.dp,
                                tier = LumaGlassTier.ROW,
                                enableBackdropBlur = false,
                                onClick = {
                                    val list = summary.topTracks.map { it.track }
                                    val idx = list.indexOfFirst { it.id == stat.track.id }.coerceAtLeast(0)
                                    onPlayTracks(list, idx)
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArtworkThumbnail(stat.track.albumArtUri, stat.track.title, Modifier.size(42.dp), 10.dp, 42.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(stat.track.title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${stat.track.artist} · ${formatListenTotal(stat.totalListenMs)}", color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
                                    }
                                    Text("${stat.playCount}×", color = palette.accentSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (summary.topAlbums.isNotEmpty()) {
                        item {
                            Text("Álbumes favoritos", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                        items(summary.topAlbums.take(6), key = { "alb_${it.album}_${it.artist}" }) { alb ->
                            LiquidGlassCard(cornerRadius = 14.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(alb.album, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(alb.artist, color = palette.textMuted, fontSize = 12.sp, maxLines = 1)
                                    }
                                    Text("${alb.playCount}× · ${formatListenTotal(alb.totalListenMs)}", color = palette.textSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    if (summary.leastPlayedTracks.isNotEmpty()) {
                        item {
                            Text("Menos escuchadas", color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                        items(summary.leastPlayedTracks.take(6), key = { "least_${it.track.id}" }) { stat ->
                            LiquidGlassCard(
                                cornerRadius = 14.dp,
                                tier = LumaGlassTier.ROW,
                                enableBackdropBlur = false,
                                onClick = { onPlayTracks(listOf(stat.track), 0) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(stat.track.title, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(stat.track.artist, color = palette.textMuted, fontSize = 11.sp, maxLines = 1)
                                    }
                                    Text("${stat.playCount}×", color = palette.textMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                "ARTISTAS" -> {
                    if (summary.topArtists.isEmpty()) {
                        item { EmptyStatsHint("Sin datos de artistas en este periodo.") }
                    } else {
                        items(summary.topArtists, key = { "art_${it.artist}" }) { art ->
                            LiquidGlassCard(cornerRadius = 14.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(art.artist, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Text("${(art.shareFraction * 100).toInt()}% · ${art.playCount}×", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(palette.glassSubtleBorder)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(art.shareFraction.coerceIn(0.03f, 1f))
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(palette.accentPrimary)
                                        )
                                    }
                                    Text(formatListenTotal(art.totalListenMs), color = palette.textMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                "HISTORIAL" -> {
                    if (summary.recentLocalHistory.isEmpty()) {
                        item { EmptyStatsHint("No hay historial local reciente en este periodo.") }
                    } else {
                        items(summary.recentLocalHistory, key = { "ev_${it.id}" }) { ev ->
                            LiquidGlassCard(cornerRadius = 14.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ev.titleSnapshot, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${ev.artistSnapshot} · ${formatListenTotal(ev.listenedMs)}", color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
                                    }
                                    Text(formatShortDate(ev.playedAt), color = palette.textMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                "ONLINE" -> {
                    if (summary.recentOnlineHistory.isEmpty()) {
                        item { EmptyStatsHint("Sin reproducciones registradas desde YouTube en este periodo. Se guardan aparte de tus archivos locales.") }
                    } else {
                        items(summary.recentOnlineHistory, key = { "on_${it.id}" }) { ev ->
                            LiquidGlassCard(cornerRadius = 14.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ev.titleSnapshot, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${ev.artistSnapshot} · ${formatListenTotal(ev.listenedMs)}", color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
                                    }
                                    Text(formatShortDate(ev.playedAt), color = palette.textMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Reiniciar estadísticas") },
            text = { Text("Se borrarán todos los registros de escucha locales y de YouTube. Tus canciones y playlists no cambiarán.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearStats()
                    confirmClear = false
                }) { Text("Reiniciar", color = palette.danger) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun StatMetricCard(label: String, value: String, footnote: String, modifier: Modifier = Modifier) {
    val palette = LocalLumaPalette.current
    LiquidGlassCard(modifier = modifier, cornerRadius = 18.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = palette.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(value, color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(footnote, color = palette.accentSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmptyStatsHint(text: String) {
    val palette = LocalLumaPalette.current
    LiquidGlassCard(cornerRadius = 16.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = palette.textMuted)
            Text(text, color = palette.textSecondary, fontSize = 12.sp)
        }
    }
}

// =============================================================================
// 4. MODO ALEATORIO AVANZADO + LISTA NEGRA
// =============================================================================

@Composable
fun ShuffleAndBlacklistDialog(
    config: ShuffleConfig,
    blacklist: List<AudioBlacklistEntry>,
    onDismiss: () -> Unit,
    onUpdateConfig: (ShuffleConfig) -> Unit,
    onRemoveBlacklistEntry: (String) -> Unit
) {
    val palette = LocalLumaPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 650.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aleatorio y exclusiones", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = palette.textMuted)
                    }
                }

                Text("Modo de mezcla", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                ShuffleMode.entries.forEach { mode ->
                    val selected = config.mode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.accentPrimary.copy(alpha = 0.2f) else palette.glassSurface)
                            .border(1.dp, if (selected) palette.accentSecondary else palette.glassSubtleBorder, RoundedCornerShape(12.dp))
                            .clickable { onUpdateConfig(config.copy(mode = mode)) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.label, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(mode.subtitle, color = palette.textMuted, fontSize = 11.sp)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentSecondary)
                        }
                    }
                }

                HorizontalDivider(color = palette.glassSubtleBorder)
                Text("Preferencias del aleatorio inteligente", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                ExpansionToggleRow("Evitar canciones recientes", config.avoidRecent) { onUpdateConfig(config.copy(avoidRecent = it)) }
                ExpansionToggleRow("Reducir mismo artista seguido", config.reduceSameArtist) { onUpdateConfig(config.copy(reduceSameArtist = it)) }
                ExpansionToggleRow("Evitar repetir en la sesión", config.noRepeatSession) { onUpdateConfig(config.copy(noRepeatSession = it)) }
                ExpansionToggleRow("Priorizar menos escuchadas", config.prioritizeLeastPlayed) { onUpdateConfig(config.copy(prioritizeLeastPlayed = it)) }

                HorizontalDivider(color = palette.glassSubtleBorder)
                Text("Exclusiones (${blacklist.size})", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Solo se excluyen de la reproducción aleatoria y shuffle por álbum. Nunca se borran ni se mueven archivos.",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
                if (blacklist.isEmpty()) {
                    Text("No hay canciones ni artistas excluidos.", color = palette.textSecondary, fontSize = 12.sp)
                } else {
                    blacklist.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.glassSurface)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = palette.danger, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.label, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(entry.targetType.label, color = palette.textMuted, fontSize = 10.sp)
                            }
                            TextButton(onClick = { onRemoveBlacklistEntry(entry.entryKey) }) {
                                Text("Restaurar", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpansionToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.accentPrimary)
        )
    }
}

// =============================================================================
// 5. EDICIÓN AVANZADA DE METADATOS POR LOTES
// =============================================================================

@Composable
fun BatchMetadataEditorDialog(
    tracks: List<AudioTrack>,
    onDismiss: () -> Unit,
    onApply: (BatchMetadataUpdate, Uri?) -> Unit
) {
    val palette = LocalLumaPalette.current
    var applyArtist by remember { mutableStateOf(false) }
    var newArtist by remember { mutableStateOf("") }
    var applyAlbum by remember { mutableStateOf(false) }
    var newAlbum by remember { mutableStateOf("") }
    var applyGenre by remember { mutableStateOf(false) }
    var newGenre by remember { mutableStateOf("") }
    var applyYear by remember { mutableStateOf(false) }
    var newYearText by remember { mutableStateOf("") }
    var selectedCoverUri by remember { mutableStateOf<Uri?>(null) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) selectedCoverUri = uri
    }

    val parsedYear = newYearText.toIntOrNull()?.takeIf { it in 1900..2100 }
    val update = BatchMetadataUpdate(
        applyArtist = applyArtist,
        newArtist = newArtist.trim(),
        applyAlbum = applyAlbum,
        newAlbum = newAlbum.trim(),
        applyGenre = applyGenre,
        newGenre = newGenre.trim(),
        applyYear = applyYear,
        newYear = parsedYear
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 650.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Editar ${tracks.size} canciones", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Marca solo los campos que deseas actualizar. Los demás quedarán intactos. Se guarda en Aureo Player respetando permisos de almacenamiento.",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )

                BatchFieldRow("Artista", applyArtist, { applyArtist = it }, newArtist, { newArtist = it })
                BatchFieldRow("Álbum", applyAlbum, { applyAlbum = it }, newAlbum, { newAlbum = it })
                BatchFieldRow("Género", applyGenre, { applyGenre = it }, newGenre, { newGenre = it })
                BatchFieldRow("Año (ej. 2024)", applyYear, { applyYear = it }, newYearText, { newYearText = it.filter { c -> c.isDigit() }.take(4) })

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glassSurface)
                        .clickable { coverPicker.launch("image/*") }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = palette.accentSecondary)
                    Text(
                        text = if (selectedCoverUri != null) "Portada seleccionada para el lote" else "Añadir portada común (opcional)",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedCoverUri != null) {
                        IconButton(onClick = { selectedCoverUri = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Quitar", tint = palette.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                if (update.hasAnyFieldSelected || selectedCoverUri != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.12f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Vista previa de cambios", color = palette.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (applyArtist) Text("• Artista → ${update.newArtist.ifBlank { "(vacío)" }}", color = palette.textPrimary, fontSize = 11.sp)
                        if (applyAlbum) Text("• Álbum → ${update.newAlbum.ifBlank { "(vacío)" }}", color = palette.textPrimary, fontSize = 11.sp)
                        if (applyGenre) Text("• Género → ${update.newGenre.ifBlank { "(vacío)" }}", color = palette.textPrimary, fontSize = 11.sp)
                        if (applyYear) Text("• Año → ${update.newYear?.toString() ?: "(sin año)"}", color = palette.textPrimary, fontSize = 11.sp)
                        if (selectedCoverUri != null) Text("• Portada → imagen seleccionada", color = palette.textPrimary, fontSize = 11.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onApply(update, selectedCoverUri)
                            onDismiss()
                        },
                        enabled = update.hasAnyFieldSelected || selectedCoverUri != null,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                    ) { Text("Aplicar a ${tracks.size}") }
                }
            }
        }
    }
}

@Composable
private fun BatchFieldRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        OutlinedTextField(
            value = value,
            onValueChange = {
                if (!checked) onCheckedChange(true)
                onValueChange(it)
            },
            singleLine = true,
            enabled = true,
            label = { Text(label) },
            modifier = Modifier.weight(1f)
        )
    }
}

// =============================================================================
// 6. INFORMACIÓN TÉCNICA DE CALIDAD DE AUDIO
// =============================================================================

@Composable
fun AudioTechInfoDialog(
    track: AudioTrack,
    loadInfo: suspend (AudioTrack) -> AudioTechnicalInfo,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    var info by remember(track.id) { mutableStateOf<AudioTechnicalInfo?>(null) }

    LaunchedEffect(track.id) {
        info = loadInfo(track)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accentSecondary)
                Text("Calidad técnica", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            val loaded = info
            if (loaded == null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text("Analizando archivo real...", fontSize = 13.sp)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(track.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${track.artist} · ${track.album}", fontSize = 12.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    HorizontalDivider(color = palette.glassSubtleBorder)
                    TechInfoRow("Formato / contenedor", loaded.formatLabel)
                    TechInfoRow("MIME", loaded.mimeType)
                    TechInfoRow("Códec", loaded.codecLabel ?: "No disponible")
                    TechInfoRow("Bitrate", loaded.bitrateKbps?.let { "$it kbps" } ?: "No disponible")
                    TechInfoRow("Frecuencia de muestreo", loaded.sampleRateHz?.let { "$it Hz" } ?: "No disponible")
                    TechInfoRow("Profundidad de bits", loaded.bitDepth?.let { "$it bits" } ?: "No disponible")
                    TechInfoRow("Canales", loaded.channelDescription ?: "No disponible")
                    TechInfoRow("Duración", formatDuration(loaded.durationMs))
                    TechInfoRow("Tamaño", formatFileSize(loaded.sizeBytes))
                    TechInfoRow(
                        "ReplayGain (pista)",
                        loaded.replayGainTrackDb?.let { String.format(Locale.US, "%+.2f dB", it) } ?: "No presente en el archivo"
                    )
                    TechInfoRow(
                        "ReplayGain (álbum)",
                        loaded.replayGainAlbumDb?.let { String.format(Locale.US, "%+.2f dB", it) } ?: "No presente en el archivo"
                    )
                    TechInfoRow(
                        "Origen de datos",
                        if (loaded.determinedFromFile) "Leído del archivo local" else "Parcial (archivo no accesible)"
                    )
                    if (loaded.filePath.isNotBlank()) {
                        Text("Ruta: ${loaded.filePath}", fontSize = 10.sp, color = palette.textMuted)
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
private fun TechInfoRow(label: String, value: String) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 12.sp, color = palette.textMuted, modifier = Modifier.weight(0.48f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.52f))
    }
}

// =============================================================================
// 7. AUDIOLIBRO / MARCADORES
// =============================================================================

@Composable
fun AudiobookBookmarksDialog(
    trackTitle: String,
    currentPositionMs: Long,
    speed: Float,
    bookmarks: List<AudiobookBookmark>,
    onDismiss: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onAddBookmark: (Long, String) -> Unit,
    onDeleteBookmark: (Long) -> Unit
) {
    val palette = LocalLumaPalette.current
    var note by remember { mutableStateOf("") }
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.accentSecondary)
                        Text("Audiolibro y marcadores", color = palette.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = palette.textMuted)
                    }
                }
                Text(trackTitle, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SkipChip("-30s", Icons.Rounded.FastRewind) { onSeekBy(-30_000L) }
                    SkipChip("-15s", Icons.Rounded.FastRewind) { onSeekBy(-15_000L) }
                    SkipChip("+15s", Icons.Rounded.FastForward) { onSeekBy(15_000L) }
                    SkipChip("+30s", Icons.Rounded.FastForward) { onSeekBy(30_000L) }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    speeds.forEach { sp ->
                        val active = kotlin.math.abs(speed - sp) < 0.05f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) palette.accentPrimary.copy(alpha = 0.25f) else palette.glassSurface)
                                .border(1.dp, if (active) palette.accentSecondary else palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                .clickable { onChangeSpeed(sp) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("${sp}×", color = if (active) palette.textPrimary else palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                HorizontalDivider(color = palette.glassSubtleBorder)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        singleLine = true,
                        label = { Text("Nota en ${formatDuration(currentPositionMs)}") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddBookmark(currentPositionMs, note.trim())
                            note = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                    ) { Text("Guardar") }
                }

                if (bookmarks.isEmpty()) {
                    Text("Aún no hay marcadores en este audio.", color = palette.textMuted, fontSize = 12.sp)
                } else {
                    bookmarks.forEach { bm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.glassSurface)
                                .clickable {
                                    onSeekTo(bm.positionMs)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDuration(bm.positionMs),
                                color = palette.accentSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(54.dp)
                            )
                            Text(
                                text = bm.note.ifBlank { "Marcador" },
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteBookmark(bm.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = palette.danger, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkipChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glassSurface)
            .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(14.dp))
        Text(label, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// =============================================================================
// 8. PERSONALIZAR INICIO Y ACCIONES RÁPIDAS
// =============================================================================

@Composable
fun HomeLayoutCustomizerDialog(
    sectionOrder: List<HomeSectionId>,
    hiddenSections: Set<HomeSectionId>,
    onDismiss: () -> Unit,
    onUpdateOrder: (List<HomeSectionId>) -> Unit,
    onUpdateHidden: (Set<HomeSectionId>) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 600.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Distribución de Inicio", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onRestoreDefaults) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restaurar", tint = palette.accentSecondary)
                    }
                }
                Text("Reordena u oculta secciones de la pantalla principal. No afecta a tu tema visual.", color = palette.textMuted, fontSize = 11.sp)

                sectionOrder.forEachIndexed { idx, section ->
                    val hidden = section in hiddenSections
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassSurface)
                            .border(BorderStroke(1.dp, palette.glassSubtleBorder), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(section.label, color = if (hidden) palette.textMuted else palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(section.subtitle, color = palette.textMuted, fontSize = 10.sp)
                        }
                        IconButton(
                            onClick = {
                                val next = sectionOrder.toMutableList()
                                if (idx > 0) {
                                    val tmp = next[idx - 1]
                                    next[idx - 1] = next[idx]
                                    next[idx] = tmp
                                    onUpdateOrder(next)
                                }
                            },
                            enabled = idx > 0,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Subir", tint = if (idx > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = {
                                val next = sectionOrder.toMutableList()
                                if (idx < next.lastIndex) {
                                    val tmp = next[idx + 1]
                                    next[idx + 1] = next[idx]
                                    next[idx] = tmp
                                    onUpdateOrder(next)
                                }
                            },
                            enabled = idx < sectionOrder.lastIndex,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Bajar", tint = if (idx < sectionOrder.lastIndex) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = {
                                onUpdateHidden(if (hidden) hiddenSections - section else hiddenSections + section)
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (hidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (hidden) "Mostrar" else "Ocultar",
                                tint = if (hidden) palette.textMuted else palette.accentSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onRestoreDefaults) { Text("Restaurar") }
                    TextButton(onClick = onDismiss) { Text("Listo") }
                }
            }
        }
    }
}

@Composable
fun QuickActionsCustomizerDialog(
    enabledActions: List<QuickActionId>,
    onDismiss: () -> Unit,
    onUpdateActions: (List<QuickActionId>) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val allOrdered = remember(enabledActions) {
        enabledActions + QuickActionId.entries.filter { it !in enabledActions }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp),
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Acciones rápidas", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onRestoreDefaults) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restaurar", tint = palette.accentSecondary)
                    }
                }
                Text("Activa y ordena los accesos directos visibles en Inicio.", color = palette.textMuted, fontSize = 11.sp)

                allOrdered.forEach { action ->
                    val enabledIdx = enabledActions.indexOf(action)
                    val isEnabled = enabledIdx >= 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isEnabled) palette.accentPrimary.copy(alpha = 0.14f) else palette.glassSurface)
                            .clickable {
                                val next = if (isEnabled) enabledActions - action else enabledActions + action
                                onUpdateActions(next)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isEnabled,
                            onCheckedChange = {
                                val next = if (isEnabled) enabledActions - action else enabledActions + action
                                onUpdateActions(next)
                            }
                        )
                        Text(action.label, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        if (isEnabled) {
                            IconButton(
                                onClick = {
                                    if (enabledIdx > 0) {
                                        val next = enabledActions.toMutableList()
                                        val tmp = next[enabledIdx - 1]
                                        next[enabledIdx - 1] = next[enabledIdx]
                                        next[enabledIdx] = tmp
                                        onUpdateActions(next)
                                    }
                                },
                                enabled = enabledIdx > 0,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Subir", tint = if (enabledIdx > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f), modifier = Modifier.size(15.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (enabledIdx < enabledActions.lastIndex) {
                                        val next = enabledActions.toMutableList()
                                        val tmp = next[enabledIdx + 1]
                                        next[enabledIdx + 1] = next[enabledIdx]
                                        next[enabledIdx] = tmp
                                        onUpdateActions(next)
                                    }
                                },
                                enabled = enabledIdx < enabledActions.lastIndex,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Bajar", tint = if (enabledIdx < enabledActions.lastIndex) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f), modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onRestoreDefaults) { Text("Restaurar") }
                    TextButton(onClick = onDismiss) { Text("Listo") }
                }
            }
        }
    }
}
