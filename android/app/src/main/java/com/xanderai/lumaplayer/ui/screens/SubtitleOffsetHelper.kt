package com.xanderai.lumaplayer.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.media3.common.MimeTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Immutable
data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

object SubtitleOffsetHelper {

    private val TIME_RANGE_REGEX = Regex(
        """(\d{1,2}:)?\d{1,2}:\d{2}[,.]\d{1,3}\s*-->\s*(\d{1,2}:)?\d{1,2}:\d{2}[,.]\d{1,3}"""
    )
    private val TTML_P_REGEX = Regex(
        """<p\b([^>]*)>(.*?)</p>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val TTML_BEGIN_REGEX = Regex("""\bbegin\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val TTML_END_REGEX = Regex("""\bend\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val TTML_DUR_REGEX = Regex("""\bdur\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val TTML_BR_REGEX = Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE)
    private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
    private val ASS_TAG_REGEX = Regex("""\{[^}]*\}""")
    private val ASS_NEWLINE_REGEX = Regex("""\\[Nn]""")
    private val SUPPORTED_REALTIME_EXTENSIONS = setOf("srt", "vtt", "webvtt", "ass", "ssa", "ttml", "xml", "dfxp")

    fun resolveDisplayName(context: Context, uri: Uri): String {
        val queried = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return queried?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Subtítulo externo"
    }

    fun detectMimeType(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "vtt", "webvtt" -> MimeTypes.TEXT_VTT
            "ass", "ssa" -> MimeTypes.TEXT_SSA
            "ttml", "xml", "dfxp" -> MimeTypes.APPLICATION_TTML
            else -> MimeTypes.APPLICATION_SUBRIP
        }
    }

