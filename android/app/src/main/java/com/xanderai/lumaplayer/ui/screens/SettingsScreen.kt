package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.xanderai.lumaplayer.data.backup.BackupFrequency
import com.xanderai.lumaplayer.data.backup.BackupUiState
import com.xanderai.lumaplayer.data.backup.RemoteBackupSummary
import com.xanderai.lumaplayer.data.backup.SyncOperationType
import com.xanderai.lumaplayer.data.model.AccentPreset
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.DuplicateGroup
import com.xanderai.lumaplayer.data.model.GestureSensitivity
import com.xanderai.lumaplayer.data.model.LibraryViewStyle
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.MediaPermissionState
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.QueueBehavior
import com.xanderai.lumaplayer.data.model.SleepTimerState
import com.xanderai.lumaplayer.data.model.ThemeMode
import com.xanderai.lumaplayer.data.model.VisualizerMode
import com.xanderai.lumaplayer.data.model.YouTubeFallbackSearchMode
import com.xanderai.lumaplayer.data.preferences.AppSettings
import com.xanderai.lumaplayer.data.preferences.ConfigurationProfile
import com.xanderai.lumaplayer.data.repository.DuplicateDeletionGuard
import com.xanderai.lumaplayer.data.repository.MediaDeleteHelper
import com.xanderai.lumaplayer.data.repository.ScanSummary
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.YouTubeLogoBadge
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.lumaRgbGlowBorder
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SettingsSearchEntry(
    val id: String,
    val section: String,
    val title: String,
    val subtitle: String,
    val keywords: String,
    val targetKey: String,
    val directAction: (() -> Unit)? = null
)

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
    onSetVisualizerEnabled: (Boolean) -> Unit,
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
    onSetReactiveBackgroundEnabled: (Boolean) -> Unit = {},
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
    onSetVisualizerMode: (VisualizerMode) -> Unit,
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
    onOpenStats: () -> Unit = {}
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showTimerDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showVisualizerDialog by remember { mutableStateOf(false) }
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
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var highlightedTargetKey by remember { mutableStateOf<String?>(null) }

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

    val searchIndex = remember(canManageMediaDirectly) {
        buildList {
            add(SettingsSearchEntry("theme", "Apariencia", "Tema", "Claro, oscuro o automático", "tema claro oscuro auto modo", "sec_appearance"))
            add(SettingsSearchEntry("custom_bg", "Apariencia", "Fondo personalizado o animado", "Imagen, GIF animado o vídeo en bucle", "fondo personalizado imagen gif video movimiento dinamico galeria", "row_custom_bg"))
            add(SettingsSearchEntry("bg_blur", "Apariencia", "Desenfoque y brillo de fondo", "Desenfoque, oscurecimiento, brillo y opacidad cristal", "blur desenfoque opacidad brillo oscurecimiento liquid glass", "sec_appearance"))
            add(SettingsSearchEntry("accent", "Apariencia", "Acento de color", "Paleta de colores del reproductor", "color acento rgb tema paleta", "sec_appearance"))
            add(SettingsSearchEntry("restore_appearance", "Apariencia", "Restaurar apariencia", "Volver al aspecto predeterminado", "restaurar reset apariencia", "sec_appearance"))
            add(SettingsSearchEntry("animations", "Movimiento y 3D", "Animaciones globales", "Transiciones y fluidez de la interfaz", "animaciones transiciones fps fluidez", "sec_motion"))
            add(SettingsSearchEntry("library_style", "Movimiento y 3D", "Estilo de visualización", "Cover Flow, Rueda 3D o Tradicional", "cover flow rueda 3d tradicional estilo biblioteca", "sec_motion"))
            add(SettingsSearchEntry("vertical_stack", "Movimiento y 3D", "Carrusel vertical 3D", "Tarjetas apiladas y superpuestas con perspectiva", "pila vertical carrusel 3d superposicion perspectiva", "sec_motion"))
            add(SettingsSearchEntry("pinch_zoom", "Movimiento y 3D", "Zoom dinámico con dos dedos", "Pellizcar para ajustar columnas", "pellizco zoom columnas densidad", "sec_motion"))
            add(SettingsSearchEntry("dynamic_colors", "Movimiento y 3D", "Colores dinámicos e iluminación RGB", "Adapta carátulas, fondo reactivo y reflejos", "colores dinamicos rgb caratula fondo reactivo luz bateria", "sec_motion"))
            add(SettingsSearchEntry("gestures", "Movimiento y 3D", "Gestos y vibración háptica", "Sensibilidad al deslizar y gestos en vídeo", "gestos sensibilidad deslizar haptica vibracion video", "sec_motion"))
            add(SettingsSearchEntry("lyrics", "Reproducción y Letras", "Letras sincronizadas y karaoke", "Desplazamiento automático, karaoke y tamaño", "letras lrc karaoke fuente auto scroll", "sec_playback"))
            add(SettingsSearchEntry("crossfade", "Reproducción y Letras", "Crossfade, Gapless y reanudar", "Fundido entre pistas, sin pausas y segundo plano", "crossfade gapless sin pausas reanudar segundo plano audio", "sec_playback"))
            add(SettingsSearchEntry("continue_video_audio", "Reproducción y Letras", "Seguir solo audio al salir del vídeo", "Continúa reproduciendo audio al volver atrás desde un vídeo", "video audio segundo plano solo audio salir atras", "row_continue_video_audio"))
            add(SettingsSearchEntry("sleep_timer", "Reproducción y Letras", "Temporizador de apagado", "Detener reproducción automáticamente", "temporizador dormir sleep timer minutos", "sec_playback") { showTimerDialog = true })
            add(SettingsSearchEntry("queue_behavior", "Reproducción y Letras", "Comportamiento de la cola", "Lista completa o pista individual", "cola lista individual queue", "sec_playback") { showQueueBehaviorDialog = true })
            add(SettingsSearchEntry("library_scan", "Biblioteca", "Escaneo, permisos y caché", "Escanear biblioteca, carpetas excluidas y caché ID3", "escanear permisos duplicados excluidas cache id3 biblioteca", "sec_library"))
            add(SettingsSearchEntry("duplicates", "Biblioteca", "Canciones duplicadas", "Inspeccionar grupos y eliminar copias de forma segura", "duplicadas copias repetidas limpiar eliminar espacio", "sec_library") { showDuplicatesDialog = true })
            if (MediaDeleteHelper.canOfferManageMediaSetting()) {
                add(SettingsSearchEntry("manage_media", "Biblioteca", "Gestión multimedia directa", "Permiso directo para eliminar pistas", "eliminar gestion directa android permiso", "sec_library"))
            }
            add(SettingsSearchEntry("config_profiles", "Perfiles", "Perfiles de configuración", "Guardar, cambiar, renombrar o eliminar perfiles personalizados", "perfiles ajustes configuracion guardar cambiar presets tema", "sec_profiles"))
            add(SettingsSearchEntry("backup_drive", "Copia de seguridad", "Google Drive y cuenta", "Vincular Google, copia automática y restaurar", "google drive copia backup restaurar wifi frecuencia cuenta", "sec_backup"))
            add(SettingsSearchEntry("youtube_fallback", "YouTube", "Búsqueda alternativa en YouTube", "Confirmar o buscar automáticamente cuando no hay resultados locales", "youtube online busqueda alternativa", "sec_youtube"))
            add(SettingsSearchEntry("equalizer", "Audio", "Ecualizador y efectos 3D", "Ecualizador de 10 bandas, graves y virtualizador", "ecualizador bandas graves bass boost 3d audio", "sec_audio") { onOpenEqualizer() })
            add(SettingsSearchEntry("visualizer", "Audio", "Visualizador de audio", "Activar y elegir estilo del visualizador", "visualizador espectro barras ondas audio", "sec_audio") { showVisualizerDialog = true })
            add(SettingsSearchEntry("general", "General y Acerca de", "Notificaciones, idioma y versión", "Avisos de nuevas canciones o vídeos y acerca de Aureo Player", "notificaciones nuevas canciones videos permisos idioma español acerca de version", "sec_general"))
        }
    }

    val searchResults = remember(searchQuery, searchIndex) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return@remember emptyList()
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        searchIndex.mapNotNull { entry ->
            val titleL = entry.title.lowercase(Locale.getDefault())
            val sectionL = entry.section.lowercase(Locale.getDefault())
            val subL = entry.subtitle.lowercase(Locale.getDefault())
            val kwL = entry.keywords.lowercase(Locale.getDefault())
            val combined = "$titleL $sectionL $subL $kwL"
            if (!tokens.all { combined.contains(it) }) return@mapNotNull null

            var score = 0
            if (titleL == q) score += 100
            if (titleL.startsWith(q)) score += 70
            if (titleL.contains(q)) score += 45
            if (sectionL.contains(q)) score += 25
            if (subL.contains(q) || kwL.contains(q)) score += 20
            tokens.forEach { tok ->
                if (titleL.contains(tok)) score += 15 else score += 8
            }
            entry to score
        }.sortedByDescending { it.second }.take(8).map { it.first }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomBackground(uri)
    }

    val settingsAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary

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

        // Search Bar with magnifying glass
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
            LiquidGlassCard(
                cornerRadius = 20.dp,
                strong = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .lumaRgbGlowBorder(
                        enabled = true,
                        cornerRadius = 20.dp,
                        borderWidth = 2.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (searchResults.isEmpty()) {
                        Text(
                            text = "No se encontraron ajustes para «${searchQuery.trim()}».",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    } else {
                        searchResults.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { jumpToSetting(entry) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = palette.accentSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.section} · ${entry.subtitle}",
                                        color = palette.textMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. APARIENCIA
        SectionLabel("Apariencia")

        val highlightAppearance = highlightedTargetKey == "sec_appearance"
        val subtleDividerColor = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSubtleBorder.copy(alpha = 0.55f)
        val pillContainerBg = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.54f)
        val pillContainerBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(requesterFor("sec_appearance"))
                .clip(RoundedCornerShape(20.dp))
                .lumaRgbGlowBorder(
                    enabled = highlightAppearance,
                    cornerRadius = 20.dp,
                    borderWidth = 2.dp
                )
                .padding(horizontal = if (highlightAppearance) 8.dp else 0.dp, vertical = if (highlightAppearance) 8.dp else 2.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tema de la aplicación — Segmented Pill (Claro | Oscuro | Auto)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(
                    text = "Tema de la aplicación",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                val themeOptions = remember {
                    listOf(
                        ThemeMode.LIGHT to "Claro",
                        ThemeMode.DARK to "Oscuro",
                        ThemeMode.AUTO to "Auto"
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(pillContainerBg)
                        .border(1.dp, pillContainerBorder, CircleShape)
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    themeOptions.forEach { (mode, label) ->
                        val selected = settings.themeMode == mode
                        val activeBorderBrush = remember(palette.isDark, palette.accentPrimary, palette.accentSecondary) {
                            if (palette.isDark) {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF67D8BC).copy(alpha = 0.90f), Color(0xFFEBD2A0).copy(alpha = 0.85f))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    listOf(palette.accentPrimary, palette.accentSecondary)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        if (palette.isDark) Color(0xFF17313C).copy(alpha = 0.88f)
                                        else palette.accentPrimary.copy(alpha = 0.14f)
                                    } else Color.Transparent
                                )
                                .then(
                                    if (selected) Modifier.border(1.3.dp, activeBorderBrush, CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    haptics.tick()
                                    onSetThemeMode(mode)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Custom Background Selector (Imagen, GIF animado o Vídeo en bucle)
            val highlightBg = highlightedTargetKey == "row_custom_bg"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(requesterFor("row_custom_bg"))
                    .clip(RoundedCornerShape(16.dp))
                    .lumaRgbGlowBorder(
                        enabled = highlightBg,
                        cornerRadius = 16.dp,
                        borderWidth = 2.dp
                    )
                    .padding(if (highlightBg) 6.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Fondo personalizado",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val bgFile = settings.customBackgroundPath?.let { File(it) }?.takeIf { it.exists() }
                    val resolvedBgType = when {
                        bgFile == null -> CustomBackgroundType.NONE
                        settings.customBackgroundType != CustomBackgroundType.NONE -> settings.customBackgroundType
                        bgFile.extension.equals("gif", ignoreCase = true) -> CustomBackgroundType.GIF
                        bgFile.extension.lowercase() in setOf("mp4", "mkv", "webm", "mov", "m4v") -> CustomBackgroundType.VIDEO
                        else -> CustomBackgroundType.IMAGE
                    }
                    val thumbModel = remember(context, bgFile, resolvedBgType) {
                        when {
                            bgFile == null -> null
                            resolvedBgType == CustomBackgroundType.VIDEO -> ImageRequest.Builder(context)
                                .data(bgFile)
                                .videoFrameMillis(500)
                                .crossfade(false)
                                .build()
                            else -> bgFile
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (palette.isDark) Color.White.copy(alpha = 0.06f) else palette.backgroundMid)
                            .border(1.dp, pillContainerBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbModel != null) {
                            AsyncImage(
                                model = thumbModel,
                                contentDescription = "Fondo actual",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (resolvedBgType == CustomBackgroundType.VIDEO || resolvedBgType == CustomBackgroundType.GIF) {
                                Text(
                                    text = if (resolvedBgType == CustomBackgroundType.VIDEO) "VÍDEO" else "GIF",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        } else {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(22.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (resolvedBgType) {
                                CustomBackgroundType.IMAGE -> "Imagen activa"
                                CustomBackgroundType.GIF -> "GIF animado activo"
                                CustomBackgroundType.VIDEO -> "Vídeo en bucle activo"
                                CustomBackgroundType.NONE -> "Fondo predeterminado"
                            },
                            color = palette.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Imagen, GIF o vídeo (máx. 15 MB)",
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(pillContainerBg)
                            .border(1.dp, pillContainerBorder, CircleShape)
                            .clickable {
                                haptics.tick()
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = settingsAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (bgFile != null) "Cambiar" else "Elegir",
                            color = settingsAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    if (bgFile != null) {
                        IconButton(
                            onClick = {
                                haptics.impact()
                                onRemoveCustomBackground()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Eliminar fondo",
                                tint = palette.danger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(subtleDividerColor))

            // Ajustes del fondo (Sliders con degradado turquesa -> oro cálido)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ajustes del fondo",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                SettingsSliderRow(
                    label = "Desenfoque del fondo",
                    valueLabel = "${(settings.backgroundBlur * 100).toInt()}%",
                    value = settings.backgroundBlur,
                    valueRange = 0f..1f,
                    onValueChange = onSetBackgroundBlur
                )
                SettingsSliderRow(
                    label = "Oscurecimiento",
                    valueLabel = "${(settings.backgroundDim * 100).toInt()}%",
                    value = settings.backgroundDim,
                    valueRange = 0.05f..0.85f,
                    onValueChange = onSetBackgroundDim
                )
                SettingsSliderRow(
                    label = "Brillo del fondo",
                    valueLabel = "${(settings.backgroundBrightness * 100).toInt()}%",
                    value = settings.backgroundBrightness,
                    valueRange = 0.45f..1.3f,
                    onValueChange = onSetBackgroundBrightness
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(subtleDividerColor))

            // Calidad Liquid Glass — Single-Row Segmented Pill Bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Calidad Liquid Glass",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = settings.liquidGlassMode.subtitle,
                    color = palette.textMuted,
                    fontSize = 11.5.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(pillContainerBg)
                        .border(1.dp, pillContainerBorder, CircleShape)
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val modes = LiquidGlassMode.entries
                    modes.forEachIndexed { idx, mode ->
                        val selected = settings.liquidGlassMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        if (palette.isDark) Color(0xFF173A3B).copy(alpha = 0.90f)
                                        else palette.accentPrimary.copy(alpha = 0.14f)
                                    } else Color.Transparent
                                )
                                .then(
                                    if (selected) Modifier.border(1.2.dp, settingsAccent.copy(alpha = 0.85f), CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    haptics.tick()
                                    onSetLiquidGlassMode(mode)
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx < modes.lastIndex && !selected && settings.liquidGlassMode != modes[idx + 1]) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(14.dp)
                                    .background(subtleDividerColor)
                            )
                        }
                    }
                }
            }

            SettingsSliderRow(
                label = "Opacidad de tarjetas cristal",
                valueLabel = "${(settings.cardTransparency * 100).toInt()}%",
                value = settings.cardTransparency,
                valueRange = 0.15f..1f,
                onValueChange = onSetCardTransparency
            )

            SettingsSliderRow(
                label = "Desenfoque del cristal",
                valueLabel = if (settings.liquidGlassMode == LiquidGlassMode.FULL || settings.liquidGlassMode == LiquidGlassMode.BALANCED) {
                    "${(settings.glassBlurLevel * 100).toInt()}%"
                } else {
                    "Inactivo"
                },
                value = settings.glassBlurLevel,
                valueRange = 0f..1f,
                onValueChange = onSetGlassBlurLevel
            )

            // Accent colors
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Acento de color", color = palette.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = settings.accentPreset == preset
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(preset.primaryHex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptics.tick()
                                    onSetAccentPreset(preset)
                                }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(pillContainerBg)
                    .border(1.dp, pillContainerBorder, CircleShape)
                    .clickable {
                        haptics.impact()
                        onRestoreDefaultAppearance()
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, tint = settingsAccent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Restaurar apariencia predeterminada",
                    color = palette.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 2. MOVIMIENTO Y EFECTOS
        SectionLabel("Movimiento, 3D y gestos")

        val highlightMotion = highlightedTargetKey == "sec_motion"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            tier = LumaGlassTier.CARD,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_motion"))
                .lumaRgbGlowBorder(
                    enabled = highlightMotion,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                SettingsToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Animaciones globales",
                    subtitle = "Transiciones suaves entre pantallas, barras y controles",
                    checked = settings.animationsEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetAnimationsEnabled(it)
                    }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ViewCarousel, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Estilo de visualización en bibliotecas",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    SegmentedChoiceRow(
                        options = listOf(
                            LibraryViewStyle.COVER_FLOW to "Cover Flow",
                            LibraryViewStyle.VERTICAL_WHEEL to "Rueda 3D",
                            LibraryViewStyle.TRADITIONAL to "Tradicional"
                        ),
                        selected = settings.libraryViewStyle,
                        onSelect = { style ->
                            haptics.tick()
                            onSetLibraryViewStyle(style)
                        }
                    )
                    Text(
                        text = settings.libraryViewStyle.subtitle,
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                }

                if (settings.libraryViewStyle != LibraryViewStyle.TRADITIONAL) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SettingsSliderRow(
                            label = if (settings.libraryViewStyle == LibraryViewStyle.VERTICAL_WHEEL) {
                                "Profundidad 3D Rueda Vertical"
                            } else {
                                "Profundidad 3D Cover Flow"
                            },
                            valueLabel = "${(settings.coverFlowPerspective * 100).toInt()}%",
                            value = settings.coverFlowPerspective,
                            valueRange = 0.25f..1.4f,
                            onValueChange = onSetCoverFlowPerspective
                        )
                        SettingsSliderRow(
                            label = "Tamaño de tarjetas",
                            valueLabel = "${(settings.cardScale * 100).toInt()}%",
                            value = settings.cardScale,
                            valueRange = 0.85f..1.2f,
                            onValueChange = onSetCardScale
                        )
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SettingsSliderRow(
                        label = "Velocidad de transiciones",
                        valueLabel = "${String.format("%.1f", settings.transitionSpeed)}×",
                        value = settings.transitionSpeed,
                        valueRange = 0.55f..1.50f,
                        onValueChange = onSetTransitionSpeed
                    )
                }

                // Independent Vertical 3D Stack Carousel controls
                SettingsToggleRow(
                    icon = Icons.Rounded.Layers,
                    title = "Carrusel vertical 3D",
                    subtitle = "Tarjetas apiladas y superpuestas con perspectiva 3D e inercia natural",
                    checked = settings.verticalStackEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetVerticalStackEnabled(it)
                    }
                )

                if (settings.verticalStackEnabled) {
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        tier = LumaGlassTier.ROW,
                        enableBackdropBlur = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SettingsSliderRow(
                                label = "Intensidad de profundidad y perspectiva",
                                valueLabel = "${(settings.verticalStackPerspective * 100).toInt()}%",
                                value = settings.verticalStackPerspective,
                                valueRange = 0.25f..1.45f,
                                onValueChange = onSetVerticalStackPerspective
                            )
                            SettingsSliderRow(
                                label = "Escala de las tarjetas",
                                valueLabel = "${(settings.verticalStackCardScale * 100).toInt()}%",
                                value = settings.verticalStackCardScale,
                                valueRange = 0.85f..1.20f,
                                onValueChange = onSetVerticalStackCardScale
                            )
                            SettingsSliderRow(
                                label = "Grado de superposición",
                                valueLabel = "${(settings.verticalStackOverlap * 100).toInt()}%",
                                value = settings.verticalStackOverlap,
                                valueRange = 0f..0.75f,
                                onValueChange = onSetVerticalStackOverlap
                            )
                            SettingsSliderRow(
                                label = "Velocidad de animaciones",
                                valueLabel = "${String.format("%.1f", settings.verticalStackSpeed)}×",
                                value = settings.verticalStackSpeed,
                                valueRange = 0.55f..1.50f,
                                onValueChange = onSetVerticalStackSpeed
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Intensidad del movimiento",
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                SegmentedChoiceRow(
                                    options = MotionIntensity.entries.map { it to it.label },
                                    selected = settings.verticalStackMotionIntensity,
                                    onSelect = {
                                        haptics.tick()
                                        onSetVerticalStackMotionIntensity(it)
                                    }
                                )
                            }
                        }
                    }
                }

                SettingsToggleRow(
                    icon = Icons.Rounded.ZoomIn,
                    title = "Zoom dinámico con dos dedos",
                    subtitle = "Pellizca para ajustar densidad y tamaño con transición progresiva",
                    checked = settings.pinchZoomEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetPinchZoomEnabled(it)
                    }
                )

                SettingsToggleRow(
                    icon = Icons.Rounded.ColorLens,
                    title = "Colores dinámicos de carátula",
                    subtitle = "Adapta visualizador, botones y resaltado a los colores del álbum",
                    checked = settings.dynamicColorsEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetDynamicColorsEnabled(it)
                    }
                )

                SettingsToggleRow(
                    icon = Icons.Rounded.BlurOn,
                    title = "Fondo reactivo al ritmo",
                    subtitle = "Pulso sutil de graves y luz ambiental en el reproductor",
                    checked = settings.reactiveBackgroundEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetReactiveBackgroundEnabled(it)
                    }
                )

                // Motion intensity selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Intensidad de efectos de movimiento",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    SegmentedChoiceRow(
                        options = MotionIntensity.entries.map { it to it.label },
                        selected = settings.motionIntensity,
                        onSelect = {
                            haptics.tick()
                            onSetMotionIntensity(it)
                        }
                    )
                }

                // Gesture sensitivity selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Swipe, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sensibilidad de gestos al deslizar",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    SegmentedChoiceRow(
                        options = GestureSensitivity.entries.map { it to it.label },
                        selected = settings.gestureSensitivity,
                        onSelect = {
                            haptics.tick()
                            onSetGestureSensitivity(it)
                        }
                    )
                }

                SettingsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Efectos hápticos generales",
                    subtitle = "Respuesta táctil en botones, pestañas, favoritos y cola",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = {
                        onSetHapticsEnabled(it)
                        if (it) haptics.impact()
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.TouchApp,
                    title = "Háptica en gestos y reordenamiento",
                    subtitle = "Vibración sutil al cambiar pista, abrir letra o arrastrar elementos",
                    checked = settings.gestureHapticsEnabled,
                    onCheckedChange = {
                        onSetGestureHapticsEnabled(it)
                        if (it) haptics.tick()
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.VideoSettings,
                    title = "Gestos táctiles en reproductor de vídeo",
                    subtitle = "Doble toque ±10s, brillo izquierdo, volumen derecho y barrido",
                    checked = settings.videoEffectsEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetVideoEffectsEnabled(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Image,
                    title = "Animación de portadas",
                    subtitle = "Desplazamiento direccional, halo y respiración al reproducir",
                    checked = settings.artworkAnimationEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetArtworkAnimationEnabled(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Wallpaper,
                    title = "Fondo dinámico ambiental",
                    subtitle = "Adapta la iluminación de fondo según la carátula",
                    checked = settings.dynamicBackgroundEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetDynamicBackgroundEnabled(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.LightMode,
                    title = "Reflejos e iluminación cristal",
                    subtitle = "Bordes especulares y sombras ambientales en tarjetas",
                    checked = settings.lightingEffectsEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetLightingEffectsEnabled(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.AccessibilityNew,
                    title = "Modo movimiento reducido",
                    subtitle = "Minimiza desplazamientos y prioriza desvanecimientos rápidos",
                    checked = settings.reducedMotion,
                    onCheckedChange = {
                        haptics.tick()
                        onSetReducedMotion(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.BatterySaver,
                    title = "Modo ahorro de batería",
                    subtitle = "Reduce el desenfoque en vivo, 3D, orbes y visualizador continuo",
                    checked = settings.batterySaverMode,
                    onCheckedChange = {
                        haptics.tick()
                        onSetBatterySaverMode(it)
                    }
                )
            }
        }

        // 3. LETRAS Y REPRODUCCIÓN
        SectionLabel("Reproducción y Letras")

        val highlightPlayback = highlightedTargetKey == "sec_playback"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_playback"))
                .lumaRgbGlowBorder(
                    enabled = highlightPlayback,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsToggleRow(
                    icon = Icons.Rounded.Sync,
                    title = "Desplazamiento automático en letras",
                    subtitle = "Sigue automáticamente el verso actual durante toda la canción",
                    checked = settings.lyricsAutoScrollEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetLyricsAutoScrollEnabled(it)
                    }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Lyrics,
                    title = "Resaltado karaoke por palabra",
                    subtitle = "Anima palabra por palabra cuando el archivo LRC incluye marcas",
                    checked = settings.lyricsKaraokeEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetLyricsKaraokeEnabled(it)
                    }
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SettingsSliderRow(
                        label = "Tamaño de texto en letras",
                        valueLabel = "${(settings.lyricsFontScale * 100).toInt()}%",
                        value = settings.lyricsFontScale,
                        valueRange = 0.8f..1.4f,
                        onValueChange = onSetLyricsFontScale
                    )
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SettingsSliderRow(
                        label = "Crossfade entre pistas",
                        valueLabel = if (settings.crossfadeSeconds == 0) "Desactivado" else "${settings.crossfadeSeconds} s",
                        value = settings.crossfadeSeconds.toFloat(),
                        valueRange = 0f..12f,
                        onValueChange = { onSetCrossfadeSeconds(it.toInt()) }
                    )
                }
                SettingsToggleRow(
                    icon = Icons.Rounded.PlayCircle,
                    title = "Reproducción sin pausas (Gapless)",
                    checked = settings.gaplessPlayback,
                    onCheckedChange = onSetGaplessPlayback
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Refresh,
                    title = "Reanudar última sesión al abrir",
                    checked = settings.resumePlaybackOnStart,
                    onCheckedChange = onSetResumePlayback
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Headphones,
                    title = "Reproducción en segundo plano",
                    checked = settings.backgroundPlayback,
                    onCheckedChange = onSetBackgroundPlayback
                )
                val highlightVideoAudio = highlightedTargetKey == "row_continue_video_audio"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(requesterFor("row_continue_video_audio"))
                        .lumaRgbGlowBorder(
                            enabled = highlightVideoAudio,
                            cornerRadius = 14.dp,
                            borderWidth = 2.dp
                        )
                ) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Movie,
                        title = "Seguir solo audio al salir del vídeo",
                        subtitle = "Al volver atrás desde un vídeo, continúa escuchándose en segundo plano",
                        checked = settings.continueVideoAudioInBackground,
                        onCheckedChange = {
                            haptics.tick()
                            onSetContinueVideoAudioInBackground(it)
                        }
                    )
                }
                SettingsNavRow(
                    icon = Icons.Rounded.Timer,
                    title = "Temporizador de apagado",
                    valueText = if (sleepTimer.active) "${(sleepTimer.remainingSeconds / 60) + 1} min" else "Desactivado",
                    onClick = { showTimerDialog = true }
                )
                SettingsNavRow(
                    icon = Icons.Rounded.QueueMusic,
                    title = "Comportamiento de la cola",
                    valueText = if (settings.queueBehavior == QueueBehavior.REPLACE_WITH_LIST) "Lista" else "Individual",
                    onClick = { showQueueBehaviorDialog = true }
                )
            }
        }

        // 4. BIBLIOTECA
        SectionLabel("Biblioteca")

        val highlightLibrary = highlightedTargetKey == "sec_library"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_library"))
                .lumaRgbGlowBorder(
                    enabled = highlightLibrary,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsToggleRow(
                    icon = Icons.Rounded.Refresh,
                    title = "Escaneo automático al iniciar",
                    checked = settings.autoScanOnStart,
                    onCheckedChange = onSetAutoScan
                )
                SettingsNavRow(
                    icon = Icons.Rounded.LockOpen,
                    title = "Permisos multimedia",
                    valueText = when {
                        permissionState.hasAllAccess -> "Concedidos"
                        permissionState.hasAnyAccess -> "Acceso parcial"
                        else -> "Denegados"
                    },
                    onClick = {
                        if (permissionState.hasAllAccess || permissionState.permanentlyDenied) {
                            onOpenAppSettings()
                        } else {
                            onRequestPermission()
                        }
                    }
                )
                SettingsNavRow(
                    icon = Icons.Rounded.FindInPage,
                    title = "Escanear biblioteca ahora",
                    valueText = "${scanSummary.totalAudio} pistas · ${scanSummary.totalVideos} vídeos",
                    onClick = onScanNow
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    title = "Archivos duplicados",
                    valueText = "${duplicates.size} grupos",
                    onClick = { showDuplicatesDialog = true }
                )
                SettingsNavRow(
                    icon = Icons.Rounded.FolderOff,
                    title = "Carpetas excluidas",
                    valueText = "${excludedPaths.size}",
                    onClick = { showExcludedDialog = true }
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Image,
                    title = "Limpiar caché de portadas ID3",
                    valueText = "Recargar",
                    onClick = onClearArtworkCache
                )
                if (MediaDeleteHelper.canOfferManageMediaSetting()) {
                    SettingsNavRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Gestión multimedia directa",
                        valueText = if (canManageMediaDirectly) "Concedida" else "Opcional",
                        onClick = onOpenManageMediaSettings
                    )
                }
            }
        }

        // 4A. PERFILES DE CONFIGURACIÓN
        SectionLabel("Perfiles de configuración")

        val highlightProfiles = highlightedTargetKey == "sec_profiles"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            tier = LumaGlassTier.CARD,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_profiles"))
                .lumaRgbGlowBorder(
                    enabled = highlightProfiles,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmarks,
                            contentDescription = null,
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Perfiles guardados",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (configProfiles.isEmpty()) {
                                    "Guarda combinaciones de tema, efectos y ecualizador"
                                } else {
                                    "${configProfiles.size} perfil(es) disponibles"
                                },
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Button(
                        onClick = {
                            haptics.tick()
                            showCreateProfileDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guardar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (configProfiles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        configProfiles.forEach { profile ->
                            val isActive = profile.id == activeProfileId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isActive) palette.accentSecondary.copy(alpha = 0.16f)
                                        else palette.glassSurface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) palette.accentSecondary.copy(alpha = 0.55f) else palette.glassSubtleBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptics.impact()
                                        onApplyProfile(profile)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = profile.name,
                                            color = palette.textPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isActive) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Perfil activo",
                                                tint = palette.accentSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isActive) "Activo · ${formatBackupDate(profile.updatedAtMs)}"
                                        else "Toca para aplicar · ${formatBackupDate(profile.updatedAtMs)}",
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.tick()
                                        onUpdateProfile(profile.id)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Save,
                                        contentDescription = "Actualizar con ajustes actuales",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.tick()
                                        renameProfileTarget = profile
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Renombrar perfil",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.tick()
                                        deleteProfileTarget = profile
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar perfil",
                                        tint = Color(0xFFFF6B6B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4B. COPIA DE SEGURIDAD Y CUENTA (GOOGLE DRIVE)
        SectionLabel("Copia de seguridad y cuenta")

        val highlightBackup = highlightedTargetKey == "sec_backup"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            tier = LumaGlassTier.CARD,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_backup"))
                .lumaRgbGlowBorder(
                    enabled = highlightBackup,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Linked Google Account header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(palette.accentPrimary.copy(alpha = 0.18f))
                            .border(1.dp, palette.glassHighlightBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!backupState.account.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = backupState.account.photoUrl,
                                contentDescription = "Avatar de Google",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = palette.accentSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (backupState.account.isLinked) {
                                backupState.account.displayName.ifBlank { backupState.account.email }
                            } else {
                                "Sin cuenta vinculada"
                            },
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (backupState.account.isLinked) {
                                backupState.account.email
                            } else {
                                "Vincula Google para guardar canciones, playlists y ajustes en Google Drive"
                            },
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Drive authorization status pill + Account button
                if (!backupState.account.isLinked) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentPrimary)
                            .clickable {
                                haptics.impact()
                                onGoogleSignIn()
                            }
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Iniciar sesión con Google",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (backupState.driveAuthorized) {
                                    Color(0xFF34D399).copy(alpha = 0.14f)
                                } else {
                                    palette.glassSurfaceStrong
                                }
                            )
                            .border(
                                1.dp,
                                if (backupState.driveAuthorized) {
                                    Color(0xFF34D399).copy(alpha = 0.42f)
                                } else {
                                    palette.glassSubtleBorder
                                },
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (backupState.driveAuthorized) {
                                Icons.Rounded.CloudDone
                            } else {
                                Icons.Rounded.CloudOff
                            },
                            contentDescription = null,
                            tint = if (backupState.driveAuthorized) Color(0xFF34D399) else palette.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (backupState.driveAuthorized) {
                                    "Google Drive conectado"
                                } else {
                                    "Permiso de Google Drive pendiente"
                                },
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (backupState.driveAuthorized) {
                                    "Acceso limitado a la carpeta «Aureo Player Backups»"
                                } else {
                                    "Autoriza acceso solo a la carpeta de copias de Aureo Player"
                                },
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }
                        if (!backupState.driveAuthorized) {
                            TextButton(onClick = {
                                haptics.impact()
                                onAuthorizeDrive()
                            }) {
                                Text("Autorizar", color = palette.accentSecondary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Backup summary metrics
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.glassSurface)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BackupInfoRow(
                            label = "Última copia",
                            value = if (backupState.lastBackupAt > 0L) {
                                formatBackupDate(backupState.lastBackupAt)
                            } else {
                                "Sin copias completadas"
                            }
                        )
                        BackupInfoRow(
                            label = "Canciones respaldadas",
                            value = "${maxOf(backupState.lastBackupSongs, backupState.syncedTracksCount)}"
                        )
                        BackupInfoRow(
                            label = "Tamaño total de copia",
                            value = if (backupState.lastBackupBytes > 0L) {
                                formatBackupBytes(backupState.lastBackupBytes)
                            } else {
                                "0 MB"
                            }
                        )
                        if (backupState.pendingOrFailedCount > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.danger.copy(alpha = 0.14f))
                                    .clickable { showFailedTracksDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = palette.danger,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${backupState.pendingOrFailedCount} archivo(s) pendientes o con error",
                                        color = palette.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text("Ver", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Active upload / restore / paused progress
                    if (backupState.isBusy || backupState.isPaused) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accentPrimary.copy(alpha = 0.12f))
                                .border(1.dp, palette.accentSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = backupState.currentPhaseLabel.ifBlank { "Procesando copia de seguridad…" },
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (backupState.currentItemName.isNotBlank()) {
                                Text(
                                    text = backupState.currentItemName,
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            LinearProgressIndicator(
                                progress = { backupState.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = palette.accentSecondary,
                                trackColor = palette.glassSubtleBorder
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${backupState.processedItems}/${backupState.totalItems} archivos",
                                    color = palette.textMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${formatBackupBytes(backupState.transferredBytes)} / ${formatBackupBytes(backupState.totalBytes)}",
                                    color = palette.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (backupState.operationType == SyncOperationType.BACKING_UP) {
                                    TextButton(
                                        onClick = {
                                            haptics.tick()
                                            onPauseBackup()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Pausar")
                                    }
                                } else if (backupState.operationType == SyncOperationType.PAUSED_BACKUP) {
                                    TextButton(
                                        onClick = {
                                            haptics.impact()
                                            onStartBackupNow()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reanudar")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        haptics.tick()
                                        onCancelBackupOrRestore()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = null, tint = palette.danger, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Cancelar", color = palette.danger)
                                }
                            }
                        }
                    }

                    // Primary Backup & Restore Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (!backupState.isBusy) palette.accentPrimary else palette.glassSubtleBorder
                                )
                                .clickable(enabled = !backupState.isBusy) {
                                    haptics.impact()
                                    onStartBackupNow()
                                }
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                Text(
                                    text = if (backupState.isPaused) "Reanudar copia" else "Hacer copia",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.glassSurfaceStrong)
                                .clickable(enabled = !backupState.isBusy) {
                                    haptics.tick()
                                    showRestorePickerDialog = true
                                    onLoadBackupsList()
                                }
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(17.dp))
                                Text(
                                    text = "Restaurar",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Auto-backup settings
                    SettingsToggleRow(
                        icon = Icons.Rounded.Sync,
                        title = "Copia automática",
                        subtitle = "Respalda canciones nuevas, playlists y ajustes en segundo plano",
                        checked = backupState.autoBackupEnabled,
                        horizontalPadding = 0.dp,
                        onCheckedChange = {
                            haptics.tick()
                            onSetAutoBackupEnabled(it)
                        }
                    )
                    if (backupState.autoBackupEnabled) {
                        SettingsToggleRow(
                            icon = Icons.Rounded.Wifi,
                            title = "Solo mediante Wi-Fi",
                            subtitle = "Evita consumo de datos móviles al subir archivos",
                            checked = backupState.autoBackupWifiOnly,
                            horizontalPadding = 0.dp,
                            onCheckedChange = {
                                haptics.tick()
                                onSetAutoBackupWifiOnly(it)
                            }
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Frecuencia automática", color = palette.textSecondary, fontSize = 12.sp)
                            SegmentedChoiceRow(
                                options = listOf(
                                    BackupFrequency.DAILY to "Diaria",
                                    BackupFrequency.EVERY_3_DAYS to "Cada 3 días",
                                    BackupFrequency.WEEKLY to "Semanal"
                                ),
                                selected = backupState.autoBackupFrequency,
                                onSelect = { freq ->
                                    haptics.tick()
                                    onSetAutoBackupFrequency(freq)
                                }
                            )
                        }
                    }

                    // Unlink Account
                    TextButton(
                        onClick = { showUnlinkConfirmDialog = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Desvincular cuenta de Google", color = palette.danger, fontSize = 12.sp)
                    }
                }

                if (!backupState.lastError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.danger.copy(alpha = 0.14f))
                            .border(1.dp, palette.danger.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = backupState.lastError,
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                } else if (!backupState.lastStatusMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.14f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = backupState.lastStatusMessage,
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 4C. BÚSQUEDA ONLINE Y YOUTUBE
        SectionLabel("Búsqueda online y YouTube")

        val highlightYoutube = highlightedTargetKey == "sec_youtube"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_youtube"))
                .lumaRgbGlowBorder(
                    enabled = highlightYoutube,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    YouTubeLogoBadge(width = 30.dp, height = 21.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Búsqueda alternativa en YouTube",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Qué hacer cuando una búsqueda en tu biblioteca local no encuentra coincidencias",
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                SegmentedChoiceRow(
                    options = listOf(
                        YouTubeFallbackSearchMode.CONFIRM_BEFORE_SEARCH to "Confirmar antes",
                        YouTubeFallbackSearchMode.AUTOMATIC to "Automática"
                    ),
                    selected = settings.youtubeFallbackSearchMode,
                    onSelect = { mode ->
                        haptics.tick()
                        onSetYouTubeFallbackMode(mode)
                    }
                )

                Text(
                    text = settings.youtubeFallbackSearchMode.subtitle,
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // 5. AUDIO
        SectionLabel("Audio")

        val highlightAudio = highlightedTargetKey == "sec_audio"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_audio"))
                .lumaRgbGlowBorder(
                    enabled = highlightAudio,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsNavRow(
                    icon = Icons.Rounded.Equalizer,
                    title = "Ecualizador y efectos 3D",
                    valueText = "10 bandas",
                    onClick = onOpenEqualizer
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.BlurOn,
                    title = "Visualizador de audio",
                    subtitle = "Desactívalo para ahorrar batería",
                    checked = settings.visualizerEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetVisualizerEnabled(it)
                    }
                )
                SettingsNavRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = "Estilo de visualizador",
                    valueText = settings.visualizerMode.label,
                    onClick = { showVisualizerDialog = true }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Headphones,
                    title = "ReplayGain (normalización)",
                    subtitle = "Ajusta el volumen según la etiqueta real del archivo sin modificarlo",
                    checked = settings.replayGainEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetReplayGainEnabled(it)
                    }
                )
                if (settings.replayGainEnabled) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SettingsSliderRow(
                            label = "Preamplificación ReplayGain",
                            valueLabel = String.format(java.util.Locale.US, "%+.1f dB", settings.replayGainPreampDb),
                            value = settings.replayGainPreampDb,
                            valueRange = -6f..6f,
                            onValueChange = { onSetReplayGainPreampDb(it) }
                        )
                    }
                }
                SettingsToggleRow(
                    icon = Icons.Rounded.Bookmark,
                    title = "Modo audiolibro y grabaciones",
                    subtitle = "Saltos ±15/30 s, marcadores y reanudación automática de posición",
                    checked = settings.audiobookModeEnabled,
                    onCheckedChange = {
                        haptics.tick()
                        onSetAudiobookModeEnabled(it)
                    }
                )
                if (settings.audiobookModeEnabled) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SettingsSliderRow(
                            label = "Velocidad de audiolibro",
                            valueLabel = String.format(java.util.Locale.US, "%.2f×", settings.audiobookSpeed),
                            value = settings.audiobookSpeed,
                            valueRange = 0.5f..2.5f,
                            onValueChange = { onSetAudiobookSpeed(it) }
                        )
                    }
                }
                SettingsNavRow(
                    icon = Icons.Rounded.Shuffle,
                    title = "Modo aleatorio y exclusiones",
                    valueText = settings.shuffleMode.label,
                    onClick = onOpenShuffleBlacklist
                )
            }
        }

        // Organización y pantalla de inicio
        SectionLabel("Organización y pantalla de inicio")
        LiquidGlassCard(cornerRadius = 22.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsNavRow(
                    icon = Icons.Rounded.Label,
                    title = "Etiquetas personalizadas",
                    valueText = "Gestionar",
                    onClick = onOpenTags
                )
                SettingsNavRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Listas inteligentes",
                    valueText = "Reglas",
                    onClick = onOpenSmartPlaylists
                )
                SettingsNavRow(
                    icon = Icons.Rounded.BarChart,
                    title = "Estadísticas personales",
                    valueText = "Ver",
                    onClick = onOpenStats
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Tune,
                    title = "Distribución de Inicio",
                    valueText = "Ordenar",
                    onClick = onOpenHomeLayoutCustomizer
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Tune,
                    title = "Acciones rápidas de Inicio",
                    valueText = "${settings.enabledQuickActions.size} activas",
                    onClick = onOpenQuickActionsCustomizer
                )
            }
        }

        // 5. GENERAL Y ACERCA DE
        SectionLabel("General y Acerca de")

        val highlightGeneral = highlightedTargetKey == "sec_general"
        LiquidGlassCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .bringIntoViewRequester(requesterFor("sec_general"))
                .lumaRgbGlowBorder(
                    enabled = highlightGeneral,
                    cornerRadius = 22.dp,
                    borderWidth = 2.4.dp
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsToggleRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notificaciones de Aureo Player",
                    subtitle = "Controles multimedia y avisos cuando se añaden nuevas canciones o vídeos",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = onSetNotifications
                )
                if (!notificationsPermissionGranted) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.14f))
                            .border(1.dp, palette.accentSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.impact()
                                onRequestNotificationPermission()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Permiso de notificaciones de Android pendiente",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Toca aquí para permitir que Aureo Player envíe notificaciones",
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                SettingsNavRow(
                    icon = Icons.Rounded.Language,
                    title = "Idioma de la interfaz",
                    valueText = "Español",
                    onClick = {}
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    title = "Acerca de Aureo Player",
                    valueText = "v1.0.0",
                    onClick = { showAboutDialog = true }
                )
            }
        }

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

    if (showVisualizerDialog) {
        AlertDialog(
            onDismissRequest = { showVisualizerDialog = false },
            title = { Text("Modo de visualizador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VisualizerMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSetVisualizerMode(mode)
                                    showVisualizerDialog = false
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, fontWeight = FontWeight.Medium)
                            if (settings.visualizerMode == mode) Text("Activo")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVisualizerDialog = false }) { Text("Cerrar") }
            }
        )
    }

    if (showQueueBehaviorDialog) {
        AlertDialog(
            onDismissRequest = { showQueueBehaviorDialog = false },
            title = { Text("Comportamiento de la cola") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QueueBehavior.entries.forEach { behavior ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSetQueueBehavior(behavior)
                                    showQueueBehaviorDialog = false
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(behavior.label, fontSize = 14.sp)
                            if (settings.queueBehavior == behavior) Text("✓")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQueueBehaviorDialog = false }) { Text("Cerrar") }
            }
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
        AlertDialog(
            onDismissRequest = { deleteProfileTarget = null },
            title = { Text("Eliminar perfil") },
            text = { Text("¿Deseas eliminar el perfil «${profile.name}»? Tus ajustes actuales no cambiarán.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(profile.id)
                        deleteProfileTarget = null
                    }
                ) {
                    Text("Eliminar", color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteProfileTarget = null }) { Text("Cancelar") }
            }
        )
    }

    if (showExcludedDialog) {
        AlertDialog(
            onDismissRequest = { showExcludedDialog = false },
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
                                IconButton(onClick = { onRemoveExcludedPath(path) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Restaurar carpeta")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExcludedDialog = false }) { Text("Cerrar") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Aureo Player") },
            text = {
                Text(
                    "Reproductor multimedia personal local-first diseñado con estética Liquid Glass.\n\n" +
                        "Versión 1.0.0 · Ecosistema XanderAI.\n" +
                        "Sin publicidad, sin suscripciones y sin servidores externos: tu música y tus vídeos siempre permanecen en tu dispositivo."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Aceptar") }
            }
        )
    }

    if (showRestorePickerDialog) {
        AlertDialog(
            onDismissRequest = { showRestorePickerDialog = false },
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
                                        .clickable {
                                            showRestorePickerDialog = false
                                            selectedBackupForConfirm = summary
                                        }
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
                TextButton(onClick = { onLoadBackupsList() }) { Text("Actualizar") }
            },
            dismissButton = {
                TextButton(onClick = { showRestorePickerDialog = false }) { Text("Cerrar") }
            }
        )
    }

    selectedBackupForConfirm?.let { targetSummary ->
        AlertDialog(
            onDismissRequest = { selectedBackupForConfirm = null },
            title = { Text("Restaurar copia de seguridad") },
            text = {
                Text(
                    "Se restaurará la copia del ${formatBackupDate(targetSummary.createdAt)} " +
                        "(${targetSummary.totalSongs} canciones, ${formatBackupBytes(targetSummary.totalBytes)}).\n\n" +
                        "Los archivos que ya existan de forma idéntica en este dispositivo se conservarán sin duplicar, y se recuperarán playlists, favoritos, historial y configuración."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val chosen = targetSummary
                    selectedBackupForConfirm = null
                    onRestoreBackup(chosen)
                }) {
                    Text("Restaurar ahora", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBackupForConfirm = null }) { Text("Cancelar") }
            }
        )
    }

    if (showUnlinkConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showUnlinkConfirmDialog = false },
            title = { Text("Desvincular cuenta de Google") },
            text = {
                Text("Se cerrará la sesión de Google y se pausará la sincronización automática. Toda tu música, playlists, favoritos y ajustes locales permanecerán en tu dispositivo.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showUnlinkConfirmDialog = false
                    onUnlinkGoogleAccount()
                }) {
                    Text("Desvincular", color = palette.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlinkConfirmDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showFailedTracksDialog) {
        AlertDialog(
            onDismissRequest = { showFailedTracksDialog = false },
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
                TextButton(onClick = { showFailedTracksDialog = false }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun BackupInfoRow(label: String, value: String) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textSecondary, fontSize = 12.sp)
        Text(value, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatBackupDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Sin fecha"
    return SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(Date(timestampMs))
}

private fun formatBackupBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.getDefault(), "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
        else -> String.format(Locale.getDefault(), "%.0f KB", kb.coerceAtLeast(1.0))
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = LocalLumaPalette.current
    Text(
        text = text,
        color = palette.textPrimary,
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun SettingsSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((clamped - valueRange.start) / span).coerceIn(0f, 1f)
    val valueTint = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    val gradStart = if (palette.isDark) Color(0xFF4BB8B8) else palette.accentPrimary
    val gradEnd = if (palette.isDark) Color(0xFFEBD2A0) else palette.accentSecondary
    val trackBg = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = palette.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(valueLabel, color = valueTint, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val trackH = 4.dp.toPx()
                val cy = size.height / 2f
                val trackTop = cy - trackH / 2f
                val radius = CornerRadius(trackH / 2f, trackH / 2f)
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackH),
                    cornerRadius = radius
                )
                val fillW = (size.width * fraction).coerceAtLeast(0f)
                if (fillW > 1f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(gradStart, gradEnd),
                            startX = 0f,
                            endX = size.width
                        ),
                        topLeft = Offset(0f, trackTop),
                        size = Size(fillW, trackH),
                        cornerRadius = radius
                    )
                }
                val thumbW = 6.dp.toPx()
                val thumbH = 16.dp.toPx()
                val thumbX = (size.width * fraction - thumbW / 2f).coerceIn(0f, (size.width - thumbW).coerceAtLeast(0f))
                drawRoundRect(
                    color = if (palette.isDark) Color(0xFFF3E2B8) else Color.White,
                    topLeft = Offset(thumbX, cy - thumbH / 2f),
                    size = Size(thumbW, thumbH),
                    cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
                )
            }
            Slider(
                value = clamped,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun <T> SegmentedChoiceRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalLumaPalette.current
    val activeAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (palette.isDark) Color.White.copy(alpha = 0.06f) else palette.glassSubtleBorder.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                shape = CircleShape
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            if (palette.isDark) Color(0xFF173A3B).copy(alpha = 0.90f)
                            else palette.accentPrimary
                        } else Color.Transparent
                    )
                    .then(
                        if (isSelected && palette.isDark) {
                            Modifier.border(1.1.dp, activeAccent.copy(alpha = 0.85f), CircleShape)
                        } else Modifier
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = when {
                        isSelected && palette.isDark -> palette.textPrimary
                        isSelected -> Color.White
                        else -> palette.textSecondary
                    },
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    val palette = LocalLumaPalette.current
    val toggleAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = horizontalPadding, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = toggleAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 14.sp)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (palette.isDark) Color(0xFF0A2424) else Color.White,
                checkedTrackColor = toggleAccent,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = if (palette.isDark) Color.White.copy(alpha = 0.72f) else palette.textMuted,
                uncheckedTrackColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    valueText: String,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val navAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = navAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, color = palette.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(valueText, color = palette.textMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileNameDialog(
    title: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("Ej. Noche, Coche, Máxima calidad") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onConfirm(trimmed)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DuplicatesManagerDialog(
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
                // Fixed Top Header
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
                            text = if (duplicates.isEmpty()) {
                                "Sin grupos detectados"
                            } else {
                                "${duplicates.size} grupo(s) · mínimo 1 copia protegida por grupo"
                            },
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selectedIds.isNotEmpty()) {
                        TextButton(onClick = { selectedIds = emptySet() }) {
                            Text("Limpiar", color = palette.accentSecondary, fontSize = 12.sp)
                        }
                    }
                }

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
                    // Independently scrolling list of duplicate groups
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
                            val first = group.tracks.first()
                            val isGroupBlocked = group.signature in deletionPlan.blockedGroupSignatures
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
                                        val isChecked = track.id in selectedIds
                                        val isHighestBitrate = distinctBitrates && track.bitrateKbps > 0 && track.bitrateKbps == bestBitrate
                                        val isNewest = distinctDates && track.dateModifiedSec > 0L && track.dateModifiedSec == newestMod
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
                                                    selectedIds = if (isChecked) {
                                                        selectedIds - track.id
                                                    } else {
                                                        selectedIds + track.id
                                                    }
                                                }
                                                .padding(start = 2.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    haptics.tick()
                                                    selectedIds = if (checked) {
                                                        selectedIds + track.id
                                                    } else {
                                                        selectedIds - track.id
                                                    }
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
                                }
                            }
                        }
                    }

                    // Fixed, Always-Visible Bottom Action Bar (responsive for narrow/large-font screens)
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
                            selectedTracks.isEmpty() -> "Ningún archivo seleccionado"
                            blockedCount > 0 -> "Selección bloqueada por seguridad"
                            mismatchCount > 0 -> "Biblioteca cambió · revisa selección"
                            else -> "${deletionPlan.tracksToDelete.size} se eliminarán · ${deletionPlan.tracksToKeep.size} se conservarán"
                        }
                        val summarySubtitle = when {
                            selectedTracks.isEmpty() -> "Marca solo las copias que quieras borrar"
                            blockedCount > 0 -> "Deja al menos 1 copia sin marcar en $blockedCount grupo(s)"
                            mismatchCount > 0 -> "$mismatchCount archivo(s) no coinciden con la biblioteca actual"
                            else -> "Liberará aprox. ${formatBackupBytes(totalSelectedBytes)}"
                        }
                        val deleteLabel = if (!deletionPlan.canExecute) {
                            "Eliminar"
                        } else {
                            "Eliminar (${deletionPlan.tracksToDelete.size})"
                        }
                        val summaryColor = if (blockedCount > 0 || mismatchCount > 0) {
                            Color(0xFFFFB27D)
                        } else {
                            palette.textPrimary
                        }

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
                                        if (deletionPlan.canExecute) {
                                            showConfirmAlert = true
                                        }
                                    },
                                    enabled = deletionPlan.canExecute,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFD94A4A),
                                        contentColor = Color.White,
                                        disabledContainerColor = palette.glassSurface,
                                        disabledContentColor = palette.textMuted
                                    )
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
                                        if (deletionPlan.canExecute) {
                                            showConfirmAlert = true
                                        }
                                    },
                                    enabled = deletionPlan.canExecute,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFD94A4A),
                                        contentColor = Color.White,
                                        disabledContainerColor = palette.glassSurface,
                                        disabledContentColor = palette.textMuted
                                    )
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
            }
        }
    }

    if (showConfirmAlert && deletionPlan.canExecute) {
        val deletePreview = remember(deletionPlan.tracksToDelete) {
            deletionPlan.tracksToDelete.take(4).joinToString("\n") { t ->
                val loc = t.filePath.ifBlank { t.contentUri.lastPathSegment.orEmpty() }
                "• ${t.title.ifBlank { "Sin título" }} (${loc.substringAfterLast('/')})"
            }
        }
        val keepPreview = remember(deletionPlan.tracksToKeep) {
            deletionPlan.tracksToKeep.take(4).joinToString("\n") { t ->
                val loc = t.filePath.ifBlank { t.contentUri.lastPathSegment.orEmpty() }
                "• ${t.title.ifBlank { "Sin título" }} (${loc.substringAfterLast('/')})"
            }
        }
        AlertDialog(
            onDismissRequest = { showConfirmAlert = false },
            title = { Text("Confirmar eliminación segura") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Se eliminarán definitivamente ${deletionPlan.tracksToDelete.size} archivo(s) (${formatBackupBytes(totalSelectedBytes)}) y se limpiarán sus referencias en playlists, favoritos e historial."
                    )
                    Text(
                        text = "Se eliminará:\n$deletePreview" +
                            if (deletionPlan.tracksToDelete.size > 4) "\n… y ${deletionPlan.tracksToDelete.size - 4} más" else "",
                        color = Color(0xFFFF7A7A),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Se conservará:\n$keepPreview" +
                            if (deletionPlan.tracksToKeep.size > 4) "\n… y ${deletionPlan.tracksToKeep.size - 4} más" else "",
                        color = Color(0xFF4ADE80),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmAlert = false
                        onConfirmDelete(deletionPlan.tracksToDelete)
                    }
                ) {
                    Text("Eliminar definitivamente", color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmAlert = false }) { Text("Cancelar") }
            }
        )
    }
}

