package com.xanderai.lumaplayer.studio.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.VideoItem
import com.xanderai.lumaplayer.studio.data.StudioProjectRepository
import com.xanderai.lumaplayer.studio.engine.StudioGlPreviewView
import com.xanderai.lumaplayer.studio.engine.StudioPreviewController
import com.xanderai.lumaplayer.studio.engine.StudioVideoExporter
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioExportState
import com.xanderai.lumaplayer.studio.model.StudioMissingSources
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.studio.model.StudioTimelineMath
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.screens.AureoCyan
import com.xanderai.lumaplayer.ui.screens.AureoGoldLight
import com.xanderai.lumaplayer.ui.screens.AureoGoldRich
import com.xanderai.lumaplayer.ui.screens.AureoMint
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class StudioToolTab(val label: String) {
    CLIPS("Clips"),
    AUDIO("Audio"),
    ADJUST("Ajustes"),
    FILTERS("Filtros"),
    SPEED("Velocidad")
}

@Composable
fun StudioEditorScreen(
    projectId: String?,
    initialVideoId: Long?,
    studioRepository: StudioProjectRepository,
    studioExporter: StudioVideoExporter,
    videos: List<VideoItem>,
    audioTracks: List<AudioTrack>,
    onBack: () -> Unit,
    onExportCompletedOpenVideos: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val haptics = rememberLumaHaptics()
    val scope = rememberCoroutineScope()

    var project by remember { mutableStateOf<StudioProject?>(null) }
    var selectedClipIdx by remember { mutableIntStateOf(0) }
    var activeTab by remember { mutableStateOf(StudioToolTab.CLIPS) }
    var missingSources by remember { mutableStateOf(StudioMissingSources()) }

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf("") }
    var showAddClipLibraryPicker by remember { mutableStateOf(false) }
    var showAudioLibraryPicker by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var relinkTargetClipId by remember { mutableStateOf<String?>(null) }
    var noticeText by remember { mutableStateOf<String?>(null) }

    val previewController = remember(context) { StudioPreviewController(context) }
    val previewState by previewController.uiState.collectAsState()
    val exportState by studioExporter.exportState.collectAsState()

    DisposableEffect(previewController) {
        onDispose { previewController.release() }
    }

    // Load project or bootstrap from initialVideoId
    LaunchedEffect(projectId, initialVideoId) {
        val loaded = when {
            !projectId.isNullOrBlank() -> studioRepository.getProject(projectId)
            initialVideoId != null && initialVideoId > 0L -> {
                val vid = videos.firstOrNull { it.id == initialVideoId }
                if (vid != null) studioRepository.createProjectFromVideo(vid)
                else studioRepository.createEmptyProject()
            }
            else -> studioRepository.createEmptyProject()
        } ?: studioRepository.createEmptyProject()
        project = loaded
        selectedClipIdx = if (loaded.clips.isNotEmpty()) 0 else -1
        missingSources = studioRepository.validateProjectSources(loaded)
        previewController.syncProject(loaded)
    }

    // Auto-persist changes debounced cleanly
    LaunchedEffect(project) {
        val cur = project ?: return@LaunchedEffect
        previewController.syncProject(cur)
        delay(220L)
        studioRepository.saveProject(cur)
        missingSources = studioRepository.validateProjectSources(cur)
    }

    fun updateProject(transform: (StudioProject) -> StudioProject) {
        val cur = project ?: return
        val updated = transform(cur)
        project = updated
        if (updated.clips.isEmpty()) {
            selectedClipIdx = -1
        } else if (selectedClipIdx !in updated.clips.indices) {
            selectedClipIdx = updated.clips.lastIndex.coerceAtLeast(0)
        }
    }

    val externalVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val newClip = studioRepository.buildClipFromUri(uri)
                if (newClip != null) {
                    val relinkId = relinkTargetClipId
                    relinkTargetClipId = null
                    updateProject { p ->
                        if (relinkId != null) {
                            p.copy(clips = p.clips.map { if (it.id == relinkId) newClip.copy(id = it.id) else it })
                        } else {
                            p.copy(clips = p.clips + newClip)
                        }
                    }
                    if (selectedClipIdx < 0) selectedClipIdx = 0
                } else {
                    relinkTargetClipId = null
                    noticeText = "No se pudo leer el archivo de vídeo seleccionado."
                }
            }
        } else {
            relinkTargetClipId = null
        }
    }

    val externalAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val item = studioRepository.buildAudioItemFromUri(uri)
                if (item != null) {
                    updateProject { it.copy(audioTrack = item) }
                } else {
                    noticeText = "No se pudo cargar la pista de audio seleccionada."
                }
            }
        }
    }

    BackHandler {
        previewController.pause()
        onBack()
    }

    val currentProject = project
    if (currentProject == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Abriendo Aureo Video Studio...", color = palette.textPrimary)
        }
        return
    }

    val safeClipIdx = selectedClipIdx.coerceIn(0, (currentProject.clips.size - 1).coerceAtLeast(0))
    val selectedClip = currentProject.clips.getOrNull(safeClipIdx)
    val placements = remember(currentProject.clips) { StudioTimelineMath.placements(currentProject.clips) }
    val totalDurationMs = remember(currentProject.clips) { StudioTimelineMath.totalDurationMs(currentProject.clips) }
    val canSplitAtPlayhead = remember(currentProject.clips, previewState.playheadMs) {
        val loc = StudioTimelineMath.locateAt(currentProject.clips, previewState.playheadMs) ?: return@remember false
        (previewState.playheadMs - loc.clipTimelineStartMs) >= 300L &&
            (loc.clipTimelineEndMs - previewState.playheadMs) >= 300L
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        // 1. Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.tick()
                    previewController.pause()
                    onBack()
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Volver", tint = palette.textPrimary)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        renameDraft = currentProject.name
                        showRenameDialog = true
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentProject.name,
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Renombrar",
                    tint = palette.textMuted,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.linearGradient(listOf(AureoGoldLight, AureoGoldRich)))
                    .clickable {
                        haptics.impact()
                        previewController.pause()
                        studioExporter.resetStateIfTerminal()
                        showExportDialog = true
                    }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "Exportar",
                    color = Color(0xFF0A0D12),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Missing source warning banner if needed
        if (missingSources.hasMissing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF3B240D))
                    .border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (missingSources.missingClipIds.isNotEmpty()) {
                        "Falta un vídeo fuente. Toca Re-vincular para recuperarlo o quítalo de la línea."
                    } else {
                        "La música vinculada ya no está accesible. Elige otra canción."
                    },
                    color = Color(0xFFFFE0B2),
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                if (missingSources.missingClipIds.isNotEmpty()) {
                    Text(
                        text = "Re-vincular",
                        color = AureoGoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                relinkTargetClipId = missingSources.missingClipIds.first()
                                externalVideoPicker.launch(arrayOf("video/*"))
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (noticeText != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.glassSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(noticeText.orEmpty(), color = palette.textPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(
                    text = "OK",
                    color = AureoGoldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { noticeText = null }
                )
            }
        }

        // 2. Live GL Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF06090E))
                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (currentProject.clips.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(Icons.Rounded.Movie, contentDescription = null, tint = AureoGoldLight.copy(alpha = 0.7f), modifier = Modifier.size(36.dp))
                    Text(
                        text = "Línea de tiempo vacía",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.linearGradient(listOf(AureoGoldLight, AureoGoldRich)))
                            .clickable { showAddClipLibraryPicker = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Añadir vídeo", color = Color(0xFF0B0E13), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                StudioGlPreviewView(
                    adjustments = currentProject.adjustments,
                    videoAspectRatio = previewState.activeClipAspectRatio,
                    fallbackRotationDeg = previewState.activeClipRotationDeg,
                    onVideoSurfaceAvailable = { surf -> previewController.attachVideoSurface(surf) },
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { previewController.togglePlayPause() }
                )

                // Subtle spec chip in top-right of preview
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.56f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    val speedStr = selectedClip?.let { "${it.safeSpeed}x" } ?: "1.0x"
                    Text(
                        text = "${currentProject.exportConfig.resolution.label} · $speedStr",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 3. Transport Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatDuration(previewState.playheadMs)} / ${formatDuration(totalDurationMs)}",
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "-1s",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.glassSurface)
                        .clickable(enabled = totalDurationMs > 0L) {
                            haptics.tick()
                            previewController.seekTo((previewState.playheadMs - 1000L).coerceAtLeast(0L))
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(AureoGoldLight, AureoGoldRich)))
                        .clickable(enabled = currentProject.clips.isNotEmpty()) {
                            haptics.impact()
                            previewController.togglePlayPause()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (previewState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Reproducir o pausar",
                        tint = Color(0xFF0A0D12),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = "+1s",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.glassSurface)
                        .clickable(enabled = totalDurationMs > 0L) {
                            haptics.tick()
                            previewController.seekTo((previewState.playheadMs + 1000L).coerceAtMost(totalDurationMs))
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }

            // Quick split icon button right on transport bar
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (canSplitAtPlayhead) AureoMint.copy(alpha = 0.20f) else palette.glassSurface.copy(alpha = 0.45f))
                    .border(
                        1.dp,
                        if (canSplitAtPlayhead) AureoMint.copy(alpha = 0.6f) else palette.glassSubtleBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = canSplitAtPlayhead) {
                        haptics.impact()
                        val res = StudioTimelineMath.splitAtPlayhead(
                            clips = currentProject.clips,
                            timelinePosMs = previewState.playheadMs,
                            newIdProvider = { studioRepository.newId() }
                        )
                        if (res != null) {
                            val (updatedClips, rightId) = res
                            updateProject { it.copy(clips = updatedClips) }
                            selectedClipIdx = updatedClips.indexOfFirst { it.id == rightId }.coerceAtLeast(0)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCut,
                    contentDescription = "Dividir",
                    tint = if (canSplitAtPlayhead) AureoMint else palette.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Dividir",
                    color = if (canSplitAtPlayhead) AureoMint else palette.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 4. Multi-Track Interactive Timeline
        LiquidGlassCard(
            cornerRadius = 18.dp,
            tier = LumaGlassTier.BASE,
            modifier = Modifier.fillMaxWidth()
        ) {
            StudioTimelineSection(
                clips = currentProject.clips,
                placements = placements,
                selectedClipIndex = safeClipIdx,
                missingClipIds = missingSources.missingClipIds,
                audioTrack = currentProject.audioTrack,
                missingAudio = missingSources.missingAudio,
                playheadMs = previewState.playheadMs,
                totalDurationMs = totalDurationMs,
                onSeekPlayhead = { targetMs -> previewController.seekTo(targetMs) },
                onSelectClip = { idx ->
                    haptics.tick()
                    selectedClipIdx = idx
                    val p = placements.getOrNull(idx)
                    if (p != null) previewController.seekTo(p.timelineStartMs)
                },
                onAddClipClick = { showAddClipLibraryPicker = true },
                onMusicStripClick = {
                    activeTab = StudioToolTab.AUDIO
                    if (currentProject.audioTrack == null) {
                        showAudioLibraryPicker = true
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 5. Contextual Tool Panel
        LiquidGlassCard(
            cornerRadius = 18.dp,
            strong = true,
            tier = LumaGlassTier.CHROME,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                when (activeTab) {
                    StudioToolTab.CLIPS -> StudioClipsPanel(
                        selectedClip = selectedClip,
                        clipIndex = safeClipIdx,
                        totalClips = currentProject.clips.size,
                        canSplitAtPlayhead = canSplitAtPlayhead,
                        onAddClipFromLibrary = { showAddClipLibraryPicker = true },
                        onAddClipFromFile = {
                            relinkTargetClipId = null
                            externalVideoPicker.launch(arrayOf("video/*"))
                        },
                        onUpdateTrim = { startMs, endMs ->
                            val target = selectedClip ?: return@StudioClipsPanel
                            updateProject { p ->
                                p.copy(
                                    clips = p.clips.map {
                                        if (it.id == target.id) it.copy(trimStartMs = startMs, trimEndMs = endMs) else it
                                    }
                                )
                            }
                        },
                        onSplitAtPlayhead = {
                            val res = StudioTimelineMath.splitAtPlayhead(
                                clips = currentProject.clips,
                                timelinePosMs = previewState.playheadMs,
                                newIdProvider = { studioRepository.newId() }
                            )
                            if (res != null) {
                                val (updatedClips, rightId) = res
                                updateProject { it.copy(clips = updatedClips) }
                                selectedClipIdx = updatedClips.indexOfFirst { it.id == rightId }.coerceAtLeast(0)
                            }
                        },
                        onMoveClip = { dir ->
                            val targetIdx = safeClipIdx + dir
                            if (safeClipIdx in currentProject.clips.indices && targetIdx in currentProject.clips.indices) {
                                val list = currentProject.clips.toMutableList()
                                val item = list.removeAt(safeClipIdx)
                                list.add(targetIdx, item)
                                selectedClipIdx = targetIdx
                                updateProject { it.copy(clips = list) }
                            }
                        },
                        onRemoveClipFromTimeline = {
                            val target = selectedClip ?: return@StudioClipsPanel
                            updateProject { p ->
                                p.copy(clips = p.clips.filterNot { it.id == target.id })
                            }
                        }
                    )

                    StudioToolTab.AUDIO -> StudioAudioPanel(
                        selectedClip = selectedClip,
                        audioTrack = currentProject.audioTrack,
                        totalTimelineDurationMs = totalDurationMs,
                        onSetClipAudio = { vol, muted ->
                            val target = selectedClip ?: return@StudioAudioPanel
                            updateProject { p ->
                                p.copy(
                                    clips = p.clips.map {
                                        if (it.id == target.id) it.copy(originalVolume = vol, originalMuted = muted) else it
                                    }
                                )
                            }
                        },
                        onPickMusicFromLibrary = { showAudioLibraryPicker = true },
                        onPickMusicFromFile = { externalAudioPicker.launch(arrayOf("audio/*")) },
                        onUpdateMusicTrack = { newAudio ->
                            updateProject { it.copy(audioTrack = newAudio) }
                        }
                    )

                    StudioToolTab.ADJUST -> StudioAdjustmentsPanel(
                        adjustments = currentProject.adjustments,
                        onChange = { adj -> updateProject { it.copy(adjustments = adj) } }
                    )

                    StudioToolTab.FILTERS -> StudioFiltersPanel(
                        selectedFilter = currentProject.adjustments.filter,
                        onSelectFilter = { preset ->
                            updateProject { it.copy(adjustments = it.adjustments.copy(filter = preset)) }
                        }
                    )

                    StudioToolTab.SPEED -> StudioSpeedPanel(
                        selectedClip = selectedClip,
                        onSetClipSpeed = { spd, applyAll ->
                            val target = selectedClip ?: return@StudioSpeedPanel
                            updateProject { p ->
                                p.copy(
                                    clips = p.clips.map {
                                        if (applyAll || it.id == target.id) it.copy(speed = spd) else it
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 6. Bottom Contextual Tool Tab Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.glassSurface.copy(alpha = 0.85f))
                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StudioToolTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val icon = when (tab) {
                    StudioToolTab.CLIPS -> Icons.Rounded.VideoLibrary
                    StudioToolTab.AUDIO -> Icons.Rounded.MusicNote
                    StudioToolTab.ADJUST -> Icons.Rounded.Tune
                    StudioToolTab.FILTERS -> Icons.Rounded.Movie
                    StudioToolTab.SPEED -> Icons.Rounded.Speed
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) AureoGoldRich.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable {
                            haptics.tick()
                            activeTab = tab
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (selected) AureoGoldLight else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tab.label,
                        color = if (selected) AureoGoldLight else palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Renombrar proyecto") },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            updateProject { it.copy(name = trimmed) }
                        }
                        showRenameDialog = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showAddClipLibraryPicker) {
        StudioVideoLibraryPickerDialog(
            videos = videos,
            onDismiss = { showAddClipLibraryPicker = false },
            onSelectVideo = { video ->
                showAddClipLibraryPicker = false
                scope.launch {
                    val clip = studioRepository.buildClipFromVideoItem(video)
                    updateProject { it.copy(clips = it.clips + clip) }
                    if (selectedClipIdx < 0) selectedClipIdx = 0
                }
            },
            onOpenExternalDocument = {
                showAddClipLibraryPicker = false
                relinkTargetClipId = null
                externalVideoPicker.launch(arrayOf("video/*"))
            }
        )
    }

    if (showAudioLibraryPicker) {
        StudioAudioPickerDialog(
            tracks = audioTracks,
            onDismiss = { showAudioLibraryPicker = false },
            onSelectTrack = { track ->
                showAudioLibraryPicker = false
                val item = studioRepository.buildAudioItemFromTrack(track)
                updateProject { it.copy(audioTrack = item) }
            },
            onOpenExternalAudio = {
                showAudioLibraryPicker = false
                externalAudioPicker.launch(arrayOf("audio/*"))
            }
        )
    }

    if (showExportDialog) {
        StudioExportDialog(
            exportConfig = currentProject.exportConfig,
            exportState = exportState,
            totalDurationMs = totalDurationMs,
            onUpdateConfig = { cfg -> updateProject { it.copy(exportConfig = cfg) } },
            onStartExport = { studioExporter.startExport(currentProject) },
            onCancelExport = { studioExporter.cancelExport() },
            onResetAndClose = {
                studioExporter.resetStateIfTerminal()
                showExportDialog = false
            },
            onOpenInVideos = {
                studioExporter.resetStateIfTerminal()
                showExportDialog = false
                onExportCompletedOpenVideos()
            }
        )
    }
}

@Composable
private fun StudioTimelineSection(
    clips: List<StudioClip>,
    placements: List<com.xanderai.lumaplayer.studio.model.StudioClipPlacement>,
    selectedClipIndex: Int,
    missingClipIds: Set<String>,
    audioTrack: com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem?,
    missingAudio: Boolean,
    playheadMs: Long,
    totalDurationMs: Long,
    onSeekPlayhead: (Long) -> Unit,
    onSelectClip: (Int) -> Unit,
    onAddClipClick: () -> Unit,
    onMusicStripClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val latestTotal by rememberUpdatedState(totalDurationMs)
    val latestSeek by rememberUpdatedState(onSeekPlayhead)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Interactive Scrubbable Time Ruler & Playhead Bar
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (latestTotal > 0L && size.width > 0) {
                            val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            latestSeek((frac * latestTotal).toLong())
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        if (latestTotal > 0L && size.width > 0) {
                            val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            latestSeek((frac * latestTotal).toLong())
                        }
                    }
                }
        ) {
            val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val headFrac = if (totalDurationMs > 0L) (playheadMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f) else 0f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ticks = 12
                for (i in 0..ticks) {
                    val x = size.width * (i.toFloat() / ticks)
                    val h = if (i % 3 == 0) size.height * 0.55f else size.height * 0.30f
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(x, size.height - h),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                val headX = widthPx * headFrac
                drawLine(
                    color = AureoGoldLight,
                    start = Offset(headX, 0f),
                    end = Offset(headX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
            val thumbOffsetPx = (widthPx * headFrac - with(density) { 5.dp.toPx() }).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx, 0) }
                    .size(width = 10.dp, height = 10.dp)
                    .clip(CircleShape)
                    .background(AureoGoldLight)
            )
        }

        // Video Clips Track
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            placements.forEach { placement ->
                val clip = placement.clip
                val selected = placement.clipIndex == selectedClipIndex
                val missing = clip.id in missingClipIds
                val clipFraction = if (totalDurationMs > 0L) {
                    (clip.effectiveDurationMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0.15f, 1f)
                } else 0.4f
                val cardWidth = (76f + clipFraction * 120f).dp

                val req = remember(context, clip.sourceUri) {
                    ImageRequest.Builder(context)
                        .data(Uri.parse(clip.sourceUri))
                        .size(120)
                        .build()
                }

                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF101620))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = when {
                                missing -> Color(0xFFFFB74D)
                                selected -> AureoGoldLight
                                else -> palette.glassSubtleBorder
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectClip(placement.clipIndex) }
                ) {
                    if (!missing) {
                        AsyncImage(
                            model = req,
                            contentDescription = clip.title,
                            contentScale = ContentScale.Crop,
                            alpha = 0.68f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.30f))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = formatDuration(clip.effectiveDurationMs),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (clip.originalMuted) {
                                Icon(Icons.Rounded.VolumeOff, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(12.dp))
                            }
                            if (kotlin.math.abs(clip.safeSpeed - 1f) > 0.02f) {
                                Text("${clip.safeSpeed}x", color = AureoGoldLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quick "+" Add Clip Chip at end of strip
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, AureoGoldLight.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onAddClipClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Añadir clip", tint = AureoGoldLight, modifier = Modifier.size(20.dp))
            }
        }

        // Background Music Track Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    when {
                        missingAudio -> Color(0xFF3E2311)
                        audioTrack != null -> AureoCyan.copy(alpha = 0.20f)
                        else -> palette.glassSurface.copy(alpha = 0.50f)
                    }
                )
                .border(
                    1.dp,
                    when {
                        missingAudio -> Color(0xFFFFB74D)
                        audioTrack != null -> AureoCyan.copy(alpha = 0.55f)
                        else -> palette.glassSubtleBorder
                    },
                    RoundedCornerShape(9.dp)
                )
                .clickable(onClick = onMusicStripClick)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = if (audioTrack != null) AureoCyan else palette.textMuted,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (audioTrack == null) {
                Text(
                    text = "+ Añadir música de biblioteca",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(
                    text = "${audioTrack.title} · Inicio ${formatDuration(audioTrack.timelineOffsetMs)} · ${(audioTrack.volume * 100).roundToInt()}%",
                    color = palette.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (audioTrack.muted) {
                    Icon(Icons.Rounded.VolumeOff, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