    fun isRealtimeCueSupported(fileName: String): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in SUPPORTED_REALTIME_EXTENSIONS
    }

    suspend fun loadCuesFromUri(
        context: Context,
        uri: Uri,
        displayName: String = ""
    ): List<SubtitleCue> = withContext(Dispatchers.IO) {
        val rawText = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull() ?: return@withContext emptyList()
        parseCues(rawText, displayName)
    }

    fun parseCues(raw: String, fileName: String = ""): List<SubtitleCue> {
        val normalized = raw
            .removePrefix("\uFEFF")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val cues = when {
            ext in setOf("ass", "ssa") || normalized.contains("[Events]", ignoreCase = true) -> {
                parseAssSsaCues(normalized)
            }
            ext in setOf("ttml", "xml", "dfxp") || normalized.contains("<tt", ignoreCase = true) -> {
                parseTtmlCues(normalized)
            }
            else -> {
                parseSrtVttCues(normalized)
            }
        }
        return if (cues.isNotEmpty()) {
            cues.sortedBy { it.startMs }
        } else {
            // Fallback detection in case extension was misleading
            val fallback = when {
                normalized.contains("-->") -> parseSrtVttCues(normalized)
                normalized.contains("Dialogue:", ignoreCase = true) -> parseAssSsaCues(normalized)
                normalized.contains("<p", ignoreCase = true) -> parseTtmlCues(normalized)
                else -> emptyList()
            }
            fallback.sortedBy { it.startMs }
        }
    }

    private fun parseSrtVttCues(normalized: String): List<SubtitleCue> {
        val lines = normalized.lines()
        val cues = ArrayList<SubtitleCue>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.contains("-->") && TIME_RANGE_REGEX.containsMatchIn(line)) {
                val parts = line.split("-->")
                if (parts.size >= 2) {
                    val startMs = parseTimestampMs(parts[0].trim())
                    val endRaw = parts[1].trim().substringBefore(' ').substringBefore('\t')
                    val endMs = parseTimestampMs(endRaw)
                    i++
                    val textBuilder = StringBuilder()
                    while (i < lines.size && lines[i].isNotBlank()) {
                        if (textBuilder.isNotEmpty()) textBuilder.append('\n')
                        textBuilder.append(lines[i].trim())
                        i++
                    }
                    val cleaned = textBuilder.toString()
                        .replace(HTML_TAG_REGEX, "")
                        .replace(ASS_TAG_REGEX, "")
                        .let(::decodeXmlEntities)
                        .trim()
                    if (startMs >= 0L && endMs > startMs && cleaned.isNotEmpty()) {
                        cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = cleaned))
                    }
                    continue
                }
            }
            i++
        }
        return cues
    }

    private fun parseAssSsaCues(normalized: String): List<SubtitleCue> {
        val cues = ArrayList<SubtitleCue>()
        var startIdx = 1
        var endIdx = 2
        var textIdx = 9
        var inEvents = false
        var sawEventsHeader = false

        normalized.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.startsWith("[") && line.endsWith("]")) {
                inEvents = line.equals("[Events]", ignoreCase = true)
                if (inEvents) sawEventsHeader = true
                return@forEach
            }
            if (sawEventsHeader && !inEvents) return@forEach

            if (line.startsWith("Format:", ignoreCase = true)) {
                val cols = line.substringAfter(':').split(',').map { it.trim().lowercase(Locale.ROOT) }
                val s = cols.indexOf("start")
                val e = cols.indexOf("end")
                val t = cols.indexOf("text")
                if (s >= 0) startIdx = s
                if (e >= 0) endIdx = e
                if (t >= 0) textIdx = t
                return@forEach
            }

            if (line.startsWith("Dialogue:", ignoreCase = true)) {
                val payload = line.substringAfter(':').trimStart()
                val maxParts = (maxOf(startIdx, endIdx, textIdx) + 1).coerceAtLeast(10)
                val fields = payload.split(',', limit = maxParts)
                if (fields.size > maxOf(startIdx, endIdx, textIdx)) {
                    val startMs = parseTimestampMs(fields[startIdx])
                    val endMs = parseTimestampMs(fields[endIdx])
                    val cleaned = fields[textIdx]
                        .replace(ASS_NEWLINE_REGEX, "\n")
                        .replace("\\h", " ")
                        .replace(ASS_TAG_REGEX, "")
                        .replace(HTML_TAG_REGEX, "")
                        .trim()
                    if (startMs >= 0L && endMs > startMs && cleaned.isNotEmpty()) {
                        cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = cleaned))
                    }
                }
            }
        }
        return cues
    }

    private fun parseTtmlCues(normalized: String): List<SubtitleCue> {
        val cues = ArrayList<SubtitleCue>()
        TTML_P_REGEX.findAll(normalized).forEach { match ->
            val attrs = match.groupValues[1]
            val body = match.groupValues[2]
            val beginRaw = TTML_BEGIN_REGEX.find(attrs)?.groupValues?.getOrNull(1) ?: return@forEach
            val endRaw = TTML_END_REGEX.find(attrs)?.groupValues?.getOrNull(1)
            val durRaw = TTML_DUR_REGEX.find(attrs)?.groupValues?.getOrNull(1)
            val startMs = parseTtmlTimeMs(beginRaw)
            val endMs = when {
                endRaw != null -> parseTtmlTimeMs(endRaw)
                durRaw != null && startMs >= 0L -> {
                    val durMs = parseTtmlTimeMs(durRaw)
                    if (durMs > 0L) startMs + durMs else -1L
                }
                else -> -1L
            }
            val cleaned = body
                .replace(TTML_BR_REGEX, "\n")
                .replace(HTML_TAG_REGEX, "")
                .let(::decodeXmlEntities)
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n")
                .trim()
            if (startMs >= 0L && endMs > startMs && cleaned.isNotEmpty()) {
                cues.add(SubtitleCue(startMs = startMs, endMs = endMs, text = cleaned))
            }
        }
        return cues
    }

    private fun decodeXmlEntities(text: String): String {
        if (!text.contains('&')) return text
        return text
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
    }

    /**
     * Looks up active cue(s) at [playbackPositionMs] applying [offsetMs].
     * Positive [offsetMs] makes subtitles appear later; negative makes them appear earlier.
     */
    fun findActiveText(
        cues: List<SubtitleCue>,
        playbackPositionMs: Long,
        offsetMs: Long
    ): String {
        if (cues.isEmpty()) return ""
        val targetMs = playbackPositionMs - offsetMs
        if (targetMs < 0L) return ""

        // Binary search to find first cue whose startMs <= targetMs nearby
        var low = 0
        var high = cues.lastIndex
        var candidate = 0
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (cues[mid].startMs <= targetMs) {
                candidate = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }

        // Check small neighborhood around candidate for overlapping cues
        val startScan = (candidate - 4).coerceAtLeast(0)
        val endScan = (candidate + 2).coerceAtMost(cues.lastIndex)
        var builder: StringBuilder? = null
        for (idx in startScan..endScan) {
            val cue = cues[idx]
            if (targetMs in cue.startMs..cue.endMs) {
                if (builder == null) {
                    builder = StringBuilder(cue.text)
                } else {
                    builder.append('\n').append(cue.text)
                }
            }
        }
        return builder?.toString().orEmpty()
    }

    private fun parseTtmlTimeMs(raw: String): Long {
        val clean = raw.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return -1L
        // Offset time forms like "12.5s", "1500ms", "1.2m", "0.5h"
        if (!clean.contains(':')) {
            return runCatching {
                when {
                    clean.endsWith("ms") -> clean.removeSuffix("ms").toDouble().toLong()
                    clean.endsWith('s') -> (clean.removeSuffix("s").toDouble() * 1000.0).toLong()
                    clean.endsWith('m') -> (clean.removeSuffix("m").toDouble() * 60_000.0).toLong()
                    clean.endsWith('h') -> (clean.removeSuffix("h").toDouble() * 3_600_000.0).toLong()
                    else -> -1L
                }
            }.getOrDefault(-1L)
        }
        // Clock time form HH:MM:SS:ff (convert frame component assuming 25 fps fallback)
        val colonParts = clean.split(':')
        if (colonParts.size == 4) {
            return runCatching {
                val h = colonParts[0].toLong()
                val m = colonParts[1].toLong()
                val s = colonParts[2].toLong()
                val frames = colonParts[3].substringBefore('.').toLong()
                val ms = (frames * 40L).coerceIn(0L, 999L)
                (((h * 60L) + m) * 60L + s) * 1000L + ms
            }.getOrDefault(-1L)
        }
        return parseTimestampMs(clean)
    }

    private fun parseTimestampMs(raw: String): Long {
        val clean = raw.trim().replace(',', '.')
        val parts = clean.split(':')
        return runCatching {
            when (parts.size) {
                3 -> {
                    val h = parts[0].toLong()
                    val m = parts[1].toLong()
                    val secParts = parts[2].split('.')
                    val s = secParts[0].toLong()
                    val ms = secParts.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
                    (((h * 60L) + m) * 60L + s) * 1000L + ms
                }
                2 -> {
                    val m = parts[0].toLong()
                    val secParts = parts[1].split('.')
                    val s = secParts[0].toLong()
                    val ms = secParts.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
                    (m * 60L + s) * 1000L + ms
                }
                else -> -1L
            }
        }.getOrDefault(-1L)
    }

    fun formatOffsetLabel(offsetMs: Long): String {
        if (offsetMs == 0L) return "0.0 s"
        val sec = offsetMs / 1000.0
        val sign = if (offsetMs > 0L) "+" else ""
        return String.format(Locale.getDefault(), "%s%.2f s", sign, sec)
    }
}
