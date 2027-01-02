package com.xanderai.lumaplayer.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xanderai.lumaplayer.LumaApplication
import com.xanderai.lumaplayer.data.backup.DriveAuthOutcome
import com.xanderai.lumaplayer.data.backup.GoogleSignInOutcome
import com.xanderai.lumaplayer.data.backup.RemoteBackupSummary
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.EqualizerState
import com.xanderai.lumaplayer.data.model.LyricLine
import com.xanderai.lumaplayer.data.model.MediaKind
import com.xanderai.lumaplayer.data.model.MediaPermissionState
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.ShuffleConfig
import com.xanderai.lumaplayer.data.model.VideoResizeOption
import com.xanderai.lumaplayer.data.notifications.AureoMusicalNotificationWorker
import com.xanderai.lumaplayer.data.preferences.AppSettings
import com.xanderai.lumaplayer.data.preferences.ConfigurationProfileStore
import com.xanderai.lumaplayer.data.repository.BackgroundMediaSaveResult
import com.xanderai.lumaplayer.data.repository.BatchDeleteOutcome
import com.xanderai.lumaplayer.data.repository.DeleteMediaOutcome
import com.xanderai.lumaplayer.data.repository.DuplicateDeletionGuard
import com.xanderai.lumaplayer.data.repository.MediaDeleteHelper
import com.xanderai.lumaplayer.data.repository.MediaLibraryNotifier
import com.xanderai.lumaplayer.data.repository.ScanSummary
import com.xanderai.lumaplayer.ui.components.AureoAmbientHeaderWash
import com.xanderai.lumaplayer.ui.components.AureoDrawerAction
import com.xanderai.lumaplayer.ui.components.AureoGlassDialogSurface
import com.xanderai.lumaplayer.ui.components.AureoSideDrawerOverlay
import com.xanderai.lumaplayer.ui.components.BottomNavTab
import com.xanderai.lumaplayer.ui.components.LiquidGlassBottomNav
import com.xanderai.lumaplayer.ui.components.LumaBackdrop
import com.xanderai.lumaplayer.ui.components.MiniPlayerBar
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.screens.AssignTagsDialog
import com.xanderai.lumaplayer.ui.screens.AudioTechInfoDialog
import com.xanderai.lumaplayer.ui.screens.AudiobookBookmarksDialog
import com.xanderai.lumaplayer.ui.screens.BackgroundGalleryDialog
import com.xanderai.lumaplayer.ui.screens.BatchMetadataEditorDialog
import com.xanderai.lumaplayer.ui.screens.EqualizerScreen
import com.xanderai.lumaplayer.ui.screens.ExpandedPlayerScreen
import com.xanderai.lumaplayer.ui.screens.HomeLayoutCustomizerDialog
import com.xanderai.lumaplayer.ui.screens.HomeScreen
import com.xanderai.lumaplayer.ui.screens.ListeningStatsScreen
import com.xanderai.lumaplayer.ui.screens.Mp4ToMp3Screen
import com.xanderai.lumaplayer.ui.screens.MusicLibraryScreen
import com.xanderai.lumaplayer.ui.screens.NowPlayingGalleryDialog
import com.xanderai.lumaplayer.ui.screens.PlaylistsScreen
import com.xanderai.lumaplayer.ui.screens.QueueScreen
import com.xanderai.lumaplayer.ui.screens.QuickActionsCustomizerDialog
import com.xanderai.lumaplayer.ui.screens.SettingsCategory
import com.xanderai.lumaplayer.ui.screens.SettingsScreen
import com.xanderai.lumaplayer.ui.screens.ShuffleAndBlacklistDialog
import com.xanderai.lumaplayer.ui.screens.SleepTimerDialog
import com.xanderai.lumaplayer.ui.screens.SmartPlaylistsScreen
import com.xanderai.lumaplayer.ui.screens.SplashScreen
import com.xanderai.lumaplayer.ui.screens.TagsManagerScreen
import com.xanderai.lumaplayer.ui.screens.VideoLibraryScreen
import com.xanderai.lumaplayer.ui.screens.VideoPlayerScreen
import com.xanderai.lumaplayer.ui.screens.WidgetsPickerScreen
import com.xanderai.lumaplayer.ui.screens.YouTubePlayerScreen
import com.xanderai.lumaplayer.ui.screens.YouTubeScreen
import com.xanderai.lumaplayer.studio.ui.StudioEditorScreen
import com.xanderai.lumaplayer.studio.ui.StudioHubScreen
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaContentLayer
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import com.xanderai.lumaplayer.ui.theme.defaultDynamicPaletteFor
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val MAIN_TAB_ORDER = listOf(
    BottomNavTab.MUSIC,
    BottomNavTab.VIDEOS,
    BottomNavTab.SETTINGS
)

private val MAIN_TAB_ROUTES = setOf(
    BottomNavTab.HOME.route,
    BottomNavTab.MUSIC.route,
    BottomNavTab.VIDEOS.route,
    BottomNavTab.PLAYLISTS.route,
    BottomNavTab.SETTINGS.route
)

private val TAB_ORDER_MAP = mapOf(
    BottomNavTab.MUSIC.route to 0,
    BottomNavTab.VIDEOS.route to 1,
    BottomNavTab.SETTINGS.route to 2
)

private enum class PendingDriveAction {
    AUTHORIZE_ONLY,
    BACKUP,
    LOAD_LIST,
    RESTORE
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private val EDGE_SWIPE_BACK_ROUTES = setOf(
    "music_search",
    "music_favorites",
    "queue",
    "equalizer",
    "studio_hub",
    "widgets",
    "mp4_to_mp3?videoId={videoId}&videoUri={videoUri}"
)

private val PLAYER_OVERLAY_HIDDEN_ROUTES = setOf(
    "splash",
    "queue",
    "equalizer",
    "video_player",
    "youtube_player/{videoId}",
    "studio_hub",
    "studio_editor?projectId={projectId}&videoId={videoId}",
    "mp4_to_mp3?videoId={videoId}&videoUri={videoUri}"
)

@Composable
fun LumaNavHost(
    app: LumaApplication,
    permissionState: MediaPermissionState,
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
    onPipEligibilityChanged: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    notificationsPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
    pendingNotificationTab: String? = null,
    onConsumeNotificationTab: () -> Unit = {}
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val playbackState by app.playbackController.uiState.collectAsState()
    val settings by app.preferences.settingsFlow.collectAsState(initial = AppSettings())

    val tracks by app.repository.audioTracks.collectAsState()
    val videos by app.repository.videos.collectAsState()
    val studioProjects by app.studioRepository.projects.collectAsState()
    val isScanning by app.repository.isScanning.collectAsState()
    val scanSummary by app.repository.lastScanSummary.collectAsState(initial = ScanSummary())
    val albums by app.repository.albumsFlow.collectAsState(initial = emptyList())
    val artists by app.repository.artistsFlow.collectAsState(initial = emptyList())
    val playlists by app.repository.playlistsFlow.collectAsState(initial = emptyList())
    val favoriteIds by app.repository.favoriteIdsFlow.collectAsState(initial = emptySet())
    val recentTracks by app.repository.recentHistoryTracksFlow.collectAsState(initial = emptyList())
    val duplicates by app.repository.duplicatesFlow.collectAsState(initial = emptyList())
    val excludedPaths by app.repository.excludedPathsFlow.collectAsState(initial = emptyList())
    val customOrders by app.repository.customOrdersFlow.collectAsState(initial = emptyMap())
    val backupState by app.backupManager.uiState.collectAsState()
    val tags by app.repository.tagsFlow.collectAsState(initial = emptyList())
    val trackTagIdsMap by app.repository.trackTagIdsMapFlow.collectAsState(initial = emptyMap())
    val smartPlaylists by app.repository.smartPlaylistsFlow.collectAsState(initial = emptyList())
    val playEvents by app.repository.playEventsFlow.collectAsState(initial = emptyList())
    val trackStatsMap by app.repository.trackStatsMapFlow.collectAsState(initial = emptyMap())
    val blacklist by app.repository.blacklistFlow.collectAsState(initial = emptyList())
    val audioPositionsMap by app.repository.audioPositionsMapFlow.collectAsState(initial = emptyMap())
    val audioPositionMsMap = remember(audioPositionsMap) {
        audioPositionsMap.mapValues { it.value.positionMs }
    }
    val liveProgress by app.playbackController.progressState.collectAsState()

    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val density = LocalDensity.current
    val edgeZonePx = remember(density) { with(density) { 28.dp.toPx() } }
    val fallbackDynamic = remember(palette) { defaultDynamicPaletteFor(palette) }

    var selectedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var pendingAlbumKey by remember { mutableStateOf<String?>(null) }
    var currentLyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }
    var dynamicPalette by remember { mutableStateOf(fallbackDynamic) }

