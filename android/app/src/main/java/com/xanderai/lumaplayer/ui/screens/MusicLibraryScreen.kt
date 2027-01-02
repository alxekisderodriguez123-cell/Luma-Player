package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.xanderai.lumaplayer.data.model.AlbumGroup
import com.xanderai.lumaplayer.data.model.ArtistGroup
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.CustomTag
import com.xanderai.lumaplayer.data.model.DurationFilter
import com.xanderai.lumaplayer.data.model.MediaPermissionState
import com.xanderai.lumaplayer.data.model.Playlist
import com.xanderai.lumaplayer.data.model.SortOrder
import com.xanderai.lumaplayer.data.model.TrackPlayStats
import com.xanderai.lumaplayer.data.model.YouTubeFallbackSearchMode
import com.xanderai.lumaplayer.data.model.applyCustomOrder
import com.xanderai.lumaplayer.data.repository.MediaShareHelper
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.CoverFlowCarousel
import com.xanderai.lumaplayer.ui.components.DragPositionBadge
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.MediaPermissionExplanatoryView
import com.xanderai.lumaplayer.ui.components.MiniEqualizerIndicator
import com.xanderai.lumaplayer.ui.components.PinchZoomOverlayBadge
import com.xanderai.lumaplayer.ui.components.YouTubeFallbackConfirmDialog
import com.xanderai.lumaplayer.ui.components.YouTubeLogoBadge
import com.xanderai.lumaplayer.ui.components.aureoHeaderGlow
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.lumaPinchToZoom
import com.xanderai.lumaplayer.ui.components.lumaRgbGlowBorder
import com.xanderai.lumaplayer.ui.components.pinchZoomSurfaceTransform
import com.xanderai.lumaplayer.ui.components.rememberLazyGridDragReorderState
import com.xanderai.lumaplayer.ui.components.rememberLazyListDragReorderState
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.components.rememberPinchZoomController
import com.xanderai.lumaplayer.ui.components.rememberVerticalStackFocusIndex
import com.xanderai.lumaplayer.ui.components.rememberVerticalWheelCenteredIndex
import com.xanderai.lumaplayer.ui.components.verticalStack3DEffect
import com.xanderai.lumaplayer.ui.components.verticalStackOverlapSpacing
import com.xanderai.lumaplayer.ui.components.verticalStackZIndex
import com.xanderai.lumaplayer.ui.components.verticalWheel3DEffect
import com.xanderai.lumaplayer.ui.components.verticalWheelZIndex
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MusicLibraryScreen(
    tracks: List<AudioTrack>,
    albums: List<AlbumGroup>,
    artists: List<ArtistGroup>,
    favoriteIds: Set<Long>,
    playlists: List<Playlist>,
    currentPlayingId: Long?,
    isPlayingNow: Boolean = false,
    activeAccentColor: Color? = null,
    songsZoomLevel: Int = 1,
    albumsZoomColumns: Int = 2,
    artistsZoomColumns: Int = 2,
    onChangeSongsZoom: (Int) -> Unit = {},
    onChangeAlbumsZoom: (Int) -> Unit = {},
    onChangeArtistsZoom: (Int) -> Unit = {},
    customOrders: Map<String, List<String>> = emptyMap(),
    onSaveCustomOrder: (String, List<String>) -> Unit = { _, _ -> },
    isScanning: Boolean,
    permissionState: MediaPermissionState,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    initialSearchOpen: Boolean = false,
    initialOnlyFavorites: Boolean = false,
    favoritesOnlyMode: Boolean = false,
    initialSelectedAlbumKey: String? = null,
    onBack: (() -> Unit)? = null,
    onRefresh: () -> Unit,
    onPlayTracks: (List<AudioTrack>, Int) -> Unit,
    onEnqueueNext: (AudioTrack) -> Unit,
    onEnqueueEnd: (AudioTrack) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onUpdateTrackMetadata: (AudioTrack, String, String, String) -> Unit,
    onSetCustomCover: (AudioTrack, Uri) -> Unit,
    onExcludeFolder: (String) -> Unit,
    youtubeFallbackMode: YouTubeFallbackSearchMode = YouTubeFallbackSearchMode.CONFIRM_BEFORE_SEARCH,
    onSearchYouTubeFallback: (String) -> Unit = {},
    tags: List<CustomTag> = emptyList(),
    trackTagIdsMap: Map<Long, Set<Long>> = emptyMap(),
    trackStatsMap: Map<Long, TrackPlayStats> = emptyMap(),
    audioPositionsMap: Map<Long, Long> = emptyMap(),
    onShuffleByAlbum: ((List<AudioTrack>) -> Unit)? = null,
    onOpenAssignTags: ((List<AudioTrack>) -> Unit)? = null,
    onOpenBatchEdit: ((List<AudioTrack>) -> Unit)? = null,
    onOpenTechInfo: ((AudioTrack) -> Unit)? = null,
    onBlacklistTrack: ((AudioTrack) -> Unit)? = null,
    onBlacklistTracks: ((List<AudioTrack>) -> Unit)? = null,
    onBlacklistArtist: ((String) -> Unit)? = null,
    onResumeAudiobookTrack: ((AudioTrack) -> Unit)? = null,
    onDeleteTracks: ((List<AudioTrack>) -> Unit)? = null,
    locateCurrentTrackRequest: Int = 0,
    onOpenDrawer: (() -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pinchController = rememberPinchZoomController()

    val songsListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val albumsWheelState = rememberLazyListState()
    val artistsGridState = rememberLazyGridState()
    val artistsWheelState = rememberLazyListState()

    val zoomSongs = songsZoomLevel.coerceIn(0, 2)
    val zoomAlbumsCols = albumsZoomColumns.coerceIn(1, 4)
    val zoomArtistsCols = artistsZoomColumns.coerceIn(1, 4)
    val resolvedAccent = activeAccentColor ?: palette.accentSecondary

    val songsOrderKey = if (favoritesOnlyMode) "favorite_songs" else "songs"

    var selectedTab by rememberSaveable(favoritesOnlyMode) { mutableIntStateOf(0) } // 0 Canciones, 1 Álbumes, 2 Artistas
    var searchOpen by rememberSaveable { mutableStateOf(initialSearchOpen) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var onlyFavorites by rememberSaveable(favoritesOnlyMode, initialOnlyFavorites) {
        mutableStateOf(favoritesOnlyMode || initialOnlyFavorites)
    }
    var sortOrder by rememberSaveable(songsOrderKey) {
        mutableStateOf(
            if (!customOrders[songsOrderKey].isNullOrEmpty()) SortOrder.CUSTOM
            else SortOrder.DATE_ADDED
        )
    }
    var sortAscending by rememberSaveable { mutableStateOf(false) }
    var durationFilter by rememberSaveable { mutableStateOf(DurationFilter.ALL) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var highlightedTrackId by remember { mutableStateOf<Long?>(null) }
    var zoomFeedbackLabel by remember { mutableStateOf<String?>(null) }
    var selectedAlbumKey by rememberSaveable(initialSelectedAlbumKey) { mutableStateOf(initialSelectedAlbumKey) }
    var selectedTagId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedTrackIds by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(initialSelectedAlbumKey) {
        if (!initialSelectedAlbumKey.isNullOrBlank()) {
            selectedAlbumKey = initialSelectedAlbumKey
        }
    }

    val selectedAlbum = remember(albums, selectedAlbumKey) {
        selectedAlbumKey?.let { key -> albums.find { "${it.albumId}_${it.name}" == key } }
    }

    BackHandler(enabled = selectedAlbum != null && !favoritesOnlyMode) {
        selectedAlbumKey = null
    }

    LaunchedEffect(highlightedTrackId) {
        if (highlightedTrackId != null) {
            delay(650L)
            highlightedTrackId = null
        }
    }

    LaunchedEffect(zoomFeedbackLabel, pinchController.isPinching) {
        if (zoomFeedbackLabel != null && !pinchController.isPinching) {
            delay(850L)
            zoomFeedbackLabel = null
        }
    }

    var playlistPickerTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var batchPlaylistPickerTracks by remember { mutableStateOf<List<AudioTrack>?>(null) }
    var confirmBatchDeleteTracks by remember { mutableStateOf<List<AudioTrack>?>(null) }
    var locateNoticeMessage by remember { mutableStateOf<String?>(null) }
    var infoTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var editTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var coverTargetTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var pendingYouTubeFallbackQuery by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(locateNoticeMessage) {
        if (locateNoticeMessage != null) {
            delay(2600L)
            locateNoticeMessage = null
        }
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = coverTargetTrack
        coverTargetTrack = null
        if (uri != null && target != null) {
            onSetCustomCover(target, uri)
        }
    }

    val effectiveFavOnly = favoritesOnlyMode || onlyFavorites
    val savedSongsOrder = customOrders[songsOrderKey]

    val filteredTracks = remember(
        tracks,
        searchQuery,
        effectiveFavOnly,
        selectedTagId,
        trackTagIdsMap,
        trackStatsMap,
        sortOrder,
        sortAscending,
        durationFilter,
        favoriteIds,
        savedSongsOrder
    ) {
        val base = tracks.asSequence()
            .filter { !effectiveFavOnly || favoriteIds.contains(it.id) }
            .filter { selectedTagId == null || trackTagIdsMap[it.id]?.contains(selectedTagId) == true }
            .filter { it.durationMs in durationFilter.minMs..durationFilter.maxMs }
            .filter {
                searchQuery.isBlank() ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.artist.contains(searchQuery, ignoreCase = true) ||
                    it.album.contains(searchQuery, ignoreCase = true) ||
                    it.genre.contains(searchQuery, ignoreCase = true)
            }
            .toList()

        when (sortOrder) {
            SortOrder.CUSTOM -> applyCustomOrder(base, savedSongsOrder) { it.id.toString() }
            SortOrder.TITLE -> {
                val sorted = base.sortedBy { it.title.lowercase() }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.ARTIST -> {
                val sorted = base.sortedBy { it.artist.lowercase() }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.ALBUM -> {
                val sorted = base.sortedBy { it.album.lowercase() }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.GENRE -> {
                val sorted = base.sortedBy { it.genre.lowercase().ifBlank { "zzz" } }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.YEAR -> {
                val sorted = base.sortedBy { it.year }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.DURATION -> {
                val sorted = base.sortedBy { it.durationMs }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.DATE_ADDED -> {
                val sorted = base.sortedBy { it.dateAddedSec }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.PLAY_COUNT -> {
                val sorted = base.sortedBy { trackStatsMap[it.id]?.playCount ?: 0 }
                if (sortAscending) sorted else sorted.reversed()
            }
            SortOrder.LEAST_PLAYED -> {
                val sorted = base.sortedBy { trackStatsMap[it.id]?.playCount ?: 0 }
                if (sortAscending) sorted.reversed() else sorted
            }
            SortOrder.LAST_PLAYED -> {
                val sorted = base.sortedBy { trackStatsMap[it.id]?.lastPlayedAt ?: 0L }
                if (sortAscending) sorted else sorted.reversed()
            }
        }
    }

    var draggableTracks by remember(filteredTracks) { mutableStateOf(filteredTracks) }
    val latestDraggableTracks by rememberUpdatedState(draggableTracks)

    LaunchedEffect(locateCurrentTrackRequest) {
        if (locateCurrentTrackRequest <= 0) return@LaunchedEffect
        val targetId = currentPlayingId
        if (targetId == null) {
            locateNoticeMessage = "No hay ninguna canción en reproducción."
            return@LaunchedEffect
        }
        selectedAlbumKey = null
        selectedTab = 0
        val currentList = latestDraggableTracks
        val targetIdx = currentList.indexOfFirst { it.id == targetId }
        if (targetIdx >= 0) {
            locateNoticeMessage = null
            highlightedTrackId = targetId
            songsListState.animateScrollToItem(targetIdx)
        } else {
            val existsInLibrary = tracks.any { it.id == targetId }
            locateNoticeMessage = if (existsInLibrary) {
                "La pista actual está oculta por el filtro o la búsqueda activa."
            } else {
                "La pista actual no pertenece a la biblioteca local."
            }
        }
    }

    val songsDragState = rememberLazyListDragReorderState(
        listState = songsListState,
        itemKeyPrefix = "song_",
        dataCount = { draggableTracks.size },
        onMove = { from, to ->
            if (from in draggableTracks.indices && to in draggableTracks.indices && from != to) {
                val mutable = draggableTracks.toMutableList()
                val moved = mutable.removeAt(from)
                mutable.add(to, moved)
                draggableTracks = mutable
                haptics.tick()
            }
        },
        onDragStopped = {
            val movedIds = draggableTracks.map { it.id.toString() }
            val merged = if (favoritesOnlyMode) {
                movedIds
            } else {
                val movedSet = movedIds.toHashSet()
                val tailIds = tracks.map { it.id.toString() }.filter { it !in movedSet }
                movedIds + tailIds
            }
            onSaveCustomOrder(songsOrderKey, merged)
            sortOrder = SortOrder.CUSTOM
        }
    )

    val latestSelectionMode by rememberUpdatedState(selectionMode)
    val handleTrackClick: (Int, AudioTrack) -> Unit = remember {
        { idx, track ->
            if (!pinchController.isClickSuppressed() && songsDragState.draggingKey == null) {
                if (latestSelectionMode) {
                    haptics.tick()
                    selectedTrackIds = if (track.id in selectedTrackIds) {
                        selectedTrackIds - track.id
                    } else {
                        selectedTrackIds + track.id
                    }
                } else {
                    haptics.tick()
                    highlightedTrackId = track.id
                    onPlayTracks(latestDraggableTracks, idx)
                }
            }
        }
    }
    val handleToggleFavorite: (Long) -> Unit = remember(onToggleFavorite) {
        { id ->
            haptics.tick()
            onToggleFavorite(id)
        }
    }
    val handleRequestAddToPlaylist: (AudioTrack) -> Unit = remember {
        { track -> playlistPickerTrack = track }
    }
    val handleShowInfo: (AudioTrack) -> Unit = remember {
        { track -> infoTrack = track }
    }
    val handleEditMetadata: (AudioTrack) -> Unit = remember {
        { track -> editTrack = track }
    }
    val handleChangeCover: (AudioTrack) -> Unit = remember {
        { track ->
            coverTargetTrack = track
            coverPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
    val handleExcludeFolder: (AudioTrack) -> Unit = remember(onExcludeFolder) {
        { track ->
            val parent = File(track.filePath).parent
            if (!parent.isNullOrBlank()) {
                onExcludeFolder(parent)
            }
        }
    }
    val handleShareTrack: (AudioTrack) -> Unit = remember(context) {
        { track ->
            haptics.tick()
            MediaShareHelper.shareAudioTrack(context, track)
        }
    }

    if (selectedAlbum != null && !favoritesOnlyMode) {
        AlbumDetailView(
            album = selectedAlbum,
            favoriteIds = favoriteIds,
            currentPlayingId = currentPlayingId,
            isPlayingNow = isPlayingNow,
            activeAccent = resolvedAccent,
            highlightedTrackId = highlightedTrackId,
            onBack = { selectedAlbumKey = null },
            onPlayAlbum = { shuffle ->
                haptics.impact()
                val queue = if (shuffle) selectedAlbum.tracks.shuffled() else selectedAlbum.tracks
                onPlayTracks(queue, 0)
            },
            onTrackClick = { idx, track ->
                haptics.tick()
                highlightedTrackId = track.id
                onPlayTracks(selectedAlbum.tracks, idx)
            },
            onToggleFavoriteTrack = handleToggleFavorite,
            onEnqueueNext = onEnqueueNext,
            onEnqueueEnd = onEnqueueEnd,
            onRequestAddToPlaylist = handleRequestAddToPlaylist,
            onShowInfo = handleShowInfo,
            onEditMetadata = handleEditMetadata,
            onChangeCover = handleChangeCover,
            onExcludeFolder = handleExcludeFolder,
            onShareTrack = handleShareTrack
        )
    } else {
        Column(modifier = Modifier.fillMaxSize().aureoHeaderGlow(heightDp = 240f, intensity = 0.96f)) {
        // Accessible Header with guaranteed prominent Search button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (favoritesOnlyMode && onBack != null) {
                IconButton(
                    onClick = {
                        haptics.tick()
                        onBack()
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = palette.textPrimary
                    )
                }
            } else if (onOpenDrawer != null) {
                IconButton(
                    onClick = {
                        haptics.tick()
                        onOpenDrawer()
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Abrir menú lateral",
                        tint = if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (effectiveFavOnly) "Favoritos" else "Biblioteca",
                    color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (effectiveFavOnly) {
                        "${filteredTracks.size} canciones favoritas"
                    } else {
                        "${tracks.size} canciones · ${albums.size} álbumes"
                    },
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (tracks.isNotEmpty()) {
                IconButton(
                    onClick = {
                        haptics.tick()
                        if (selectionMode) {
                            selectionMode = false
                            selectedTrackIds = emptySet()
                        } else {
                            selectionMode = true
                            selectedTab = 0
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .then(
                            if (selectionMode) {
                                Modifier
                                    .clip(CircleShape)
                                    .background(resolvedAccent.copy(alpha = 0.18f))
                                    .border(1.dp, resolvedAccent.copy(alpha = 0.65f), CircleShape)
                            } else Modifier
                        )
                ) {
                    Icon(
                        imageVector = if (selectionMode) Icons.Rounded.CheckCircle else Icons.Rounded.Checklist,
                        contentDescription = if (selectionMode) "Salir de selección múltiple" else "Selección múltiple",
                        tint = if (selectionMode) resolvedAccent else if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            IconButton(
                onClick = {
                    haptics.tick()
                    searchOpen = !searchOpen
                    if (!searchOpen) searchQuery = ""
                },
                modifier = Modifier
                    .size(40.dp)
                    .then(
                        if (searchOpen) {
                            Modifier
                                .clip(CircleShape)
                                .background(resolvedAccent.copy(alpha = 0.16f))
                                .border(1.dp, resolvedAccent.copy(alpha = 0.6f), CircleShape)
                        } else Modifier
                    )
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "Cerrar búsqueda" else "Buscar en biblioteca",
                    tint = if (searchOpen) resolvedAccent else if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = {
                    haptics.tick()
                    onRefresh()
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Actualizar biblioteca",
                    tint = if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        val currentMusicTab = if (favoritesOnlyMode) 0 else selectedTab
        val currentTabHasMatches = when (currentMusicTab) {
            0 -> draggableTracks.isNotEmpty()
            1 -> albums.any {
                searchQuery.isBlank() ||
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.artist.contains(searchQuery, ignoreCase = true)
            }
            else -> artists.any {
                searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
            }
        }
        val triggerYouTubeFallbackIfNeeded: () -> Unit = {
            val clean = searchQuery.trim()
            if (clean.isNotEmpty() && !isScanning && !currentTabHasMatches) {
                when (youtubeFallbackMode) {
                    YouTubeFallbackSearchMode.AUTOMATIC -> onSearchYouTubeFallback(clean)
                    YouTubeFallbackSearchMode.CONFIRM_BEFORE_SEARCH -> pendingYouTubeFallbackQuery = clean
                }
            }
        }

        if (searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por canción, artista o álbum...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.textMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = palette.textSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerYouTubeFallbackIfNeeded() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.glassSubtleBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 8.dp)
            )
        }

        // Compact Filters & Sort Row (cleanly prevents header crowding on compact screens)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!favoritesOnlyMode) {
                LibraryControlChip(
                    icon = if (onlyFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (onlyFavorites) "Favoritos (${favoriteIds.size})" else "Favoritos",
                    active = onlyFavorites,
                    accentColor = resolvedAccent,
                    onClick = {
                        haptics.tick()
                        onlyFavorites = !onlyFavorites
                        if (onlyFavorites) selectedTab = 0
                    }
                )
            }

            Box {
                LibraryControlChip(
                    icon = Icons.Rounded.FilterList,
                    label = if (durationFilter == DurationFilter.ALL) "Duración" else durationFilter.label,
                    active = durationFilter != DurationFilter.ALL,
                    accentColor = resolvedAccent,
                    onClick = { filterMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false }
                ) {
                    DurationFilter.entries.forEach { df ->
                        DropdownMenuItem(
                            text = { Text(if (df == durationFilter) "✓ ${df.label}" else df.label) },
                            onClick = {
                                durationFilter = df
                                filterMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Box {
                LibraryControlChip(
                    icon = Icons.Rounded.Sort,
                    label = "Orden: ${sortOrder.label}",
                    active = sortOrder == SortOrder.CUSTOM,
                    accentColor = resolvedAccent,
                    onClick = { sortMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    SortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(if (order == sortOrder) "✓ ${order.label}" else order.label) },
                            onClick = {
                                sortOrder = order
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }

            if (sortOrder != SortOrder.CUSTOM) {
                LibraryControlChip(
                    icon = if (sortAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    label = if (sortAscending) "Ascendente" else "Descendente",
                    active = false,
                    accentColor = resolvedAccent,
                    onClick = {
                        haptics.tick()
                        sortAscending = !sortAscending
                    }
                )
            }

            if (onShuffleByAlbum != null && tracks.isNotEmpty()) {
                LibraryControlChip(
                    icon = Icons.Rounded.Shuffle,
                    label = "Álbum al azar",
                    active = false,
                    accentColor = resolvedAccent,
                    onClick = {
                        haptics.impact()
                        onShuffleByAlbum(tracks)
                    }
                )
            }

            if ((onOpenAssignTags != null || onOpenBatchEdit != null || onBlacklistTracks != null) && tracks.isNotEmpty()) {
                LibraryControlChip(
                    icon = if (selectionMode) Icons.Rounded.CheckCircle else Icons.Rounded.Edit,
                    label = if (selectionMode) "Listo (${selectedTrackIds.size})" else "Seleccionar",
                    active = selectionMode,
                    accentColor = resolvedAccent,
                    onClick = {
                        haptics.tick()
                        if (selectionMode) {
                            selectionMode = false
                            selectedTrackIds = emptySet()
                        } else {
                            selectionMode = true
                            selectedTab = 0
                        }
                    }
                )
            }

            tags.forEach { tag ->
                val isSelected = selectedTagId == tag.id
                LibraryControlChip(
                    icon = Icons.Rounded.Label,
                    label = tag.name,
                    active = isSelected,
                    accentColor = Color(tag.colorHex),
                    onClick = {
                        haptics.tick()
                        selectedTagId = if (isSelected) null else tag.id
                        selectedTab = 0
                    }
                )
            }
        }

        locateNoticeMessage?.let { msg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (palette.isDark) Color(0xE8181510) else palette.glassSurface)
                    .border(
                        1.dp,
                        if (palette.isDark) AureoPalette.GoldLight.copy(alpha = 0.55f) else resolvedAccent.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = if (palette.isDark) AureoPalette.GoldLight else resolvedAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = msg,
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (selectionMode) {
            val visibleIds = remember(draggableTracks) { draggableTracks.map { it.id }.toSet() }
            val allVisibleSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedTrackIds }
            val pickedTracks = remember(selectedTrackIds, tracks) {
                tracks.filter { it.id in selectedTrackIds }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (palette.isDark) Color(0xEC16130E) else palette.accentPrimary.copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        if (palette.isDark) AureoPalette.GoldLight.copy(alpha = 0.55f) else palette.accentSecondary.copy(alpha = 0.5f),
                        RoundedCornerShape(14.dp)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${pickedTracks.size} sel.",
                    color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                LibraryControlChip(
                    icon = Icons.Rounded.SelectAll,
                    label = if (allVisibleSelected) "Ninguna" else "Todas",
                    active = allVisibleSelected,
                    accentColor = resolvedAccent,
                    onClick = {
                        haptics.tick()
                        selectedTrackIds = if (allVisibleSelected) {
                            selectedTrackIds - visibleIds
                        } else {
                            selectedTrackIds + visibleIds
                        }
                    }
                )
                LibraryControlChip(
                    icon = Icons.Rounded.Share,
                    label = "Compartir",
                    active = pickedTracks.isNotEmpty(),
                    accentColor = resolvedAccent,
                    onClick = {
                        if (pickedTracks.isNotEmpty()) {
                            MediaShareHelper.shareAudioTracks(context, pickedTracks)
                        }
                    }
                )
                LibraryControlChip(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    label = "Playlist",
                    active = pickedTracks.isNotEmpty(),
                    accentColor = resolvedAccent,
                    onClick = {
                        if (pickedTracks.isNotEmpty()) {
                            batchPlaylistPickerTracks = pickedTracks
                        }
                    }
                )
                if (onOpenAssignTags != null) {
                    LibraryControlChip(
                        icon = Icons.Rounded.Label,
                        label = "Etiquetar",
                        active = pickedTracks.isNotEmpty(),
                        accentColor = resolvedAccent,
                        onClick = {
                            if (pickedTracks.isNotEmpty()) onOpenAssignTags(pickedTracks)
                        }
                    )
                }
                if (onOpenBatchEdit != null) {
                    LibraryControlChip(
                        icon = Icons.Rounded.Edit,
                        label = "Metadatos",
                        active = pickedTracks.isNotEmpty(),
                        accentColor = resolvedAccent,
                        onClick = {
                            if (pickedTracks.isNotEmpty()) onOpenBatchEdit(pickedTracks)
                        }
                    )
                }
                if (onDeleteTracks != null) {
                    LibraryControlChip(
                        icon = Icons.Rounded.Delete,
                        label = "Eliminar",
                        active = false,
                        accentColor = palette.danger,
                        onClick = {
                            if (pickedTracks.isNotEmpty()) {
                                confirmBatchDeleteTracks = pickedTracks
                            }
                        }
                    )
                }
                if (onBlacklistTracks != null) {
                    LibraryControlChip(
                        icon = Icons.Rounded.Block,
                        label = "Excluir",
                        active = false,
                        accentColor = palette.danger,
                        onClick = {
                            if (pickedTracks.isNotEmpty()) {
                                onBlacklistTracks(pickedTracks)
                                selectionMode = false
                                selectedTrackIds = emptySet()
                            }
                        }
                    )
                }
                LibraryControlChip(
                    icon = Icons.Rounded.Close,
                    label = "Salir",
                    active = false,
                    accentColor = palette.textMuted,
                    onClick = {
                        selectionMode = false
                        selectedTrackIds = emptySet()
                    }
                )
            }
        }

        // Segmented Tabs (hidden in dedicated Favorites-only view)
        if (!favoritesOnlyMode) {
            val tabTrackBg = if (palette.isDark) {
                Color.White.copy(alpha = 0.08f)
            } else {
                Color.White.copy(alpha = 0.52f)
            }
            val tabTrackBorder = if (palette.isDark) {
                Color.White.copy(alpha = 0.14f)
            } else {
                palette.glassSubtleBorder
            }
            val tabLabels = listOf("Canciones", "Álbumes", "Artistas")
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(CircleShape)
                    .background(tabTrackBg)
                    .border(1.dp, tabTrackBorder, CircleShape)
                    .padding(3.dp)
            ) {
                val tabWidth = maxWidth / tabLabels.size
                val indicatorOffsetState = animateDpAsState(
                    targetValue = tabWidth * selectedTab,
                    animationSpec = if (effects.effectiveAnimations) {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    } else tween(1),
                    label = "library_tab_indicator"
                )
                val tabPillBrush = remember(palette.isDark, palette.accentPrimary, palette.accentSecondary) {
                    if (palette.isDark) {
                        Brush.horizontalGradient(
                            listOf(AureoPalette.GoldLight, AureoPalette.GoldRich)
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(AureoPalette.GoldRich, AureoPalette.GoldLight)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffsetState.value.roundToPx(), 0) }
                        .width(tabWidth)
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(tabPillBrush)
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    tabLabels.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        val textColor = when {
                            active -> AureoPalette.Obsidian
                            else -> palette.textSecondary
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.tick()
                                    selectedTab = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (!permissionState.audioGranted && permissionState.promptCompleted) {
            MediaPermissionExplanatoryView(
                permissionState = permissionState,
                focusLabel = "tus archivos de audio (MP3, FLAC, AAC, WAV, OGG)",
                onRequestPermission = onRequestPermission,
                onOpenAppSettings = onOpenAppSettings,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        val activeTab = if (favoritesOnlyMode) 0 else selectedTab

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> {
                    if (draggableTracks.isEmpty()) {
                        EmptyMediaState(
                            title = when {
                                isScanning -> "Escaneando biblioteca musical…"
                                effectiveFavOnly && searchQuery.isBlank() -> "Aún no tienes canciones favoritas"
                                else -> "Sin canciones disponibles"
                            },
                            subtitle = when {
                                isScanning -> "Leyendo metadatos ID3 y carátulas incrustadas de tus archivos locales."
                                effectiveFavOnly && searchQuery.isBlank() ->
                                    "Toca el icono de corazón en cualquier canción o en el reproductor para verla aquí."
                                else -> "No se encontraron pistas que coincidan con tu búsqueda o filtros."
                            },
                            youtubeSearchQuery = searchQuery.trim().takeIf { it.isNotEmpty() && !isScanning },
                            onSearchYouTube = triggerYouTubeFallbackIfNeeded,
                            onRefresh = onRefresh
                        )
                    } else {
                        val useVerticalStack = effects.effectiveVerticalStack && songsDragState.draggingKey == null
                        val useVerticalWheel = !effects.effectiveVerticalStack && effects.effectiveVerticalWheel && songsDragState.draggingKey == null
                        val snapFling = rememberSnapFlingBehavior(lazyListState = songsListState)
                        val stackFocusedIndex by rememberVerticalStackFocusIndex(songsListState, useVerticalStack)
                        val wheelCenteredIndex by rememberVerticalWheelCenteredIndex(songsListState, useVerticalWheel)

                        val targetStackHeight = when (zoomSongs) {
                            0 -> 158.dp
                            2 -> 224.dp
                            else -> 190.dp
                        }
                        val stackCardHeight by animateDpAsState(
                            targetValue = targetStackHeight,
                            animationSpec = tween(durationMillis = effects.verticalStackDuration(240)),
                            label = "song_stack_card_height"
                        )
                        val songsListSpacing by animateDpAsState(
                            targetValue = if (effects.effectiveVerticalStack) {
                                verticalStackOverlapSpacing(targetStackHeight, effects.verticalStackOverlap)
                            } else {
                                if (zoomSongs == 0) 6.dp else if (zoomSongs == 2) 10.dp else 8.dp
                            },
                            animationSpec = tween(durationMillis = effects.verticalStackDuration(220)),
                            label = "songs_list_spacing"
                        )

                        LazyColumn(
                            state = songsListState,
                            flingBehavior = if (useVerticalWheel) snapFling else ScrollableDefaults.flingBehavior(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                end = 18.dp,
                                top = if (effects.effectiveVerticalStack) 18.dp else 4.dp,
                                bottom = 158.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(songsListSpacing),
                            modifier = Modifier
                                .fillMaxSize()
                                .pinchZoomSurfaceTransform(pinchController, effects.pinchZoomEnabled)
                                .lumaPinchToZoom(
                                    enabled = effects.pinchZoomEnabled,
                                    controller = pinchController,
                                    sensitivity = effects.gestureSensitivity,
                                    onZoomIn = {
                                        if (zoomSongs < 2) {
                                            val next = zoomSongs + 1
                                            val anchor = songsListState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeSongsZoom(next)
                                            zoomFeedbackLabel = when (next) {
                                                0 -> "Vista compacta"
                                                2 -> "Vista amplia"
                                                else -> "Vista equilibrada"
                                            }
                                            scope.launch { songsListState.scrollToItem(anchor) }
                                        }
                                    },
                                    onZoomOut = {
                                        if (zoomSongs > 0) {
                                            val next = zoomSongs - 1
                                            val anchor = songsListState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeSongsZoom(next)
                                            zoomFeedbackLabel = when (next) {
                                                0 -> "Vista compacta"
                                                2 -> "Vista amplia"
                                                else -> "Vista equilibrada"
                                            }
                                            scope.launch { songsListState.scrollToItem(anchor) }
                                        }
                                    }
                                )
                        ) {
                            itemsIndexed(
                                items = draggableTracks,
                                key = { _, item -> "song_${item.id}" },
                                contentType = { _, _ -> if (effects.effectiveVerticalStack) "song_stack_card" else "track_row" }
                            ) { idx, track ->
                                val itemKey = "song_${track.id}"
                                val isDragging = songsDragState.isDragging(itemKey)
                                val isStackFocused = useVerticalStack && idx == stackFocusedIndex
                                val isWheelCentered = useVerticalWheel && idx == wheelCenteredIndex
                                val dragScale by animateFloatAsState(
                                    targetValue = if (isDragging && effects.effectiveAnimations) 1.03f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "song_drag_scale"
                                )

                                val itemModifier = Modifier
                                    .pointerInput(songsDragState, itemKey) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                val liveIdx = latestDraggableTracks.indexOfFirst { "song_${it.id}" == itemKey }
                                                songsDragState.startDrag(itemKey, if (liveIdx >= 0) liveIdx else idx)
                                                haptics.impact()
                                            },
                                            onDragEnd = { songsDragState.endDrag() },
                                            onDragCancel = { songsDragState.endDrag() },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                songsDragState.onDragBy(dragAmount.y)
                                            }
                                        )
                                    }
                                    .then(
                                        if (isDragging) Modifier
                                        else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                                    )
                                    .zIndex(
                                        if (effects.effectiveVerticalStack) {
                                            verticalStackZIndex(idx, stackFocusedIndex, useVerticalStack, isDragging)
                                        } else {
                                            verticalWheelZIndex(idx, wheelCenteredIndex, useVerticalWheel, isDragging)
                                        }
                                    )
                                    .then(
                                        if (effects.effectiveVerticalStack) {
                                            Modifier.verticalStack3DEffect(
                                                listState = songsListState,
                                                itemIndex = idx,
                                                enabled = useVerticalStack,
                                                isDragging = isDragging,
                                                overlapFraction = effects.verticalStackOverlap
                                            )
                                        } else {
                                            Modifier.verticalWheel3DEffect(
                                                listState = songsListState,
                                                itemIndex = idx,
                                                enabled = useVerticalWheel,
                                                isDragging = isDragging,
                                                itemSpacingDp = if (zoomSongs == 0) 6.dp else if (zoomSongs == 2) 10.dp else 8.dp
                                            )
                                        }
                                    )
                                    .graphicsLayer {
                                        translationY += songsDragState.currentDisplacementFor(itemKey)
                                        scaleX *= dragScale
                                        scaleY *= dragScale
                                    }

                                if (effects.effectiveVerticalStack) {
                                    SongVerticalStackCard(
                                        modifier = itemModifier,
                                        index = idx,
                                        cardHeight = stackCardHeight,
                                        positionBadgeNumber = if (isDragging) idx + 1 else null,
                                        track = track,
                                        isCurrentTrack = track.id == currentPlayingId,
                                        isActivelyPlaying = track.id == currentPlayingId && isPlayingNow,
                                        isStackFocused = isStackFocused,
                                        isDragging = isDragging,
                                        activeAccent = resolvedAccent,
                                        isTempHighlighted = track.id == highlightedTrackId,
                                        isFavorite = favoriteIds.contains(track.id),
                                        onTrackClick = handleTrackClick,
                                        onToggleFavoriteTrack = handleToggleFavorite,
                                        onEnqueueNext = onEnqueueNext,
                                        onEnqueueEnd = onEnqueueEnd,
                                        onRequestAddToPlaylist = handleRequestAddToPlaylist,
                                        onShowInfo = handleShowInfo,
                                        onEditMetadata = handleEditMetadata,
                                        onChangeCover = handleChangeCover,
                                        onExcludeFolder = handleExcludeFolder,
                                        onShareTrack = handleShareTrack
                                    )
                                } else {
                                    TrackRow(
                                        modifier = itemModifier,
                                        index = idx,
                                        positionBadgeNumber = if (isDragging) idx + 1 else null,
                                        track = track,
                                        zoomLevel = zoomSongs,
                                        isCurrentTrack = track.id == currentPlayingId,
                                        isActivelyPlaying = track.id == currentPlayingId && isPlayingNow,
                                        isWheelCentered = isWheelCentered,
                                        isDragging = isDragging,
                                        selectionMode = selectionMode,
                                        isSelected = track.id in selectedTrackIds,
                                        hasSavedPosition = (audioPositionsMap[track.id] ?: 0L) > 5_000L,
                                        activeAccent = resolvedAccent,
                                        isTempHighlighted = track.id == highlightedTrackId,
                                        isFavorite = favoriteIds.contains(track.id),
                                        onTrackClick = handleTrackClick,
                                        onToggleFavoriteTrack = handleToggleFavorite,
                                        onEnqueueNext = onEnqueueNext,
                                        onEnqueueEnd = onEnqueueEnd,
                                        onRequestAddToPlaylist = handleRequestAddToPlaylist,
                                        onShowInfo = handleShowInfo,
                                        onEditMetadata = handleEditMetadata,
                                        onChangeCover = handleChangeCover,
                                        onExcludeFolder = handleExcludeFolder,
                                        onShareTrack = handleShareTrack,
                                        onOpenAssignTags = onOpenAssignTags?.let { fn -> { t -> fn(listOf(t)) } },
                                        onOpenTechInfo = onOpenTechInfo,
                                        onBlacklistTrack = onBlacklistTrack,
                                        onBlacklistArtist = onBlacklistArtist,
                                        onResumeAudiobookTrack = onResumeAudiobookTrack
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val savedAlbumsOrder = customOrders["albums"]
                    val filteredAlbums = remember(albums, searchQuery, savedAlbumsOrder) {
                        val base = if (searchQuery.isBlank()) albums
                        else albums.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                                it.artist.contains(searchQuery, ignoreCase = true)
                        }
                        applyCustomOrder(base, savedAlbumsOrder) { "${it.albumId}_${it.name}" }
                    }
                    var draggableAlbums by remember(filteredAlbums) { mutableStateOf(filteredAlbums) }
                    val featuredAlbums = remember(draggableAlbums) { draggableAlbums.take(10) }

                    if (draggableAlbums.isEmpty()) {
                        EmptyMediaState(
                            title = "Sin álbumes",
                            subtitle = "Agrega música local o actualiza el escaneo de tu biblioteca.",
                            youtubeSearchQuery = searchQuery.trim().takeIf { it.isNotEmpty() && !isScanning },
                            onSearchYouTube = triggerYouTubeFallbackIfNeeded,
                            onRefresh = onRefresh
                        )
                    } else if (effects.effectiveVerticalStack || effects.effectiveVerticalWheel) {
                        val albumsWheelDragState = rememberLazyListDragReorderState(
                            listState = albumsWheelState,
                            itemKeyPrefix = "alb_wheel_",
                            dataCount = { draggableAlbums.size },
                            onMove = { from, to ->
                                if (from in draggableAlbums.indices && to in draggableAlbums.indices && from != to) {
                                    val mutable = draggableAlbums.toMutableList()
                                    val moved = mutable.removeAt(from)
                                    mutable.add(to, moved)
                                    draggableAlbums = mutable
                                    haptics.tick()
                                }
                            },
                            onDragStopped = {
                                val movedKeys = draggableAlbums.map { "${it.albumId}_${it.name}" }
                                val movedSet = movedKeys.toHashSet()
                                val tail = albums.map { "${it.albumId}_${it.name}" }.filter { it !in movedSet }
                                onSaveCustomOrder("albums", movedKeys + tail)
                            }
                        )
                        val useVerticalStack = effects.effectiveVerticalStack
                        val stackActive = useVerticalStack && albumsWheelDragState.draggingKey == null
                        val wheelActive = !useVerticalStack && effects.effectiveVerticalWheel && albumsWheelDragState.draggingKey == null
                        val stackFocused by rememberVerticalStackFocusIndex(albumsWheelState, stackActive)
                        val wheelCentered by rememberVerticalWheelCenteredIndex(albumsWheelState, wheelActive)
                        val snapFling = rememberSnapFlingBehavior(lazyListState = albumsWheelState)

                        val targetStackHeight = when {
                            zoomAlbumsCols <= 1 -> 212.dp
                            zoomAlbumsCols == 2 -> 178.dp
                            else -> 148.dp
                        }
                        val stackCardHeight by animateDpAsState(
                            targetValue = targetStackHeight,
                            animationSpec = tween(effects.verticalStackDuration(240)),
                            label = "alb_stack_height"
                        )
                        val albumsListSpacing by animateDpAsState(
                            targetValue = if (useVerticalStack) {
                                verticalStackOverlapSpacing(targetStackHeight, effects.verticalStackOverlap)
                            } else 10.dp,
                            animationSpec = tween(effects.verticalStackDuration(220)),
                            label = "alb_stack_spacing"
                        )

                        LazyColumn(
                            state = albumsWheelState,
                            flingBehavior = if (wheelActive) snapFling else ScrollableDefaults.flingBehavior(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                end = 18.dp,
                                top = if (useVerticalStack) 18.dp else 6.dp,
                                bottom = 158.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(albumsListSpacing),
                            modifier = Modifier
                                .fillMaxSize()
                                .pinchZoomSurfaceTransform(pinchController, effects.pinchZoomEnabled)
                                .lumaPinchToZoom(
                                    enabled = effects.pinchZoomEnabled,
                                    controller = pinchController,
                                    sensitivity = effects.gestureSensitivity,
                                    onZoomIn = {
                                        if (zoomAlbumsCols > 1) {
                                            val next = zoomAlbumsCols - 1
                                            haptics.tick()
                                            onChangeAlbumsZoom(next)
                                            zoomFeedbackLabel = "Tarjetas más grandes"
                                        }
                                    },
                                    onZoomOut = {
                                        if (zoomAlbumsCols < 4) {
                                            val next = zoomAlbumsCols + 1
                                            haptics.tick()
                                            onChangeAlbumsZoom(next)
                                            zoomFeedbackLabel = "Tarjetas compactas"
                                        }
                                    }
                                )
                        ) {
                            itemsIndexed(
                                items = draggableAlbums,
                                key = { _, a -> "alb_wheel_${a.albumId}_${a.name}" },
                                contentType = { _, _ -> if (useVerticalStack) "album_stack_card" else "album_wheel_card" }
                            ) { idx, album ->
                                val itemKey = "alb_wheel_${album.albumId}_${album.name}"
                                val isDragging = albumsWheelDragState.isDragging(itemKey)
                                val isStackFocused = stackActive && idx == stackFocused
                                val isWheelCentered = wheelActive && idx == wheelCentered
                                val hasPlaying = album.tracks.any { it.id == currentPlayingId }
                                val dragScale by animateFloatAsState(
                                    targetValue = if (isDragging && effects.effectiveAnimations) 1.035f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "alb_wheel_drag"
                                )
                                val thumbSize by animateDpAsState(
                                    targetValue = when {
                                        zoomAlbumsCols <= 1 -> 88.dp
                                        zoomAlbumsCols == 2 -> 72.dp
                                        else -> 56.dp
                                    },
                                    animationSpec = tween(effects.duration(220)),
                                    label = "alb_wheel_thumb"
                                )

                                LiquidGlassCard(
                                    cornerRadius = if (useVerticalStack) 24.dp else 20.dp,
                                    strong = hasPlaying || isWheelCentered || isStackFocused || isDragging,
                                    tier = if (isWheelCentered || isStackFocused || isDragging) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                    enableBackdropBlur = false,
                                    onClick = {
                                        if (!pinchController.isClickSuppressed() && albumsWheelDragState.draggingKey == null) {
                                            haptics.tick()
                                            selectedAlbumKey = "${album.albumId}_${album.name}"
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (useVerticalStack) Modifier.height(stackCardHeight) else Modifier
                                        )
                                        .then(
                                            if (isDragging) Modifier
                                            else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                                        )
                                        .zIndex(
                                            if (useVerticalStack) {
                                                verticalStackZIndex(idx, stackFocused, stackActive, isDragging)
                                            } else {
                                                verticalWheelZIndex(idx, wheelCentered, wheelActive, isDragging)
                                            }
                                        )
                                        .then(
                                            if (useVerticalStack) {
                                                Modifier.verticalStack3DEffect(
                                                    listState = albumsWheelState,
                                                    itemIndex = idx,
                                                    enabled = stackActive,
                                                    isDragging = isDragging,
                                                    overlapFraction = effects.verticalStackOverlap
                                                )
                                            } else {
                                                Modifier.verticalWheel3DEffect(
                                                    listState = albumsWheelState,
                                                    itemIndex = idx,
                                                    enabled = wheelActive,
                                                    isDragging = isDragging,
                                                    itemSpacingDp = 10.dp
                                                )
                                            }
                                        )
                                        .graphicsLayer {
                                            translationY += albumsWheelDragState.currentDisplacementFor(itemKey)
                                            scaleX *= dragScale
                                            scaleY *= dragScale
                                        }
                                        .then(
                                            if (hasPlaying || isDragging) {
                                                Modifier.border(
                                                    BorderStroke(1.5.dp, resolvedAccent.copy(alpha = if (isDragging) 0.9f else 0.75f)),
                                                    RoundedCornerShape(if (useVerticalStack) 24.dp else 20.dp)
                                                )
                                            } else Modifier
                                        )
                                        .pointerInput(albumsWheelDragState, itemKey) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    albumsWheelDragState.startDrag(itemKey, idx)
                                                    haptics.impact()
                                                },
                                                onDragEnd = { albumsWheelDragState.endDrag() },
                                                onDragCancel = { albumsWheelDragState.endDrag() },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    albumsWheelDragState.onDragBy(dragAmount.y)
                                                }
                                            )
                                        }
                                ) {
                                    if (useVerticalStack) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            ArtworkThumbnail(
                                                artUri = album.artUri,
                                                title = album.name,
                                                modifier = Modifier.fillMaxSize(),
                                                cornerRadius = 24.dp,
                                                targetSizeDp = 240.dp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Black.copy(alpha = 0.18f),
                                                                Color.Black.copy(alpha = 0.14f),
                                                                Color.Black.copy(alpha = 0.80f)
                                                            )
                                                        )
                                                    )
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isDragging) {
                                                    DragPositionBadge(
                                                        positionOneBased = idx + 1,
                                                        accentColor = resolvedAccent
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color.Black.copy(alpha = 0.45f))
                                                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${album.tracks.size} canciones",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = album.name,
                                                        color = if (hasPlaying) resolvedAccent else Color.White,
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = album.artist,
                                                        color = Color.White.copy(alpha = 0.82f),
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (hasPlaying) {
                                                    MiniEqualizerIndicator(
                                                        isPlaying = isPlayingNow,
                                                        accentColor = resolvedAccent
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ArtworkThumbnail(
                                                artUri = album.artUri,
                                                title = album.name,
                                                modifier = Modifier.size(thumbSize),
                                                cornerRadius = 14.dp,
                                                targetSizeDp = thumbSize
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = album.name,
                                                    color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${album.artist} · ${album.tracks.size} canciones",
                                                    color = palette.textSecondary,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (isDragging) {
                                                DragPositionBadge(
                                                    positionOneBased = idx + 1,
                                                    accentColor = resolvedAccent,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                            }
                                            if (hasPlaying) {
                                                MiniEqualizerIndicator(
                                                    isPlaying = isPlayingNow,
                                                    accentColor = resolvedAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val showAlbumsCoverFlow = !searchOpen && featuredAlbums.size > 1 && effects.effectiveCoverFlow
                        val albumsHeaderCount = if (showAlbumsCoverFlow) 1 else 0
                        val albumsGridDragState = rememberLazyGridDragReorderState(
                            gridState = albumsGridState,
                            itemKeyPrefix = "alb_grid_",
                            headerCount = { albumsHeaderCount },
                            dataCount = { draggableAlbums.size },
                            onMove = { from, to ->
                                if (from in draggableAlbums.indices && to in draggableAlbums.indices && from != to) {
                                    val mutable = draggableAlbums.toMutableList()
                                    val moved = mutable.removeAt(from)
                                    mutable.add(to, moved)
                                    draggableAlbums = mutable
                                    haptics.tick()
                                }
                            },
                            onDragStopped = {
                                val movedKeys = draggableAlbums.map { "${it.albumId}_${it.name}" }
                                val movedSet = movedKeys.toHashSet()
                                val tail = albums.map { "${it.albumId}_${it.name}" }.filter { it !in movedSet }
                                onSaveCustomOrder("albums", movedKeys + tail)
                            }
                        )

                        LazyVerticalGrid(
                            state = albumsGridState,
                            columns = GridCells.Fixed(zoomAlbumsCols),
                            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (zoomAlbumsCols >= 3) 8.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(if (zoomAlbumsCols >= 3) 8.dp else 12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .pinchZoomSurfaceTransform(pinchController, effects.pinchZoomEnabled)
                                .lumaPinchToZoom(
                                    enabled = effects.pinchZoomEnabled,
                                    controller = pinchController,
                                    sensitivity = effects.gestureSensitivity,
                                    onZoomIn = {
                                        if (zoomAlbumsCols > 1) {
                                            val next = zoomAlbumsCols - 1
                                            val anchor = albumsGridState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeAlbumsZoom(next)
                                            zoomFeedbackLabel = "$next ${if (next == 1) "columna" else "columnas"}"
                                            scope.launch { albumsGridState.scrollToItem(anchor) }
                                        }
                                    },
                                    onZoomOut = {
                                        if (zoomAlbumsCols < 4) {
                                            val next = zoomAlbumsCols + 1
                                            val anchor = albumsGridState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeAlbumsZoom(next)
                                            zoomFeedbackLabel = "$next columnas"
                                            scope.launch { albumsGridState.scrollToItem(anchor) }
                                        }
                                    }
                                )
                        ) {
                            if (showAlbumsCoverFlow) {
                                item(
                                    key = "albums_coverflow_strip",
                                    span = { GridItemSpan(maxLineSpan) },
                                    contentType = "albums_featured_strip"
                                ) {
                                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                        Text(
                                            text = "Álbumes destacados",
                                            color = palette.textSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                        CoverFlowCarousel(
                                            items = featuredAlbums,
                                            key = { _, a -> "alb_cf_${a.albumId}_${a.name}" },
                                            baseCardWidth = 148.dp,
                                            onItemClick = { _, album ->
                                                if (!pinchController.isClickSuppressed()) {
                                                    haptics.tick()
                                                    selectedAlbumKey = "${album.albumId}_${album.name}"
                                                }
                                            },
                                            contentType = "album_featured"
                                        ) { _, album, isCentered, cardWidth, onCardClick ->
                                            val hasPlaying = album.tracks.any { it.id == currentPlayingId }
                                            LiquidGlassCard(
                                                cornerRadius = 18.dp,
                                                strong = isCentered || hasPlaying,
                                                tier = if (isCentered) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                                enableBackdropBlur = false,
                                                onClick = onCardClick,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .then(
                                                        if (hasPlaying) {
                                                            Modifier.border(
                                                                BorderStroke(1.5.dp, resolvedAccent.copy(alpha = 0.78f)),
                                                                RoundedCornerShape(18.dp)
                                                            )
                                                        } else Modifier
                                                    )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    ArtworkThumbnail(
                                                        artUri = album.artUri,
                                                        title = album.name,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(cardWidth - 20.dp),
                                                        cornerRadius = 12.dp,
                                                        targetSizeDp = 140.dp
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = album.name,
                                                        color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${album.tracks.size} pistas",
                                                        color = palette.textMuted,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            gridItemsIndexed(
                                items = draggableAlbums,
                                key = { _, it -> "alb_grid_${it.albumId}_${it.name}" },
                                contentType = { _, _ -> "album_card" }
                            ) { idx, album ->
                                val itemKey = "alb_grid_${album.albumId}_${album.name}"
                                val isDragging = albumsGridDragState.isDragging(itemKey)
                                val hasPlaying = album.tracks.any { it.id == currentPlayingId }
                                val compact = zoomAlbumsCols >= 3
                                val dragScale by animateFloatAsState(
                                    targetValue = if (isDragging && effects.effectiveAnimations) 1.045f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "alb_grid_drag"
                                )

                                LiquidGlassCard(
                                    cornerRadius = if (compact) 16.dp else 20.dp,
                                    strong = hasPlaying || isDragging,
                                    tier = if (isDragging) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                    enableBackdropBlur = false,
                                    onClick = {
                                        if (!pinchController.isClickSuppressed() && albumsGridDragState.draggingKey == null) {
                                            haptics.tick()
                                            selectedAlbumKey = "${album.albumId}_${album.name}"
                                        }
                                    },
                                    modifier = Modifier
                                        .then(
                                            if (isDragging) Modifier
                                            else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                                        )
                                        .zIndex(if (isDragging) 18f else 0f)
                                        .graphicsLayer {
                                            translationX = albumsGridDragState.currentDisplacementXFor(itemKey)
                                            translationY = albumsGridDragState.currentDisplacementYFor(itemKey)
                                            scaleX = dragScale
                                            scaleY = dragScale
                                        }
                                        .then(
                                            if (hasPlaying || isDragging) {
                                                Modifier.border(
                                                    BorderStroke(
                                                        if (isDragging) 1.6.dp else 1.4.dp,
                                                        resolvedAccent.copy(alpha = if (isDragging) 0.9f else 0.75f)
                                                    ),
                                                    RoundedCornerShape(if (compact) 16.dp else 20.dp)
                                                )
                                            } else Modifier
                                        )
                                        .pointerInput(albumsGridDragState, itemKey) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    albumsGridDragState.startDrag(itemKey, idx)
                                                    haptics.impact()
                                                },
                                                onDragEnd = { albumsGridDragState.endDrag() },
                                                onDragCancel = { albumsGridDragState.endDrag() },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    albumsGridDragState.onDragBy(dragAmount.x, dragAmount.y)
                                                }
                                            )
                                        }
                                ) {
                                    if (zoomAlbumsCols == 1) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ArtworkThumbnail(
                                                artUri = album.artUri,
                                                title = album.name,
                                                modifier = Modifier.size(72.dp),
                                                cornerRadius = 14.dp,
                                                targetSizeDp = 72.dp
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = album.name,
                                                    color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${album.artist} · ${album.tracks.size} canciones",
                                                    color = palette.textSecondary,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (isDragging) {
                                                DragPositionBadge(
                                                    positionOneBased = idx + 1,
                                                    accentColor = resolvedAccent,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                            }
                                            if (hasPlaying) {
                                                MiniEqualizerIndicator(
                                                    isPlaying = isPlayingNow,
                                                    accentColor = resolvedAccent
                                                )
                                            }
                                        }
                                    } else {
                                        Column(modifier = Modifier.padding(if (compact) 7.dp else 10.dp)) {
                                            Box {
                                                ArtworkThumbnail(
                                                    artUri = album.artUri,
                                                    title = album.name,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(1f),
                                                    cornerRadius = if (compact) 10.dp else 14.dp,
                                                    targetSizeDp = if (compact) 100.dp else 140.dp
                                                )
                                                if (isDragging) {
                                                    DragPositionBadge(
                                                        positionOneBased = idx + 1,
                                                        accentColor = resolvedAccent,
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(6.dp)
                                                    )
                                                }
                                                if (hasPlaying) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(6.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color.Black.copy(alpha = 0.65f))
                                                            .padding(horizontal = 5.dp, vertical = 3.dp)
                                                    ) {
                                                        MiniEqualizerIndicator(
                                                            isPlaying = isPlayingNow,
                                                            accentColor = resolvedAccent
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(if (compact) 5.dp else 8.dp))
                                            Text(
                                                text = album.name,
                                                color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                fontSize = if (compact) 12.sp else 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${album.artist} · ${album.tracks.size}",
                                                color = palette.textSecondary,
                                                fontSize = if (compact) 10.sp else 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val savedArtistsOrder = customOrders["artists"]
                    val filteredArtists = remember(artists, searchQuery, savedArtistsOrder) {
                        val base = if (searchQuery.isBlank()) artists
                        else artists.filter { it.name.contains(searchQuery, ignoreCase = true) }
                        applyCustomOrder(base, savedArtistsOrder) { it.name }
                    }
                    var draggableArtists by remember(filteredArtists) { mutableStateOf(filteredArtists) }
                    val featuredArtists = remember(draggableArtists) { draggableArtists.take(10) }

                    if (draggableArtists.isEmpty()) {
                        EmptyMediaState(
                            title = "Sin artistas",
                            subtitle = "Escanea tu dispositivo para agrupar tus pistas por artista.",
                            youtubeSearchQuery = searchQuery.trim().takeIf { it.isNotEmpty() && !isScanning },
                            onSearchYouTube = triggerYouTubeFallbackIfNeeded,
                            onRefresh = onRefresh
                        )
                    } else if (effects.effectiveVerticalStack || effects.effectiveVerticalWheel) {
                        val artistsWheelDragState = rememberLazyListDragReorderState(
                            listState = artistsWheelState,
                            itemKeyPrefix = "art_wheel_",
                            dataCount = { draggableArtists.size },
                            onMove = { from, to ->
                                if (from in draggableArtists.indices && to in draggableArtists.indices && from != to) {
                                    val mutable = draggableArtists.toMutableList()
                                    val moved = mutable.removeAt(from)
                                    mutable.add(to, moved)
                                    draggableArtists = mutable
                                    haptics.tick()
                                }
                            },
                            onDragStopped = {
                                val movedKeys = draggableArtists.map { it.name }
                                val movedSet = movedKeys.toHashSet()
                                val tail = artists.map { it.name }.filter { it !in movedSet }
                                onSaveCustomOrder("artists", movedKeys + tail)
                            }
                        )
                        val useVerticalStack = effects.effectiveVerticalStack
                        val stackActive = useVerticalStack && artistsWheelDragState.draggingKey == null
                        val wheelActive = !useVerticalStack && effects.effectiveVerticalWheel && artistsWheelDragState.draggingKey == null
                        val stackFocused by rememberVerticalStackFocusIndex(artistsWheelState, stackActive)
                        val wheelCentered by rememberVerticalWheelCenteredIndex(artistsWheelState, wheelActive)
                        val snapFling = rememberSnapFlingBehavior(lazyListState = artistsWheelState)

                        val targetStackHeight = when {
                            zoomArtistsCols <= 1 -> 196.dp
                            zoomArtistsCols == 2 -> 164.dp
                            else -> 138.dp
                        }
                        val stackCardHeight by animateDpAsState(
                            targetValue = targetStackHeight,
                            animationSpec = tween(effects.verticalStackDuration(240)),
                            label = "art_stack_height"
                        )
                        val artistsListSpacing by animateDpAsState(
                            targetValue = if (useVerticalStack) {
                                verticalStackOverlapSpacing(targetStackHeight, effects.verticalStackOverlap)
                            } else 10.dp,
                            animationSpec = tween(effects.verticalStackDuration(220)),
                            label = "art_stack_spacing"
                        )

                        LazyColumn(
                            state = artistsWheelState,
                            flingBehavior = if (wheelActive) snapFling else ScrollableDefaults.flingBehavior(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                end = 18.dp,
                                top = if (useVerticalStack) 18.dp else 6.dp,
                                bottom = 158.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(artistsListSpacing),
                            modifier = Modifier
                                .fillMaxSize()
                                .pinchZoomSurfaceTransform(pinchController, effects.pinchZoomEnabled)
                                .lumaPinchToZoom(
                                    enabled = effects.pinchZoomEnabled,
                                    controller = pinchController,
                                    sensitivity = effects.gestureSensitivity,
                                    onZoomIn = {
                                        if (zoomArtistsCols > 1) {
                                            onChangeArtistsZoom(zoomArtistsCols - 1)
                                            haptics.tick()
                                            zoomFeedbackLabel = "Tarjetas más grandes"
                                        }
                                    },
                                    onZoomOut = {
                                        if (zoomArtistsCols < 4) {
                                            onChangeArtistsZoom(zoomArtistsCols + 1)
                                            haptics.tick()
                                            zoomFeedbackLabel = "Tarjetas compactas"
                                        }
                                    }
                                )
                        ) {
                            itemsIndexed(
                                items = draggableArtists,
                                key = { _, a -> "art_wheel_${a.name}" },
                                contentType = { _, _ -> if (useVerticalStack) "artist_stack_card" else "artist_wheel_card" }
                            ) { idx, artist ->
                                val itemKey = "art_wheel_${artist.name}"
                                val isDragging = artistsWheelDragState.isDragging(itemKey)
                                val isStackFocused = stackActive && idx == stackFocused
                                val isWheelCentered = wheelActive && idx == wheelCentered
                                val hasPlaying = artist.tracks.any { it.id == currentPlayingId }
                                val dragScale by animateFloatAsState(
                                    targetValue = if (isDragging && effects.effectiveAnimations) 1.035f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "art_wheel_drag"
                                )
                                val avatarSize by animateDpAsState(
                                    targetValue = when {
                                        zoomArtistsCols <= 1 -> 74.dp
                                        zoomArtistsCols == 2 -> 60.dp
                                        else -> 48.dp
                                    },
                                    animationSpec = tween(effects.duration(220)),
                                    label = "art_wheel_avatar"
                                )

                                LiquidGlassCard(
                                    cornerRadius = if (useVerticalStack) 24.dp else 20.dp,
                                    strong = hasPlaying || isWheelCentered || isStackFocused || isDragging,
                                    tier = if (isWheelCentered || isStackFocused || isDragging) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                    enableBackdropBlur = false,
                                    onClick = {
                                        if (!pinchController.isClickSuppressed() && artistsWheelDragState.draggingKey == null) {
                                            haptics.tick()
                                            onPlayTracks(artist.tracks, 0)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (useVerticalStack) Modifier.height(stackCardHeight) else Modifier
                                        )
                                        .then(
                                            if (isDragging) Modifier
                                            else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                                        )
                                        .zIndex(
                                            if (useVerticalStack) {
                                                verticalStackZIndex(idx, stackFocused, stackActive, isDragging)
                                            } else {
                                                verticalWheelZIndex(idx, wheelCentered, wheelActive, isDragging)
                                            }
                                        )
                                        .then(
                                            if (useVerticalStack) {
                                                Modifier.verticalStack3DEffect(
                                                    listState = artistsWheelState,
                                                    itemIndex = idx,
                                                    enabled = stackActive,
                                                    isDragging = isDragging,
                                                    overlapFraction = effects.verticalStackOverlap
                                                )
                                            } else {
                                                Modifier.verticalWheel3DEffect(
                                                    listState = artistsWheelState,
                                                    itemIndex = idx,
                                                    enabled = wheelActive,
                                                    isDragging = isDragging,
                                                    itemSpacingDp = 10.dp
                                                )
                                            }
                                        )
                                        .graphicsLayer {
                                            translationY += artistsWheelDragState.currentDisplacementFor(itemKey)
                                            scaleX *= dragScale
                                            scaleY *= dragScale
                                        }
                                        .then(
                                            if (hasPlaying || isDragging) {
                                                Modifier.border(
                                                    BorderStroke(1.5.dp, resolvedAccent.copy(alpha = if (isDragging) 0.9f else 0.75f)),
                                                    RoundedCornerShape(if (useVerticalStack) 24.dp else 20.dp)
                                                )
                                            } else Modifier
                                        )
                                        .pointerInput(artistsWheelDragState, itemKey) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    artistsWheelDragState.startDrag(itemKey, idx)
                                                    haptics.impact()
                                                },
                                                onDragEnd = { artistsWheelDragState.endDrag() },
                                                onDragCancel = { artistsWheelDragState.endDrag() },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    artistsWheelDragState.onDragBy(dragAmount.y)
                                                }
                                            )
                                        }
                                ) {
                                    if (useVerticalStack) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            ArtworkThumbnail(
                                                artUri = artist.artUri,
                                                title = artist.name,
                                                modifier = Modifier.fillMaxSize(),
                                                cornerRadius = 24.dp,
                                                targetSizeDp = 240.dp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Black.copy(alpha = 0.18f),
                                                                Color.Black.copy(alpha = 0.14f),
                                                                Color.Black.copy(alpha = 0.80f)
                                                            )
                                                        )
                                                    )
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isDragging) {
                                                    DragPositionBadge(
                                                        positionOneBased = idx + 1,
                                                        accentColor = resolvedAccent
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color.Black.copy(alpha = 0.45f))
                                                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${artist.tracks.size} canciones",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = artist.name,
                                                    color = if (hasPlaying) resolvedAccent else Color.White,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (hasPlaying) {
                                                    MiniEqualizerIndicator(
                                                        isPlaying = isPlayingNow,
                                                        accentColor = resolvedAccent
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ArtworkThumbnail(
                                                artUri = artist.artUri,
                                                title = artist.name,
                                                modifier = Modifier.size(avatarSize),
                                                cornerRadius = avatarSize / 2,
                                                targetSizeDp = avatarSize
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = artist.name,
                                                    color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${artist.tracks.size} canciones",
                                                    color = palette.textSecondary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            if (isDragging) {
                                                DragPositionBadge(
                                                    positionOneBased = idx + 1,
                                                    accentColor = resolvedAccent,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                            }
                                            if (hasPlaying) {
                                                MiniEqualizerIndicator(
                                                    isPlaying = isPlayingNow,
                                                    accentColor = resolvedAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val showArtistsCoverFlow = !searchOpen && featuredArtists.size > 1 && effects.effectiveCoverFlow
                        val artistsHeaderCount = if (showArtistsCoverFlow) 1 else 0
                        val artistsGridDragState = rememberLazyGridDragReorderState(
                            gridState = artistsGridState,
                            itemKeyPrefix = "art_grid_",
                            headerCount = { artistsHeaderCount },
                            dataCount = { draggableArtists.size },
                            onMove = { from, to ->
                                if (from in draggableArtists.indices && to in draggableArtists.indices && from != to) {
                                    val mutable = draggableArtists.toMutableList()
                                    val moved = mutable.removeAt(from)
                                    mutable.add(to, moved)
                                    draggableArtists = mutable
                                    haptics.tick()
                                }
                            },
                            onDragStopped = {
                                val movedKeys = draggableArtists.map { it.name }
                                val movedSet = movedKeys.toHashSet()
                                val tail = artists.map { it.name }.filter { it !in movedSet }
                                onSaveCustomOrder("artists", movedKeys + tail)
                            }
                        )

                        LazyVerticalGrid(
                            state = artistsGridState,
                            columns = GridCells.Fixed(zoomArtistsCols),
                            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (zoomArtistsCols >= 3) 8.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(if (zoomArtistsCols >= 3) 8.dp else 12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .pinchZoomSurfaceTransform(pinchController, effects.pinchZoomEnabled)
                                .lumaPinchToZoom(
                                    enabled = effects.pinchZoomEnabled,
                                    controller = pinchController,
                                    sensitivity = effects.gestureSensitivity,
                                    onZoomIn = {
                                        if (zoomArtistsCols > 1) {
                                            val next = zoomArtistsCols - 1
                                            val anchor = artistsGridState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeArtistsZoom(next)
                                            zoomFeedbackLabel = "$next ${if (next == 1) "columna" else "columnas"}"
                                            scope.launch { artistsGridState.scrollToItem(anchor) }
                                        }
                                    },
                                    onZoomOut = {
                                        if (zoomArtistsCols < 4) {
                                            val next = zoomArtistsCols + 1
                                            val anchor = artistsGridState.firstVisibleItemIndex
                                            haptics.tick()
                                            onChangeArtistsZoom(next)
                                            zoomFeedbackLabel = "$next columnas"
                                            scope.launch { artistsGridState.scrollToItem(anchor) }
                                        }
                                    }
                                )
                        ) {
                            if (showArtistsCoverFlow) {
                                item(
                                    key = "artists_coverflow_strip",
                                    span = { GridItemSpan(maxLineSpan) },
                                    contentType = "artists_featured_strip"
                                ) {
                                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                        Text(
                                            text = "Artistas destacados",
                                            color = palette.textSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                        CoverFlowCarousel(
                                            items = featuredArtists,
                                            key = { _, a -> "art_cf_${a.name}" },
                                            baseCardWidth = 142.dp,
                                            onItemClick = { _, artist ->
                                                if (!pinchController.isClickSuppressed()) {
                                                    onPlayTracks(artist.tracks, 0)
                                                }
                                            },
                                            contentType = "artist_featured"
                                        ) { _, artist, isCentered, _, onCardClick ->
                                            val hasPlaying = artist.tracks.any { it.id == currentPlayingId }
                                            LiquidGlassCard(
                                                cornerRadius = 20.dp,
                                                strong = isCentered || hasPlaying,
                                                tier = if (isCentered) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                                enableBackdropBlur = false,
                                                onClick = onCardClick,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .then(
                                                        if (hasPlaying) {
                                                            Modifier.border(
                                                                BorderStroke(1.5.dp, resolvedAccent.copy(alpha = 0.78f)),
                                                                RoundedCornerShape(20.dp)
                                                            )
                                                        } else Modifier
                                                    )
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    ArtworkThumbnail(
                                                        artUri = artist.artUri,
                                                        title = artist.name,
                                                        modifier = Modifier.size(86.dp),
                                                        cornerRadius = 43.dp,
                                                        targetSizeDp = 86.dp
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = artist.name,
                                                        color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${artist.tracks.size} canciones",
                                                        color = palette.textSecondary,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            gridItemsIndexed(
                                items = draggableArtists,
                                key = { _, it -> "art_grid_${it.name}" },
                                contentType = { _, _ -> "artist_card" }
                            ) { idx, artist ->
                                val itemKey = "art_grid_${artist.name}"
                                val isDragging = artistsGridDragState.isDragging(itemKey)
                                val hasPlaying = artist.tracks.any { it.id == currentPlayingId }
                                val compact = zoomArtistsCols >= 3
                                val dragScale by animateFloatAsState(
                                    targetValue = if (isDragging && effects.effectiveAnimations) 1.045f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "art_grid_drag"
                                )

                                LiquidGlassCard(
                                    cornerRadius = if (compact) 16.dp else 20.dp,
                                    strong = hasPlaying || isDragging,
                                    tier = if (isDragging) LumaGlassTier.CARD else LumaGlassTier.ROW,
                                    enableBackdropBlur = false,
                                    onClick = {
                                        if (!pinchController.isClickSuppressed() && artistsGridDragState.draggingKey == null) {
                                            haptics.tick()
                                            onPlayTracks(artist.tracks, 0)
                                        }
                                    },
                                    modifier = Modifier
                                        .then(
                                            if (isDragging) Modifier
                                            else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                                        )
                                        .zIndex(if (isDragging) 18f else 0f)
                                        .graphicsLayer {
                                            translationX = artistsGridDragState.currentDisplacementXFor(itemKey)
                                            translationY = artistsGridDragState.currentDisplacementYFor(itemKey)
                                            scaleX = dragScale
                                            scaleY = dragScale
                                        }
                                        .then(
                                            if (hasPlaying || isDragging) {
                                                Modifier.border(
                                                    BorderStroke(
                                                        if (isDragging) 1.6.dp else 1.4.dp,
                                                        resolvedAccent.copy(alpha = if (isDragging) 0.9f else 0.75f)
                                                    ),
                                                    RoundedCornerShape(if (compact) 16.dp else 20.dp)
                                                )
                                            } else Modifier
                                        )
                                        .pointerInput(artistsGridDragState, itemKey) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    artistsGridDragState.startDrag(itemKey, idx)
                                                    haptics.impact()
                                                },
                                                onDragEnd = { artistsGridDragState.endDrag() },
                                                onDragCancel = { artistsGridDragState.endDrag() },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    artistsGridDragState.onDragBy(dragAmount.x, dragAmount.y)
                                                }
                                            )
                                        }
                                ) {
                                    if (zoomArtistsCols == 1) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ArtworkThumbnail(
                                                artUri = artist.artUri,
                                                title = artist.name,
                                                modifier = Modifier.size(62.dp),
                                                cornerRadius = 31.dp,
                                                targetSizeDp = 62.dp
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = artist.name,
                                                    color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${artist.tracks.size} canciones",
                                                    color = palette.textSecondary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            if (isDragging) {
                                                DragPositionBadge(
                                                    positionOneBased = idx + 1,
                                                    accentColor = resolvedAccent,
                                                    modifier = Modifier.padding(end = 6.dp)
                                                )
                                            }
                                            if (hasPlaying) {
                                                MiniEqualizerIndicator(
                                                    isPlaying = isPlayingNow,
                                                    accentColor = resolvedAccent
                                                )
                                            }
                                        }
                                    } else {
                                        Box {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(if (compact) 8.dp else 14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                val avatarDp = if (compact) 58.dp else 86.dp
                                                ArtworkThumbnail(
                                                    artUri = artist.artUri,
                                                    title = artist.name,
                                                    modifier = Modifier.size(avatarDp),
                                                    cornerRadius = avatarDp / 2,
                                                    targetSizeDp = avatarDp
                                                )
                                                Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))
                                                Text(
                                                    text = artist.name,
                                                    color = if (hasPlaying) resolvedAccent else palette.textPrimary,
                                                    fontSize = if (compact) 12.sp else 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${artist.tracks.size} canciones",
                                                    color = palette.textSecondary,
                                                    fontSize = if (compact) 10.sp else 12.sp
                                                )
                                            }
                                            if (isDragging) {
                                                DragPositionBadge(
                                                    positionOneBased = idx + 1,
                                                    accentColor = resolvedAccent,
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PinchZoomOverlayBadge(
                label = zoomFeedbackLabel,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            )
        }
    }
    }

    playlistPickerTrack?.let { targetTrack ->
        AddToPlaylistDialog(
            playlists = playlists,
            onDismiss = { playlistPickerTrack = null },
            onSelectPlaylist = { playlistId ->
                onAddToPlaylist(playlistId, targetTrack.id)
                playlistPickerTrack = null
            }
        )
    }

    batchPlaylistPickerTracks?.let { targets ->
        AddToPlaylistDialog(
            playlists = playlists,
            onDismiss = { batchPlaylistPickerTracks = null },
            onSelectPlaylist = { playlistId ->
                targets.forEach { t -> onAddToPlaylist(playlistId, t.id) }
                batchPlaylistPickerTracks = null
                selectionMode = false
                selectedTrackIds = emptySet()
            }
        )
    }

    confirmBatchDeleteTracks?.let { targets ->
        AlertDialog(
            onDismissRequest = { confirmBatchDeleteTracks = null },
            containerColor = if (palette.isDark) Color(0xF215120E) else palette.backgroundMid,
            titleContentColor = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
            textContentColor = palette.textPrimary,
            title = { Text("Eliminar ${targets.size} canciones") },
            text = {
                Text(
                    "Se eliminarán definitivamente del dispositivo ${targets.size} archivo(s) de audio seleccionados. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmBatchDeleteTracks = null
                        onDeleteTracks?.invoke(targets)
                        selectionMode = false
                        selectedTrackIds = emptySet()
                    }
                ) {
                    Text("Eliminar", color = palette.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmBatchDeleteTracks = null }) {
                    Text("Cancelar", color = palette.textSecondary)
                }
            }
        )
    }

    infoTrack?.let { track ->
        AlertDialog(
            onDismissRequest = { infoTrack = null },
            title = { Text("Información del archivo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Título: ${track.title}", fontSize = 13.sp)
                    Text("Artista: ${track.artist}", fontSize = 13.sp)
                    Text("Álbum: ${track.album}", fontSize = 13.sp)
                    Text("Duración: ${formatDuration(track.durationMs)}", fontSize = 13.sp)
                    Text("Formato: ${track.mimeType}", fontSize = 13.sp)
                    if (track.bitrateKbps > 0) {
                        Text("Tasa de bits: ${track.bitrateKbps} kbps", fontSize = 13.sp)
                    }
                    Text(
                        "Tamaño: ${String.format("%.2f MB", track.sizeBytes / (1024.0 * 1024.0))}",
                        fontSize = 13.sp
                    )
                    if (track.filePath.isNotBlank()) {
                        Text("Ruta: ${track.filePath}", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { infoTrack = null }) { Text("Cerrar") }
            }
        )
    }

    editTrack?.let { track ->
        var titleState by remember(track.id) { mutableStateOf(track.title) }
        var artistState by remember(track.id) { mutableStateOf(track.artist) }
        var albumState by remember(track.id) { mutableStateOf(track.album) }

        AlertDialog(
            onDismissRequest = { editTrack = null },
            title = { Text("Editar metadatos") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleState,
                        onValueChange = { titleState = it },
                        label = { Text("Título") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = artistState,
                        onValueChange = { artistState = it },
                        label = { Text("Artista") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = albumState,
                        onValueChange = { albumState = it },
                        label = { Text("Álbum") },
                        singleLine = true
                    )
                    TextButton(
                        onClick = {
                            coverTargetTrack = track
                            editTrack = null
                            coverPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Elegir portada personalizada")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateTrackMetadata(track, titleState, artistState, albumState)
                        editTrack = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editTrack = null }) { Text("Cancelar") }
            }
        )
    }

    pendingYouTubeFallbackQuery?.let { fallbackQuery ->
        YouTubeFallbackConfirmDialog(
            query = fallbackQuery,
            isVideoSearch = false,
            onConfirmSearchYouTube = {
                pendingYouTubeFallbackQuery = null
                onSearchYouTubeFallback(fallbackQuery)
            },
            onDismiss = {
                pendingYouTubeFallbackQuery = null
            }
        )
    }
}

@Composable
private fun LibraryControlChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val chipAccent = if (palette.isDark && accentColor == palette.accentSecondary) {
        AureoPalette.GoldLight
    } else {
        accentColor
    }
    val bgColor = when {
        active -> chipAccent.copy(alpha = 0.16f)
        palette.isDark -> Color.White.copy(alpha = 0.06f)
        else -> Color.White.copy(alpha = 0.58f)
    }
    val borderColor = when {
        active -> chipAccent.copy(alpha = 0.55f)
        palette.isDark -> Color.White.copy(alpha = 0.14f)
        else -> palette.glassSubtleBorder
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) chipAccent else palette.textSecondary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = if (active) chipAccent else palette.textPrimary,
            fontSize = 11.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyMediaState(
    title: String,
    subtitle: String,
    youtubeSearchQuery: String? = null,
    onSearchYouTube: (() -> Unit)? = null,
    onRefresh: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(38.dp)
                )
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                if (!youtubeSearchQuery.isNullOrBlank() && onSearchYouTube != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.22f))
                            .border(
                                BorderStroke(1.dp, palette.accentSecondary.copy(alpha = 0.55f)),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(onClick = onSearchYouTube)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YouTubeLogoBadge(width = 24.dp, height = 17.dp)
                        Text(
                            text = "Buscar «$youtubeSearchQuery» en YouTube",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(onClick = onRefresh) {
                    Text("Volver a escanear", color = palette.accentSecondary)
                }
            }
        }
    }
}

@Composable
private fun AlbumDetailView(
    album: AlbumGroup,
    favoriteIds: Set<Long>,
    currentPlayingId: Long?,
    isPlayingNow: Boolean,
    activeAccent: Color,
    highlightedTrackId: Long?,
    onBack: () -> Unit,
    onPlayAlbum: (shuffle: Boolean) -> Unit,
    onTrackClick: (Int, AudioTrack) -> Unit,
    onToggleFavoriteTrack: (Long) -> Unit,
    onEnqueueNext: (AudioTrack) -> Unit,
    onEnqueueEnd: (AudioTrack) -> Unit,
    onRequestAddToPlaylist: (AudioTrack) -> Unit,
    onShowInfo: (AudioTrack) -> Unit,
    onEditMetadata: (AudioTrack) -> Unit,
    onChangeCover: (AudioTrack) -> Unit,
    onExcludeFolder: (AudioTrack) -> Unit,
    onShareTrack: (AudioTrack) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val listState = rememberLazyListState()

    val totalDurationMs = remember(album.tracks) { album.tracks.sumOf { it.durationMs } }
    val formatSummary = remember(album.tracks) {
        val mimes = album.tracks.mapNotNull { it.mimeType.substringAfterLast('/').takeIf { ext -> ext.isNotBlank() }?.uppercase() }.distinct()
        val avgBitrate = album.tracks.mapNotNull { it.bitrateKbps.takeIf { b -> b > 0 } }.average().takeIf { !it.isNaN() }?.toInt()
        buildList {
            add("${album.tracks.size} ${if (album.tracks.size == 1) "canción" else "canciones"}")
            if (totalDurationMs > 0L) add(formatDuration(totalDurationMs))
            if (mimes.isNotEmpty()) add(mimes.take(2).joinToString("/"))
            if (avgBitrate != null && avgBitrate > 0) add("$avgBitrate kbps")
        }.joinToString(" · ")
    }
    val hasPlayingInAlbum = remember(album.tracks, currentPlayingId) {
        album.tracks.any { it.id == currentPlayingId }
    }

    var headerDragY by remember { mutableStateOf(0f) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { headerDragY = 0f },
                        onDragEnd = {
                            if (headerDragY > 85f) {
                                haptics.tick()
                                onBack()
                            }
                            headerDragY = 0f
                        },
                        onDragCancel = { headerDragY = 0f },
                        onVerticalDrag = { _, dy -> headerDragY += dy }
                    )
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    haptics.tick()
                    onBack()
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver a álbumes",
                    tint = palette.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = album.name,
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = album.artist,
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasPlayingInAlbum) {
                MiniEqualizerIndicator(
                    isPlaying = isPlayingNow,
                    accentColor = activeAccent,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 158.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "album_hero_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(204.dp)
                                .lumaRgbGlowBorder(
                                    enabled = effects.effectiveLighting && hasPlayingInAlbum,
                                    cornerRadius = 26.dp,
                                    borderWidth = 2.dp,
                                    glowSpread = 6.dp,
                                    animate = hasPlayingInAlbum && isPlayingNow,
                                    alphaMultiplier = if (isPlayingNow) 0.96f else 0.50f
                                )
                        ) {
                            ArtworkThumbnail(
                                artUri = album.artUri,
                                title = album.name,
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = 26.dp,
                                targetSizeDp = 240.dp,
                                enableCrossfade = true
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = album.name,
                            color = palette.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = album.artist,
                            color = activeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatSummary,
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LiquidGlassCard(
                                cornerRadius = 18.dp,
                                strong = true,
                                tier = LumaGlassTier.CARD,
                                borderColors = listOf(activeAccent, palette.accentSecondary),
                                onClick = { onPlayAlbum(false) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = activeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Reproducir",
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            LiquidGlassCard(
                                cornerRadius = 18.dp,
                                tier = LumaGlassTier.ROW,
                                onClick = { onPlayAlbum(true) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = null,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Aleatorio",
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                items = album.tracks,
                key = { _, track -> "alb_detail_track_${track.id}" }
            ) { idx, track ->
                TrackRow(
                    index = idx,
                    track = track,
                    zoomLevel = 1,
                    isCurrentTrack = track.id == currentPlayingId,
                    isActivelyPlaying = track.id == currentPlayingId && isPlayingNow,
                    activeAccent = activeAccent,
                    isTempHighlighted = track.id == highlightedTrackId,
                    isFavorite = favoriteIds.contains(track.id),
                    onTrackClick = onTrackClick,
                    onToggleFavoriteTrack = onToggleFavoriteTrack,
                    onEnqueueNext = onEnqueueNext,
                    onEnqueueEnd = onEnqueueEnd,
                    onRequestAddToPlaylist = onRequestAddToPlaylist,
                    onShowInfo = onShowInfo,
                    onEditMetadata = onEditMetadata,
                    onChangeCover = onChangeCover,
                    onExcludeFolder = onExcludeFolder,
                    onShareTrack = onShareTrack
                )
            }
        }
    }
}

@Composable
private fun TrackRow(
    modifier: Modifier = Modifier,
    index: Int,
    positionBadgeNumber: Int? = null,
    track: AudioTrack,
    zoomLevel: Int,
    isCurrentTrack: Boolean,
    isActivelyPlaying: Boolean,
    isWheelCentered: Boolean = false,
    isDragging: Boolean = false,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    hasSavedPosition: Boolean = false,
    activeAccent: Color,
    isTempHighlighted: Boolean,
    isFavorite: Boolean,
    onTrackClick: (Int, AudioTrack) -> Unit,
    onToggleFavoriteTrack: (Long) -> Unit,
    onEnqueueNext: (AudioTrack) -> Unit,
    onEnqueueEnd: (AudioTrack) -> Unit,
    onRequestAddToPlaylist: (AudioTrack) -> Unit,
    onShowInfo: (AudioTrack) -> Unit,
    onEditMetadata: (AudioTrack) -> Unit,
    onChangeCover: (AudioTrack) -> Unit,
    onExcludeFolder: (AudioTrack) -> Unit,
    onShareTrack: (AudioTrack) -> Unit,
    onOpenAssignTags: ((AudioTrack) -> Unit)? = null,
    onOpenTechInfo: ((AudioTrack) -> Unit)? = null,
    onBlacklistTrack: ((AudioTrack) -> Unit)? = null,
    onBlacklistArtist: ((String) -> Unit)? = null,
    onResumeAudiobookTrack: ((AudioTrack) -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    var menuExpanded by remember { mutableStateOf(false) }

    val highlightColor by animateColorAsState(
        targetValue = when {
            isDragging -> activeAccent.copy(alpha = 0.24f)
            isTempHighlighted -> activeAccent.copy(alpha = 0.24f)
            isCurrentTrack -> activeAccent.copy(alpha = 0.14f)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = effects.duration(340)),
        label = "track_row_bg"
    )
    val activeBorderColor by animateColorAsState(
        targetValue = when {
            isDragging -> activeAccent.copy(alpha = 0.9f)
            isCurrentTrack -> activeAccent.copy(alpha = 0.72f)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = effects.duration(340)),
        label = "track_row_border"
    )
    val durationLabel = remember(track.durationMs) { formatDuration(track.durationMs) }
    val subtitleLabel = remember(track.artist, track.album) { "${track.artist} · ${track.album}" }

    val targetArtSize = when (zoomLevel) {
        0 -> 38.dp
        2 -> 60.dp
        else -> 48.dp
    }
    val targetRowVPad = when (zoomLevel) {
        0 -> 6.dp
        2 -> 11.dp
        else -> 8.dp
    }
    val artSize by animateDpAsState(
        targetValue = targetArtSize,
        animationSpec = tween(durationMillis = effects.duration(220)),
        label = "track_row_art_size"
    )
    val rowVPad by animateDpAsState(
        targetValue = targetRowVPad,
        animationSpec = tween(durationMillis = effects.duration(220)),
        label = "track_row_vpad"
    )

    val rowAccent = if (palette.isDark) AureoPalette.GoldLight else activeAccent
    val elevateCard = isCurrentTrack || isTempHighlighted || isDragging || (selectionMode && isSelected)

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    when {
                        selectionMode && isSelected -> Modifier.background(activeAccent.copy(alpha = 0.16f))
                        highlightColor != Color.Transparent -> Modifier.background(highlightColor)
                        else -> Modifier
                    }
                )
                .padding(horizontal = if (elevateCard) 11.dp else 4.dp, vertical = rowVPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Seleccionada" else "No seleccionada",
                    tint = if (isSelected) activeAccent else palette.textMuted,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(22.dp)
                )
            }
            ArtworkThumbnail(
                artUri = track.albumArtUri,
                title = track.title,
                modifier = Modifier.size(artSize),
                cornerRadius = if (zoomLevel == 0) 9.dp else 12.dp,
                targetSizeDp = artSize
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isCurrentTrack) activeAccent else palette.textPrimary,
                    fontSize = if (zoomLevel == 0) 13.sp else if (zoomLevel == 2) 15.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleLabel,
                    color = if (isCurrentTrack) activeAccent.copy(alpha = 0.8f) else palette.textSecondary,
                    fontSize = if (zoomLevel == 0) 11.sp else 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (positionBadgeNumber != null) {
                DragPositionBadge(
                    positionOneBased = positionBadgeNumber,
                    accentColor = activeAccent,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            if (isCurrentTrack) {
                MiniEqualizerIndicator(
                    isPlaying = isActivelyPlaying,
                    accentColor = rowAccent,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            Text(
                text = durationLabel,
                color = if (isCurrentTrack) rowAccent else palette.textMuted,
                fontSize = 12.sp,
                fontWeight = if (isCurrentTrack) FontWeight.SemiBold else FontWeight.Normal
            )
            IconButton(
                onClick = { onToggleFavoriteTrack(track.id) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                    tint = if (isFavorite) Color(0xFFFF5E9E) else palette.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones",
                        tint = palette.textSecondary
                    )
                }
                if (menuExpanded) {
                    DropdownMenu(
                        expanded = true,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos") },
                            onClick = {
                                menuExpanded = false
                                onToggleFavoriteTrack(track.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reproducir a continuación") },
                            onClick = {
                                menuExpanded = false
                                onEnqueueNext(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Añadir a la cola") },
                            onClick = {
                                menuExpanded = false
                                onEnqueueEnd(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Añadir a playlist") },
                            onClick = {
                                menuExpanded = false
                                onRequestAddToPlaylist(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Editar metadatos") },
                            onClick = {
                                menuExpanded = false
                                onEditMetadata(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Cambiar portada") },
                            onClick = {
                                menuExpanded = false
                                onChangeCover(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Compartir canción") },
                            leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onShareTrack(track)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Información del archivo") },
                            onClick = {
                                menuExpanded = false
                                onShowInfo(track)
                            }
                        )
                        if (onOpenTechInfo != null) {
                            DropdownMenuItem(
                                text = { Text("Calidad técnica de audio") },
                                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenTechInfo(track)
                                }
                            )
                        }
                        if (onOpenAssignTags != null) {
                            DropdownMenuItem(
                                text = { Text("Asignar etiquetas") },
                                leadingIcon = { Icon(Icons.Rounded.Label, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenAssignTags(track)
                                }
                            )
                        }
                        if (hasSavedPosition && onResumeAudiobookTrack != null) {
                            DropdownMenuItem(
                                text = { Text("Reanudar audiolibro") },
                                leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onResumeAudiobookTrack(track)
                                }
                            )
                        }
                        if (onBlacklistTrack != null) {
                            DropdownMenuItem(
                                text = { Text("Excluir de aleatorio") },
                                leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onBlacklistTrack(track)
                                }
                            )
                        }
                        if (onBlacklistArtist != null && track.artist.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("Excluir artista de aleatorio") },
                                onClick = {
                                    menuExpanded = false
                                    onBlacklistArtist(track.artist)
                                }
                            )
                        }
                        if (track.filePath.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("Excluir carpeta") },
                                onClick = {
                                    menuExpanded = false
                                    onExcludeFolder(track)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Always keep ONE stable root Box so transitioning to/from isDragging or isCurrentTrack
    // never tears down the subtree or cancels active long-press drag gestures.
    val rowShape = remember { RoundedCornerShape(18.dp) }
    val cardBgBrush = remember(elevateCard, isDragging, isCurrentTrack, palette.isDark, palette.glassSurfaceStrong, palette.glassSurface) {
        if (!elevateCard) {
            null
        } else {
            val base = if (isDragging) {
                if (palette.isDark) Color(0xFF142A36).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.92f)
            } else {
                if (palette.isDark) palette.glassSurfaceStrong.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.78f)
            }
            val bottom = if (isDragging) {
                if (palette.isDark) Color(0xFF1A160D).copy(alpha = 0.84f) else palette.glassSurface.copy(alpha = 0.88f)
            } else {
                if (palette.isDark) palette.glassSurface.copy(alpha = 0.44f) else palette.glassSurface.copy(alpha = 0.62f)
            }
            Brush.verticalGradient(listOf(base, bottom))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isCurrentTrack && !isDragging) {
                    Modifier.lumaRgbGlowBorder(
                        enabled = true,
                        cornerRadius = 18.dp,
                        borderWidth = 1.9.dp,
                        glowSpread = 5.5.dp,
                        animate = isActivelyPlaying,
                        alphaMultiplier = if (isActivelyPlaying) 0.98f else 0.52f
                    )
                } else Modifier
            )
            .clip(rowShape)
            .then(
                if (cardBgBrush != null) Modifier.background(cardBgBrush) else Modifier
            )
            .then(
                when {
                    isDragging -> Modifier.border(
                        BorderStroke(1.5.dp, activeBorderColor),
                        rowShape
                    )
                    elevateCard && !isCurrentTrack -> Modifier.border(
                        BorderStroke(0.9.dp, palette.glassHighlightBorder.copy(alpha = 0.55f)),
                        rowShape
                    )
                    else -> Modifier
                }
            )
            .clickable { onTrackClick(index, track) }
    ) {
        rowContent()
    }
}

@Composable
private fun SongVerticalStackCard(
    modifier: Modifier = Modifier,
    index: Int,
    cardHeight: Dp,
    positionBadgeNumber: Int? = null,
    track: AudioTrack,
    isCurrentTrack: Boolean,
    isActivelyPlaying: Boolean,
    isStackFocused: Boolean,
    isDragging: Boolean,
    activeAccent: Color,
    isTempHighlighted: Boolean,
    isFavorite: Boolean,
    onTrackClick: (Int, AudioTrack) -> Unit,
    onToggleFavoriteTrack: (Long) -> Unit,
    onEnqueueNext: (AudioTrack) -> Unit,
    onEnqueueEnd: (AudioTrack) -> Unit,
    onRequestAddToPlaylist: (AudioTrack) -> Unit,
    onShowInfo: (AudioTrack) -> Unit,
    onEditMetadata: (AudioTrack) -> Unit,
    onChangeCover: (AudioTrack) -> Unit,
    onExcludeFolder: (AudioTrack) -> Unit,
    onShareTrack: (AudioTrack) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    var menuExpanded by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isDragging -> activeAccent.copy(alpha = 0.92f)
            isCurrentTrack || isTempHighlighted -> activeAccent.copy(alpha = 0.78f)
            isStackFocused -> palette.glassHighlightBorder.copy(alpha = 0.65f)
            else -> palette.glassSubtleBorder
        },
        animationSpec = tween(durationMillis = effects.verticalStackDuration(260)),
        label = "song_stack_border"
    )
    val durationLabel = remember(track.durationMs) { formatDuration(track.durationMs) }
    val subtitleLabel = remember(track.artist, track.album) { "${track.artist} · ${track.album}" }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .then(
                if (isCurrentTrack && !isDragging) {
                    Modifier.lumaRgbGlowBorder(
                        enabled = true,
                        cornerRadius = 24.dp,
                        borderWidth = 2.dp,
                        glowSpread = 6.dp,
                        animate = isActivelyPlaying,
                        alphaMultiplier = if (isActivelyPlaying) 0.98f else 0.52f
                    )
                } else {
                    Modifier.border(
                        BorderStroke(if (isDragging) 1.5.dp else 1.dp, borderColor),
                        RoundedCornerShape(24.dp)
                    )
                }
            ),
        cornerRadius = 24.dp,
        strong = isCurrentTrack || isTempHighlighted || isStackFocused || isDragging,
        tier = if (isStackFocused || isDragging) LumaGlassTier.CARD else LumaGlassTier.ROW,
        enableBackdropBlur = false,
        onClick = { onTrackClick(index, track) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ArtworkThumbnail(
                artUri = track.albumArtUri,
                title = track.title,
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 24.dp,
                targetSizeDp = 240.dp
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.24f),
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.82f)
                            )
                        )
                    )
            )
            if (isCurrentTrack || isDragging || isTempHighlighted) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(activeAccent.copy(alpha = if (isDragging) 0.18f else 0.10f))
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (positionBadgeNumber != null) {
                        DragPositionBadge(
                            positionOneBased = positionBadgeNumber,
                            accentColor = activeAccent
                        )
                    }
                    if (isCurrentTrack) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.48f))
                                .border(0.8.dp, activeAccent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MiniEqualizerIndicator(
                                isPlaying = isActivelyPlaying,
                                accentColor = activeAccent
                            )
                            Text(
                                text = if (isActivelyPlaying) "Sonando" else "En pausa",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.46f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = durationLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavoriteTrack(track.id) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.42f))
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                            tint = if (isFavorite) Color(0xFFFF5E9E) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.42f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Opciones",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        if (menuExpanded) {
                            DropdownMenu(
                                expanded = true,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos") },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleFavoriteTrack(track.id)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Reproducir a continuación") },
                                    onClick = {
                                        menuExpanded = false
                                        onEnqueueNext(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Añadir a la cola") },
                                    onClick = {
                                        menuExpanded = false
                                        onEnqueueEnd(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Añadir a playlist") },
                                    onClick = {
                                        menuExpanded = false
                                        onRequestAddToPlaylist(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Editar metadatos") },
                                    onClick = {
                                        menuExpanded = false
                                        onEditMetadata(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Cambiar portada") },
                                    onClick = {
                                        menuExpanded = false
                                        onChangeCover(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Compartir canción") },
                                    leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onShareTrack(track)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Información del archivo") },
                                    onClick = {
                                        menuExpanded = false
                                        onShowInfo(track)
                                    }
                                )
                                if (track.filePath.isNotBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Excluir carpeta") },
                                        onClick = {
                                            menuExpanded = false
                                            onExcludeFolder(track)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = track.title,
                    color = if (isCurrentTrack) activeAccent else Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleLabel,
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir a playlist") },
        text = {
            if (playlists.isEmpty()) {
                Text("No hay playlists todavía. Crea una en la pestaña Playlists.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPlaylist(playlist.id) }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(playlist.name, fontWeight = FontWeight.Medium)
                            Text("${playlist.tracks.size}")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
