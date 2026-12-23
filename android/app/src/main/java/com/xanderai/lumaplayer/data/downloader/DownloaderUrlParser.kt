package com.xanderai.lumaplayer.data.downloader

import android.net.Uri
import java.util.Locale

data class ParsedDownloaderUrl(
    val originalUrl: String,
    val normalizedUrl: String,
    val host: String,
    val platform: DownloadPlatform,
    val youtubeVideoId: String? = null,
    val directFormat: DownloadFormat? = null,
    val unsupportedPlatformName: String? = null
)

object DownloaderUrlParser {

    private val SAFE_YT_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")
    private val URL_IN_TEXT_REGEX = Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE)

    fun extractCandidateUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ""
        val match = URL_IN_TEXT_REGEX.find(trimmed)
        return match?.value?.trimEnd('.', ',', ';', ')', ']') ?: trimmed
    }

    fun parse(rawInput: String): ParsedDownloaderUrl? {
        val candidate = extractCandidateUrl(rawInput)
        if (candidate.isBlank()) return null

        val withScheme = when {
            candidate.startsWith("http://", ignoreCase = true) ||
                candidate.startsWith("https://", ignoreCase = true) -> candidate
            candidate.contains('.') && !candidate.contains(' ') -> "https://$candidate"
            else -> return null
        }

        val uri = runCatching { Uri.parse(withScheme) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        if (scheme != "https" && scheme != "http") return null

        val host = uri.host?.lowercase(Locale.US)?.removePrefix("www.").orEmpty()
        if (host.isBlank() || !host.contains('.')) return null

        // 1. YouTube detection (primary integration)
        val ytId = extractYouTubeVideoId(uri, host)
        if (ytId != null) {
            return ParsedDownloaderUrl(
                originalUrl = rawInput.trim(),
                normalizedUrl = "https://www.youtube.com/watch?v=$ytId",
                host = host,
                platform = DownloadPlatform.YOUTUBE,
                youtubeVideoId = ytId
            )
        }
        if (isYouTubeHost(host)) {
            return ParsedDownloaderUrl(
                originalUrl = rawInput.trim(),
                normalizedUrl = withScheme,
                host = host,
                platform = DownloadPlatform.YOUTUBE,
                youtubeVideoId = null
            )
        }

        // 2. Direct MP3 / MP4 HTTPS/HTTP media URLs (real downloadable sources only)
        val pathLower = uri.path.orEmpty().lowercase(Locale.US)
        val directFormat = when {
            pathLower.endsWith(".mp3") -> DownloadFormat.MP3
            pathLower.endsWith(".mp4") -> DownloadFormat.MP4
            else -> null
        }
        if (directFormat != null) {
            return ParsedDownloaderUrl(
                originalUrl = rawInput.trim(),
                normalizedUrl = withScheme,
                host = host,
                platform = DownloadPlatform.DIRECT_MEDIA,
                directFormat = directFormat
            )
        }

        // 3. Recognize other known platforms honestly (no fake adapters in this phase)
        val knownUnsupported = when {
            host == "tiktok.com" || host.endsWith(".tiktok.com") -> "TikTok"
            host == "spotify.com" || host.endsWith(".spotify.com") -> "Spotify"
            host == "x.com" || host == "twitter.com" || host.endsWith(".twitter.com") -> "X / Twitter"
            host == "instagram.com" || host.endsWith(".instagram.com") -> "Instagram"
            host == "soundcloud.com" || host.endsWith(".soundcloud.com") -> "SoundCloud"
            else -> null
        }

        return ParsedDownloaderUrl(
            originalUrl = rawInput.trim(),
            normalizedUrl = withScheme,
            host = host,
            platform = DownloadPlatform.UNSUPPORTED,
            unsupportedPlatformName = knownUnsupported
        )
    }

    fun buildYouTubeWatchUrl(videoId: String): String {
        return "https://www.youtube.com/watch?v=${videoId.trim()}"
    }

    private fun isYouTubeHost(host: String): Boolean {
        return host == "youtube.com" ||
            host == "m.youtube.com" ||
            host == "music.youtube.com" ||
            host == "youtube-nocookie.com" ||
            host == "youtu.be"
    }

    private fun extractYouTubeVideoId(uri: Uri, host: String): String? {
        val rawId = when {
            host == "youtu.be" -> uri.pathSegments.firstOrNull()
            host == "youtube.com" || host == "m.youtube.com" ||
                host == "music.youtube.com" || host == "youtube-nocookie.com" -> {
                val segs = uri.pathSegments
                when {
                    segs.firstOrNull().equals("watch", ignoreCase = true) || segs.isEmpty() ->
                        uri.getQueryParameter("v")
                    segs.size >= 2 && (
                        segs[0].equals("shorts", ignoreCase = true) ||
                            segs[0].equals("embed", ignoreCase = true) ||
                            segs[0].equals("live", ignoreCase = true) ||
                            segs[0].equals("v", ignoreCase = true)
                        ) -> segs[1]
                    else -> uri.getQueryParameter("v")
                }
            }
            else -> null
        }?.trim().orEmpty()

        return rawId.takeIf { SAFE_YT_ID_REGEX.matches(it) }
    }
}