    // Expansion dialogs state
    var techInfoTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var assignTagsTracks by remember { mutableStateOf<List<AudioTrack>?>(null) }
    var batchEditTracks by remember { mutableStateOf<List<AudioTrack>?>(null) }
    var showShuffleDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }
    var showHomeLayoutDialog by remember { mutableStateOf(false) }
    var showQuickActionsDialog by remember { mutableStateOf(false) }
    var isBackgroundGalleryOpen by remember { mutableStateOf(false) }
    var showBackgroundGalleryFromDrawer by remember { mutableStateOf(false) }
    var showNowPlayingGalleryFromPlayer by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var locateTrackRequest by remember { mutableIntStateOf(0) }
    var isPlayerOverlayOpen by remember { mutableStateOf(false) }
    var pendingSettingsHighlightKey by remember { mutableStateOf<String?>(null) }

    // Permanent deletion states & launchers
    var pendingDeleteTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var pendingBatchDeleteTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var pendingBatchAlreadyDeleted by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var pendingManageMediaTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var showManageMediaExplainDialog by remember { mutableStateOf(false) }
    var noticeDialogTitle by remember { mutableStateOf<String?>(null) }
    var noticeDialogMessage by remember { mutableStateOf<String?>(null) }

    // Configuration profiles state
    var configProfiles by remember { mutableStateOf(ConfigurationProfileStore.loadProfiles(context)) }
    var activeProfileId by remember { mutableStateOf(ConfigurationProfileStore.getActiveProfileId(context)) }

    // Google Drive authorization & backup/restore orchestration
    var pendingDriveAction by remember { mutableStateOf<PendingDriveAction?>(null) }
    var pendingRestoreSummary by remember { mutableStateOf<RemoteBackupSummary?>(null) }

    val finishConfirmedDelete: suspend (AudioTrack) -> Unit = { track ->
        app.playbackController.onTrackPermanentlyDeleted(track.id)
        app.repository.finalizeTrackDeletion(track)
        pendingDeleteTrack = null
        noticeDialogTitle = "Canción eliminada"
        noticeDialogMessage = "«${track.title}» se eliminó definitivamente del dispositivo."
    }

    val proceedSystemDeleteRef = remember { mutableStateOf<(AudioTrack) -> Unit>({}) }

    val deleteIntentSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val track = pendingDeleteTrack ?: return@rememberLauncherForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                val alreadyGone = MediaDeleteHelper.verifyUriDeleted(context, track.contentUri)
                if (alreadyGone) {
                    finishConfirmedDelete(track)
                } else {
                    when (val retry = MediaDeleteHelper.attemptPermanentAudioDelete(context, track)) {
                        is DeleteMediaOutcome.Deleted -> finishConfirmedDelete(track)
                        is DeleteMediaOutcome.Failed -> {
                            pendingDeleteTrack = null
                            noticeDialogTitle = "No se pudo eliminar"
                            noticeDialogMessage = retry.message
                        }
                        else -> {
                            pendingDeleteTrack = null
                        }
                    }
                }
            }
        } else {
            // User declined system prompt: preserve audio file, DB and playback untouched
            pendingDeleteTrack = null
        }
    }

    val legacyWriteDeleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val track = pendingDeleteTrack ?: return@rememberLauncherForActivityResult
        if (granted) {
            proceedSystemDeleteRef.value(track)
        } else {
            pendingDeleteTrack = null
            noticeDialogTitle = "Permiso requerido"
            noticeDialogMessage = "Se necesita permiso de escritura en el almacenamiento para eliminar archivos en esta versión de Android."
        }
    }

    val manageMediaSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val track = pendingManageMediaTrack
        pendingManageMediaTrack = null
        if (track != null) {
            proceedSystemDeleteRef.value(track)
        }
    }

    val proceedSystemDelete: (AudioTrack) -> Unit = { track ->
        pendingDeleteTrack = track
        scope.launch {
            when (val outcome = MediaDeleteHelper.attemptPermanentAudioDelete(context, track)) {
                is DeleteMediaOutcome.Deleted -> finishConfirmedDelete(track)
                is DeleteMediaOutcome.NeedsIntentSenderApproval -> {
                    deleteIntentSenderLauncher.launch(
                        IntentSenderRequest.Builder(outcome.intentSender).build()
                    )
                }
                is DeleteMediaOutcome.NeedsLegacyWritePermission -> {
                    legacyWriteDeleteLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
                is DeleteMediaOutcome.Failed -> {
                    pendingDeleteTrack = null
                    noticeDialogTitle = "No se pudo eliminar"
                    noticeDialogMessage = outcome.message
                }
            }
        }
    }
    proceedSystemDeleteRef.value = proceedSystemDelete

    val startPermanentDeleteFlow: (AudioTrack) -> Unit = { track ->
        if (MediaDeleteHelper.canOfferManageMediaSetting() &&
            !MediaDeleteHelper.canManageMediaSilently(context) &&
            !settings.manageMediaPromptShown
        ) {
            pendingManageMediaTrack = track
            showManageMediaExplainDialog = true
        } else {
            proceedSystemDelete(track)
        }
    }

    val finishBatchConfirmedDelete: suspend (List<AudioTrack>, List<AudioTrack>) -> Unit = { deleted, failed ->
        deleted.forEach { track ->
            app.playbackController.onTrackPermanentlyDeleted(track.id)
        }
        if (deleted.isNotEmpty()) {
            app.repository.finalizeTracksDeletion(deleted)
        }
        pendingBatchDeleteTracks = emptyList()
        pendingBatchAlreadyDeleted = emptyList()
        noticeDialogTitle = when {
            deleted.isNotEmpty() && failed.isEmpty() -> "Duplicados eliminados"
            deleted.isNotEmpty() -> "Eliminación parcial"
            else -> "No se pudo eliminar"
        }
        noticeDialogMessage = when {
            deleted.isNotEmpty() && failed.isEmpty() ->
                "Se eliminaron definitivamente ${deleted.size} archivo(s) de audio del dispositivo y se limpiaron sus referencias."
            deleted.isNotEmpty() ->
                "Se eliminaron ${deleted.size} archivo(s), pero ${failed.size} no pudieron eliminarse del dispositivo."
            else ->
                "El sistema no pudo eliminar los archivos seleccionados."
        }
    }

    val proceedBatchDeleteRef = remember { mutableStateOf<(List<AudioTrack>) -> Unit>({}) }

    val batchDeleteIntentSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val pending = pendingBatchDeleteTracks
        val already = pendingBatchAlreadyDeleted
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                val newlyDeleted = mutableListOf<AudioTrack>()
                val stillPresent = mutableListOf<AudioTrack>()
                pending.forEach { track ->
                    if (MediaDeleteHelper.verifyUriDeleted(context, track.contentUri)) {
                        newlyDeleted.add(track)
                    } else {
                        stillPresent.add(track)
                    }
                }
                if (stillPresent.isNotEmpty() && pending.size > 1 && Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                    // On Android 10 RecoverableSecurityException authorizes one item at a time; continue with remaining
                    pendingBatchAlreadyDeleted = already + newlyDeleted
                    proceedBatchDeleteRef.value(stillPresent)
                } else {
                    finishBatchConfirmedDelete(already + newlyDeleted, stillPresent)
                }
            }
        } else {
            scope.launch {
                if (already.isNotEmpty()) {
                    finishBatchConfirmedDelete(already, pending)
                } else {
                    pendingBatchDeleteTracks = emptyList()
                    pendingBatchAlreadyDeleted = emptyList()
                }
            }
        }
    }

    val batchLegacyWriteDeleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val tracksToDelete = pendingBatchDeleteTracks
        if (granted && tracksToDelete.isNotEmpty()) {
            proceedBatchDeleteRef.value(tracksToDelete)
        } else {
            pendingBatchDeleteTracks = emptyList()
            pendingBatchAlreadyDeleted = emptyList()
            noticeDialogTitle = "Permiso requerido"
            noticeDialogMessage = "Se necesita permiso de escritura en el almacenamiento para eliminar archivos en esta versión de Android."
        }
    }

    val proceedBatchDelete: (List<AudioTrack>) -> Unit = { batch ->
        pendingBatchDeleteTracks = batch
        scope.launch {
            when (val outcome = MediaDeleteHelper.attemptBatchPermanentAudioDelete(context, batch)) {
                is BatchDeleteOutcome.Completed -> {
                    val allDeleted = pendingBatchAlreadyDeleted + outcome.deleted
                    finishBatchConfirmedDelete(allDeleted, outcome.failed)
                }
                is BatchDeleteOutcome.NeedsIntentSenderApproval -> {
                    pendingBatchAlreadyDeleted = pendingBatchAlreadyDeleted + outcome.alreadyDeleted
                    pendingBatchDeleteTracks = outcome.pendingTracks
                    batchDeleteIntentSenderLauncher.launch(
                        IntentSenderRequest.Builder(outcome.intentSender).build()
                    )
                }
                is BatchDeleteOutcome.NeedsLegacyWritePermission -> {
                    pendingBatchDeleteTracks = outcome.tracks
                    batchLegacyWriteDeleteLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
                is BatchDeleteOutcome.Failed -> {
                    val already = pendingBatchAlreadyDeleted
                    if (already.isNotEmpty()) {
                        finishBatchConfirmedDelete(already, batch)
                    } else {
                        pendingBatchDeleteTracks = emptyList()
                        pendingBatchAlreadyDeleted = emptyList()
                        noticeDialogTitle = "No se pudo eliminar"
                        noticeDialogMessage = outcome.message
                    }
                }
            }
        }
    }
    proceedBatchDeleteRef.value = proceedBatchDelete

    val startBatchPermanentDeleteFlow: (List<AudioTrack>) -> Unit = { selectedTracks ->
        if (selectedTracks.isNotEmpty()) {
            val plan = DuplicateDeletionGuard.buildSafePlan(
                groups = duplicates,
                requestedTracks = selectedTracks,
                liveLibrary = tracks
            )
            if (!plan.canExecute) {
                pendingBatchDeleteTracks = emptyList()
                pendingBatchAlreadyDeleted = emptyList()
                noticeDialogTitle = "Eliminación bloqueada por seguridad"
                noticeDialogMessage = when {
                    plan.blockedGroupSignatures.isNotEmpty() ->
                        "No se permite eliminar todas las copias de un grupo de duplicados. Conserva al menos 1 archivo por grupo."
                    plan.mismatchedIds.isNotEmpty() ->
                        "Algunos archivos seleccionados ya no coinciden con la biblioteca actual. Actualiza la lista e inténtalo de nuevo."
                    else ->
                        "No hay copias válidas para eliminar de forma segura."
                }
            } else {
                pendingBatchAlreadyDeleted = emptyList()
                proceedBatchDelete(plan.tracksToDelete)
            }
        }
    }

    val runDriveActionWithToken: (String, PendingDriveAction, RemoteBackupSummary?) -> Unit = { token, action, summary ->
        when (action) {
            PendingDriveAction.AUTHORIZE_ONLY -> Unit
            PendingDriveAction.BACKUP -> app.backupManager.launchBackupAsync(token)
            PendingDriveAction.LOAD_LIST -> {
                scope.launch { app.backupManager.loadAvailableBackups(token) }
            }
            PendingDriveAction.RESTORE -> {
                if (summary != null) {
                    app.backupManager.launchRestoreAsync(token, summary)
                }
            }
        }
    }

    val driveResolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val action = pendingDriveAction ?: PendingDriveAction.AUTHORIZE_ONLY
        val summary = pendingRestoreSummary
        pendingDriveAction = null
        pendingRestoreSummary = null

        if (result.resultCode == Activity.RESULT_OK) {
            when (val outcome = app.backupManager.authManager.extractTokenFromResolutionIntent(result.data)) {
                is DriveAuthOutcome.Authorized -> {
                    scope.launch {
                        app.backupManager.onDriveAuthorizationGranted()
                        runDriveActionWithToken(outcome.accessToken, action, summary)
                    }
                }
                is DriveAuthOutcome.Error -> {
                    noticeDialogTitle = "Autorización de Google Drive"
                    noticeDialogMessage = outcome.message
                }
                else -> Unit
            }
        } else {
            noticeDialogTitle = "Permiso no concedido"
            noticeDialogMessage = "No se otorgó permiso para acceder a Google Drive."
        }
    }

    val triggerDriveAction: (PendingDriveAction, RemoteBackupSummary?) -> Unit = { action, summary ->
        if (!backupState.account.isLinked) {
            noticeDialogTitle = "Cuenta no vinculada"
            noticeDialogMessage = "Inicia sesión primero con tu cuenta de Google en «Copia de seguridad y cuenta»."
        } else {
            scope.launch {
                when (val outcome = app.backupManager.authManager.authorizeDriveScope()) {
                    is DriveAuthOutcome.Authorized -> {
                        app.backupManager.onDriveAuthorizationGranted()
                        runDriveActionWithToken(outcome.accessToken, action, summary)
                    }
                    is DriveAuthOutcome.ResolutionRequired -> {
                        pendingDriveAction = action
                        pendingRestoreSummary = summary
                        driveResolutionLauncher.launch(
                            IntentSenderRequest.Builder(outcome.intentSender).build()
                        )
                    }
                    is DriveAuthOutcome.Error -> {
                        noticeDialogTitle = "Error de Google Drive"
                        noticeDialogMessage = outcome.message
                    }
                }
            }
        }
    }

    val legacyRestoreWriteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val summary = pendingRestoreSummary
        if (granted && summary != null) {
            triggerDriveAction(PendingDriveAction.RESTORE, summary)
        } else {
            pendingRestoreSummary = null
            noticeDialogTitle = "Permiso de almacenamiento"
            noticeDialogMessage = "Se requiere permiso de escritura en el almacenamiento para guardar las canciones restauradas."
        }
    }

    val startRestoreFlow: (RemoteBackupSummary) -> Unit = { summary ->
        if (!permissionState.audioGranted) {
            onRequestPermission()
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingRestoreSummary = summary
            legacyRestoreWriteLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            triggerDriveAction(PendingDriveAction.RESTORE, summary)
        }
    }

    LaunchedEffect(playbackState.currentMediaId, tracks) {
        val currentTrack = tracks.find { it.id == playbackState.currentMediaId }
        currentLyrics = if (currentTrack != null) {
            app.repository.loadLyrics(currentTrack)
        } else emptyList()
    }

    LaunchedEffect(
        playbackState.currentArtUri,
        palette.isDark,
        settings.dynamicColorsEnabled,
        effects.batterySaverMode
    ) {
        dynamicPalette = if (settings.dynamicColorsEnabled && !effects.batterySaverMode) {
            app.artworkCacheManager.extractDynamicPalette(
                artUri = playbackState.currentArtUri,
                isDark = palette.isDark
            ) ?: fallbackDynamic
        } else {
            fallbackDynamic
        }
    }

    val ambientColors: Pair<Color, Color>? = remember(dynamicPalette) {
        if (dynamicPalette.hasArtwork) dynamicPalette.primary to dynamicPalette.secondary else null
    }
    val extraAmbientColors: List<Color>? = remember(dynamicPalette) {
        if (dynamicPalette.hasArtwork) listOf(dynamicPalette.accent, dynamicPalette.complementary) else null
    }
    val activeAccentColor: Color? = remember(effects.effectiveDynamicColors, dynamicPalette) {
        if (effects.effectiveDynamicColors && dynamicPalette.hasArtwork) dynamicPalette.secondary else null
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

    val isSettingsCategoryRoute = currentRoute.startsWith("settings/")
    val showChrome = currentRoute in MAIN_TAB_ROUTES || isSettingsCategoryRoute
    val canSwipeTabs = currentRoute in TAB_ORDER_MAP.keys && selectedPlaylistId == null && !isDrawerOpen
    val isPlayerOverlayVisible = isPlayerOverlayOpen && currentRoute !in PLAYER_OVERLAY_HIDDEN_ROUTES
    val contentLayer = rememberGraphicsLayer()
    val isFullscreenVideoRoute = currentRoute == "video_player" || currentRoute?.startsWith("youtube_player") == true
    val recordChromeLayer = showChrome &&
        !isFullscreenVideoRoute &&
        !isPlayerOverlayVisible &&
        (effects.effectiveBlurLevel > 0f || effects.effectiveRefractionLevel > 0f) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val selectMainTab: (BottomNavTab) -> Unit = remember(navController) {
        { tab ->
            pendingAlbumKey = null
            if (tab == BottomNavTab.PLAYLISTS) selectedPlaylistId = null
            val currentDestinationRoute = navController.currentDestination?.route
            if (tab == BottomNavTab.SETTINGS && currentDestinationRoute?.startsWith("settings/") == true) {
                navController.popBackStack(BottomNavTab.SETTINGS.route, inclusive = false)
            } else {
                navController.navigate(tab.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }
    val latestRoute by rememberUpdatedState(currentRoute)
    val latestCanSwipeTabs by rememberUpdatedState(canSwipeTabs)
    val latestSelectedPlaylistId by rememberUpdatedState(selectedPlaylistId)
    val latestSensitivity by rememberUpdatedState(effects.gestureSensitivity)
    val latestGestureHaptics by rememberUpdatedState(effects.effectiveGestureHaptics)

    LaunchedEffect(isPlayerOverlayOpen, playbackState.currentMediaId, playbackState.queue.size) {
        if (isPlayerOverlayOpen && playbackState.currentMediaId == null && playbackState.queue.isEmpty()) {
            isPlayerOverlayOpen = false
        }
    }

    LaunchedEffect(currentRoute, playbackState.isPlaying, playbackState.currentMediaId, videos) {
        if (currentRoute != BottomNavTab.MUSIC.route) {
            pendingAlbumKey = null
        }
        val activeVideo = videos.find { it.id == playbackState.currentMediaId }
        onPipEligibilityChanged(
            currentRoute == "video_player" && playbackState.isPlaying,
            activeVideo?.width ?: 16,
            activeVideo?.height ?: 9
        )
    }

    LaunchedEffect(currentRoute, pendingNotificationTab) {
        val target = pendingNotificationTab ?: return@LaunchedEffect
        if (currentRoute == "splash") return@LaunchedEffect
        isPlayerOverlayOpen = false
        when (target) {
            MediaLibraryNotifier.TAB_MUSIC -> selectMainTab(BottomNavTab.MUSIC)
            MediaLibraryNotifier.TAB_VIDEOS -> selectMainTab(BottomNavTab.VIDEOS)
        }
        onConsumeNotificationTab()
    }

    val openYouTubeSearch: (String?) -> Unit = { query ->
        val clean = query?.trim().orEmpty()
        val route = if (clean.isEmpty()) "youtube" else "youtube?query=${Uri.encode(clean)}"
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val shouldPauseBackdrop =
        isBackgroundGalleryOpen ||
            showBackgroundGalleryFromDrawer ||
            showNowPlayingGalleryFromPlayer ||
            isPlayerOverlayVisible ||
            isFullscreenVideoRoute ||
            currentRoute == "splash" ||
            currentRoute == "player" ||
            currentRoute?.startsWith("studio") == true

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (recordChromeLayer) {
                        Modifier.drawWithContent {
                            contentLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(contentLayer)
                        }
                    } else Modifier
                )
        ) {
            LumaBackdrop(
                customBackgroundPath = settings.customBackgroundPath,
                customBackgroundType = settings.customBackgroundType,
                presetBackgroundId = settings.presetBackgroundId,
                pauseBackgroundAnimation = shouldPauseBackdrop,
                backgroundBlur = settings.backgroundBlur,
                backgroundDim = settings.backgroundDim,
                backgroundBrightness = settings.backgroundBrightness,
                ambientColors = if (settings.dynamicBackgroundEnabled) ambientColors else null,
                extraAmbientColors = if (settings.dynamicBackgroundEnabled) extraAmbientColors else null
            ) {
                if (!isFullscreenVideoRoute && currentRoute != "player" && currentRoute?.startsWith("studio") != true) {
                    AureoAmbientHeaderWash(
                        height = 248.dp,
                        intensity = if (showChrome) 0.92f else 0.72f
                    )
                }
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .then(if (!isFullscreenVideoRoute) Modifier.statusBarsPadding() else Modifier)
                    ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(navController, edgeZonePx) {
                            awaitEachGesture {
                                val down = awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial
                                )
                                val isLeftEdge = down.position.x <= edgeZonePx
                                val isEdgeSwipe = isLeftEdge ||
                                    down.position.x >= size.width - edgeZonePx
                                val canEdgeBack = isLeftEdge && (
                                    (latestRoute == BottomNavTab.PLAYLISTS.route && latestSelectedPlaylistId != null) ||
                                        latestRoute in EDGE_SWIPE_BACK_ROUTES ||
                                        latestRoute.startsWith("settings/") ||
                                        latestRoute.startsWith("youtube?query=") ||
                                        latestRoute == "youtube"
                                    )
                                if (!latestCanSwipeTabs && !canEdgeBack) return@awaitEachGesture
                                val pass = if (isEdgeSwipe) PointerEventPass.Initial else PointerEventPass.Main

                                var accumX = 0f
                                var accumY = 0f
                                var axisLocked = false
                                val slop = viewConfiguration.touchSlop
                                val threshold = latestSensitivity.thresholdPx

                                while (true) {
                                    val event = awaitPointerEvent(pass = pass)
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.size >= 2) break

                                    val tracked = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!tracked.pressed) break
                                    if (!isEdgeSwipe && tracked.isConsumed) break

                                    val delta = tracked.positionChange()
                                    accumX += delta.x
                                    accumY += delta.y

                                    if (!axisLocked) {
                                        if (abs(accumX) > slop || abs(accumY) > slop) {
                                            if (abs(accumX) > abs(accumY) * 1.45f) {
                                                axisLocked = true
                                            } else {
                                                break
                                            }
                                        }
                                    }

                                    if (axisLocked && abs(accumX) >= threshold) {
                                        if (canEdgeBack && accumX > 0f) {
                                            if (latestGestureHaptics) haptics.tick()
                                            if (latestRoute == BottomNavTab.PLAYLISTS.route && latestSelectedPlaylistId != null) {
                                                selectedPlaylistId = null
                                            } else {
                                                navController.popBackStack()
                                            }
                                            tracked.consume()
                                            break
                                        }
                                        if (latestCanSwipeTabs) {
                                            val curIdx = TAB_ORDER_MAP[latestRoute]
                                            if (curIdx != null) {
                                                val nextIdx = if (accumX < 0f) curIdx + 1 else curIdx - 1
                                                if (nextIdx in MAIN_TAB_ORDER.indices) {
                                                    if (latestGestureHaptics) haptics.tick()
                                                    selectMainTab(MAIN_TAB_ORDER[nextIdx])
                                                }
                                            }
                                            tracked.consume()
                                            break
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    val renderSettings: @Composable (SettingsCategory?) -> Unit = { selectedCategory ->
                        SettingsScreen(
                            settings = settings,
                            sleepTimer = playbackState.sleepTimer,
                            scanSummary = scanSummary,
                            permissionState = permissionState,
                            duplicates = duplicates,
                            allTracks = tracks,
                            excludedPaths = excludedPaths,
                            category = selectedCategory,
                            onSelectCategory = { cat ->
                                navController.navigate("settings/${cat.routeKey}") {
                                    launchSingleTop = true
                                }
                            },
                            onOpenSearchTarget = { cat, targetKey ->
                                pendingSettingsHighlightKey = targetKey
                                navController.navigate("settings/${cat.routeKey}") {
                                    launchSingleTop = true
                                }
                            },
                            onBack = { navController.popBackStack() },
                            initialHighlightKey = if (selectedCategory != null) pendingSettingsHighlightKey else null,
                            onClearInitialHighlight = { pendingSettingsHighlightKey = null },
                            onRequestPermission = onRequestPermission,
                            onOpenAppSettings = onOpenAppSettings,
                            onSetThemeMode = { mode -> scope.launch { app.preferences.setThemeMode(mode) } },
                            onSetAccentPreset = { preset -> scope.launch { app.preferences.setAccentPreset(preset) } },
                            onPickCustomBackground = { uri ->
                                scope.launch {
                                    when (val res = app.artworkCacheManager.savePersistentBackgroundMedia(uri)) {
                                        is BackgroundMediaSaveResult.Success -> {
                                            app.preferences.setCustomBackground(res.filePath, res.type)
                                        }
                                        is BackgroundMediaSaveResult.Error -> {
                                            noticeDialogTitle = "Fondo no compatible"
                                            noticeDialogMessage = res.reason
                                        }
                                    }
                                }
                            },
                            onRemoveCustomBackground = {
                                scope.launch {
                                    app.artworkCacheManager.clearCustomBackgrounds()
                                    app.preferences.setCustomBackground(null, CustomBackgroundType.NONE)
                                }
                            },
                            onSetPresetBackground = { presetId ->
                                scope.launch {
                                    app.preferences.setPresetBackground(presetId)
                                }
                            },
                            onResetDefaultBackground = {
                                scope.launch {
                                    app.artworkCacheManager.clearCustomBackgrounds()
                                    app.preferences.resetToDefaultBackground()
                                }
                            },
                            onSetNowPlayingStyle = { style ->
                                scope.launch { app.preferences.setNowPlayingStyle(style) }
                            },
                            onResetDefaultNowPlayingStyle = {
                                scope.launch { app.preferences.setNowPlayingStyle(NowPlayingStyle.DEFAULT) }
                            },
                            currentPlaybackState = playbackState,
                            currentProgressFlow = app.playbackController.progressState,
                            currentTrackIsFavorite = playbackState.currentMediaId?.let { favoriteIds.contains(it) } == true,
                            currentDynamicPalette = dynamicPalette,
                            onGalleryVisibilityChanged = { visible ->
                                isBackgroundGalleryOpen = visible
                            },
                            onSetBackgroundBlur = { v -> scope.launch { app.preferences.setBackgroundBlur(v) } },
                            onSetBackgroundDim = { v -> scope.launch { app.preferences.setBackgroundDim(v) } },
                            onSetBackgroundBrightness = { v -> scope.launch { app.preferences.setBackgroundBrightness(v) } },
                            onSetCardTransparency = { v -> scope.launch { app.preferences.setCardTransparency(v) } },
                            onSetGlassBlurLevel = { v -> scope.launch { app.preferences.setGlassBlurLevel(v) } },
                            onSetGlassRefractionLevel = { v -> scope.launch { app.preferences.setGlassRefractionLevel(v) } },
                            onSetGlassReflectionLevel = { v -> scope.launch { app.preferences.setGlassReflectionLevel(v) } },
                            onSetGlassLightingLevel = { v -> scope.launch { app.preferences.setGlassLightingLevel(v) } },
                            onSetLiquidGlassMode = { mode -> scope.launch { app.preferences.setLiquidGlassMode(mode) } },
                            onSetAnimationsEnabled = { v -> scope.launch { app.preferences.setAnimationsEnabled(v) } },
                            onSetMotionIntensity = { i -> scope.launch { app.preferences.setMotionIntensity(i) } },
                            onSetReducedMotion = { v -> scope.launch { app.preferences.setReducedMotion(v) } },
                            onSetBatterySaverMode = { v -> scope.launch { app.preferences.setBatterySaverMode(v) } },
                            onSetHapticsEnabled = { v -> scope.launch { app.preferences.setHapticsEnabled(v) } },
                            onSetArtworkAnimationEnabled = { v -> scope.launch { app.preferences.setArtworkAnimationEnabled(v) } },
                            onSetDynamicBackgroundEnabled = { v -> scope.launch { app.preferences.setDynamicBackgroundEnabled(v) } },
                            onSetLightingEffectsEnabled = { v -> scope.launch { app.preferences.setLightingEffectsEnabled(v) } },
                            onSetGestureSensitivity = { s -> scope.launch { app.preferences.setGestureSensitivity(s) } },
                            onSetCoverFlowEnabled = { v -> scope.launch { app.preferences.setCoverFlowEnabled(v) } },
                            onSetLibraryViewStyle = { style -> scope.launch { app.preferences.setLibraryViewStyle(style) } },
                            onSetTransitionSpeed = { speed -> scope.launch { app.preferences.setTransitionSpeed(speed) } },
                            onSetCoverFlowPerspective = { v -> scope.launch { app.preferences.setCoverFlowPerspective(v) } },
                            onSetCardScale = { v -> scope.launch { app.preferences.setCardScale(v) } },
                            onSetVerticalStackEnabled = { v -> scope.launch { app.preferences.setVerticalStackEnabled(v) } },
                            onSetVerticalStackPerspective = { v -> scope.launch { app.preferences.setVerticalStackPerspective(v) } },
                            onSetVerticalStackCardScale = { v -> scope.launch { app.preferences.setVerticalStackCardScale(v) } },
                            onSetVerticalStackOverlap = { v -> scope.launch { app.preferences.setVerticalStackOverlap(v) } },
                            onSetVerticalStackSpeed = { v -> scope.launch { app.preferences.setVerticalStackSpeed(v) } },
                            onSetVerticalStackMotionIntensity = { i -> scope.launch { app.preferences.setVerticalStackMotionIntensity(i) } },
                            onSetPinchZoomEnabled = { v -> scope.launch { app.preferences.setPinchZoomEnabled(v) } },
                            onSetDynamicColorsEnabled = { v -> scope.launch { app.preferences.setDynamicColorsEnabled(v) } },
                            onSetLyricsAutoScrollEnabled = { v -> scope.launch { app.preferences.setLyricsAutoScrollEnabled(v) } },
                            onSetLyricsKaraokeEnabled = { v -> scope.launch { app.preferences.setLyricsKaraokeEnabled(v) } },
                            onSetLyricsFontScale = { v -> scope.launch { app.preferences.setLyricsFontScale(v) } },
                            onSetVideoEffectsEnabled = { v -> scope.launch { app.preferences.setVideoEffectsEnabled(v) } },
                            onSetGestureHapticsEnabled = { v -> scope.launch { app.preferences.setGestureHapticsEnabled(v) } },
                            onRestoreDefaultAppearance = {
                                scope.launch { app.preferences.restoreDefaultAppearance() }
                            },
                            onSetBackgroundPlayback = { v -> scope.launch { app.preferences.setBackgroundPlayback(v) } },
                            onSetGaplessPlayback = { v -> scope.launch { app.preferences.setGaplessPlayback(v) } },
                            onSetCrossfadeSeconds = { s -> scope.launch { app.preferences.setCrossfadeSeconds(s) } },
                            onSetResumePlayback = { v -> scope.launch { app.preferences.setResumePlaybackOnStart(v) } },
                            onSetQueueBehavior = { b -> scope.launch { app.preferences.setQueueBehavior(b) } },
                            onSetAutoScan = { v -> scope.launch { app.preferences.setAutoScanOnStart(v) } },
                            onScanNow = { scope.launch { app.repository.refreshLibrary() } },
                            onClearArtworkCache = { scope.launch { app.repository.clearArtworkCache() } },
                            onRemoveExcludedPath = { path -> scope.launch { app.repository.removeExcludedPath(path) } },
                            notificationsPermissionGranted = notificationsPermissionGranted,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onSetNotifications = { v ->
                                scope.launch { app.preferences.setNotificationsEnabled(v) }
                                AureoMusicalNotificationWorker.syncSchedule(
                                    context = context,
                                    notificationsEnabled = v,
                                    promptsEnabled = settings.musicalPromptsEnabled,
                                    weeklyRecapEnabled = settings.weeklyRecapEnabled
                                )
                                if (v && !notificationsPermissionGranted) {
                                    onRequestNotificationPermission()
                                }
                            },
                            onSetMusicalPrompts = { v ->
                                scope.launch { app.preferences.setMusicalPromptsEnabled(v) }
                                AureoMusicalNotificationWorker.syncSchedule(
                                    context = context,
                                    notificationsEnabled = settings.notificationsEnabled,
                                    promptsEnabled = v,
                                    weeklyRecapEnabled = settings.weeklyRecapEnabled
                                )
                                if (v && !notificationsPermissionGranted) {
                                    onRequestNotificationPermission()
                                }
                            },
                            onSetWeeklyRecap = { v ->
                                scope.launch { app.preferences.setWeeklyRecapEnabled(v) }
                                AureoMusicalNotificationWorker.syncSchedule(
                                    context = context,
                                    notificationsEnabled = settings.notificationsEnabled,
                                    promptsEnabled = settings.musicalPromptsEnabled,
                                    weeklyRecapEnabled = v
                                )
                                if (v && !notificationsPermissionGranted) {
                                    onRequestNotificationPermission()
                                }
                            },
                            onSetSleepTimer = { mins -> app.playbackController.startSleepTimer(mins) },
                            onOpenEqualizer = { navController.navigate("equalizer") },
                            backupState = backupState,
                            canManageMediaDirectly = MediaDeleteHelper.canManageMediaSilently(context),
                            onOpenManageMediaSettings = {
                                MediaDeleteHelper.createManageMediaSettingsIntent(context)?.let { intent ->
                                    manageMediaSettingsLauncher.launch(intent)
                                }
                            },
                            onGoogleSignIn = {
                                val activity = context.findActivity()
                                if (activity == null) {
                                    noticeDialogTitle = "No disponible"
                                    noticeDialogMessage = "No se encontró una actividad válida para abrir el selector de Google."
                                } else {
                                    scope.launch {
                                        when (val signIn = app.backupManager.authManager.signInWithGoogle(activity)) {
                                            is GoogleSignInOutcome.Success -> {
                                                app.backupManager.onGoogleAccountSignedIn(signIn.profile)
                                            }
                                            is GoogleSignInOutcome.ConfigurationMissing -> {
                                                noticeDialogTitle = "Configuración OAuth pendiente"
                                                noticeDialogMessage = signIn.message
                                            }
                                            is GoogleSignInOutcome.Error -> {
                                                noticeDialogTitle = "Inicio de sesión"
                                                noticeDialogMessage = signIn.message
                                            }
                                            is GoogleSignInOutcome.Cancelled -> Unit
                                        }
                                    }
                                }
                            },
                            onAuthorizeDrive = {
                                triggerDriveAction(PendingDriveAction.AUTHORIZE_ONLY, null)
                            },
                            onUnlinkGoogleAccount = {
                                scope.launch { app.backupManager.unlinkGoogleAccount() }
                            },
                            onStartBackupNow = {
                                triggerDriveAction(PendingDriveAction.BACKUP, null)
                            },
                            onPauseBackup = {
                                app.backupManager.pauseBackup()
                            },
                            onCancelBackupOrRestore = {
                                app.backupManager.cancelActiveOperation()
                            },
                            onLoadBackupsList = {
                                triggerDriveAction(PendingDriveAction.LOAD_LIST, null)
                            },
                            onRestoreBackup = { summary ->
                                startRestoreFlow(summary)
                            },
                            onSetAutoBackupEnabled = { enabled ->
                                scope.launch {
                                    app.backupManager.updateAutoBackupConfig(
                                        enabled = enabled,
                                        wifiOnly = backupState.autoBackupWifiOnly,
                                        frequency = backupState.autoBackupFrequency
                                    )
                                    if (enabled && !backupState.driveAuthorized) {
                                        triggerDriveAction(PendingDriveAction.AUTHORIZE_ONLY, null)
                                    }
                                }
                            },
                            onSetAutoBackupWifiOnly = { wifiOnly ->
                                scope.launch {
                                    app.backupManager.updateAutoBackupConfig(
                                        enabled = backupState.autoBackupEnabled,
                                        wifiOnly = wifiOnly,
                                        frequency = backupState.autoBackupFrequency
                                    )
                                }
                            },
                            onSetAutoBackupFrequency = { freq ->
                                scope.launch {
                                    app.backupManager.updateAutoBackupConfig(
                                        enabled = backupState.autoBackupEnabled,
                                        wifiOnly = backupState.autoBackupWifiOnly,
                                        frequency = freq
                                    )
                                }
                            },
                            onSetYouTubeFallbackMode = { mode ->
                                scope.launch { app.preferences.setYouTubeFallbackSearchMode(mode) }
                            },
                            onSetContinueVideoAudioInBackground = { enabled ->
                                scope.launch { app.preferences.setContinueVideoAudioInBackground(enabled) }
                            },
                            onDeleteDuplicateTracks = { selectedDuplicates ->
                                startBatchPermanentDeleteFlow(selectedDuplicates)
                            },
                            configProfiles = configProfiles,
                            activeProfileId = activeProfileId,
                            onCreateProfile = { profileName ->
                                scope.launch {
                                    val created = ConfigurationProfileStore.createProfile(context, app.preferences, profileName)
                                    if (created != null) {
                                        configProfiles = ConfigurationProfileStore.loadProfiles(context)
                                        activeProfileId = created.id
                                        noticeDialogTitle = "Perfil guardado"
                                        noticeDialogMessage = "Se creó el perfil «${created.name}» con tus ajustes actuales."
                                    }
                                }
                            },
                            onApplyProfile = { profile ->
                                scope.launch {
                                    val ok = ConfigurationProfileStore.applyProfile(context, app.preferences, profile)
                                    if (ok) {
                                        activeProfileId = profile.id
                                        noticeDialogTitle = "Perfil aplicado"
                                        noticeDialogMessage = "Se aplicó «${profile.name}» correctamente."
                                    }
                                }
                            },
                            onUpdateProfile = { profileId ->
                                scope.launch {
                                    configProfiles = ConfigurationProfileStore.overwriteProfileWithCurrent(
                                        context,
                                        app.preferences,
                                        profileId
                                    )
                                    activeProfileId = profileId
                                    noticeDialogTitle = "Perfil actualizado"
                                    noticeDialogMessage = "El perfil se actualizó con tu configuración actual."
                                }
                            },
                            onRenameProfile = { profileId, newName ->
                                configProfiles = ConfigurationProfileStore.renameProfile(context, profileId, newName)
                            },
                            onDeleteProfile = { profileId ->
                                configProfiles = ConfigurationProfileStore.deleteProfile(context, profileId)
                                activeProfileId = ConfigurationProfileStore.getActiveProfileId(context)
                            },
                            onSetReplayGainEnabled = { v -> scope.launch { app.preferences.setReplayGainEnabled(v) } },
                            onSetReplayGainPreampDb = { v -> scope.launch { app.preferences.setReplayGainPreampDb(v) } },
                            onSetAudiobookModeEnabled = { v -> scope.launch { app.preferences.setAudiobookModeEnabled(v) } },
                            onSetAudiobookSpeed = { v ->
                                scope.launch { app.preferences.setAudiobookSpeed(v) }
                                if (settings.audiobookModeEnabled) app.playbackController.setPlaybackSpeed(v)
                            },
                            onOpenShuffleBlacklist = { showShuffleDialog = true },
                            onOpenHomeLayoutCustomizer = { showHomeLayoutDialog = true },
                            onOpenQuickActionsCustomizer = { showQuickActionsDialog = true },
                            onOpenTags = { navController.navigate("tags") },
                            onOpenSmartPlaylists = { navController.navigate("smart_playlists") },
                            onOpenStats = { navController.navigate("stats") }
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        enterTransition = {
                            val dur = effects.duration(300)
                            if (!settings.animationsEnabled || effects.batterySaverMode) {
                                EnterTransition.None
                            } else if (effects.reducedMotion) {
                                fadeIn(tween(dur))
                            } else {
                                val fromIdx = TAB_ORDER_MAP[initialState.destination.route]
                                val toIdx = TAB_ORDER_MAP[targetState.destination.route]
                                if (fromIdx != null && toIdx != null && fromIdx != toIdx) {
                                    val dir = if (toIdx > fromIdx) 1 else -1
                                    slideInHorizontally(tween(dur, easing = FastOutSlowInEasing)) { dir * it / 6 } +
                                        fadeIn(tween(dur)) +
                                        scaleIn(tween(dur), initialScale = 0.985f)
                                } else {
                                    fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.985f)
                                }
                            }
                        },
                        exitTransition = {
                            val dur = effects.duration(260)
                            if (!settings.animationsEnabled || effects.batterySaverMode) {
                                ExitTransition.None
                            } else if (effects.reducedMotion) {
                                fadeOut(tween(dur))
                            } else {
                                val fromIdx = TAB_ORDER_MAP[initialState.destination.route]
                                val toIdx = TAB_ORDER_MAP[targetState.destination.route]
                                if (fromIdx != null && toIdx != null && fromIdx != toIdx) {
                                    val dir = if (toIdx > fromIdx) -1 else 1
                                    slideOutHorizontally(tween(dur, easing = FastOutSlowInEasing)) { dir * it / 7 } +
                                        fadeOut(tween(dur))
                                } else {
                                    fadeOut(tween(dur))
                                }
                            }
                        },
                        popEnterTransition = {
                            val dur = effects.duration(280)
                            if (!settings.animationsEnabled || effects.batterySaverMode) EnterTransition.None
                            else if (effects.reducedMotion) fadeIn(tween(dur))
                            else fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.98f)
                        },
                        popExitTransition = {
                            val dur = effects.duration(240)
                            if (!settings.animationsEnabled || effects.batterySaverMode) ExitTransition.None
                            else if (effects.reducedMotion) fadeOut(tween(dur))
                            else fadeOut(tween(dur)) + scaleOut(tween(dur), targetScale = 0.97f)
                        }
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onFinished = {
                                    navController.navigate(BottomNavTab.MUSIC.route) {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(BottomNavTab.HOME.route) {
                            HomeScreen(
                                playbackState = playbackState,
                                tracks = tracks,
                                recentTracks = recentTracks,
                                albums = albums,
                                videos = videos,
                                playlists = playlists,
                                favoriteCount = favoriteIds.size,
                                customOrders = customOrders,
                                onSaveCustomOrder = { key, order ->
                                    scope.launch { app.repository.saveCustomOrder(key, order) }
                                },
                                permissionState = permissionState,
                                onRequestPermission = onRequestPermission,
                                onOpenAppSettings = onOpenAppSettings,
                                onOpenSearch = { navController.navigate("music_search") },
                                onNavigateMusic = { selectMainTab(BottomNavTab.MUSIC) },
                                onNavigateFavorites = { navController.navigate("music_favorites") },
                                onNavigateVideos = { selectMainTab(BottomNavTab.VIDEOS) },
                                onNavigatePlaylists = { selectMainTab(BottomNavTab.PLAYLISTS) },
                                onNavigateQueue = { navController.navigate("queue") },
                                onNavigateEqualizer = { navController.navigate("equalizer") },
                                onNavigateSettings = { selectMainTab(BottomNavTab.SETTINGS) },
                                onNavigateYouTube = { openYouTubeSearch(null) },
                                onOpenPlayer = {
                                    if (playbackState.currentKind == MediaKind.VIDEO && !playbackState.videoMinimizedToAudio) {
                                        navController.navigate("video_player")
                                    } else {
                                        isPlayerOverlayOpen = true
                                    }
                                },
                                onTogglePlayPause = { app.playbackController.togglePlayPause() },
                                onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                                onPlayVideo = { video ->
                                    app.playbackController.playVideo(video)
                                    navController.navigate("video_player")
                                },
                                onOpenPlaylist = { playlistId ->
                                    selectedPlaylistId = playlistId
                                    navController.navigate(BottomNavTab.PLAYLISTS.route)
                                },
                                onOpenAlbum = { albumKey ->
                                    pendingAlbumKey = albumKey
                                    navController.navigate(BottomNavTab.MUSIC.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                tagsCount = tags.size,
                                smartPlaylistsCount = smartPlaylists.size,
                                homeSectionOrder = settings.homeSectionOrder,
                                hiddenHomeSections = settings.hiddenHomeSections,
                                enabledQuickActions = settings.enabledQuickActions,
                                onNavigateTags = { navController.navigate("tags") },
                                onNavigateSmartPlaylists = { navController.navigate("smart_playlists") },
                                onNavigateStats = { navController.navigate("stats") },
                                onShuffleByAlbum = {
                                    if (tracks.isNotEmpty()) {
                                        app.playbackController.playAlbumShuffle(tracks)
                                    }
                                },
                                onOpenAudiobookBookmarks = {
                                    if (playbackState.currentKind == MediaKind.AUDIO && playbackState.currentMediaId != null) {
                                        showBookmarksDialog = true
                                    } else {
                                        noticeDialogTitle = "Audiolibro y marcadores"
                                        noticeDialogMessage = "Reproduce una pista de audio o audiolibro para guardar marcadores."
                                    }
                                },
                                onOpenShuffleBlacklist = { showShuffleDialog = true },
                                onOpenHomeLayoutCustomizer = { showHomeLayoutDialog = true },
                                onOpenQuickActionsCustomizer = { showQuickActionsDialog = true },
                                onNavigateStudio = {
                                    navController.navigate("studio_hub") {
                                        launchSingleTop = true
                                    }
                                },
                                studioRecentCount = studioProjects.size,
                                onOpenDrawer = { isDrawerOpen = true }
                            )
                        }

                    composable(BottomNavTab.MUSIC.route) {
                        MusicLibraryScreen(
                            tracks = tracks,
                            albums = albums,
                            artists = artists,
                            favoriteIds = favoriteIds,
                            playlists = playlists,
                            currentPlayingId = playbackState.currentMediaId,
                            isPlayingNow = playbackState.isPlaying,
                            activeAccentColor = activeAccentColor,
                            songsZoomLevel = settings.songsZoomLevel,
                            albumsZoomColumns = settings.albumsZoomColumns,
                            artistsZoomColumns = settings.artistsZoomColumns,
                            onChangeSongsZoom = { v -> scope.launch { app.preferences.setSongsZoomLevel(v) } },
                            onChangeAlbumsZoom = { v -> scope.launch { app.preferences.setAlbumsZoomColumns(v) } },
                            onChangeArtistsZoom = { v -> scope.launch { app.preferences.setArtistsZoomColumns(v) } },
                            customOrders = customOrders,
                            onSaveCustomOrder = { key, order ->
                                scope.launch { app.repository.saveCustomOrder(key, order) }
                            },
                            isScanning = isScanning,
                            permissionState = permissionState,
                            initialSelectedAlbumKey = pendingAlbumKey,
                            onRequestPermission = onRequestPermission,
                            onOpenAppSettings = onOpenAppSettings,
                            onRefresh = { scope.launch { app.repository.refreshLibrary() } },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onEnqueueNext = { app.playbackController.enqueueNext(it) },
                            onEnqueueEnd = { app.playbackController.enqueueAtEnd(it) },
                            onToggleFavorite = { id -> scope.launch { app.repository.toggleFavorite(id) } },
                            onAddToPlaylist = { pid, tid -> scope.launch { app.repository.addTrackToPlaylist(pid, tid) } },
                            onUpdateTrackMetadata = { t, title, artist, album ->
                                scope.launch { app.repository.updateTrackMetadata(t, title, artist, album) }
                            },
                            onSetCustomCover = { t, uri ->
                                scope.launch { app.repository.setCustomTrackCover(t, uri) }
                            },
                            onExcludeFolder = { path ->
                                scope.launch { app.repository.addExcludedPath(path) }
                            },
                            youtubeFallbackMode = settings.youtubeFallbackSearchMode,
                            onSearchYouTubeFallback = { query -> openYouTubeSearch(query) },
                            tags = tags,
                            trackTagIdsMap = trackTagIdsMap,
                            trackStatsMap = trackStatsMap,
                            audioPositionsMap = audioPositionMsMap,
                            onShuffleByAlbum = { list -> app.playbackController.playAlbumShuffle(list) },
                            onOpenAssignTags = { list -> assignTagsTracks = list },
                            onOpenBatchEdit = { list -> batchEditTracks = list },
                            onOpenTechInfo = { t -> techInfoTrack = t },
                            onBlacklistTrack = { t -> scope.launch { app.repository.blacklistTrack(t) } },
                            onBlacklistTracks = { list -> scope.launch { app.repository.blacklistTracks(list) } },
                            onBlacklistArtist = { artist -> scope.launch { app.repository.blacklistArtist(artist) } },
                            onResumeAudiobookTrack = { t -> app.playbackController.resumeAudioFromSavedPosition(t) },
                            onDeleteTracks = { list -> startBatchPermanentDeleteFlow(list) },
                            locateCurrentTrackRequest = locateTrackRequest,
                            onOpenDrawer = { isDrawerOpen = true }
                        )
                    }

                    composable("music_search") {
                        MusicLibraryScreen(
                            tracks = tracks,
                            albums = albums,
                            artists = artists,
                            favoriteIds = favoriteIds,
                            playlists = playlists,
                            currentPlayingId = playbackState.currentMediaId,
                            isPlayingNow = playbackState.isPlaying,
                            activeAccentColor = activeAccentColor,
                            songsZoomLevel = settings.songsZoomLevel,
                            albumsZoomColumns = settings.albumsZoomColumns,
                            artistsZoomColumns = settings.artistsZoomColumns,
                            onChangeSongsZoom = { v -> scope.launch { app.preferences.setSongsZoomLevel(v) } },
                            onChangeAlbumsZoom = { v -> scope.launch { app.preferences.setAlbumsZoomColumns(v) } },
                            onChangeArtistsZoom = { v -> scope.launch { app.preferences.setArtistsZoomColumns(v) } },
                            customOrders = customOrders,
                            onSaveCustomOrder = { key, order ->
                                scope.launch { app.repository.saveCustomOrder(key, order) }
                            },
                            isScanning = isScanning,
                            permissionState = permissionState,
                            onRequestPermission = onRequestPermission,
                            onOpenAppSettings = onOpenAppSettings,
                            initialSearchOpen = true,
                            onRefresh = { scope.launch { app.repository.refreshLibrary() } },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onEnqueueNext = { app.playbackController.enqueueNext(it) },
                            onEnqueueEnd = { app.playbackController.enqueueAtEnd(it) },
                            onToggleFavorite = { id -> scope.launch { app.repository.toggleFavorite(id) } },
                            onAddToPlaylist = { pid, tid -> scope.launch { app.repository.addTrackToPlaylist(pid, tid) } },
                            onUpdateTrackMetadata = { t, title, artist, album ->
                                scope.launch { app.repository.updateTrackMetadata(t, title, artist, album) }
                            },
                            onSetCustomCover = { t, uri ->
                                scope.launch { app.repository.setCustomTrackCover(t, uri) }
                            },
                            onExcludeFolder = { path ->
                                scope.launch { app.repository.addExcludedPath(path) }
                            },
                            youtubeFallbackMode = settings.youtubeFallbackSearchMode,
                            onSearchYouTubeFallback = { query -> openYouTubeSearch(query) },
                            tags = tags,
                            trackTagIdsMap = trackTagIdsMap,
                            trackStatsMap = trackStatsMap,
                            audioPositionsMap = audioPositionMsMap,
                            onShuffleByAlbum = { list -> app.playbackController.playAlbumShuffle(list) },
                            onOpenAssignTags = { list -> assignTagsTracks = list },
                            onOpenBatchEdit = { list -> batchEditTracks = list },
                            onOpenTechInfo = { t -> techInfoTrack = t },
                            onBlacklistTrack = { t -> scope.launch { app.repository.blacklistTrack(t) } },
                            onBlacklistTracks = { list -> scope.launch { app.repository.blacklistTracks(list) } },
                            onBlacklistArtist = { artist -> scope.launch { app.repository.blacklistArtist(artist) } },
                            onResumeAudiobookTrack = { t -> app.playbackController.resumeAudioFromSavedPosition(t) },
                            onDeleteTracks = { list -> startBatchPermanentDeleteFlow(list) }
                        )
                    }

                    composable("music_favorites") {
                        MusicLibraryScreen(
                            tracks = tracks,
                            albums = albums,
                            artists = artists,
                            favoriteIds = favoriteIds,
                            playlists = playlists,
                            currentPlayingId = playbackState.currentMediaId,
                            isPlayingNow = playbackState.isPlaying,
                            activeAccentColor = activeAccentColor,
                            songsZoomLevel = settings.songsZoomLevel,
                            albumsZoomColumns = settings.albumsZoomColumns,
                            artistsZoomColumns = settings.artistsZoomColumns,
                            onChangeSongsZoom = { v -> scope.launch { app.preferences.setSongsZoomLevel(v) } },
                            onChangeAlbumsZoom = { v -> scope.launch { app.preferences.setAlbumsZoomColumns(v) } },
                            onChangeArtistsZoom = { v -> scope.launch { app.preferences.setArtistsZoomColumns(v) } },
                            customOrders = customOrders,
                            onSaveCustomOrder = { key, order ->
                                scope.launch { app.repository.saveCustomOrder(key, order) }
                            },
                            isScanning = isScanning,
                            permissionState = permissionState,
                            onRequestPermission = onRequestPermission,
                            onOpenAppSettings = onOpenAppSettings,
                            initialOnlyFavorites = true,
                            favoritesOnlyMode = true,
                            onBack = { navController.popBackStack() },
                            onRefresh = { scope.launch { app.repository.refreshLibrary() } },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onEnqueueNext = { app.playbackController.enqueueNext(it) },
                            onEnqueueEnd = { app.playbackController.enqueueAtEnd(it) },
                            onToggleFavorite = { id -> scope.launch { app.repository.toggleFavorite(id) } },
                            onAddToPlaylist = { pid, tid -> scope.launch { app.repository.addTrackToPlaylist(pid, tid) } },
                            onUpdateTrackMetadata = { t, title, artist, album ->
                                scope.launch { app.repository.updateTrackMetadata(t, title, artist, album) }
                            },
                            onSetCustomCover = { t, uri ->
                                scope.launch { app.repository.setCustomTrackCover(t, uri) }
                            },
                            onExcludeFolder = { path ->
                                scope.launch { app.repository.addExcludedPath(path) }
                            },
                            youtubeFallbackMode = settings.youtubeFallbackSearchMode,
                            onSearchYouTubeFallback = { query -> openYouTubeSearch(query) },
                            tags = tags,
                            trackTagIdsMap = trackTagIdsMap,
                            trackStatsMap = trackStatsMap,
                            audioPositionsMap = audioPositionMsMap,
                            onShuffleByAlbum = { list -> app.playbackController.playAlbumShuffle(list) },
                            onOpenAssignTags = { list -> assignTagsTracks = list },
                            onOpenBatchEdit = { list -> batchEditTracks = list },
                            onOpenTechInfo = { t -> techInfoTrack = t },
                            onBlacklistTrack = { t -> scope.launch { app.repository.blacklistTrack(t) } },
                            onBlacklistTracks = { list -> scope.launch { app.repository.blacklistTracks(list) } },
                            onBlacklistArtist = { artist -> scope.launch { app.repository.blacklistArtist(artist) } },
                            onResumeAudiobookTrack = { t -> app.playbackController.resumeAudioFromSavedPosition(t) },
                            onDeleteTracks = { list -> startBatchPermanentDeleteFlow(list) }
                        )
                    }

                    composable(BottomNavTab.VIDEOS.route) {
                        VideoLibraryScreen(
                            videos = videos,
                            isScanning = isScanning,
                            permissionState = permissionState,
                            videosZoomColumns = settings.videosZoomColumns,
                            onChangeVideosZoom = { v -> scope.launch { app.preferences.setVideosZoomColumns(v) } },
                            customOrders = customOrders,
                            onSaveCustomOrder = { key, order ->
                                scope.launch { app.repository.saveCustomOrder(key, order) }
                            },
                            onRequestPermission = onRequestPermission,
                            onOpenAppSettings = onOpenAppSettings,
                            onRefresh = { scope.launch { app.repository.refreshLibrary() } },
                            onPlayVideo = { video ->
                                app.playbackController.playVideo(video)
                                navController.navigate("video_player")
                            },
                            youtubeFallbackMode = settings.youtubeFallbackSearchMode,
                            onSearchYouTubeFallback = { query -> openYouTubeSearch(query) },
                            onOpenDrawer = { isDrawerOpen = true }
                        )
                    }

                    composable(BottomNavTab.PLAYLISTS.route) {
                        PlaylistsScreen(
                            playlists = playlists,
                            allTracks = tracks,
                            selectedPlaylistId = selectedPlaylistId,
                            currentPlayingId = playbackState.currentMediaId,
                            isPlayingNow = playbackState.isPlaying,
                            activeAccentColor = activeAccentColor,
                            playlistsZoomColumns = settings.playlistsZoomColumns,
                            onChangePlaylistsZoom = { v -> scope.launch { app.preferences.setPlaylistsZoomColumns(v) } },
                            customOrders = customOrders,
                            onSaveCustomOrder = { key, order ->
                                scope.launch { app.repository.saveCustomOrder(key, order) }
                            },
                            onSelectPlaylist = { selectedPlaylistId = it },
                            onCreatePlaylist = { name -> scope.launch { app.repository.createPlaylist(name) } },
                            onRenamePlaylist = { id, name -> scope.launch { app.repository.renamePlaylist(id, name) } },
                            onDeletePlaylist = { id -> scope.launch { app.repository.deletePlaylist(id) } },
                            onPlayPlaylist = { pl, idx ->
                                if (pl.tracks.isNotEmpty()) app.playbackController.playTracks(pl.tracks, idx)
                            },
                            onAddTrackToPlaylist = { pid, tid ->
                                scope.launch { app.repository.addTrackToPlaylist(pid, tid) }
                            },
                            onAddTracksToPlaylist = { pid, tids ->
                                scope.launch { app.repository.addTracksToPlaylist(pid, tids) }
                            },
                            onRemoveTrackFromPlaylist = { pid, tid ->
                                scope.launch { app.repository.removeTrackFromPlaylist(pid, tid) }
                            },
                            onReorderPlaylist = { pid, orderedIds ->
                                scope.launch { app.repository.reorderPlaylist(pid, orderedIds) }
                            },
                            onExportPlaylist = { pl, destUri ->
                                scope.launch(Dispatchers.IO) {
                                    val json = app.repository.exportPlaylistToJson(pl)
                                    runCatching {
                                        context.contentResolver.openOutputStream(destUri)?.bufferedWriter()?.use {
                                            it.write(json)
                                        }
                                    }
                                }
                            },
                            onImportPlaylist = { rawContent, fallback ->
                                scope.launch { app.repository.importPlaylistFromContent(rawContent, fallback) }
                            },
                            onOpenDrawer = { isDrawerOpen = true }
                        )
                    }

                    composable(BottomNavTab.SETTINGS.route) {
                        renderSettings(null)
                    }

                    composable(
                        route = "settings/{category}",
                        arguments = listOf(
                            navArgument("category") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val cat = SettingsCategory.fromRouteKey(backStackEntry.arguments?.getString("category"))
                        if (cat == null) {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        } else {
                            renderSettings(cat)
                        }
                    }

                    composable("player") {
                        LaunchedEffect(Unit) {
                            isPlayerOverlayOpen = true
                            navController.popBackStack()
                        }
                    }

                    composable("video_player") {
                        VideoPlayerScreen(
                            player = app.playbackController.playerInstance,
                            playbackState = playbackState,
                            progressFlow = app.playbackController.progressState,
                            onBack = { navController.popBackStack() },
                            onMinimizeToAudio = {
                                app.playbackController.setVideoMinimizedToAudio(true)
                                navController.popBackStack()
                            },
                            onTogglePlayPause = { app.playbackController.togglePlayPause() },
                            onSeekTo = { app.playbackController.seekTo(it) },
                            onSeekBy = { app.playbackController.seekBy(it) },
                            onVolumeChange = { app.playbackController.setVolume(it) },
                            onSetPlaybackSpeed = { speed -> app.playbackController.setPlaybackSpeed(speed) },
                            onSaveVideoPosition = { app.playbackController.saveCurrentVideoPosition() },
                            resizeOption = settings.videoResizeOption,
                            onCycleResizeOption = {
                                val entries = VideoResizeOption.entries
                                val next = entries[(entries.indexOf(settings.videoResizeOption) + 1) % entries.size]
                                scope.launch { app.preferences.setVideoResizeOption(next) }
                            },
                            isInPipMode = isInPipMode,
                            onEnterPip = onEnterPip,
                            continueAudioInBackground = settings.continueVideoAudioInBackground,
                            onPauseAndBack = {
                                app.playbackController.pauseVideoOnExit()
                                navController.popBackStack()
                            },
                            onEditInStudio = {
                                val activeVid = playbackState.currentMediaId
                                app.playbackController.pauseVideoOnExit()
                                if (activeVid != null && activeVid > 0L) {
                                    navController.navigate("studio_editor?videoId=$activeVid") {
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.navigate("studio_hub") {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onConvertToMp3 = {
                                val activeVid = playbackState.currentMediaId
                                val activeUri = playbackState.currentContentUri
                                app.playbackController.pauseVideoOnExit()
                                when {
                                    activeVid != null && activeVid > 0L -> {
                                        navController.navigate("mp4_to_mp3?videoId=$activeVid") {
                                            launchSingleTop = true
                                        }
                                    }
                                    activeUri != null -> {
                                        navController.navigate("mp4_to_mp3?videoUri=${Uri.encode(activeUri.toString())}") {
                                            launchSingleTop = true
                                        }
                                    }
                                    else -> {
                                        navController.navigate("mp4_to_mp3") {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        )
                    }

                    composable("queue") {
                        QueueScreen(
                            playbackState = playbackState,
                            activeAccentColor = activeAccentColor,
                            onBack = { navController.popBackStack() },
                            onJumpToIndex = { app.playbackController.jumpToQueueIndex(it) },
                            onMoveItem = { from, to -> app.playbackController.moveQueueItem(from, to) },
                            onRemoveItem = { app.playbackController.removeQueueItem(it) },
                            onClearQueue = { app.playbackController.clearQueue() },
                            onSaveQueueAsPlaylist = { name ->
                                scope.launch {
                                    app.repository.createPlaylistFromQueue(name, playbackState.queue)
                                }
                            },
                            onShuffleQueueNow = { app.playbackController.shuffleCurrentQueueNow() },
                            onOpenShuffleSettings = { showShuffleDialog = true }
                        )
                    }

                    composable("equalizer") {
                        val eqState by app.preferences.equalizerFlow.collectAsState(initial = EqualizerState())
                        EqualizerScreen(
                            state = eqState,
                            replayGainEnabled = settings.replayGainEnabled,
                            replayGainDb = playbackState.currentReplayGainDb,
                            onToggleReplayGain = { v -> scope.launch { app.preferences.setReplayGainEnabled(v) } },
                            onBack = { navController.popBackStack() },
                            onUpdateState = { next ->
                                scope.launch { app.preferences.saveEqualizerState(next) }
                            }
                        )
                    }

                    composable("tags") {
                        TagsManagerScreen(
                            tags = tags,
                            allTracks = tracks,
                            trackTagIdsMap = trackTagIdsMap,
                            onBack = { navController.popBackStack() },
                            onCreateTag = { name, color -> scope.launch { app.repository.createTag(name, color) } },
                            onUpdateTag = { tag -> scope.launch { app.repository.updateTag(tag) } },
                            onDeleteTag = { id -> scope.launch { app.repository.deleteTag(id) } },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onShuffleTracks = { list -> app.playbackController.playSmartShuffle(list) },
                            onOpenAssignTracks = { list -> assignTagsTracks = list }
                        )
                    }

                    composable("smart_playlists") {
                        SmartPlaylistsScreen(
                            smartPlaylists = smartPlaylists,
                            allTracks = tracks,
                            tags = tags,
                            trackTagIdsMap = trackTagIdsMap,
                            trackStatsMap = trackStatsMap,
                            onBack = { navController.popBackStack() },
                            onCreateSmartPlaylist = { name, mode, rules ->
                                scope.launch { app.repository.createSmartPlaylist(name, mode, rules) }
                            },
                            onUpdateSmartPlaylist = { pl -> scope.launch { app.repository.updateSmartPlaylist(pl) } },
                            onDeleteSmartPlaylist = { id -> scope.launch { app.repository.deleteSmartPlaylist(id) } },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onShuffleTracks = { list -> app.playbackController.playSmartShuffle(list) }
                        )
                    }

                    composable("stats") {
                        ListeningStatsScreen(
                            allTracks = tracks,
                            playEvents = playEvents,
                            onBack = { navController.popBackStack() },
                            onPlayTracks = { list, idx -> app.playbackController.playTracks(list, idx) },
                            onClearStats = { scope.launch { app.repository.clearAllPlayEvents() } }
                        )
                    }

                    composable(
                        route = "youtube?query={query}",
                        arguments = listOf(
                            navArgument("query") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val initialQuery = backStackEntry.arguments?.getString("query")
                        YouTubeScreen(
                            repository = app.youTubeRepository,
                            initialQuery = initialQuery,
                            onBack = { navController.popBackStack() },
                            onOpenVideo = { videoId ->
                                navController.navigate("youtube_player/${Uri.encode(videoId)}")
                            }
                        )
                    }

                    composable(
                        route = "youtube_player/{videoId}",
                        arguments = listOf(
                            navArgument("videoId") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->
                        val videoId = backStackEntry.arguments?.getString("videoId").orEmpty()
                        val selectedVideo = remember(videoId) {
                            app.youTubeRepository.findCachedVideoById(videoId)
                        }
                        LaunchedEffect(videoId) {
                            app.playbackController.pauseForExternalPlayback()
                        }
                        YouTubePlayerScreen(
                            videoId = videoId,
                            videoItem = selectedVideo,
                            onBack = { navController.popBackStack() },
                            onRecordOnlinePlay = { vid, title, channel, listenedMs ->
                                scope.launch {
                                    app.repository.recordOnlinePlayEvent(
                                        videoId = vid,
                                        title = title,
                                        channelTitle = channel,
                                        listenedMs = listenedMs
                                    )
                                }
                            }
                        )
                    }

                    composable("studio_hub") {
                        LaunchedEffect(Unit) {
                            app.playbackController.pauseForExternalPlayback()
                        }
                        StudioHubScreen(
                            studioRepository = app.studioRepository,
                            studioExporter = app.studioExporter,
                            videos = videos,
                            onBack = { navController.popBackStack() },
                            onOpenProject = { projectId ->
                                navController.navigate("studio_editor?projectId=${Uri.encode(projectId)}") {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(
                        route = "studio_editor?projectId={projectId}&videoId={videoId}",
                        arguments = listOf(
                            navArgument("projectId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            },
                            navArgument("videoId") {
                                type = NavType.LongType
                                defaultValue = -1L
                            }
                        )
                    ) { backStackEntry ->
                        val projectIdArg = backStackEntry.arguments?.getString("projectId")
                        val videoIdArg = backStackEntry.arguments?.getLong("videoId") ?: -1L
                        LaunchedEffect(projectIdArg, videoIdArg) {
                            app.playbackController.pauseForExternalPlayback()
                        }
                        StudioEditorScreen(
                            projectId = projectIdArg,
                            initialVideoId = videoIdArg.takeIf { it > 0L },
                            studioRepository = app.studioRepository,
                            studioExporter = app.studioExporter,
                            videos = videos,
                            audioTracks = tracks,
                            onBack = { navController.popBackStack() },
                            onExportCompletedOpenVideos = {
                                selectMainTab(BottomNavTab.VIDEOS)
                            }
                        )
                    }

                    composable("widgets") {
                        WidgetsPickerScreen(
                            playbackState = playbackState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "mp4_to_mp3?videoId={videoId}&videoUri={videoUri}",
                        arguments = listOf(
                            navArgument("videoId") {
                                type = NavType.LongType
                                defaultValue = -1L
                            },
                            navArgument("videoUri") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val videoIdArg = backStackEntry.arguments?.getLong("videoId") ?: -1L
                        val videoUriArg = backStackEntry.arguments?.getString("videoUri")
                        val preloadedVideo = remember(videoIdArg, videos) {
                            if (videoIdArg > 0L) videos.find { it.id == videoIdArg } else null
                        }
                        val preloadedUri = remember(videoUriArg) {
                            videoUriArg?.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
                        }
                        Mp4ToMp3Screen(
                            initialVideo = preloadedVideo,
                            initialVideoUri = preloadedUri,
                            onBack = { navController.popBackStack() },
                            onConversionSuccess = {
                                scope.launch { app.repository.refreshLibrary() }
                            }
                        )
                    }
                }
            }
        }
        }
        }
        }

        if (showChrome) {
            CompositionLocalProvider(LocalLumaContentLayer provides contentLayer) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    val showLocateButton =
                        currentRoute == BottomNavTab.MUSIC.route &&
                            playbackState.currentMediaId != null &&
                            playbackState.currentKind == MediaKind.AUDIO
                    if (showLocateButton) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (palette.isDark) Color(0xEC16130E) else palette.glassSurface)
                                    .border(
                                        width = 1.dp,
                                        color = if (palette.isDark) AureoPalette.GoldLight.copy(alpha = 0.62f)
                                        else palette.accentSecondary.copy(alpha = 0.68f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptics.tick()
                                        locateTrackRequest++
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Ir a la pista actual",
                                    tint = if (palette.isDark) AureoPalette.GoldLight else palette.accentSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ubicar actual",
                                    color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    MiniPlayerBar(
                        playbackState = playbackState,
                        progressFlow = app.playbackController.progressState,
                        dynamicPalette = dynamicPalette,
                        onOpenPlayer = {
                            if (playbackState.currentKind == MediaKind.VIDEO && !playbackState.videoMinimizedToAudio) {
                                navController.navigate("video_player")
                            } else if (playbackState.currentKind == MediaKind.VIDEO && playbackState.videoMinimizedToAudio) {
                                app.playbackController.setVideoMinimizedToAudio(false)
                                navController.navigate("video_player")
                            } else {
                                isPlayerOverlayOpen = true
                            }
                        },
                        onTogglePlayPause = { app.playbackController.togglePlayPause() },
                        onNext = { app.playbackController.seekNext() },
                        onPrevious = { app.playbackController.seekPrevious() }
                    )
                    LiquidGlassBottomNav(
                        currentRoute = if (isSettingsCategoryRoute) BottomNavTab.SETTINGS.route else currentRoute,
                        onSelectTab = selectMainTab
                    )
                }
            }
        }

        if (isPlayerOverlayVisible) {
            BackHandler(enabled = true) {
                isPlayerOverlayOpen = false
            }
        }
        AnimatedVisibility(
            visible = isPlayerOverlayVisible,
            enter = if (!effects.effectiveAnimations) fadeIn(tween(1))
            else fadeIn(tween(effects.duration(260))),
            exit = if (!effects.effectiveAnimations) fadeOut(tween(1))
            else fadeOut(tween(effects.duration(220))),
            modifier = Modifier.fillMaxSize()
        ) {
            val sheetEnter = if (!effects.effectiveAnimations) EnterTransition.None
            else slideInVertically(tween(effects.duration(340), easing = FastOutSlowInEasing)) { it } +
                scaleIn(tween(effects.duration(340), easing = FastOutSlowInEasing), initialScale = 0.96f)
            val sheetExit = if (!effects.effectiveAnimations) ExitTransition.None
            else slideOutVertically(tween(effects.duration(280), easing = FastOutSlowInEasing)) { it } +
                scaleOut(tween(effects.duration(280), easing = FastOutSlowInEasing), targetScale = 0.97f)
            val currentAudioTrack = remember(playbackState.currentMediaId, playbackState.currentKind, tracks) {
                if (playbackState.currentKind == MediaKind.AUDIO) {
                    tracks.find { it.id == playbackState.currentMediaId }
                } else null
            }
            val sheetAnimatedModifier = Modifier
                .fillMaxSize()
                .animateEnterExit(enter = sheetEnter, exit = sheetExit)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.44f))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                        }
                    }
            ) {
                Box(modifier = sheetAnimatedModifier) {
                    ExpandedPlayerScreen(
                        playbackState = playbackState,
                        progressFlow = app.playbackController.progressState,
                        isFavorite = playbackState.currentMediaId?.let { favoriteIds.contains(it) } == true,
                        lyrics = currentLyrics,
                        ambientColors = ambientColors,
                        dynamicPalette = dynamicPalette,
                        lyricsAutoScroll = settings.lyricsAutoScrollEnabled,
                        lyricsKaraoke = settings.lyricsKaraokeEnabled,
                        lyricsFontScale = settings.lyricsFontScale,
                        onToggleLyricsAutoScroll = { v -> scope.launch { app.preferences.setLyricsAutoScrollEnabled(v) } },
                        onCollapse = { isPlayerOverlayOpen = false },
                        onTogglePlayPause = { app.playbackController.togglePlayPause() },
                        onNext = { app.playbackController.seekNext() },
                        onPrevious = { app.playbackController.seekPrevious() },
                        onSeekTo = { app.playbackController.seekTo(it) },
                        onVolumeChange = { app.playbackController.setVolume(it) },
                        onToggleShuffle = { app.playbackController.toggleShuffle() },
                        onCycleRepeat = { app.playbackController.cycleRepeatMode() },
                        onToggleFavorite = {
                            playbackState.currentMediaId?.let { id ->
                                scope.launch { app.repository.toggleFavorite(id) }
                            }
                        },
                        onOpenQueue = { navController.navigate("queue") },
                        onOpenEqualizer = { navController.navigate("equalizer") },
                        onSetSleepTimer = { mins -> app.playbackController.startSleepTimer(mins) },
                        canDeleteCurrentTrack = currentAudioTrack != null,
                        onDeleteCurrentTrack = {
                            currentAudioTrack?.let { startPermanentDeleteFlow(it) }
                        },
                        audiobookModeEnabled = settings.audiobookModeEnabled,
                        audiobookSpeed = settings.audiobookSpeed,
                        replayGainEnabled = settings.replayGainEnabled,
                        onSeekBy = { delta ->
                            val nextPos = (liveProgress.positionMs + delta).coerceIn(0L, liveProgress.durationMs.coerceAtLeast(0L))
                            app.playbackController.seekTo(nextPos)
                        },
                        onOpenTechInfo = currentAudioTrack?.let { t -> { techInfoTrack = t } },
                        onOpenAssignTags = currentAudioTrack?.let { t -> { assignTagsTracks = listOf(t) } },
                        onBlacklistCurrentTrack = currentAudioTrack?.let { t -> { scope.launch { app.repository.blacklistTrack(t) } } },
                        onOpenAudiobookBookmarks = if (currentAudioTrack != null) ({ showBookmarksDialog = true }) else null,
                        onOpenShuffleSettings = { showShuffleDialog = true },
                        nowPlayingStyle = settings.nowPlayingStyle,
                        onOpenNowPlayingGallery = { showNowPlayingGalleryFromPlayer = true },
                        applySystemBarPadding = true
                    )
                }
            }
        }
        val sleepTimerBadge = if (playbackState.sleepTimer.active) {
            "${(playbackState.sleepTimer.remainingSeconds / 60L) + 1L} min"
        } else null
        AureoSideDrawerOverlay(
            visible = isDrawerOpen,
            sleepTimerLabel = sleepTimerBadge,
            onDismiss = { isDrawerOpen = false },
            onSelectAction = { action ->
                isDrawerOpen = false
                when (action) {
                    AureoDrawerAction.THEMES -> showBackgroundGalleryFromDrawer = true
                    AureoDrawerAction.WIDGETS -> navController.navigate("widgets") { launchSingleTop = true }
                    AureoDrawerAction.EQUALIZER -> navController.navigate("equalizer") { launchSingleTop = true }
                    AureoDrawerAction.NOW_PLAYING -> showNowPlayingGalleryFromPlayer = true
                    AureoDrawerAction.SLEEP_TIMER -> showSleepTimerDialog = true
                    AureoDrawerAction.PLAYLISTS -> navController.navigate(BottomNavTab.PLAYLISTS.route) { launchSingleTop = true }
                    AureoDrawerAction.MP4_TO_MP3 -> navController.navigate("mp4_to_mp3") { launchSingleTop = true }
                    AureoDrawerAction.SETTINGS -> selectMainTab(BottomNavTab.SETTINGS)
                }
            }
        )
    }

    if (showManageMediaExplainDialog) {
        val queuedTrack = pendingManageMediaTrack
        Dialog(
            onDismissRequest = {
                showManageMediaExplainDialog = false
                pendingManageMediaTrack = null
            }
        ) {
            AureoGlassDialogSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Gestión multimedia directa (opcional)",
                        color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "En Android 12 o superior puedes conceder a Aureo Player permiso de gestión multimedia para eliminar canciones confirmadas sin una ventana extra del sistema cada vez.\n\n" +
                            "Si prefieres no activarlo, puedes continuar usando la confirmación estándar de Android.",
                        color = palette.textPrimary,
                        fontSize = 13.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            showManageMediaExplainDialog = false
                            scope.launch { app.preferences.setManageMediaPromptShown(true) }
                            pendingManageMediaTrack = null
                            if (queuedTrack != null) {
                                proceedSystemDelete(queuedTrack)
                            }
                        }) {
                            Text("Continuar sin permiso", color = palette.textSecondary)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        TextButton(onClick = {
                            showManageMediaExplainDialog = false
                            scope.launch { app.preferences.setManageMediaPromptShown(true) }
                            val intent = MediaDeleteHelper.createManageMediaSettingsIntent(context)
                            if (intent != null) {
                                manageMediaSettingsLauncher.launch(intent)
                            } else if (queuedTrack != null) {
                                pendingManageMediaTrack = null
                                proceedSystemDelete(queuedTrack)
                            }
                        }) {
                            Text(
                                "Configurar permiso",
                                color = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (noticeDialogMessage != null) {
        Dialog(
            onDismissRequest = {
                noticeDialogTitle = null
                noticeDialogMessage = null
            }
        ) {
            AureoGlassDialogSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = noticeDialogTitle ?: "Aviso",
                        color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = noticeDialogMessage.orEmpty(),
                        color = palette.textPrimary,
                        fontSize = 14.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            noticeDialogTitle = null
                            noticeDialogMessage = null
                        }) {
                            Text(
                                "Aceptar",
                                color = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    techInfoTrack?.let { t ->
        AudioTechInfoDialog(
            track = t,
            loadInfo = { app.repository.readAudioTechnicalInfo(it) },
            onDismiss = { techInfoTrack = null }
        )
    }

    assignTagsTracks?.let { list ->
        AssignTagsDialog(
            tracks = list,
            allTags = tags,
            trackTagIdsMap = trackTagIdsMap,
            onDismiss = { assignTagsTracks = null },
            onCreateTag = { name, color -> scope.launch { app.repository.createTag(name, color) } },
            onSave = { ids, tagIds -> scope.launch { app.repository.assignTagsToTracks(ids, tagIds) } }
        )
    }

    batchEditTracks?.let { list ->
        BatchMetadataEditorDialog(
            tracks = list,
            onDismiss = { batchEditTracks = null },
            onApply = { update, coverUri ->
                scope.launch {
                    app.repository.updateTracksBatchMetadata(list, update, coverUri)
                    noticeDialogTitle = "Metadatos actualizados"
                    noticeDialogMessage = "Se aplicaron los campos seleccionados a ${list.size} canciones."
                }
            }
        )
    }

    if (showShuffleDialog) {
        ShuffleAndBlacklistDialog(
            config = ShuffleConfig(
                mode = settings.shuffleMode,
                avoidRecent = settings.shuffleAvoidRecent,
                reduceSameArtist = settings.shuffleReduceSameArtist,
                noRepeatSession = settings.shuffleNoRepeatSession,
                prioritizeLeastPlayed = settings.shufflePrioritizeLeastPlayed
            ),
            blacklist = blacklist,
            onDismiss = { showShuffleDialog = false },
            onUpdateConfig = { next ->
                scope.launch {
                    app.preferences.setShuffleMode(next.mode)
                    app.preferences.setShuffleAvoidRecent(next.avoidRecent)
                    app.preferences.setShuffleReduceSameArtist(next.reduceSameArtist)
                    app.preferences.setShuffleNoRepeatSession(next.noRepeatSession)
                    app.preferences.setShufflePrioritizeLeastPlayed(next.prioritizeLeastPlayed)
                }
            },
            onRemoveBlacklistEntry = { key -> scope.launch { app.repository.removeBlacklistEntry(key) } }
        )
    }

    if (showBookmarksDialog && playbackState.currentKind == MediaKind.AUDIO && playbackState.currentMediaId != null) {
        val currentTrackId = playbackState.currentMediaId!!
        val allBookmarks by app.repository.audiobookBookmarksFlow.collectAsState(initial = emptyList())
        val bookmarks = remember(allBookmarks, currentTrackId) {
            allBookmarks.filter { it.trackId == currentTrackId }
        }
        AudiobookBookmarksDialog(
            trackTitle = playbackState.currentTitle,
            currentPositionMs = liveProgress.positionMs,
            speed = settings.audiobookSpeed,
            bookmarks = bookmarks,
            onDismiss = { showBookmarksDialog = false },
            onSeekBy = { delta ->
                val nextPos = (liveProgress.positionMs + delta).coerceIn(0L, liveProgress.durationMs.coerceAtLeast(0L))
                app.playbackController.seekTo(nextPos)
            },
            onSeekTo = { pos -> app.playbackController.seekTo(pos) },
            onChangeSpeed = { sp ->
                scope.launch { app.preferences.setAudiobookSpeed(sp) }
                app.playbackController.setPlaybackSpeed(sp)
            },
            onAddBookmark = { pos, note ->
                scope.launch { app.repository.addAudiobookBookmark(currentTrackId, pos, note) }
            },
            onDeleteBookmark = { id ->
                scope.launch { app.repository.deleteAudiobookBookmark(id) }
            }
        )
    }

    if (showHomeLayoutDialog) {
        HomeLayoutCustomizerDialog(
            sectionOrder = settings.homeSectionOrder,
            hiddenSections = settings.hiddenHomeSections,
            onDismiss = { showHomeLayoutDialog = false },
            onUpdateOrder = { order -> scope.launch { app.preferences.setHomeSectionOrder(order) } },
            onUpdateHidden = { hidden -> scope.launch { app.preferences.setHiddenHomeSections(hidden) } },
            onRestoreDefaults = { scope.launch { app.preferences.restoreDefaultHomeLayout() } }
        )
    }

    if (showQuickActionsDialog) {
        QuickActionsCustomizerDialog(
            enabledActions = settings.enabledQuickActions,
            onDismiss = { showQuickActionsDialog = false },
            onUpdateActions = { actions -> scope.launch { app.preferences.setEnabledQuickActions(actions) } },
            onRestoreDefaults = { scope.launch { app.preferences.restoreDefaultQuickActions() } }
        )
    }

    if (showNowPlayingGalleryFromPlayer) {
        NowPlayingGalleryDialog(
            activeStyle = settings.nowPlayingStyle,
            playbackState = playbackState,
            progressFlow = app.playbackController.progressState,
            isFavorite = playbackState.currentMediaId?.let { favoriteIds.contains(it) } == true,
            dynamicPalette = dynamicPalette,
            audiobookSpeed = settings.audiobookSpeed,
            replayGainEnabled = settings.replayGainEnabled,
            onApplyStyle = { style ->
                scope.launch { app.preferences.setNowPlayingStyle(style) }
            },
            onResetToDefault = {
                scope.launch { app.preferences.setNowPlayingStyle(NowPlayingStyle.DEFAULT) }
            },
            onDismiss = { showNowPlayingGalleryFromPlayer = false }
        )
    }

    if (showBackgroundGalleryFromDrawer) {
        BackgroundGalleryDialog(
            activePresetId = settings.presetBackgroundId,
            hasCustomFileBackground = settings.customBackgroundType != CustomBackgroundType.NONE,
            backgroundBlur = settings.backgroundBlur,
            backgroundDim = settings.backgroundDim,
            backgroundBrightness = settings.backgroundBrightness,
            onApplyPreset = { presetId ->
                scope.launch {
                    app.artworkCacheManager.clearCustomBackgrounds()
                    app.preferences.setPresetBackground(presetId)
                }
            },
            onResetToDefault = {
                scope.launch {
                    app.artworkCacheManager.clearCustomBackgrounds()
                    app.preferences.resetToDefaultBackground()
                }
            },
            onDismiss = { showBackgroundGalleryFromDrawer = false }
        )
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            active = playbackState.sleepTimer.active,
            remainingSeconds = playbackState.sleepTimer.remainingSeconds,
            onSelectMinutes = { mins ->
                app.playbackController.startSleepTimer(mins)
                showSleepTimerDialog = false
            },
            onDismiss = { showSleepTimerDialog = false }
        )
    }
}
