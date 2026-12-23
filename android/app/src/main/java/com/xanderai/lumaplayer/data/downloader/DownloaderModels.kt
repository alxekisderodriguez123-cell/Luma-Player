package com.xanderai.lumaplayer.data.downloader

import androidx.compose.runtime.Immutable

enum class DownloadPlatform(val displayName: String) {
    YOUTUBE("YouTube"),
    DIRECT_MEDIA("Enlace directo"),
    UNSUPPORTED("Plataforma no compatible")
}

enum class DownloadFormat(
    val label: String,
    val extension: String,
    val defaultMimeType: String,
    val isAudio: Boolean
) {
    MP3(
        label = "Audio MP3",
        extension = "mp3",
        defaultMimeType = "audio/mpeg",
        isAudio = true
    ),
    MP4(
        label = "Vídeo MP4",
        extension = "mp4",
        defaultMimeType = "video/mp4",
        isAudio = false
    )
}

enum class DownloadAvailability {
    READY,
    PLATFORM_RESTRICTED,
    LIVE_CONTENT,
    UNAVAILABLE
}

@Immutable
data class DownloadOption(
    val optionId: String,
    val format: DownloadFormat,
    val qualityLabel: String,
    val mimeType: String,
    val fileSizeBytes: Long? = null,
    val directUrl: String? = null
)

@Immutable
data class AnalyzedMedia(
    val sourceUrl: String,
    val canonicalUrl: String,
    val platform: DownloadPlatform,
    val externalId: String? = null,
    val title: String,
    val author: String = "",
    val thumbnailUrl: String = "",
    val durationMs: Long? = null,
    val durationLabel: String = "",
    val isLive: Boolean = false,
    val availability: DownloadAvailability,
    val availabilityMessage: String? = null,
    val options: List<DownloadOption> = emptyList(),
    val supportsInlinePlayback: Boolean = false
)

enum class DownloadTaskStatus(val label: String) {
    QUEUED("En cola"),
    DOWNLOADING("Descargando"),
    SAVING("Guardando"),
    COMPLETED("Completada"),
    CANCELLED("Cancelada"),
    FAILED("Error")
}

@Immutable
data class DownloadTaskRecord(
    val id: String,
    val sourceUrl: String,
    val platform: DownloadPlatform,
    val title: String,
    val author: String = "",
    val thumbnailUrl: String = "",
    val format: DownloadFormat,
    val qualityLabel: String,
    val fileName: String,
    val savedUri: String? = null,
    val savedPath: String? = null,
    val storageLabel: String = "",
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val status: DownloadTaskStatus = DownloadTaskStatus.QUEUED,
    val errorMessage: String? = null,
    val importedToLibrary: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val progressFraction: Float?
        get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null

    val isActive: Boolean
        get() = status == DownloadTaskStatus.QUEUED ||
            status == DownloadTaskStatus.DOWNLOADING ||
            status == DownloadTaskStatus.SAVING
}

@Immutable
data class DownloadStorageConfig(
    val customTreeUri: String? = null,
    val displayLabel: String = "Almacenamiento Aureo (Music / Movies)"
)

@Immutable
data class DownloaderUiState(
    val urlInput: String = "",
    val contextNotice: String? = null,
    val isAnalyzing: Boolean = false,
    val analyzedMedia: AnalyzedMedia? = null,
    val selectedOptionId: String? = null,
    val analyzeError: String? = null,
    val storageConfig: DownloadStorageConfig = DownloadStorageConfig(),
    val tasks: List<DownloadTaskRecord> = emptyList(),
    val lastActionMessage: String? = null
)
