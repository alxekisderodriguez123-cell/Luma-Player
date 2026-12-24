package com.xanderai.lumaplayer.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class MediaKind {
    AUDIO,
    VIDEO
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class MotionIntensity(val label: String, val speedMultiplier: Float) {
    FULL("Completa", 1.0f),
    BALANCED("Equilibrada", 0.7f),
    MINIMAL("Mínima", 0.35f)
}

enum class GestureSensitivity(val label: String, val thresholdPx: Float) {
    LOW("Baja", 145f),
    MEDIUM("Media", 95f),
    HIGH("Alta", 60f)
}

enum class ThemeMode(val label: String) {
    AUTO("Automático"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

enum class QueueBehavior(val label: String) {
    REPLACE_WITH_LIST("Reemplazar cola con la lista"),
    PLAY_NEXT_SINGLE("Insertar solo la pista elegida")
}

enum class DurationFilter(val label: String, val minMs: Long, val maxMs: Long) {
    ALL("Todas", 0L, Long.MAX_VALUE),
    SHORT("Cortas (< 2 min)", 0L, 120_000L),
    MEDIUM("Normales (2 - 5 min)", 120_000L, 300_000L),
    LONG("Largas (> 5 min)", 300_000L, Long.MAX_VALUE)
}

enum class AccentPreset(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    SKY_BLUE("sky_blue", "Azul Luma", 0xFF3FA9FF, 0xFF7CE8FF),
    INDIGO("indigo", "Índigo", 0xFF5D7CFF, 0xFF9FB4FF),
    VIOLET("violet", "Violeta", 0xFF9E6BFF, 0xFFC7A6FF),
    ROSE("rose", "Rosa", 0xFFFF5E9E, 0xFFFFA8CB),
    AMBER("amber", "Ámbar", 0xFFFFA43D, 0xFFFFD089),
    EMERALD("emerald", "Esmeralda", 0xFF34D399, 0xFF86EFAC),
    SILVER("silver", "Platino", 0xFFB8C7E0, 0xFFE6EEF9)
}

enum class CustomBackgroundType(val label: String) {
    NONE("Predeterminado"),
    IMAGE("Imagen"),
    GIF("GIF animado"),
    VIDEO("Vídeo en bucle")
}

enum class VideoResizeOption(val label: String) {
    FIT("Ajustar"),
    FILL("Rellenar"),
    ZOOM("Adaptar")
}

enum class LibraryViewStyle(val label: String, val subtitle: String) {
    COVER_FLOW("Cover Flow 3D", "Carrusel horizontal destacado con perspectiva 3D"),
    VERTICAL_WHEEL("Rueda Vertical 3D", "Tarjetas verticales con profundidad y enfoque central"),
    TRADITIONAL("Tradicional", "Listas y cuadrículas clásicas sin efectos 3D")
}

enum class LiquidGlassMode(
    val label: String,
    val subtitle: String,
    val blurMultiplier: Float
) {
    FULL(
        label = "Completo",
        subtitle = "Desenfoque real, refracción sutil y reflejos ópticos",
        blurMultiplier = 1.0f
    ),
    BALANCED(
        label = "Equilibrado",
        subtitle = "Blur moderado y menor coste de renderizado",
        blurMultiplier = 0.62f
    ),
    LIGHT(
        label = "Ligero",
        subtitle = "Transparencia y brillos suaves sin blur en vivo",
        blurMultiplier = 0f
    ),
    OFF(
        label = "Desactivado",
        subtitle = "Superficie sencilla sin desenfoque ni efectos costosos",
        blurMultiplier = 0f
    )
}

enum class NowPlayingStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    CLASSIC_AUREO(
        id = "classic_aureo",
        title = "Clásico Áureo",
        subtitle = "Carátula protagonista con halo y barra clásica",
        badge = "Predeterminado"
    ),
    VINYL_NEEDLE(
        id = "vinyl_needle",
        title = "Vinilo & Aguja",
        subtitle = "Disco giratorio con surcos, cristal y aguja",
        badge = "Vinilo"
    ),
    IMMERSIVE_FULL_COVER(
        id = "immersive_full_cover",
        title = "Inmersivo Full-Cover",
        subtitle = "Portada expandida superior fundida con degradado",
        badge = "Inmersivo"
    ),
    WAVE_SPECTRUM_AUREO(
        id = "wave_spectrum_aureo",
        title = "Onda & Espectro Áureo",
        subtitle = "Onda dorada interactiva con tiempos integrados",
        badge = "Onda"
    ),
    FLOATING_GLASS_CARD(
        id = "floating_glass_card",
        title = "Tarjeta Flotante Cristal",
        subtitle = "Panel Liquid Glass elevado sobre el fondo activo",
        badge = "Cristal"
    ),
    CIRCULAR_AUREO_RING(
        id = "circular_aureo_ring",
        title = "Anillo Áureo Circular",
        subtitle = "Carátula circular con arco de progreso táctil",
        badge = "Anillo"
    );

    companion object {
        val DEFAULT: NowPlayingStyle = CLASSIC_AUREO

        fun fromId(raw: String?): NowPlayingStyle {
            if (raw.isNullOrBlank()) return DEFAULT
            return entries.find { it.id == raw || it.name == raw } ?: DEFAULT
        }
    }
}

enum class SortOrder(val label: String) {
    TITLE("Título"),
    ARTIST("Artista"),
    ALBUM("Álbum"),
    GENRE("Género"),
    YEAR("Año"),
    DURATION("Duración"),
    DATE_ADDED("Fecha"),
    PLAY_COUNT("Más reproducidas"),
    LEAST_PLAYED("Menos escuchadas"),
    LAST_PLAYED("Última reproducción"),
    CUSTOM("Personalizado")
}

fun <T> applyCustomOrder(
    items: List<T>,
    orderedKeys: List<String>?,
    keySelector: (T) -> String
): List<T> {
    if (orderedKeys.isNullOrEmpty() || items.size <= 1) return items
    val rank = HashMap<String, Int>(orderedKeys.size * 2)
    orderedKeys.forEachIndexed { idx, key -> rank[key] = idx }
    return items.withIndex()
        .sortedWith(
            compareBy<IndexedValue<T>>(
                { rank[keySelector(it.value)] ?: Int.MAX_VALUE },
                { it.index }
            )
        )
        .map { it.value }
}

@Immutable
data class AudioTrack(
    val id: Long,
    val contentUri: Uri,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val albumArtUri: Uri?,
    val durationMs: Long,
    val dateAddedSec: Long,
    val dateModifiedSec: Long = 0L,
    val filePath: String = "",
    val sizeBytes: Long = 0L,
    val mimeType: String = "audio/mpeg",
    val bitrateKbps: Int = 0,
    val genre: String = "",
    val year: Int = 0,
    val trackNumber: Int = 0,
    val replayGainTrackDb: Float? = null,
    val replayGainAlbumDb: Float? = null
)

@Immutable
data class VideoItem(
    val id: Long,
    val contentUri: Uri,
    val title: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val folderName: String,
    val filePath: String = "",
    val mimeType: String = "video/mp4",
    val relativePath: String = "",
    val bucketId: Long = 0L
) {
    val detectedSource: String
        get() {
            val haystack = "$relativePath $filePath $folderName".lowercase()
            return when {
                "snaptube" in haystack -> "Snaptube"
                "youtube" in haystack || "revanced" in haystack || "newpipe" in haystack -> "YouTube"
                "google" in haystack || "photos" in haystack -> "Google"
                "whatsapp" in haystack -> "WhatsApp"
                "telegram" in haystack -> "Telegram"
                "tiktok" in haystack -> "TikTok"
                "instagram" in haystack -> "Instagram"
                "screen" in haystack || "captur" in haystack || "record" in haystack -> "Capturas"
                "dcim" in haystack || "camera" in haystack || "cámara" in haystack -> "Cámara"
                "download" in haystack || "descarg" in haystack -> "Descargas"
                folderName.isNotBlank() -> folderName
                else -> "Local"
            }
        }
}

@Immutable
data class AlbumGroup(
    val albumId: Long,
    val name: String,
    val artist: String,
    val artUri: Uri?,
    val tracks: List<AudioTrack>
)

@Immutable
data class ArtistGroup(
    val name: String,
    val tracks: List<AudioTrack>,
    val artUri: Uri?
)

@Immutable
data class Playlist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val tracks: List<AudioTrack> = emptyList()
)

@Immutable
data class LyricWord(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

@Immutable
data class LyricLine(
    val timeMs: Long,
    val text: String,
    val endTimeMs: Long? = null,
    val words: List<LyricWord> = emptyList(),
    val isSynchronized: Boolean = true
)

@Immutable
data class DynamicArtworkPalette(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val complementary: Color,
    val contrast: Color,
    val hasArtwork: Boolean = false
)

@Immutable
data class SleepTimerState(
    val active: Boolean = false,
    val totalMinutes: Int = 0,
    val remainingSeconds: Long = 0L
)

@Immutable
data class EqualizerState(
    val enabled: Boolean = true,
    val presetName: String = "Personalizado",
    val bandLevelsMb: List<Int> = List(10) { 0 },
    val bassBoostStrength: Int = 350,
    val virtualizerStrength: Int = 300
)

@Immutable
data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

@Immutable
data class PlaybackUiState(
    val currentMediaId: Long? = null,
    val currentKind: MediaKind = MediaKind.AUDIO,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentArtUri: Uri? = null,
    val currentContentUri: Uri? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val volume: Float = 0.85f,
    val queue: List<QueueMediaItem> = emptyList(),
    val currentQueueIndex: Int = -1,
    val videoMinimizedToAudio: Boolean = false,
    val sleepTimer: SleepTimerState = SleepTimerState(),
    val activeShuffleMode: ShuffleMode = ShuffleMode.STANDARD,
    val currentReplayGainDb: Float? = null
)

@Immutable
data class QueueMediaItem(
    val mediaId: Long,
    val kind: MediaKind,
    val title: String,
    val subtitle: String,
    val durationMs: Long,
    val contentUri: Uri,
    val artUri: Uri?,
    val album: String = ""
)

@Immutable
data class DuplicateGroup(
    val signature: String,
    val tracks: List<AudioTrack>
)

@Immutable
data class MediaPermissionState(
    val audioGranted: Boolean = false,
    val videoGranted: Boolean = false,
    val promptCompleted: Boolean = false,
    val permanentlyDenied: Boolean = false
) {
    val hasAnyAccess: Boolean get() = audioGranted || videoGranted
    val hasAllAccess: Boolean get() = audioGranted && videoGranted
}

enum class VideoGestureAction(val label: String) {
    NONE("Desactivado"),
    BRIGHTNESS("Brillo"),
    VOLUME("Volumen"),
    SEEK_SCRUB("Buscar tiempo"),
    SEEK_BACK_10("Retroceder 10 s"),
    SEEK_FWD_10("Avanzar 10 s"),
    TOGGLE_PLAY_PAUSE("Reproducir / Pausar")
}

@Immutable
data class VideoGestureConfig(
    val leftVertical: VideoGestureAction = VideoGestureAction.BRIGHTNESS,
    val rightVertical: VideoGestureAction = VideoGestureAction.VOLUME,
    val horizontalSwipe: VideoGestureAction = VideoGestureAction.SEEK_SCRUB,
    val doubleTapLeft: VideoGestureAction = VideoGestureAction.SEEK_BACK_10,
    val doubleTapRight: VideoGestureAction = VideoGestureAction.SEEK_FWD_10,
    val doubleTapCenter: VideoGestureAction = VideoGestureAction.TOGGLE_PLAY_PAUSE
)

@Immutable
data class TrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String,
    val detail: String,
    val isSelected: Boolean
)
