package com.xanderai.lumaplayer.data.downloader

import com.xanderai.lumaplayer.data.model.YouTubeVideoItem
import com.xanderai.lumaplayer.data.youtube.YouTubeApiService
import com.xanderai.lumaplayer.data.youtube.YouTubeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.net.URLDecoder
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ResolvedStream(
    val downloadUrl: String,
    val mimeType: String,
    val expectedSizeBytes: Long? = null,
    val suggestedFileName: String? = null
)

/**
 * Independent platform adapter contract so additional sources can be plugged in later
 * without changing the UI, download engine, storage, or library importer.
 */
interface DownloaderPlatformAdapter {
    val platform: DownloadPlatform
    val displayName: String
    fun canHandle(parsed: ParsedDownloaderUrl): Boolean
    suspend fun analyze(parsed: ParsedDownloaderUrl): AnalyzedMedia
    suspend fun resolveStream(media: AnalyzedMedia, option: DownloadOption): ResolvedStream
}

/**
 * Optional contract for an authorized external stream resolver for YouTube.
 * By default none is configured, so Aureo Player never bypasses YouTube protections/DRM
 * or simulates downloads.
 */
interface YouTubeAuthorizedStreamResolver {
    suspend fun fetchAuthorizedOptions(videoId: String, watchUrl: String): List<DownloadOption>
    suspend fun resolveAuthorizedStream(videoId: String, option: DownloadOption): ResolvedStream?
}

class YouTubeDownloaderAdapter(
    private val httpClient: OkHttpClient,
    private val youTubeRepository: YouTubeRepository,
    private val youTubeApiService: YouTubeApiService,
    private val authorizedStreamResolver: YouTubeAuthorizedStreamResolver? = null
) : DownloaderPlatformAdapter {

    override val platform: DownloadPlatform = DownloadPlatform.YOUTUBE
    override val displayName: String = "YouTube"

    override fun canHandle(parsed: ParsedDownloaderUrl): Boolean {
        return parsed.platform == DownloadPlatform.YOUTUBE
    }

    override suspend fun analyze(parsed: ParsedDownloaderUrl): AnalyzedMedia {
        val videoId = parsed.youtubeVideoId
            ?: return AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.YOUTUBE,
                title = "Enlace de YouTube no compatible",
                availability = DownloadAvailability.UNAVAILABLE,
                availabilityMessage = "Introduce el enlace directo de un vídeo de YouTube (watch, youtu.be o Shorts), no de un canal o lista."
            )

        // 1. Reuse in-memory search cache if this video came from YouTube search / player
        val cachedItem: YouTubeVideoItem? = youTubeRepository.findCachedVideoById(videoId)

        // 2. Fetch real metadata via public YouTube oEmbed (works without API key)
        val oEmbedMeta = runCatching { fetchOEmbedMetadata(parsed.normalizedUrl) }.getOrNull()

        val title = cachedItem?.title?.takeIf { it.isNotBlank() }
            ?: oEmbedMeta?.title?.takeIf { it.isNotBlank() }
            ?: "Vídeo de YouTube ($videoId)"
        val author = cachedItem?.channelTitle?.takeIf { it.isNotBlank() }
            ?: oEmbedMeta?.author?.takeIf { it.isNotBlank() }
            ?: ""
        val thumbnailUrl = cachedItem?.highThumbnailUrl?.takeIf { it.isNotBlank() }
            ?: cachedItem?.thumbnailUrl?.takeIf { it.isNotBlank() }
            ?: oEmbedMeta?.thumbnailUrl?.takeIf { it.isNotBlank() }
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        val isLive = cachedItem?.isLiveContent == true

        if (isLive) {
            return AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.YOUTUBE,
                externalId = videoId,
                title = title,
                author = author,
                thumbnailUrl = thumbnailUrl,
                durationMs = null,
                durationLabel = "EN VIVO",
                isLive = true,
                availability = DownloadAvailability.LIVE_CONTENT,
                availabilityMessage = "Las transmisiones en vivo de YouTube no están disponibles para descarga directa.",
                options = emptyList(),
                supportsInlinePlayback = true
            )
        }

        val authorizedOptions = authorizedStreamResolver?.let { resolver ->
            runCatching { resolver.fetchAuthorizedOptions(videoId, parsed.normalizedUrl) }
                .getOrNull()
                .orEmpty()
        }.orEmpty()

        val hasRealMetadata = cachedItem != null || oEmbedMeta != null
        val apiNote = if (!youTubeApiService.isApiKeyConfigured() && oEmbedMeta == null) {
            " No se pudo leer la ficha pública del vídeo en este momento."
        } else {
            ""
        }

        return if (authorizedOptions.isNotEmpty()) {
            AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.YOUTUBE,
                externalId = videoId,
                title = title,
                author = author,
                thumbnailUrl = thumbnailUrl,
                durationMs = cachedItem?.durationMs,
                durationLabel = cachedItem?.durationLabel.orEmpty(),
                isLive = false,
                availability = DownloadAvailability.READY,
                availabilityMessage = null,
                options = authorizedOptions,
                supportsInlinePlayback = true
            )
        } else {
            val restrictionMessage = if (hasRealMetadata) {
                "Información obtenida correctamente. La API pública de YouTube no proporciona enlaces directos de descarga MP3/MP4, y Aureo Player no elude restricciones técnicas ni DRM. Puedes reproducir este vídeo directamente en Aureo o abrirlo en YouTube."
            } else {
                "No se pudo verificar este vídeo mediante la API pública de YouTube.$apiNote Además, YouTube no ofrece descarga directa MP3/MP4 mediante métodos oficiales."
            }
            AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.YOUTUBE,
                externalId = videoId,
                title = title,
                author = author,
                thumbnailUrl = thumbnailUrl,
                durationMs = cachedItem?.durationMs,
                durationLabel = cachedItem?.durationLabel.orEmpty(),
                isLive = false,
                availability = if (hasRealMetadata) DownloadAvailability.PLATFORM_RESTRICTED else DownloadAvailability.UNAVAILABLE,
                availabilityMessage = restrictionMessage,
                options = emptyList(),
                supportsInlinePlayback = true
            )
        }
    }

    override suspend fun resolveStream(media: AnalyzedMedia, option: DownloadOption): ResolvedStream {
        val resolver = authorizedStreamResolver
            ?: throw IOException("La descarga directa desde YouTube no está disponible sin un proveedor autorizado compatible.")
        val vid = media.externalId
            ?: throw IOException("Identificador de vídeo de YouTube no válido.")
        return resolver.resolveAuthorizedStream(vid, option)
            ?: throw IOException("El proveedor autorizado no devolvió un archivo descargable para este formato.")
    }

    private data class OEmbedMeta(
        val title: String,
        val author: String,
        val thumbnailUrl: String
    )

    private suspend fun fetchOEmbedMetadata(watchUrl: String): OEmbedMeta? = withContext(Dispatchers.IO) {
        val url = "https://www.youtube.com/oembed".toHttpUrlOrNull()?.newBuilder()
            ?.addQueryParameter("url", watchUrl)
            ?.addQueryParameter("format", "json")
            ?.build()
            ?: return@withContext null

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        val body = executeForBody(httpClient, request) ?: return@withContext null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext null
        OEmbedMeta(
            title = json.optString("title", "").trim(),
            author = json.optString("author_name", "").trim(),
            thumbnailUrl = json.optString("thumbnail_url", "").trim()
        )
    }
}

