package com.xanderai.lumaplayer.studio.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioClipPlacement
import com.xanderai.lumaplayer.studio.model.StudioMissingSources
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.studio.model.StudioTimelineMath
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.screens.AureoCyan
import com.xanderai.lumaplayer.ui.screens.AureoGoldLight
import com.xanderai.lumaplayer.ui.screens.AureoGoldRich
import com.xanderai.lumaplayer.ui.screens.AureoMint
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import kotlin.math.abs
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
    var isToolPanelExpanded by remember { mutableStateOf(false) }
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

    val studioBg = Color(0xFF0A0F17)
    val dockBg = Color(0xFF0E1520)
    val hairlineColor = Color.White.copy(alpha = 0.08f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(studioBg)
    ) {
        // 1. Header Bar (Back, editable 2-line title + pencil, resolution/speed pill, Exportar button)
        StudioTopHeaderBar(
            projectName = currentProject.name,
            resolutionLabel = currentProject.exportConfig.resolution.label,
            speedLabel = formatStudioSpeed(selectedClip?.safeSpeed ?: 1f),
            onBack = {
                haptics.tick()
                previewController.pause()
                onBack()
            },
            onRenameClick = {
                renameDraft = currentProject.name
                showRenameDialog = true
            },
            onSpecPillClick = {
                haptics.tick()
                previewController.pause()
                studioExporter.resetStateIfTerminal()
                showExportDialog = true
            },
            onExportClick = {
                haptics.impact()
                previewController.pause()
                studioExporter.resetStateIfTerminal()
                showExportDialog = true
            }
        )

        if (missingSources.hasMissing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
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
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(noticeText.orEmpty(), color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(
                    text = "OK",
                    color = AureoGoldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { noticeText = null }
                )
            }
        }

        // 2. Spacious Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF05080D))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (currentProject.clips.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = AureoGoldLight.copy(alpha = 0.72f),
                        modifier = Modifier.size(38.dp)
                    )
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

                // Minimal real corner control: toggle mute of active clip audio
                if (selectedClip != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.54f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.tick()
                                updateProject { p ->
                                    p.copy(
                                        clips = p.clips.map {
                                            if (it.id == selectedClip.id) it.copy(originalMuted = !it.originalMuted) else it
                                        }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selectedClip.originalMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (selectedClip.originalMuted) "Activar audio del clip" else "Silenciar audio del clip",
                            tint = if (selectedClip.originalMuted) Color(0xFFFF8A80) else Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 3. Integrated Transport Bar
        StudioTransportBar(
            playheadMs = previewState.playheadMs,
            totalDurationMs = totalDurationMs,
            isPlaying = previewState.isPlaying,
            hasClips = currentProject.clips.isNotEmpty(),
            canSplitAtPlayhead = canSplitAtPlayhead,
            onStepBackward = {
                haptics.tick()
                previewController.seekTo((previewState.playheadMs - 1000L).coerceAtLeast(0L))
            },
            onTogglePlayPause = {
                haptics.impact()
                previewController.togglePlayPause()
            },
            onStepForward = {
                haptics.tick()
                previewController.seekTo((previewState.playheadMs + 1000L).coerceAtMost(totalDurationMs))
            },
            onSplitAtPlayhead = {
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
        )

        HorizontalDivider(color = hairlineColor, thickness = 1.dp)

        // 4. Integrated Multi-Track Timeline (flat directly below transport bar, continuous playhead)
        StudioTimelineSection(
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
                isToolPanelExpanded = true
                if (currentProject.audioTrack == null) {
                    showAudioLibraryPicker = true
                }
            }
        )

        // 5. Collapsible Contextual Tool Panel (real tools only)
        AnimatedVisibility(
            visible = isToolPanelExpanded,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0C121C))
            ) {
                HorizontalDivider(color = hairlineColor, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeTab.label,
                        color = AureoGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Contraer panel",
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.tick()
                                isToolPanelExpanded = false
                            }
                            .padding(3.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 210.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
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
        }

        // 6. Fixed Edge-to-Edge Docked Bottom Tool Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(dockBg)
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = hairlineColor, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StudioToolTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = when (tab) {
                        StudioToolTab.CLIPS -> Icons.Rounded.ContentCut
                        StudioToolTab.AUDIO -> Icons.Rounded.MusicNote
                        StudioToolTab.ADJUST -> Icons.Rounded.Tune
                        StudioToolTab.FILTERS -> Icons.Rounded.Movie
                        StudioToolTab.SPEED -> Icons.Rounded.Speed
                    }
                    val tint = if (selected) AureoGoldLight else Color.White.copy(alpha = 0.70f)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected && isToolPanelExpanded) AureoGoldRich.copy(alpha = 0.22f)
                                else if (selected) AureoGoldRich.copy(alpha = 0.14f)
                                else Color.Transparent
                            )
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        0.8.dp,
                                        AureoGoldLight.copy(alpha = if (isToolPanelExpanded) 0.45f else 0.24f),
                                        RoundedCornerShape(12.dp)
                                    )
                                } else Modifier
                            )
                            .clickable {
                                haptics.tick()
                                if (activeTab == tab) {
                                    isToolPanelExpanded = !isToolPanelExpanded
                                } else {
                                    activeTab = tab
                                    isToolPanelExpanded = true
                                }
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tab.label,
                            color = tint,
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
private fun StudioTopHeaderBar(
    projectName: String,
    resolutionLabel: String,
    speedLabel: String,
    onBack: () -> Unit,
    onRenameClick: () -> Unit,
    onSpecPillClick: () -> Unit,
    onExportClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                tint = Color.White,
                modifier = Modifier.size(23.dp)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onRenameClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = projectName,
                color = Color.White,
                fontSize = 13.5.sp,
                lineHeight = 16.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Renombrar proyecto",
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(14.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1A222E))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                .clickable(onClick = onSpecPillClick)
                .padding(horizontal = 9.dp, vertical = 7.dp)
        ) {
            Text(
                text = "$resolutionLabel · $speedLabel",
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(AureoGoldLight, AureoGoldRich)))
                .clickable(onClick = onExportClick)
                .padding(horizontal = 13.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Exportar",
                color = Color(0xFF0A0D12),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StudioTransportBar(
    playheadMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    hasClips: Boolean,
    canSplitAtPlayhead: Boolean,
    onStepBackward: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStepForward: () -> Unit,
    onSplitAtPlayhead: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatDuration(playheadMs),
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = " / ${formatDuration(totalDurationMs)}",
                color = Color.White.copy(alpha = 0.50f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A222E))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .clickable(enabled = totalDurationMs > 0L, onClick = onStepBackward)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "-1s",
                    color = Color.White.copy(alpha = if (totalDurationMs > 0L) 0.90f else 0.40f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(AureoGoldLight, AureoGoldRich)
                        )
                    )
                    .clickable(enabled = hasClips, onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Reproducir o pausar",
                    tint = Color(0xFF0A0D12),
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A222E))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .clickable(enabled = totalDurationMs > 0L, onClick = onStepForward)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "+1s",
                    color = Color.White.copy(alpha = if (totalDurationMs > 0L) 0.90f else 0.40f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (canSplitAtPlayhead) Color(0xFF1B2B2E) else Color(0xFF151C27))
                .border(
                    1.dp,
                    if (canSplitAtPlayhead) AureoMint.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(10.dp)
                )
                .clickable(enabled = canSplitAtPlayhead, onClick = onSplitAtPlayhead)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCut,
                contentDescription = "Dividir",
                tint = if (canSplitAtPlayhead) AureoMint else Color.White.copy(alpha = 0.42f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Dividir",
                color = if (canSplitAtPlayhead) Color.White else Color.White.copy(alpha = 0.45f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StudioTimelineSection(
    placements: List<StudioClipPlacement>,
    selectedClipIndex: Int,
    missingClipIds: Set<String>,
    audioTrack: StudioAudioTrackItem?,
    missingAudio: Boolean,
    playheadMs: Long,
    totalDurationMs: Long,
    onSeekPlayhead: (Long) -> Unit,
    onSelectClip: (Int) -> Unit,
    onAddClipClick: () -> Unit,
    onMusicStripClick: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val latestTotal by rememberUpdatedState(totalDurationMs)
    val latestSeek by rememberUpdatedState(onSeekPlayhead)
    val headFrac = if (totalDurationMs > 0L) (playheadMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f) else 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)
    ) {
        val availableWidth = maxWidth
        val timelineWidthPx = with(density) { availableWidth.toPx() }.coerceAtLeast(1f)
        val markerCount = remember(totalDurationMs) {
            when {
                totalDurationMs <= 0L -> 5
                else -> (totalDurationMs / 1000L).coerceIn(2L, 6L).toInt()
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Scrubbable Time Ruler with timestamps and subtle dot ticks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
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
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in 0..markerCount) {
                    val ms = if (totalDurationMs > 0L) (totalDurationMs * i) / markerCount else i * 1000L
                    Text(
                        text = formatDuration(ms),
                        color = if (i == 0 && headFrac < 0.08f) Color.White else Color.White.copy(alpha = 0.56f),
                        fontSize = 10.sp,
                        fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (i < markerCount) {
                        Box(
                            modifier = Modifier
                                .size(2.5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f))
                        )
                    }
                }
            }

            // Video Clips Strip with crisp white "+" button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                placements.forEach { placement ->
                    val clip = placement.clip
                    val selected = placement.clipIndex == selectedClipIndex
                    val missing = clip.id in missingClipIds
                    val clipFraction = if (totalDurationMs > 0L) {
                        (clip.effectiveDurationMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0.18f, 1f)
                    } else 0.45f
                    val cardWidth = if (placements.size == 1) {
                        (availableWidth - 52.dp).coerceAtLeast(180.dp)
                    } else {
                        (96f + clipFraction * 160f).dp
                    }

                    val req = remember(context, clip.sourceUri) {
                        ImageRequest.Builder(context)
                            .data(Uri.parse(clip.sourceUri))
                            .size(160)
                            .build()
                    }

                    Box(
                        modifier = Modifier
                            .width(cardWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF131B26))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    missing -> Color(0xFFFFB74D)
                                    selected -> AureoGoldLight
                                    else -> Color.White.copy(alpha = 0.14f)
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
                                alpha = 0.80f,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                    )
                                )
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = formatDuration(clip.effectiveDurationMs),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (clip.originalMuted) {
                                    Icon(
                                        Icons.Rounded.VolumeOff,
                                        contentDescription = null,
                                        tint = Color(0xFFFF8A80),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                if (abs(clip.safeSpeed - 1f) > 0.02f) {
                                    Text(
                                        text = formatStudioSpeed(clip.safeSpeed),
                                        color = AureoGoldLight,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Crisp white "+" button matching the reference
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .clickable(onClick = onAddClipClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Añadir clip",
                        tint = Color(0xFF0B0F16),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Distinct Audio Track Strip (real functionality only — no fake Text track)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        when {
                            missingAudio -> Color(0xFF3E2311)
                            audioTrack != null -> Color(0xFF132D36)
                            else -> Color(0xFF18202C)
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            missingAudio -> Color(0xFFFFB74D)
                            audioTrack != null -> AureoCyan.copy(alpha = 0.50f)
                            else -> Color.White.copy(alpha = 0.08f)
                        },
                        RoundedCornerShape(9.dp)
                    )
                    .clickable(onClick = onMusicStripClick)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = if (audioTrack != null) AureoCyan else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (audioTrack == null) {
                    Text(
                        text = "Agregar audio",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                } else {
                    Text(
                        text = "${audioTrack.title} · Inicio ${formatDuration(audioTrack.timelineOffsetMs)} · ${(audioTrack.volume * 100).roundToInt()}%",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (audioTrack.muted) {
                        Icon(
                            Icons.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Single continuous vertical playhead line crossing ruler, video strip, and audio track
        Canvas(modifier = Modifier.matchParentSize()) {
            val x = (timelineWidthPx * headFrac).coerceIn(2.dp.toPx(), (size.width - 2.dp.toPx()).coerceAtLeast(2.dp.toPx()))
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = Offset(x, 18.dp.toPx()),
                end = Offset(x, size.height),
                strokeWidth = 2.dp.toPx()
            )
            drawCircle(
                color = AureoGoldLight,
                radius = 3.5.dp.toPx(),
                center = Offset(x, 18.dp.toPx())
            )
        }
    }
}
