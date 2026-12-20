package com.xanderai.lumaplayer.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class CustomTag(
    val id: Long,
    val name: String,
    val colorHex: Long = 0xFF3FA9FF,
    val createdAt: Long = System.currentTimeMillis()
)

val DEFAULT_TAG_COLORS: List<Long> = listOf(
    0xFF3FA9FF, // Azul Aureo
    0xFF34D399, // Esmeralda
    0xFFFF6B8A, // Coral
    0xFF9E6BFF, // Violeta
    0xFFFFA43D, // Ámbar
    0xFF38BDF8, // Cielo
    0xFFF472B6, // Rosa
    0xFFA3E635, // Lima
    0xFFE879F9, // Fucsia
    0xFF94A3B8  // Plata
)

enum class SmartMatchMode(val label: String) {
    ALL("Todas las condiciones"),
    ANY("Cualquier condición")
}

enum class SmartRuleField(val label: String, val isNumeric: Boolean) {
    TAG("Etiqueta personalizada", false),
    ARTIST("Artista", false),
    ALBUM("Álbum", false),
    GENRE("Género", false),
    YEAR("Año", true),
    DURATION_SEC("Duración (seg)", true),
    DAYS_SINCE_ADDED("Días desde agregada", true),
    DAYS_SINCE_PLAYED("Días sin reproducir", true),
    PLAY_COUNT("Reproducciones", true)
}

enum class SmartRuleOperator(val label: String) {
    CONTAINS("contiene"),
    EQUALS("es igual a"),
    NOT_EQUALS("no es"),
    GREATER_OR_EQUAL("mayor o igual a"),
    LESS_OR_EQUAL("menor o igual a")
}

@Immutable
data class SmartRule(
    val field: SmartRuleField,
    val operator: SmartRuleOperator,
    val value: String
)