/**
 * Handles real direct HTTPS/HTTP MP3 and MP4 media links (for example, user-owned servers
 * or Creative Commons media) without spoofing formats or bypassing access controls.
 */
class DirectMediaDownloaderAdapter(
    private val httpClient: OkHttpClient
) : DownloaderPlatformAdapter {

    override val platform: DownloadPlatform = DownloadPlatform.DIRECT_MEDIA
    override val displayName: String = "Enlace directo"

    override fun canHandle(parsed: ParsedDownloaderUrl): Boolean {
        return parsed.platform == DownloadPlatform.DIRECT_MEDIA && parsed.directFormat != null
    }

    override suspend fun analyze(parsed: ParsedDownloaderUrl): AnalyzedMedia = withContext(Dispatchers.IO) {
        val format = parsed.directFormat ?: return@withContext AnalyzedMedia(
            sourceUrl = parsed.originalUrl,
            canonicalUrl = parsed.normalizedUrl,
            platform = DownloadPlatform.DIRECT_MEDIA,
            title = "Formato no compatible",
            availability = DownloadAvailability.UNAVAILABLE,
            availabilityMessage = "Solo se admiten enlaces directos MP3 y MP4."
        )

        val request = Request.Builder()
            .url(parsed.normalizedUrl)
            .head()
            .build()

        val probe = runCatching { executeHeadProbe(httpClient, request) }.getOrNull()
        if (probe != null && probe.httpCode !in 200..299 && probe.httpCode != 405) {
            return@withContext AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.DIRECT_MEDIA,
                title = inferTitleFromUrl(parsed.normalizedUrl),
                author = parsed.host,
                availability = DownloadAvailability.UNAVAILABLE,
                availabilityMessage = "El servidor respondió con HTTP ${probe.httpCode}. Comprueba que el enlace sea público y válido."
            )
        }

        val mime = probe?.contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        if (mime.isNotBlank() && mime.startsWith("text/html")) {
            return@withContext AnalyzedMedia(
                sourceUrl = parsed.originalUrl,
                canonicalUrl = parsed.normalizedUrl,
                platform = DownloadPlatform.DIRECT_MEDIA,
                title = inferTitleFromUrl(parsed.normalizedUrl),
                author = parsed.host,
                availability = DownloadAvailability.UNAVAILABLE,
                availabilityMessage = "El enlace devuelve una página web en lugar de un archivo ${format.extension.uppercase()} descargable."
            )
        }

        val effectiveMime = mime.ifBlank { format.defaultMimeType }
        val sizeBytes = probe?.contentLength?.takeIf { it > 0L }
        val fileNameTitle = probe?.dispositionFileName?.substringBeforeLast('.')
            ?.takeIf { it.isNotBlank() }
            ?: inferTitleFromUrl(parsed.normalizedUrl)

        val option = DownloadOption(
            optionId = "direct_${format.extension}",
            format = format,
            qualityLabel = if (format.isAudio) "Audio original (MP3)" else "Vídeo original (MP4)",
            mimeType = effectiveMime,
            fileSizeBytes = sizeBytes,
            directUrl = parsed.normalizedUrl
        )

        AnalyzedMedia(
            sourceUrl = parsed.originalUrl,
            canonicalUrl = parsed.normalizedUrl,
            platform = DownloadPlatform.DIRECT_MEDIA,
            title = fileNameTitle,
            author = parsed.host,
            availability = DownloadAvailability.READY,
            options = listOf(option),
            supportsInlinePlayback = false
        )
    }

    override suspend fun resolveStream(media: AnalyzedMedia, option: DownloadOption): ResolvedStream {
        val url = option.directUrl?.takeIf { it.isNotBlank() }
            ?: throw IOException("No hay una URL directa válida para esta opción.")
        return ResolvedStream(
            downloadUrl = url,
            mimeType = option.mimeType.ifBlank { option.format.defaultMimeType },
            expectedSizeBytes = option.fileSizeBytes,
            suggestedFileName = "${sanitizeDownloadBaseName(media.title)}.${option.format.extension}"
        )
    }

    private data class HeadProbe(
        val httpCode: Int,
        val contentType: String?,
        val contentLength: Long?,
        val dispositionFileName: String?
    )

    private suspend fun executeHeadProbe(client: OkHttpClient, request: Request): HeadProbe =
        suspendCancellableCoroutine { cont ->
            val call = client.newCall(request)
            cont.invokeOnCancellation { runCatching { call.cancel() } }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (!cont.isCancelled) cont.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { res ->
                        val disp = res.header("Content-Disposition")
                        val fileName = disp?.let { parseDispositionFileName(it) }
                        val len = res.header("Content-Length")?.toLongOrNull()
                        if (!cont.isCancelled) {
                            cont.resume(
                                HeadProbe(
                                    httpCode = res.code,
                                    contentType = res.header("Content-Type"),
                                    contentLength = len,
                                    dispositionFileName = fileName
                                )
                            )
                        }
                    }
                }
            })
        }

    private fun parseDispositionFileName(header: String): String? {
        val regex = Regex("""filename\*?=(?:UTF-8'')?\"?([^\";]+)\"?""", RegexOption.IGNORE_CASE)
        val raw = regex.find(header)?.groupValues?.getOrNull(1)?.trim() ?: return null
        return runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
    }

    private fun inferTitleFromUrl(url: String): String {
        val path = url.substringBefore('?').substringBefore('#')
        val last = path.substringAfterLast('/')
        val decoded = runCatching { URLDecoder.decode(last, "UTF-8") }.getOrDefault(last)
        return decoded.substringBeforeLast('.').ifBlank { "Archivo multimedia" }
    }
}

private suspend fun executeForBody(client: OkHttpClient, request: Request): String? =
    suspendCancellableCoroutine { cont ->
        val call = client.newCall(request)
        cont.invokeOnCancellation { runCatching { call.cancel() } }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!cont.isCancelled) cont.resume(null)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful) {
                        if (!cont.isCancelled) cont.resume(null)
                        return
                    }
                    val body = runCatching { res.body?.string() }.getOrNull()
                    if (!cont.isCancelled) cont.resume(body)
                }
            }
        })
    }

internal fun sanitizeDownloadBaseName(raw: String): String {
    val cleaned = raw
        .replace(Regex("""[\\/:*?"<>|\u0000-\u001F]"""), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()
        .trim('.')
    return cleaned.take(80).ifBlank { "aureo_download" }
}
