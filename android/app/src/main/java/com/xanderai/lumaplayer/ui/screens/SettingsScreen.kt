package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.backup.BackupFrequency
import com.xanderai.lumaplayer.data.backup.BackupUiState
import com.xanderai.lumaplayer.data.backup.RemoteBackupSummary
import com.xanderai.lumaplayer.data.model.AccentPreset
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.DuplicateGroup
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.GestureSensitivity
import com.xanderai.lumaplayer.data.model.LibraryViewStyle
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.MediaPermissionState
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.QueueBehavior
import com.xanderai.lumaplayer.data.model.SleepTimerState
import com.xanderai.lumaplayer.data.model.ThemeMode
import com.xanderai.lumaplayer.data.model.YouTubeFallbackSearchMode
import com.xanderai.lumaplayer.data.preferences.AppSettings
import com.xanderai.lumaplayer.data.preferences.ConfigurationProfile
import com.xanderai.lumaplayer.data.repository.ScanSummary
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.aureoHeaderGlow
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    sleepTimer: SleepTimerState,
    scanSummary: ScanSummary,
    permissionState: MediaPermissionState,
    duplicates: List<DuplicateGroup>,
    allTracks: List<AudioTrack> = emptyList(),
    excludedPaths: List<String>,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onPickCustomBackground: (Uri) -> Unit,
    onRemoveCustomBackground: () -> Unit,
    onSetBackgroundBlur: (Float) -> Unit,
    onSetBackgroundDim: (Float) -> Unit,
    onSetBackgroundBrightness: (Float) -> Unit,
    onSetCardTransparency: (Float) -> Unit,
    onSetGlassBlurLevel: (Float) -> Unit,
    onSetGlassRefractionLevel: (Float) -> Unit = {},
    onSetGlassReflectionLevel: (Float) -> Unit = {},
    onSetGlassLightingLevel: (Float) -> Unit = {},
    onSetLiquidGlassMode: (LiquidGlassMode) -> Unit = {},
    onSetAnimationsEnabled: (Boolean) -> Unit,
    onSetMotionIntensity: (MotionIntensity) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetBatterySaverMode: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetArtworkAnimationEnabled: (Boolean) -> Unit,
    onSetDynamicBackgroundEnabled: (Boolean) -> Unit,
    onSetLightingEffectsEnabled: (Boolean) -> Unit,
    onSetGestureSensitivity: (GestureSensitivity) -> Unit,
    onSetCoverFlowEnabled: (Boolean) -> Unit = {},
    onSetLibraryViewStyle: (LibraryViewStyle) -> Unit = {},
    onSetTransitionSpeed: (Float) -> Unit = {},
    onSetCoverFlowPerspective: (Float) -> Unit = {},
    onSetCardScale: (Float) -> Unit = {},
    onSetVerticalStackEnabled: (Boolean) -> Unit = {},
    onSetVerticalStackPerspective: (Float) -> Unit = {},
    onSetVerticalStackCardScale: (Float) -> Unit = {},
    onSetVerticalStackOverlap: (Float) -> Unit = {},
    onSetVerticalStackSpeed: (Float) -> Unit = {},
    onSetVerticalStackMotionIntensity: (MotionIntensity) -> Unit = {},
    onSetPinchZoomEnabled: (Boolean) -> Unit = {},
    onSetDynamicColorsEnabled: (Boolean) -> Unit = {},
    onSetLyricsAutoScrollEnabled: (Boolean) -> Unit = {},
    onSetLyricsKaraokeEnabled: (Boolean) -> Unit = {},
    onSetLyricsFontScale: (Float) -> Unit = {},
    onSetVideoEffectsEnabled: (Boolean) -> Unit = {},
    onSetGestureHapticsEnabled: (Boolean) -> Unit = {},
    onRestoreDefaultAppearance: () -> Unit,
    onSetBackgroundPlayback: (Boolean) -> Unit,
    onSetGaplessPlayback: (Boolean) -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit,
    onSetResumePlayback: (Boolean) -> Unit,
    onSetQueueBehavior: (QueueBehavior) -> Unit,
    onSetAutoScan: (Boolean) -> Unit,
    onScanNow: () -> Unit,
    onClearArtworkCache: () -> Unit,
    onRemoveExcludedPath: (String) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetMusicalPrompts: (Boolean) -> Unit = {},
    onSetWeeklyRecap: (Boolean) -> Unit = {},
    onSetSleepTimer: (Int) -> Unit,
    onOpenEqualizer: () -> Unit,
    backupState: BackupUiState = BackupUiState(),
    canManageMediaDirectly: Boolean = false,
    onOpenManageMediaSettings: () -> Unit = {},
    onGoogleSignIn: () -> Unit = {},
    onAuthorizeDrive: () -> Unit = {},
    onUnlinkGoogleAccount: () -> Unit = {},
    onStartBackupNow: () -> Unit = {},
    onPauseBackup: () -> Unit = {},
    onCancelBackupOrRestore: () -> Unit = {},
    onLoadBackupsList: () -> Unit = {},
    onRestoreBackup: (RemoteBackupSummary) -> Unit = {},
    onSetAutoBackupEnabled: (Boolean) -> Unit = {},
    onSetAutoBackupWifiOnly: (Boolean) -> Unit = {},
    onSetAutoBackupFrequency: (BackupFrequency) -> Unit = {},
    onSetYouTubeFallbackMode: (YouTubeFallbackSearchMode) -> Unit = {},
    onSetContinueVideoAudioInBackground: (Boolean) -> Unit = {},
    notificationsPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
    onDeleteDuplicateTracks: (List<AudioTrack>) -> Unit = {},
    configProfiles: List<ConfigurationProfile> = emptyList(),
    activeProfileId: String? = null,
    onCreateProfile: (String) -> Unit = {},
    onApplyProfile: (ConfigurationProfile) -> Unit = {},
    onUpdateProfile: (String) -> Unit = {},
    onRenameProfile: (String, String) -> Unit = { _, _ -> },
    onDeleteProfile: (String) -> Unit = {},
    onSetReplayGainEnabled: (Boolean) -> Unit = {},
    onSetReplayGainPreampDb: (Float) -> Unit = {},
    onSetAudiobookModeEnabled: (Boolean) -> Unit = {},
    onSetAudiobookSpeed: (Float) -> Unit = {},
    onOpenShuffleBlacklist: () -> Unit = {},
    onOpenHomeLayoutCustomizer: () -> Unit = {},
    onOpenQuickActionsCustomizer: () -> Unit = {},
    onOpenTags: () -> Unit = {},
    onOpenSmartPlaylists: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onSetPresetBackground: (String) -> Unit = {},
    onResetDefaultBackground: () -> Unit = {},
    onSetNowPlayingStyle: (NowPlayingStyle) -> Unit = {},
    onResetDefaultNowPlayingStyle: () -> Unit = {},
    currentPlaybackState: PlaybackUiState = PlaybackUiState(),
    currentProgressFlow: StateFlow<PlaybackProgress>? = null,
    currentTrackIsFavorite: Boolean = false,
    currentDynamicPalette: DynamicArtworkPalette? = null,
    onGalleryVisibilityChanged: (Boolean) -> Unit = {},
    category: SettingsCategory? = null,
    onSelectCategory: (SettingsCategory) -> Unit = {},
    onBack: () -> Unit = {},
    initialHighlightKey: String? = null,
    onClearInitialHighlight: () -> Unit = {},
    onOpenSearchTarget: ((SettingsCategory, String) -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val scope = rememberCoroutineScope()

    var showTimerDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showQueueBehaviorDialog by remember { mutableStateOf(false) }
    var showDuplicatesDialog by remember { mutableStateOf(false) }
    var showExcludedDialog by remember { mutableStateOf(false) }
    var showCreateProfileDialog by remember { mutableStateOf(false) }
    var renameProfileTarget by remember { mutableStateOf<ConfigurationProfile?>(null) }
    var deleteProfileTarget by remember { mutableStateOf<ConfigurationProfile?>(null) }
    var showRestorePickerDialog by remember { mutableStateOf(false) }
    var showUnlinkConfirmDialog by remember { mutableStateOf(false) }
    var selectedBackupForConfirm by remember { mutableStateOf<RemoteBackupSummary?>(null) }
    var showFailedTracksDialog by remember { mutableStateOf(false) }
    var showBackgroundGallery by remember { mutableStateOf(false) }
    var galleryInitialPreviewId by remember { mutableStateOf<String?>(null) }
    var showNowPlayingGallery by remember { mutableStateOf(false) }
    var nowPlayingInitialPreview by remember { mutableStateOf<NowPlayingStyle?>(null) }

    var searchQuery by rememberSaveable(category) { mutableStateOf("") }
    var searchExpanded by rememberSaveable(category) { mutableStateOf(false) }
    var highlightedTargetKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(showBackgroundGallery, showNowPlayingGallery) {
        onGalleryVisibilityChanged(showBackgroundGallery || showNowPlayingGallery)
    }
    DisposableEffect(Unit) {
        onDispose {
            onGalleryVisibilityChanged(false)
        }
    }

    val requesters = remember { mutableMapOf<String, BringIntoViewRequester>() }
    val requesterFor: (String) -> BringIntoViewRequester = remember {
        { key -> requesters.getOrPut(key) { BringIntoViewRequester() } }
    }

    LaunchedEffect(category, initialHighlightKey) {
        if (category != null && !initialHighlightKey.isNullOrBlank()) {
            highlightedTargetKey = initialHighlightKey
            delay(120L)
            requesters[initialHighlightKey]?.bringIntoView()
            onClearInitialHighlight()
        }
    }

    LaunchedEffect(highlightedTargetKey) {
        if (highlightedTargetKey != null) {
            delay(1800L)
            highlightedTargetKey = null
        }
    }

    val searchIndex = remember(canManageMediaDirectly, onOpenEqualizer) {
        buildSettingsSearchIndex(
            onOpenTimerDialog = { showTimerDialog = true },
            onOpenQueueBehaviorDialog = { showQueueBehaviorDialog = true },
            onOpenDuplicatesDialog = { showDuplicatesDialog = true },
            onOpenEqualizer = onOpenEqualizer
        )
    }

    val searchResults = remember(searchQuery, searchIndex) {
        filterSettingsSearchEntries(searchQuery, searchIndex)
    }

    val handleSelectSearchEntry: (SettingsSearchEntry) -> Unit = { entry ->
        haptics.tick()
        if (entry.id == "equalizer") {
            onOpenEqualizer()
        } else if (category == null || entry.category != category) {
            searchQuery = ""
            searchExpanded = false
            if (onOpenSearchTarget != null) {
                onOpenSearchTarget(entry.category, entry.targetKey)
            } else {
                onSelectCategory(entry.category)
            }
        } else {
            highlightedTargetKey = entry.targetKey
            scope.launch {
                delay(60L)
                requesters[entry.targetKey]?.bringIntoView()
                entry.directAction?.invoke()
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomBackground(uri)
    }

    val settingsAccent = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary
    val subtleDividerColor = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSubtleBorder.copy(alpha = 0.55f)
    val pillContainerBg = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.54f)
    val pillContainerBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    if (category == null) {
        SettingsHubContent(
            searchQuery = searchQuery,
            searchExpanded = searchExpanded,
            searchResults = searchResults,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onToggleSearch = {
                haptics.tick()
                if (searchExpanded && searchQuery.isNotEmpty()) {
                    searchQuery = ""
                } else {
                    searchExpanded = !searchExpanded
                    if (!searchExpanded) searchQuery = ""
                }
            },
            onSearchQueryChange = { searchQuery = it },
            onSelectSearchEntry = handleSelectSearchEntry,
            onSelectCategory = { cat ->
                haptics.tick()
                onSelectCategory(cat)
            },
            onBack = onBack
        )
    } else {
        SettingsCategoryContent(
            category = category,
            settings = settings,
            sleepTimer = sleepTimer,
            scanSummary = scanSummary,
            permissionState = permissionState,
            duplicates = duplicates,
            excludedPaths = excludedPaths,
            backupState = backupState,
            canManageMediaDirectly = canManageMediaDirectly,
            notificationsPermissionGranted = notificationsPermissionGranted,
            configProfiles = configProfiles,
            activeProfileId = activeProfileId,
            highlightedTargetKey = highlightedTargetKey,
            requesterFor = requesterFor,
            subtleDividerColor = subtleDividerColor,
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onBack = onBack,
            onRequestPermission = onRequestPermission,
            onOpenAppSettings = onOpenAppSettings,
            onSetThemeMode = onSetThemeMode,
            onSetAccentPreset = onSetAccentPreset,
            onOpenBackgroundGallery = { previewId ->
                galleryInitialPreviewId = previewId
                showBackgroundGallery = true
            },
            onResetDefaultBackground = onResetDefaultBackground,
            onPickCustomBackgroundClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            onRemoveCustomBackground = onRemoveCustomBackground,
            onSetBackgroundBlur = onSetBackgroundBlur,
            onSetBackgroundDim = onSetBackgroundDim,
            onSetBackgroundBrightness = onSetBackgroundBrightness,
            onSetCardTransparency = onSetCardTransparency,
            onSetGlassBlurLevel = onSetGlassBlurLevel,
            onSetGlassRefractionLevel = onSetGlassRefractionLevel,
            onSetGlassReflectionLevel = onSetGlassReflectionLevel,
            onSetGlassLightingLevel = onSetGlassLightingLevel,
            onSetLiquidGlassMode = onSetLiquidGlassMode,
            onOpenNowPlayingGallery = { previewStyle ->
                nowPlayingInitialPreview = previewStyle
                showNowPlayingGallery = true
            },
            onResetDefaultNowPlayingStyle = onResetDefaultNowPlayingStyle,
            onRestoreDefaultAppearance = onRestoreDefaultAppearance,
            onSetAnimationsEnabled = onSetAnimationsEnabled,
            onSetLibraryViewStyle = onSetLibraryViewStyle,
            onSetCoverFlowPerspective = onSetCoverFlowPerspective,
            onSetCardScale = onSetCardScale,
            onSetTransitionSpeed = onSetTransitionSpeed,
            onSetVerticalStackEnabled = onSetVerticalStackEnabled,
            onSetVerticalStackPerspective = onSetVerticalStackPerspective,
            onSetVerticalStackCardScale = onSetVerticalStackCardScale,
            onSetVerticalStackOverlap = onSetVerticalStackOverlap,
            onSetVerticalStackSpeed = onSetVerticalStackSpeed,
            onSetVerticalStackMotionIntensity = onSetVerticalStackMotionIntensity,
            onSetPinchZoomEnabled = onSetPinchZoomEnabled,
            onSetDynamicColorsEnabled = onSetDynamicColorsEnabled,
            onSetMotionIntensity = onSetMotionIntensity,
            onSetGestureSensitivity = onSetGestureSensitivity,
            onSetHapticsEnabled = onSetHapticsEnabled,
            onSetGestureHapticsEnabled = onSetGestureHapticsEnabled,
            onSetVideoEffectsEnabled = onSetVideoEffectsEnabled,
            onSetArtworkAnimationEnabled = onSetArtworkAnimationEnabled,
            onSetDynamicBackgroundEnabled = onSetDynamicBackgroundEnabled,
            onSetLightingEffectsEnabled = onSetLightingEffectsEnabled,
            onSetReducedMotion = onSetReducedMotion,
            onSetBatterySaverMode = onSetBatterySaverMode,
            onSetLyricsAutoScrollEnabled = onSetLyricsAutoScrollEnabled,
            onSetLyricsKaraokeEnabled = onSetLyricsKaraokeEnabled,
            onSetLyricsFontScale = onSetLyricsFontScale,
            onSetCrossfadeSeconds = onSetCrossfadeSeconds,
            onSetGaplessPlayback = onSetGaplessPlayback,
            onSetResumePlayback = onSetResumePlayback,
            onSetBackgroundPlayback = onSetBackgroundPlayback,
            onSetContinueVideoAudioInBackground = onSetContinueVideoAudioInBackground,
            onOpenTimerDialog = { showTimerDialog = true },
            onOpenQueueBehaviorDialog = { showQueueBehaviorDialog = true },
            onOpenEqualizer = onOpenEqualizer,
            onSetReplayGainEnabled = onSetReplayGainEnabled,
            onSetReplayGainPreampDb = onSetReplayGainPreampDb,
            onSetAudiobookModeEnabled = onSetAudiobookModeEnabled,
            onSetAudiobookSpeed = onSetAudiobookSpeed,
            onOpenShuffleBlacklist = onOpenShuffleBlacklist,
            onSetAutoScan = onSetAutoScan,
            onScanNow = onScanNow,
            onOpenDuplicatesDialog = { showDuplicatesDialog = true },
            onOpenExcludedDialog = { showExcludedDialog = true },
            onClearArtworkCache = onClearArtworkCache,
            onOpenManageMediaSettings = onOpenManageMediaSettings,
            onOpenHomeLayoutCustomizer = onOpenHomeLayoutCustomizer,
            onOpenQuickActionsCustomizer = onOpenQuickActionsCustomizer,
            onOpenTags = onOpenTags,
            onOpenSmartPlaylists = onOpenSmartPlaylists,
            onOpenStats = onOpenStats,
            onCreateProfileClick = { showCreateProfileDialog = true },
            onApplyProfile = onApplyProfile,
            onUpdateProfile = onUpdateProfile,
            onRenameProfileClick = { renameProfileTarget = it },
            onDeleteProfileClick = { deleteProfileTarget = it },
            onGoogleSignIn = onGoogleSignIn,
            onAuthorizeDrive = onAuthorizeDrive,
            onStartBackupNow = onStartBackupNow,
            onPauseBackup = onPauseBackup,
            onCancelBackupOrRestore = onCancelBackupOrRestore,
            onOpenRestorePicker = {
                showRestorePickerDialog = true
                onLoadBackupsList()
            },
            onOpenFailedTracksDialog = { showFailedTracksDialog = true },
            onOpenUnlinkConfirmDialog = { showUnlinkConfirmDialog = true },
            onSetAutoBackupEnabled = onSetAutoBackupEnabled,
            onSetAutoBackupWifiOnly = onSetAutoBackupWifiOnly,
            onSetAutoBackupFrequency = onSetAutoBackupFrequency,
            onSetYouTubeFallbackMode = onSetYouTubeFallbackMode,
            onSetNotifications = onSetNotifications,
            onSetMusicalPrompts = onSetMusicalPrompts,
            onSetWeeklyRecap = onSetWeeklyRecap,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onOpenAboutDialog = { showAboutDialog = true }
        )
    }

    SettingsScreenDialogs(
        settings = settings,
        sleepTimer = sleepTimer,
        duplicates = duplicates,
        allTracks = allTracks,
        excludedPaths = excludedPaths,
        backupState = backupState,
        currentPlaybackState = currentPlaybackState,
        currentProgressFlow = currentProgressFlow,
        currentTrackIsFavorite = currentTrackIsFavorite,
        currentDynamicPalette = currentDynamicPalette,
        showTimerDialog = showTimerDialog,
        showQueueBehaviorDialog = showQueueBehaviorDialog,
        showDuplicatesDialog = showDuplicatesDialog,
        showCreateProfileDialog = showCreateProfileDialog,
        renameProfileTarget = renameProfileTarget,
        deleteProfileTarget = deleteProfileTarget,
        showExcludedDialog = showExcludedDialog,
        showAboutDialog = showAboutDialog,
        showRestorePickerDialog = showRestorePickerDialog,
        selectedBackupForConfirm = selectedBackupForConfirm,
        showUnlinkConfirmDialog = showUnlinkConfirmDialog,
        showFailedTracksDialog = showFailedTracksDialog,
        showBackgroundGallery = showBackgroundGallery,
        galleryInitialPreviewId = galleryInitialPreviewId,
        showNowPlayingGallery = showNowPlayingGallery,
        nowPlayingInitialPreview = nowPlayingInitialPreview,
        onDismissTimer = { showTimerDialog = false },
        onSetSleepTimer = {
            onSetSleepTimer(it)
            showTimerDialog = false
        },
        onDismissQueueBehavior = { showQueueBehaviorDialog = false },
        onSetQueueBehavior = {
            onSetQueueBehavior(it)
            showQueueBehaviorDialog = false
        },
        onDismissDuplicates = { showDuplicatesDialog = false },
        onConfirmDeleteDuplicates = { list ->
            showDuplicatesDialog = false
            if (list.isNotEmpty()) onDeleteDuplicateTracks(list)
        },
        onDismissCreateProfile = { showCreateProfileDialog = false },
        onCreateProfile = {
            onCreateProfile(it)
            showCreateProfileDialog = false
        },
        onDismissRenameProfile = { renameProfileTarget = null },
        onRenameProfile = { id, newName ->
            onRenameProfile(id, newName)
            renameProfileTarget = null
        },
        onDismissDeleteProfile = { deleteProfileTarget = null },
        onDeleteProfile = { id ->
            onDeleteProfile(id)
            deleteProfileTarget = null
        },
        onDismissExcluded = { showExcludedDialog = false },
        onRemoveExcludedPath = onRemoveExcludedPath,
        onDismissAbout = { showAboutDialog = false },
        onDismissRestorePicker = { showRestorePickerDialog = false },
        onSelectBackupSummary = { summary ->
            showRestorePickerDialog = false
            selectedBackupForConfirm = summary
        },
        onLoadBackupsList = onLoadBackupsList,
        onDismissRestoreConfirm = { selectedBackupForConfirm = null },
        onConfirmRestore = { summary ->
            selectedBackupForConfirm = null
            onRestoreBackup(summary)
        },
        onDismissUnlink = { showUnlinkConfirmDialog = false },
        onConfirmUnlink = {
            showUnlinkConfirmDialog = false
            onUnlinkGoogleAccount()
        },
        onDismissFailedTracks = { showFailedTracksDialog = false },
        onApplyPresetBackground = onSetPresetBackground,
        onResetDefaultBackground = onResetDefaultBackground,
        onDismissBackgroundGallery = {
            showBackgroundGallery = false
            galleryInitialPreviewId = null
        },
        onSetNowPlayingStyle = onSetNowPlayingStyle,
        onResetDefaultNowPlayingStyle = onResetDefaultNowPlayingStyle,
        onDismissNowPlayingGallery = {
            showNowPlayingGallery = false
            nowPlayingInitialPreview = null
        }
    )
}

@Composable
private fun SettingsHubContent(
    searchQuery: String,
    searchExpanded: Boolean,
    searchResults: List<SettingsSearchEntry>,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSearchEntry: (SettingsSearchEntry) -> Unit,
    onSelectCategory: (SettingsCategory) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .aureoHeaderGlow(heightDp = 260f, intensity = 0.96f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptics.tick()
                        onBack()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Configuraciones",
                color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .then(
                        if (searchExpanded || searchQuery.isNotBlank()) {
                            Modifier
                                .background(settingsAccent.copy(alpha = 0.16f))
                                .border(1.dp, settingsAccent.copy(alpha = 0.50f), CircleShape)
                        } else Modifier
                    )
                    .clickable(onClick = onToggleSearch),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (searchExpanded || searchQuery.isNotBlank()) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "Buscar configuración",
                    tint = if (searchExpanded || searchQuery.isNotBlank()) settingsAccent else if (palette.isDark) AureoPalette.GoldSoft else palette.textPrimary,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = searchExpanded || searchQuery.isNotBlank(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Buscar configuración…", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = settingsAccent
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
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
                keyboardActions = KeyboardActions(
                    onSearch = { searchResults.firstOrNull()?.let(onSelectSearchEntry) }
                ),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = settingsAccent.copy(alpha = 0.72f),
                    unfocusedBorderColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                    focusedContainerColor = if (palette.isDark) Color.White.copy(alpha = 0.06f) else palette.glassSurface,
                    unfocusedContainerColor = if (palette.isDark) Color.White.copy(alpha = 0.05f) else palette.glassSurface,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )
        }

        if (searchQuery.isNotBlank()) {
            SettingsSearchResultsCard(
                searchQuery = searchQuery,
                searchResults = searchResults,
                onSelectEntry = onSelectSearchEntry
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsCategory.entries.forEach { cat ->
                SettingsCategoryCard(
                    category = cat,
                    onClick = { onSelectCategory(cat) }
                )
            }
        }
    }
}

@Composable
private fun SettingsCategoryHeader(
    category: SettingsCategory,
    haptics: LumaHapticsController,
    onBack: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                    haptics.tick()
                    onBack()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver a Configuraciones",
                tint = palette.textPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.title,
                color = palette.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 24.sp
            )
            Text(
                text = category.description,
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SettingsCategoryContent(
    category: SettingsCategory,
    settings: AppSettings,
    sleepTimer: SleepTimerState,
    scanSummary: ScanSummary,
    permissionState: MediaPermissionState,
    duplicates: List<DuplicateGroup>,
    excludedPaths: List<String>,
    backupState: BackupUiState,
    canManageMediaDirectly: Boolean,
    notificationsPermissionGranted: Boolean,
    configProfiles: List<ConfigurationProfile>,
    activeProfileId: String?,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    subtleDividerColor: Color,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onBack: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onOpenBackgroundGallery: (String?) -> Unit,
    onResetDefaultBackground: () -> Unit,
    onPickCustomBackgroundClick: () -> Unit,
    onRemoveCustomBackground: () -> Unit,
    onSetBackgroundBlur: (Float) -> Unit,
    onSetBackgroundDim: (Float) -> Unit,
    onSetBackgroundBrightness: (Float) -> Unit,
    onSetCardTransparency: (Float) -> Unit,
    onSetGlassBlurLevel: (Float) -> Unit,
    onSetGlassRefractionLevel: (Float) -> Unit,
    onSetGlassReflectionLevel: (Float) -> Unit,
    onSetGlassLightingLevel: (Float) -> Unit,
    onSetLiquidGlassMode: (LiquidGlassMode) -> Unit,
    onOpenNowPlayingGallery: (NowPlayingStyle?) -> Unit,
    onResetDefaultNowPlayingStyle: () -> Unit,
    onRestoreDefaultAppearance: () -> Unit,
    onSetAnimationsEnabled: (Boolean) -> Unit,
    onSetLibraryViewStyle: (LibraryViewStyle) -> Unit,
    onSetCoverFlowPerspective: (Float) -> Unit,
    onSetCardScale: (Float) -> Unit,
    onSetTransitionSpeed: (Float) -> Unit,
    onSetVerticalStackEnabled: (Boolean) -> Unit,
    onSetVerticalStackPerspective: (Float) -> Unit,
    onSetVerticalStackCardScale: (Float) -> Unit,
    onSetVerticalStackOverlap: (Float) -> Unit,
    onSetVerticalStackSpeed: (Float) -> Unit,
    onSetVerticalStackMotionIntensity: (MotionIntensity) -> Unit,
    onSetPinchZoomEnabled: (Boolean) -> Unit,
    onSetDynamicColorsEnabled: (Boolean) -> Unit,
    onSetMotionIntensity: (MotionIntensity) -> Unit,
    onSetGestureSensitivity: (GestureSensitivity) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetGestureHapticsEnabled: (Boolean) -> Unit,
    onSetVideoEffectsEnabled: (Boolean) -> Unit,
    onSetArtworkAnimationEnabled: (Boolean) -> Unit,
    onSetDynamicBackgroundEnabled: (Boolean) -> Unit,
    onSetLightingEffectsEnabled: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetBatterySaverMode: (Boolean) -> Unit,
    onSetLyricsAutoScrollEnabled: (Boolean) -> Unit,
    onSetLyricsKaraokeEnabled: (Boolean) -> Unit,
    onSetLyricsFontScale: (Float) -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit,
    onSetGaplessPlayback: (Boolean) -> Unit,
    onSetResumePlayback: (Boolean) -> Unit,
    onSetBackgroundPlayback: (Boolean) -> Unit,
    onSetContinueVideoAudioInBackground: (Boolean) -> Unit,
    onOpenTimerDialog: () -> Unit,
    onOpenQueueBehaviorDialog: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onSetReplayGainEnabled: (Boolean) -> Unit,
    onSetReplayGainPreampDb: (Float) -> Unit,
    onSetAudiobookModeEnabled: (Boolean) -> Unit,
    onSetAudiobookSpeed: (Float) -> Unit,
    onOpenShuffleBlacklist: () -> Unit,
    onSetAutoScan: (Boolean) -> Unit,
    onScanNow: () -> Unit,
    onOpenDuplicatesDialog: () -> Unit,
    onOpenExcludedDialog: () -> Unit,
    onClearArtworkCache: () -> Unit,
    onOpenManageMediaSettings: () -> Unit,
    onOpenHomeLayoutCustomizer: () -> Unit,
    onOpenQuickActionsCustomizer: () -> Unit,
    onOpenTags: () -> Unit,
    onOpenSmartPlaylists: () -> Unit,
    onOpenStats: () -> Unit,
    onCreateProfileClick: () -> Unit,
    onApplyProfile: (ConfigurationProfile) -> Unit,
    onUpdateProfile: (String) -> Unit,
    onRenameProfileClick: (ConfigurationProfile) -> Unit,
    onDeleteProfileClick: (ConfigurationProfile) -> Unit,
    onGoogleSignIn: () -> Unit,
    onAuthorizeDrive: () -> Unit,
    onStartBackupNow: () -> Unit,
    onPauseBackup: () -> Unit,
    onCancelBackupOrRestore: () -> Unit,
    onOpenRestorePicker: () -> Unit,
    onOpenFailedTracksDialog: () -> Unit,
    onOpenUnlinkConfirmDialog: () -> Unit,
    onSetAutoBackupEnabled: (Boolean) -> Unit,
    onSetAutoBackupWifiOnly: (Boolean) -> Unit,
    onSetAutoBackupFrequency: (BackupFrequency) -> Unit,
    onSetYouTubeFallbackMode: (YouTubeFallbackSearchMode) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetMusicalPrompts: (Boolean) -> Unit,
    onSetWeeklyRecap: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAboutDialog: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .padding(bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsCategoryHeader(
            category = category,
            haptics = haptics,
            onBack = onBack
        )

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

        when (category) {
            SettingsCategory.GENERAL -> {
                SettingsGeneralSection(
                    notificationsEnabled = settings.notificationsEnabled,
                    musicalPromptsEnabled = settings.musicalPromptsEnabled,
                    weeklyRecapEnabled = settings.weeklyRecapEnabled,
                    notificationsPermissionGranted = notificationsPermissionGranted,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onSetNotifications = onSetNotifications,
                    onSetMusicalPrompts = onSetMusicalPrompts,
                    onSetWeeklyRecap = onSetWeeklyRecap,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenAboutDialog = onOpenAboutDialog
                )
                HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)
                SettingsYouTubeSection(
                    youtubeFallbackSearchMode = settings.youtubeFallbackSearchMode,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onSetYouTubeFallbackMode = onSetYouTubeFallbackMode
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Aureo Player v1.0.0", color = palette.textMuted, fontSize = 12.sp)
                    Text(
                        "Hecho con ❤️ por XanderAI",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            SettingsCategory.ACCOUNT_BACKUP -> {
                SettingsBackupSection(
                    backupState = backupState,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onGoogleSignIn = onGoogleSignIn,
                    onAuthorizeDrive = onAuthorizeDrive,
                    onStartBackupNow = onStartBackupNow,
                    onPauseBackup = onPauseBackup,
                    onCancelBackupOrRestore = onCancelBackupOrRestore,
                    onOpenRestorePicker = onOpenRestorePicker,
                    onOpenFailedTracksDialog = onOpenFailedTracksDialog,
                    onOpenUnlinkConfirmDialog = onOpenUnlinkConfirmDialog,
                    onSetAutoBackupEnabled = onSetAutoBackupEnabled,
                    onSetAutoBackupWifiOnly = onSetAutoBackupWifiOnly,
                    onSetAutoBackupFrequency = onSetAutoBackupFrequency
                )
            }

            SettingsCategory.PERSONALIZATION -> {
                SettingsThemeAndGlassSection(
                    settings = settings,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    subtleDividerColor = subtleDividerColor,
                    pillContainerBg = pillContainerBg,
                    pillContainerBorder = pillContainerBorder,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onSetThemeMode = onSetThemeMode,
                    onSetLiquidGlassMode = onSetLiquidGlassMode,
                    onSetCardTransparency = onSetCardTransparency,
                    onSetGlassBlurLevel = onSetGlassBlurLevel,
                    onSetGlassRefractionLevel = onSetGlassRefractionLevel,
                    onSetGlassReflectionLevel = onSetGlassReflectionLevel,
                    onSetGlassLightingLevel = onSetGlassLightingLevel,
                    onSetAccentPreset = onSetAccentPreset,
                    onOpenNowPlayingGallery = onOpenNowPlayingGallery,
                    onResetDefaultNowPlayingStyle = onResetDefaultNowPlayingStyle,
                    onRestoreDefaultAppearance = onRestoreDefaultAppearance
                )
                HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)
                SettingsMotionSection(
                    settings = settings,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onSetAnimationsEnabled = onSetAnimationsEnabled,
                    onSetLibraryViewStyle = onSetLibraryViewStyle,
                    onSetCoverFlowPerspective = onSetCoverFlowPerspective,
                    onSetCardScale = onSetCardScale,
                    onSetTransitionSpeed = onSetTransitionSpeed,
                    onSetVerticalStackEnabled = onSetVerticalStackEnabled,
                    onSetVerticalStackPerspective = onSetVerticalStackPerspective,
                    onSetVerticalStackCardScale = onSetVerticalStackCardScale,
                    onSetVerticalStackOverlap = onSetVerticalStackOverlap,
                    onSetVerticalStackSpeed = onSetVerticalStackSpeed,
                    onSetVerticalStackMotionIntensity = onSetVerticalStackMotionIntensity,
                    onSetPinchZoomEnabled = onSetPinchZoomEnabled,
                    onSetDynamicColorsEnabled = onSetDynamicColorsEnabled,
                    onSetMotionIntensity = onSetMotionIntensity,
                    onSetGestureSensitivity = onSetGestureSensitivity,
                    onSetHapticsEnabled = onSetHapticsEnabled,
                    onSetGestureHapticsEnabled = onSetGestureHapticsEnabled,
                    onSetVideoEffectsEnabled = onSetVideoEffectsEnabled,
                    onSetArtworkAnimationEnabled = onSetArtworkAnimationEnabled,
                    onSetDynamicBackgroundEnabled = onSetDynamicBackgroundEnabled,
                    onSetLightingEffectsEnabled = onSetLightingEffectsEnabled,
                    onSetReducedMotion = onSetReducedMotion,
                    onSetBatterySaverMode = onSetBatterySaverMode,
                    includeDynamicBackgroundToggle = false
                )
                HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)
                SettingsHomeLayoutSection(
                    enabledQuickActionsCount = settings.enabledQuickActions.size,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    onOpenHomeLayoutCustomizer = onOpenHomeLayoutCustomizer,
                    onOpenQuickActionsCustomizer = onOpenQuickActionsCustomizer
                )
            }

            SettingsCategory.BACKGROUNDS -> {
                SettingsBackgroundsSection(
                    settings = settings,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    subtleDividerColor = subtleDividerColor,
                    pillContainerBg = pillContainerBg,
                    pillContainerBorder = pillContainerBorder,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onOpenBackgroundGallery = onOpenBackgroundGallery,
                    onResetDefaultBackground = onResetDefaultBackground,
                    onPickCustomBackgroundClick = onPickCustomBackgroundClick,
                    onRemoveCustomBackground = onRemoveCustomBackground,
                    onSetBackgroundBlur = onSetBackgroundBlur,
                    onSetBackgroundDim = onSetBackgroundDim,
                    onSetBackgroundBrightness = onSetBackgroundBrightness,
                    onSetDynamicBackgroundEnabled = onSetDynamicBackgroundEnabled
                )
            }

            SettingsCategory.PLAYBACK -> {
                SettingsAudioSection(
                    settings = settings,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onOpenEqualizer = onOpenEqualizer,
                    onSetReplayGainEnabled = onSetReplayGainEnabled,
                    onSetReplayGainPreampDb = onSetReplayGainPreampDb,
                    onSetAudiobookModeEnabled = onSetAudiobookModeEnabled,
                    onSetAudiobookSpeed = onSetAudiobookSpeed,
                    onOpenShuffleBlacklist = onOpenShuffleBlacklist
                )
                HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)
                SettingsPlaybackSection(
                    settings = settings,
                    sleepTimer = sleepTimer,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onSetLyricsAutoScrollEnabled = onSetLyricsAutoScrollEnabled,
                    onSetLyricsKaraokeEnabled = onSetLyricsKaraokeEnabled,
                    onSetLyricsFontScale = onSetLyricsFontScale,
                    onSetCrossfadeSeconds = onSetCrossfadeSeconds,
                    onSetGaplessPlayback = onSetGaplessPlayback,
                    onSetResumePlayback = onSetResumePlayback,
                    onSetBackgroundPlayback = onSetBackgroundPlayback,
                    onSetContinueVideoAudioInBackground = onSetContinueVideoAudioInBackground,
                    onOpenTimerDialog = onOpenTimerDialog,
                    onOpenQueueBehaviorDialog = onOpenQueueBehaviorDialog
                )
            }

            SettingsCategory.LIBRARY -> {
                SettingsLibrarySection(
                    autoScanOnStart = settings.autoScanOnStart,
                    permissionState = permissionState,
                    scanSummary = scanSummary,
                    duplicatesCount = duplicates.size,
                    excludedPathsCount = excludedPaths.size,
                    canManageMediaDirectly = canManageMediaDirectly,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    onSetAutoScan = onSetAutoScan,
                    onRequestPermission = onRequestPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onScanNow = onScanNow,
                    onOpenDuplicatesDialog = onOpenDuplicatesDialog,
                    onOpenExcludedDialog = onOpenExcludedDialog,
                    onClearArtworkCache = onClearArtworkCache,
                    onOpenManageMediaSettings = onOpenManageMediaSettings
                )
                HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)
                SettingsLibraryToolsSection(
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    onOpenTags = onOpenTags,
                    onOpenSmartPlaylists = onOpenSmartPlaylists,
                    onOpenStats = onOpenStats
                )
            }

            SettingsCategory.PROFILES -> {
                SettingsProfilesSection(
                    configProfiles = configProfiles,
                    activeProfileId = activeProfileId,
                    highlightedTargetKey = highlightedTargetKey,
                    requesterFor = requesterFor,
                    sectionAccent = settingsAccent,
                    haptics = haptics,
                    onCreateProfileClick = onCreateProfileClick,
                    onApplyProfile = onApplyProfile,
                    onUpdateProfile = onUpdateProfile,
                    onRenameProfileClick = onRenameProfileClick,
                    onDeleteProfileClick = onDeleteProfileClick
                )
            }
        }
    }
}