@Immutable
data class SmartPlaylist(
    val id: Long,
    val name: String,
    val matchMode: SmartMatchMode = SmartMatchMode.ALL,
    val rules: List<SmartRule> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class StatsPeriod(val label: String, val windowMs: Long?) {
    DAY("Hoy", 24L * 60L * 60L * 1000L),
    WEEK("Semana", 7L * 24L * 60L * 60L * 1000L),
    MONTH("Mes", 30L * 24L * 60L * 60L * 1000L),
    ALL("Total", null)
}

@Immutable
data class TrackPlayStats(
    val trackId: Long,
    val playCount: Int = 0,
    val totalListenMs: Long = 0L,
    val lastPlayedAt: Long = 0L
)

@Immutable
data class RankedTrackStat(
    val track: AudioTrack,
    val playCount: Int,
    val totalListenMs: Long,
    val lastPlayedAt: Long
)

@Immutable
data class RankedArtistStat(
    val artist: String,
    val playCount: Int,
    val totalListenMs: Long,
    val shareFraction: Float
)

@Immutable
data class RankedAlbumStat(
    val album: String,
    val artist: String,
    val playCount: Int,
    val totalListenMs: Long
)

@Immutable
data class PlayEventRecord(
    val id: Long,
    val mediaId: Long,
    val kind: String,
    val source: String, // "LOCAL" | "ONLINE"
    val externalKey: String?,
    val titleSnapshot: String,
    val artistSnapshot: String,
    val albumSnapshot: String,
    val listenedMs: Long,
    val playedAt: Long
)

@Immutable
data class ListeningStatsSummary(
    val period: StatsPeriod = StatsPeriod.ALL,
    val totalLocalPlays: Int = 0,
    val totalLocalListenMs: Long = 0L,
    val totalOnlinePlays: Int = 0,
    val totalOnlineListenMs: Long = 0L,
    val topTracks: List<RankedTrackStat> = emptyList(),
    val mostRepeatedTracks: List<RankedTrackStat> = emptyList(),
    val leastPlayedTracks: List<RankedTrackStat> = emptyList(),
    val topArtists: List<RankedArtistStat> = emptyList(),
    val topAlbums: List<RankedAlbumStat> = emptyList(),
    val recentLocalHistory: List<PlayEventRecord> = emptyList(),
    val recentOnlineHistory: List<PlayEventRecord> = emptyList()
)

enum class ShuffleMode(val label: String, val subtitle: String) {
    STANDARD("Normal", "Mezcla aleatoria directa"),
    SMART("Inteligente", "Evita recientes, agrupa menos el mismo artista y equilibra"),
    ALBUM("Por álbum", "Elige álbumes al azar y respeta el orden de sus pistas")
}

@Immutable
data class ShuffleConfig(
    val mode: ShuffleMode = ShuffleMode.SMART,
    val avoidRecent: Boolean = true,
    val reduceSameArtist: Boolean = true,
    val noRepeatSession: Boolean = true,
    val prioritizeLeastPlayed: Boolean = false
)

enum class BlacklistTargetType(val label: String) {
    TRACK("Canción"),
    ARTIST("Artista")
}

@Immutable
data class AudioBlacklistEntry(
    val entryKey: String,
    val targetType: BlacklistTargetType,
    val trackId: Long? = null,
    val artistName: String? = null,
    val label: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Immutable
data class AudiobookBookmark(
    val id: Long,
    val trackId: Long,
    val positionMs: Long,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class AudioPositionRecord(
    val trackId: Long,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class HomeSectionId(val label: String, val subtitle: String) {
    QUICK_ACTIONS("Acciones rápidas", "Accesos directos personalizables"),
    RECENT("Escuchado recientemente", "Carrusel de tus últimas pistas"),
    LIBRARY_TOOLS("Organización inteligente", "Etiquetas, listas inteligentes y estadísticas"),
    ALBUMS("Álbumes destacados", "Portadas de tus álbumes"),
    VIDEOS("Vídeos recientes", "Miniaturas de vídeos locales"),
    PLAYLISTS("Tus playlists", "Listas de reproducción ordenables")
}

enum class QuickActionId(val label: String, val shortLabel: String) {
    SEARCH("Buscar música", "Buscar"),
    FAVORITES("Favoritos", "Favoritos"),
    PLAYLISTS("Playlists", "Playlists"),
    TAGS("Etiquetas", "Etiquetas"),
    SMART_LISTS("Listas inteligentes", "Inteligentes"),
    STATS("Estadísticas", "Estadísticas"),
    SHUFFLE_ALBUM("Shuffle por álbum", "Álbum al azar"),
    QUEUE("Cola de reproducción", "Cola"),
    EQUALIZER("Ecualizador", "Ecualizador"),
    AUDIOBOOK("Modo audiolibro", "Audiolibro"),
    BLACKLIST("Lista de exclusiones", "Exclusiones"),
    YOUTUBE("YouTube", "YouTube")
}

val DEFAULT_HOME_SECTION_ORDER: List<HomeSectionId> = listOf(
    HomeSectionId.QUICK_ACTIONS,
    HomeSectionId.RECENT,
    HomeSectionId.LIBRARY_TOOLS,
    HomeSectionId.ALBUMS,
    HomeSectionId.VIDEOS,
    HomeSectionId.PLAYLISTS
)

val DEFAULT_ENABLED_QUICK_ACTIONS: List<QuickActionId> = listOf(
    QuickActionId.SEARCH,
    QuickActionId.FAVORITES,
    QuickActionId.TAGS,
    QuickActionId.SMART_LISTS,
    QuickActionId.STATS,
    QuickActionId.SHUFFLE_ALBUM,
    QuickActionId.QUEUE,
    QuickActionId.EQUALIZER
)

@Immutable
data class AudioTechnicalInfo(
    val trackId: Long,
    val formatLabel: String,
    val mimeType: String,
    val codecLabel: String?,
    val bitrateKbps: Int?,
    val sampleRateHz: Int?,
    val bitDepth: Int?,
    val channelCount: Int?,
    val durationMs: Long,
    val sizeBytes: Long,
    val replayGainTrackDb: Float?,
    val replayGainAlbumDb: Float?,
    val filePath: String,
    val determinedFromFile: Boolean
) {
    val channelDescription: String?
        get() = when (channelCount) {
            1 -> "Mono (1 canal)"
            2 -> "Estéreo (2 canales)"
            6 -> "5.1 (6 canales)"
            8 -> "7.1 (8 canales)"
            null -> null
            else -> "$channelCount canales"
        }
}

@Immutable
data class BatchMetadataUpdate(
    val applyArtist: Boolean = false,
    val newArtist: String = "",
    val applyAlbum: Boolean = false,
    val newAlbum: String = "",
    val applyGenre: Boolean = false,
    val newGenre: String = "",
    val applyYear: Boolean = false,
    val newYear: Int? = null
) {
    val hasAnyFieldSelected: Boolean
        get() = applyArtist || applyAlbum || applyGenre || applyYear
}

fun parseHomeSectionOrder(raw: String?): List<HomeSectionId> {
    if (raw.isNullOrBlank()) return DEFAULT_HOME_SECTION_ORDER
    val parsed = raw.split(",")
        .mapNotNull { token -> runCatching { HomeSectionId.valueOf(token.trim()) }.getOrNull() }
        .distinct()
    val missing = DEFAULT_HOME_SECTION_ORDER.filter { it !in parsed }
    return parsed + missing
}

fun parseHomeSectionSet(raw: String?): Set<HomeSectionId> {
    if (raw.isNullOrBlank()) return emptySet()
    return raw.split(",")
        .mapNotNull { token -> runCatching { HomeSectionId.valueOf(token.trim()) }.getOrNull() }
        .toSet()
}

fun parseQuickActionsList(raw: String?): List<QuickActionId> {
    if (raw.isNullOrBlank()) return DEFAULT_ENABLED_QUICK_ACTIONS
    val parsed = raw.split(",")
        .mapNotNull { token -> runCatching { QuickActionId.valueOf(token.trim()) }.getOrNull() }
        .distinct()
    return if (parsed.isEmpty()) DEFAULT_ENABLED_QUICK_ACTIONS else parsed
}
