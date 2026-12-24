package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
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
    onGalleryVisibilityChanged: (Boolean) -> Unit = {}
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
    var searchQuery by rememberSaveable { mutableStateOf("") }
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

    LaunchedEffect(highlightedTargetKey) {
        if (highlightedTargetKey != null) {
            delay(1800L)
            highlightedTargetKey = null
        }
    }

    val jumpToSetting: (SettingsSearchEntry) -> Unit = { entry ->
        haptics.tick()
        highlightedTargetKey = entry.targetKey
        scope.launch {
            delay(60L)
            requesters[entry.targetKey]?.bringIntoView()
            entry.directAction?.invoke()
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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomBackground(uri)
    }

    val settingsAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    val subtleDividerColor = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSubtleBorder.copy(alpha = 0.55f)
    val pillContainerBg = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.54f)
    val pillContainerBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .padding(bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Ajustes",
            color = palette.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar configuración…", fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Buscar configuración",
                    tint = settingsAccent
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda", tint = palette.textSecondary)
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { searchResults.firstOrNull()?.let(jumpToSetting) }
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
            modifier = Modifier.fillMaxWidth()
        )

        if (searchQuery.isNotBlank()) {
            SettingsSearchResultsCard(
                searchQuery = searchQuery,
                searchResults = searchResults,
                onSelectEntry = jumpToSetting
            )
        }

        SettingsAppearanceSection(
            settings = settings,
            highlightedTargetKey = highlightedTargetKey,
            requesterFor = requesterFor,
            subtleDividerColor = subtleDividerColor,
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onSetThemeMode = onSetThemeMode,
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
            onSetLiquidGlassMode = onSetLiquidGlassMode,
            onSetCardTransparency = onSetCardTransparency,
            onSetGlassBlurLevel = onSetGlassBlurLevel,
            onSetAccentPreset = onSetAccentPreset,
            onOpenNowPlayingGallery = { previewStyle ->
                nowPlayingInitialPreview = previewStyle
                showNowPlayingGallery = true
            },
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
            onSetBatterySaverMode = onSetBatterySaverMode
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
            onOpenTimerDialog = { showTimerDialog = true },
            onOpenQueueBehaviorDialog = { showQueueBehaviorDialog = true }
        )

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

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
            onOpenDuplicatesDialog = { showDuplicatesDialog = true },
            onOpenExcludedDialog = { showExcludedDialog = true },
            onClearArtworkCache = onClearArtworkCache,
            onOpenManageMediaSettings = onOpenManageMediaSettings
        )

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

        SettingsProfilesSection(
            configProfiles = configProfiles,
            activeProfileId = activeProfileId,
            highlightedTargetKey = highlightedTargetKey,
            requesterFor = requesterFor,
            sectionAccent = settingsAccent,
            haptics = haptics,
            onCreateProfileClick = { showCreateProfileDialog = true },
            onApplyProfile = onApplyProfile,
            onUpdateProfile = onUpdateProfile,
            onRenameProfileClick = { profile -> renameProfileTarget = profile },
            onDeleteProfileClick = { profile -> deleteProfileTarget = profile }
        )

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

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
            onOpenRestorePicker = {
                showRestorePickerDialog = true
                onLoadBackupsList()
            },
            onOpenFailedTracksDialog = { showFailedTracksDialog = true },
            onOpenUnlinkConfirmDialog = { showUnlinkConfirmDialog = true },
            onSetAutoBackupEnabled = onSetAutoBackupEnabled,
            onSetAutoBackupWifiOnly = onSetAutoBackupWifiOnly,
            onSetAutoBackupFrequency = onSetAutoBackupFrequency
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

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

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

        SettingsOrganizationSection(
            enabledQuickActionsCount = settings.enabledQuickActions.size,
            onOpenTags = onOpenTags,
            onOpenSmartPlaylists = onOpenSmartPlaylists,
            onOpenStats = onOpenStats,
            onOpenHomeLayoutCustomizer = onOpenHomeLayoutCustomizer,
            onOpenQuickActionsCustomizer = onOpenQuickActionsCustomizer
        )

        HorizontalDivider(color = subtleDividerColor, thickness = 1.dp)

        SettingsGeneralSection(
            notificationsEnabled = settings.notificationsEnabled,
            notificationsPermissionGranted = notificationsPermissionGranted,
            highlightedTargetKey = highlightedTargetKey,
            requesterFor = requesterFor,
            sectionAccent = settingsAccent,
            haptics = haptics,
            onSetNotifications = onSetNotifications,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onOpenAboutDialog = { showAboutDialog = true }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Aureo Player v1.0.0", color = palette.textMuted, fontSize = 12.sp)
            Text("Hecho con ❤️ por XanderAI", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }

    if (showTimerDialog) {
        SleepTimerDialog(
            active = sleepTimer.active,
            remainingSeconds = sleepTimer.remainingSeconds,
            onSelectMinutes = { mins ->
                onSetSleepTimer(mins)
                showTimerDialog = false
            },
            onDismiss = { showTimerDialog = false }
        )
    }

    if (showQueueBehaviorDialog) {
        SettingsQueueBehaviorDialog(
            selectedBehavior = settings.queueBehavior,
            onSelectBehavior = { behavior ->
                onSetQueueBehavior(behavior)
                showQueueBehaviorDialog = false
            },
            onDismiss = { showQueueBehaviorDialog = false }
        )
    }

    if (showDuplicatesDialog) {
        DuplicatesManagerDialog(
            duplicates = duplicates,
            liveLibrary = allTracks,
            onDismiss = { showDuplicatesDialog = false },
            onConfirmDelete = { tracksToDelete ->
                showDuplicatesDialog = false
                if (tracksToDelete.isNotEmpty()) {
                    onDeleteDuplicateTracks(tracksToDelete)
                }
            }
        )
    }

    if (showCreateProfileDialog) {
        ProfileNameDialog(
            title = "Nuevo perfil de configuración",
            initialName = "",
            onDismiss = { showCreateProfileDialog = false },
            onConfirm = { name ->
                onCreateProfile(name)
                showCreateProfileDialog = false
            }
        )
    }

    renameProfileTarget?.let { profile ->
        ProfileNameDialog(
            title = "Renombrar perfil",
            initialName = profile.name,
            onDismiss = { renameProfileTarget = null },
            onConfirm = { newName ->
                onRenameProfile(profile.id, newName)
                renameProfileTarget = null
            }
        )
    }

    deleteProfileTarget?.let { profile ->
        SettingsDeleteProfileDialog(
            profile = profile,
            onDismiss = { deleteProfileTarget = null },
            onConfirm = {
                onDeleteProfile(profile.id)
                deleteProfileTarget = null
            }
        )
    }

    if (showExcludedDialog) {
        SettingsExcludedFoldersDialog(
            excludedPaths = excludedPaths,
            onRemovePath = onRemoveExcludedPath,
            onDismiss = { showExcludedDialog = false }
        )
    }

    if (showAboutDialog) {
        SettingsAboutDialog(
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showRestorePickerDialog) {
        SettingsRestorePickerDialog(
            backupState = backupState,
            onSelectSummary = { summary ->
                showRestorePickerDialog = false
                selectedBackupForConfirm = summary
            },
            onRefresh = onLoadBackupsList,
            onDismiss = { showRestorePickerDialog = false }
        )
    }

    selectedBackupForConfirm?.let { targetSummary ->
        SettingsRestoreConfirmDialog(
            summary = targetSummary,
            onConfirm = {
                selectedBackupForConfirm = null
                onRestoreBackup(targetSummary)
            },
            onDismiss = { selectedBackupForConfirm = null }
        )
    }

    if (showUnlinkConfirmDialog) {
        SettingsUnlinkConfirmDialog(
            onConfirm = {
                showUnlinkConfirmDialog = false
                onUnlinkGoogleAccount()
            },
            onDismiss = { showUnlinkConfirmDialog = false }
        )
    }

    if (showFailedTracksDialog) {
        SettingsFailedTracksDialog(
            backupState = backupState,
            onDismiss = { showFailedTracksDialog = false }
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
            onApplyPreset = onSetPresetBackground,
            onResetToDefault = onResetDefaultBackground,
            onDismiss = {
                showBackgroundGallery = false
                galleryInitialPreviewId = null
            }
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
            onDismiss = {
                showNowPlayingGallery = false
                nowPlayingInitialPreview = null
            }
        )
    }
}