@Composable
private fun SettingsScreenDialogs(
    settings: AppSettings,
    sleepTimer: SleepTimerState,
    duplicates: List<DuplicateGroup>,
    allTracks: List<AudioTrack>,
    excludedPaths: List<String>,
    backupState: BackupUiState,
    currentPlaybackState: PlaybackUiState,
    currentProgressFlow: StateFlow<PlaybackProgress>?,
    currentTrackIsFavorite: Boolean,
    currentDynamicPalette: DynamicArtworkPalette?,
    showTimerDialog: Boolean,
    showQueueBehaviorDialog: Boolean,
    showDuplicatesDialog: Boolean,
    showCreateProfileDialog: Boolean,
    renameProfileTarget: ConfigurationProfile?,
    deleteProfileTarget: ConfigurationProfile?,
    showExcludedDialog: Boolean,
    showAboutDialog: Boolean,
    showRestorePickerDialog: Boolean,
    selectedBackupForConfirm: RemoteBackupSummary?,
    showUnlinkConfirmDialog: Boolean,
    showFailedTracksDialog: Boolean,
    showBackgroundGallery: Boolean,
    galleryInitialPreviewId: String?,
    showNowPlayingGallery: Boolean,
    nowPlayingInitialPreview: NowPlayingStyle?,
    onDismissTimer: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onDismissQueueBehavior: () -> Unit,
    onSetQueueBehavior: (QueueBehavior) -> Unit,
    onDismissDuplicates: () -> Unit,
    onConfirmDeleteDuplicates: (List<AudioTrack>) -> Unit,
    onDismissCreateProfile: () -> Unit,
    onCreateProfile: (String) -> Unit,
    onDismissRenameProfile: () -> Unit,
    onRenameProfile: (String, String) -> Unit,
    onDismissDeleteProfile: () -> Unit,
    onDeleteProfile: (String) -> Unit,
    onDismissExcluded: () -> Unit,
    onRemoveExcludedPath: (String) -> Unit,
    onDismissAbout: () -> Unit,
    onDismissRestorePicker: () -> Unit,
    onSelectBackupSummary: (RemoteBackupSummary) -> Unit,
    onLoadBackupsList: () -> Unit,
    onDismissRestoreConfirm: () -> Unit,
    onConfirmRestore: (RemoteBackupSummary) -> Unit,
    onDismissUnlink: () -> Unit,
    onConfirmUnlink: () -> Unit,
    onDismissFailedTracks: () -> Unit,
    onApplyPresetBackground: (String) -> Unit,
    onResetDefaultBackground: () -> Unit,
    onDismissBackgroundGallery: () -> Unit,
    onSetNowPlayingStyle: (NowPlayingStyle) -> Unit,
    onResetDefaultNowPlayingStyle: () -> Unit,
    onDismissNowPlayingGallery: () -> Unit
) {
    if (showTimerDialog) {
        SleepTimerDialog(
            active = sleepTimer.active,
            remainingSeconds = sleepTimer.remainingSeconds,
            onSelectMinutes = onSetSleepTimer,
            onDismiss = onDismissTimer
        )
    }

    if (showQueueBehaviorDialog) {
        SettingsQueueBehaviorDialog(
            selectedBehavior = settings.queueBehavior,
            onSelectBehavior = onSetQueueBehavior,
            onDismiss = onDismissQueueBehavior
        )
    }

    if (showDuplicatesDialog) {
        DuplicatesManagerDialog(
            duplicates = duplicates,
            liveLibrary = allTracks,
            onDismiss = onDismissDuplicates,
            onConfirmDelete = onConfirmDeleteDuplicates
        )
    }

    if (showCreateProfileDialog) {
        ProfileNameDialog(
            title = "Nuevo perfil de configuración",
            initialName = "",
            onDismiss = onDismissCreateProfile,
            onConfirm = onCreateProfile
        )
    }

    renameProfileTarget?.let { profile ->
        ProfileNameDialog(
            title = "Renombrar perfil",
            initialName = profile.name,
            onDismiss = onDismissRenameProfile,
            onConfirm = { newName -> onRenameProfile(profile.id, newName) }
        )
    }

    deleteProfileTarget?.let { profile ->
        SettingsDeleteProfileDialog(
            profile = profile,
            onDismiss = onDismissDeleteProfile,
            onConfirm = { onDeleteProfile(profile.id) }
        )
    }

    if (showExcludedDialog) {
        SettingsExcludedFoldersDialog(
            excludedPaths = excludedPaths,
            onRemovePath = onRemoveExcludedPath,
            onDismiss = onDismissExcluded
        )
    }

    if (showAboutDialog) {
        SettingsAboutDialog(onDismiss = onDismissAbout)
    }

    if (showRestorePickerDialog) {
        SettingsRestorePickerDialog(
            backupState = backupState,
            onSelectSummary = onSelectBackupSummary,
            onRefresh = onLoadBackupsList,
            onDismiss = onDismissRestorePicker
        )
    }

    selectedBackupForConfirm?.let { targetSummary ->
        SettingsRestoreConfirmDialog(
            summary = targetSummary,
            onConfirm = { onConfirmRestore(targetSummary) },
            onDismiss = onDismissRestoreConfirm
        )
    }

    if (showUnlinkConfirmDialog) {
        SettingsUnlinkConfirmDialog(
            onConfirm = onConfirmUnlink,
            onDismiss = onDismissUnlink
        )
    }

    if (showFailedTracksDialog) {
        SettingsFailedTracksDialog(
            backupState = backupState,
            onDismiss = onDismissFailedTracks
        )
    }

    if (showBackgroundGallery) {
        val hasCustomFile = remember(settings.customBackgroundPath) {
            settings.customBackgroundPath?.let { File(it).exists() } == true
        }
        BackgroundGalleryDialog(
            activePresetId = settings.presetBackgroundId,
            hasCustomFileBackground = hasCustomFile,
            backgroundBlur = settings.backgroundBlur,
            backgroundDim = settings.backgroundDim,
            backgroundBrightness = settings.backgroundBrightness,
            initialPreviewId = galleryInitialPreviewId,
            onApplyPreset = onApplyPresetBackground,
            onResetToDefault = onResetDefaultBackground,
            onDismiss = onDismissBackgroundGallery
        )
    }

    if (showNowPlayingGallery) {
        val fallbackProgressFlow = remember { MutableStateFlow(PlaybackProgress()) }
        NowPlayingGalleryDialog(
            activeStyle = settings.nowPlayingStyle,
            playbackState = currentPlaybackState,
            progressFlow = currentProgressFlow ?: fallbackProgressFlow,
            isFavorite = currentTrackIsFavorite,
            dynamicPalette = currentDynamicPalette,
            audiobookSpeed = settings.audiobookSpeed,
            replayGainEnabled = settings.replayGainEnabled,
            initialPreviewStyle = nowPlayingInitialPreview,
            onApplyStyle = onSetNowPlayingStyle,
            onResetToDefault = onResetDefaultNowPlayingStyle,
            onDismiss = onDismissNowPlayingGallery
        )
    }
}
