package com.xanderai.lumaplayer.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class WidgetSizeBucket(
    val id: String,
    val coverSizePx: Int,
    val coverCornerPx: Float,
    val bgWidthPx: Int,
    val bgHeightPx: Int,
    val bgCornerPx: Float
) {
    COMPACT(
        id = "c",
        coverSizePx = 104,
        coverCornerPx = 18f,
        bgWidthPx = 192,
        bgHeightPx = 68,
        bgCornerPx = 22f
    ),
    MEDIUM(
        id = "m",
        coverSizePx = 160,
        coverCornerPx = 24f,
        bgWidthPx = 224,
        bgHeightPx = 124,
        bgCornerPx = 26f
    ),
    EXPANDED(
        id = "e",
        coverSizePx = 224,
        coverCornerPx = 28f,
        bgWidthPx = 240,
        bgHeightPx = 192,
        bgCornerPx = 26f
    );

    companion object {
        fun resolve(minWidthDp: Int, minHeightDp: Int): WidgetSizeBucket {
            return when {
                minHeightDp >= 168 -> EXPANDED
                minHeightDp >= 96 -> MEDIUM
                else -> COMPACT
            }
        }
    }
}

data class WidgetArtworkBundle(
    val coverBitmap: Bitmap?,
    val backdropBitmap: Bitmap?
)

/**
 * Lightweight, low-memory Dynamic Artwork renderer and two-tier cache for Android home-screen
 * RemoteViews widgets. Designed to stay well under Binder limits and run smoothly on entry-level
 * devices (e.g., Infinix Smart 8 64 GB) without adding dependencies or touching the player engine.
 */
object WidgetArtworkRenderer {

    private const val CACHE_DIR_NAME = "aureo_widget_cache"
    private const val MAX_DISK_CACHE_FILES = 24 // ~12 tracks x (cover + backdrop)
    private const val MAX_MEMORY_CACHE_BYTES = 1_600_000 // ~1.6 MB cap
    private const val BLUR_SAMPLE_SIZE = 40
    private const val NO_ART_CACHE_LIMIT = 64

    private val memoryCache = object : LruCache<String, Bitmap>(MAX_MEMORY_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.allocationByteCount.coerceAtLeast(1)
        }
    }

    private val noArtKeys = object : LinkedHashMap<String, Boolean>(NO_ART_CACHE_LIMIT, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?): Boolean {
            return size > NO_ART_CACHE_LIMIT
        }
    }

    private val waveformCache = LruCache<String, Bitmap>(12)
    private val lock = Any()

    /**
     * Renders a crisp luminous circular cyan audio waveform ring inspired by the horizontal
     * Liquid Glass 2.0 player reference. Pre-composited cleanly into a compact Bitmap so
     * RemoteViews home-screen widgets render smoothly without live GPU shaders or high battery use.
     */
    fun renderCircularWaveformRing(
        sizePx: Int,
        trackSeed: String,
        isPlaying: Boolean
    ): Bitmap? {
        val safeSize = sizePx.coerceIn(72, 220)
        val key = "${safeSize}_${trackSeed.hashCode()}_${if (isPlaying) 1 else 0}"
        synchronized(lock) {
            waveformCache.get(key)?.takeUnless { it.isRecycled }?.let { return it }
        }

        val rendered = runCatching {
            val bmp = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val cx = safeSize / 2f
            val cy = safeSize / 2f
            val outerR = safeSize * 0.43f

            // Deep translucent glass disc interior for crisp cyan contrast
            val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, outerR,
                    intArrayOf(
                        Color.argb(if (isPlaying) 170 else 135, 10, 26, 56),
                        Color.argb(if (isPlaying) 205 else 165, 5, 14, 34),
                        Color.argb(220, 8, 22, 48)
                    ),
                    floatArrayOf(0f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cx, cy, outerR, discPaint)

            // Soft outer cyan-to-violet halo glow
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = safeSize * 0.055f
                color = Color.argb(if (isPlaying) 76 else 42, 74, 226, 255)
            }
            canvas.drawCircle(cx, cy, outerR, glowPaint)

            val midGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = safeSize * 0.028f
                color = Color.argb(if (isPlaying) 138 else 72, 120, 240, 255)
            }
            canvas.drawCircle(cx, cy, outerR, midGlowPaint)

            // Crisp luminous ring rim
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize * 0.014f).coerceAtLeast(1.8f)
                shader = LinearGradient(
                    0f, 0f, safeSize.toFloat(), safeSize.toFloat(),
                    intArrayOf(
                        Color.argb(if (isPlaying) 250 else 170, 175, 248, 255),
                        Color.argb(if (isPlaying) 245 else 155, 78, 224, 255),
                        Color.argb(if (isPlaying) 235 else 145, 148, 124, 255)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cx, cy, outerR, rimPaint)

            // Deterministic smooth acoustic waveform inside the circle
            val seed = abs(trackSeed.ifBlank { "Aureo" }.hashCode())
            val phase = (seed % 37) * 0.21f
            val freq = 3.2f + (seed % 4) * 0.45f
            val waveLeft = cx - outerR * 0.80f
            val waveWidth = outerR * 1.60f
            val maxAmp = outerR * (if (isPlaying) 0.42f else 0.20f)
            val samples = 64

            val wavePath = Path()
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize * 0.008f).coerceAtLeast(1.0f)
                strokeCap = Paint.Cap.ROUND
                color = Color.argb(if (isPlaying) 92 else 52, 118, 242, 255)
            }

            for (i in 0 until samples) {
                val t = i.toFloat() / (samples - 1)
                val x = waveLeft + t * waveWidth
                val env = sin(t * PI).toFloat()
                val mod = sin(t * PI * freq + phase).toFloat() * 0.72f +
                    sin(t * PI * (freq * 2.15f) + phase * 1.4f).toFloat() * 0.28f
                val y = cy + mod * maxAmp * env
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)

                if (i % 2 == 0) {
                    canvas.drawLine(x, cy, x, y, barPaint)
                }
            }

            // Wide soft glow stroke behind waveform curve
            val waveGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize * 0.032f).coerceAtLeast(3.2f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = Color.argb(if (isPlaying) 96 else 48, 86, 232, 255)
            }
            canvas.drawPath(wavePath, waveGlowPaint)

            // Crisp bright cyan-white core waveform curve
            val waveCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize * 0.015f).coerceAtLeast(1.6f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                shader = LinearGradient(
                    waveLeft, cy, waveLeft + waveWidth, cy,
                    intArrayOf(
                        Color.argb(if (isPlaying) 220 else 140, 110, 224, 255),
                        Color.argb(if (isPlaying) 255 else 185, 226, 252, 255),
                        Color.argb(if (isPlaying) 220 else 140, 148, 178, 255)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(wavePath, waveCorePaint)
            bmp
        }.getOrNull()

        if (rendered != null) {
            synchronized(lock) { waveformCache.put(key, rendered) }
        }
        return rendered
    }

    fun computeArtworkKey(artUriString: String?, mediaUriString: String?): String? {
        val raw = when {
            !artUriString.isNullOrBlank() -> "art:$artUriString"
            !mediaUriString.isNullOrBlank() -> "media:$mediaUriString"
            else -> return null
        }
        return sha256Short(raw)
    }

    fun getMemoryCached(
        artworkKey: String?,
        bucket: WidgetSizeBucket
    ): WidgetArtworkBundle? {
        if (artworkKey.isNullOrBlank()) {
            return WidgetArtworkBundle(coverBitmap = null, backdropBitmap = null)
        }
        synchronized(lock) {
            if (noArtKeys.containsKey(artworkKey)) {
                return WidgetArtworkBundle(coverBitmap = null, backdropBitmap = null)
            }
            val cover = memoryCache.get(memKey(artworkKey, bucket, "cov"))?.takeUnless { it.isRecycled }
            val bg = memoryCache.get(memKey(artworkKey, bucket, "bg"))?.takeUnless { it.isRecycled }
            if (cover != null && bg != null) {
                return WidgetArtworkBundle(coverBitmap = cover, backdropBitmap = bg)
            }
        }
        return null
    }

    fun loadOrRender(
        context: Context,
        artUriString: String?,
        mediaUriString: String?,
        bucket: WidgetSizeBucket
    ): WidgetArtworkBundle {
        val artworkKey = computeArtworkKey(artUriString, mediaUriString)
            ?: return WidgetArtworkBundle(coverBitmap = null, backdropBitmap = null)

        getMemoryCached(artworkKey, bucket)?.let { return it }

        val dir = File(context.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
        val coverFile = File(dir, "${artworkKey}_${bucket.id}_cov.png")
        val bgFile = File(dir, "${artworkKey}_${bucket.id}_bg.png")

        // 1. Try disk cache first (no decoding of full original cover or blur work needed)
        val diskCover = decodeCachedPng(coverFile)
        val diskBg = decodeCachedPng(bgFile)
        if (diskCover != null && diskBg != null) {
            touchQuietly(coverFile)
            touchQuietly(bgFile)
            putMemory(artworkKey, bucket, diskCover, diskBg)
            return WidgetArtworkBundle(diskCover, diskBg)
        }
        diskCover?.recycle()
        diskBg?.recycle()

        // 2. Decode downsampled source artwork (safe for low-RAM devices)
        val source = decodeSourceArtwork(
            context = context.applicationContext,
            artUriString = artUriString,
            mediaUriString = mediaUriString,
            targetPx = max(bucket.coverSizePx, 224)
        )

        if (source == null) {
            synchronized(lock) { noArtKeys[artworkKey] = true }
            return WidgetArtworkBundle(coverBitmap = null, backdropBitmap = null)
        }

        val coverRendered = renderRoundedCover(
            source = source,
            sizePx = bucket.coverSizePx,
            cornerRadiusPx = bucket.coverCornerPx
        )
        val bgRendered = renderBlurredBackdrop(
            source = source,
            widthPx = bucket.bgWidthPx,
            heightPx = bucket.bgHeightPx,
            cornerRadiusPx = bucket.bgCornerPx
        )
        if (!source.isRecycled) source.recycle()

        if (coverRendered != null && bgRendered != null) {
            savePng(coverFile, coverRendered)
            savePng(bgFile, bgRendered)
            pruneDiskCache(dir)
            putMemory(artworkKey, bucket, coverRendered, bgRendered)
            return WidgetArtworkBundle(coverRendered, bgRendered)
        }

        coverRendered?.recycle()
        bgRendered?.recycle()
        return WidgetArtworkBundle(coverBitmap = null, backdropBitmap = null)
    }

    private fun putMemory(
        artworkKey: String,
        bucket: WidgetSizeBucket,
        cover: Bitmap,
        bg: Bitmap
    ) {
        synchronized(lock) {
            noArtKeys.remove(artworkKey)
            memoryCache.put(memKey(artworkKey, bucket, "cov"), cover)
            memoryCache.put(memKey(artworkKey, bucket, "bg"), bg)
        }
    }

    private fun memKey(artworkKey: String, bucket: WidgetSizeBucket, kind: String): String {
        return "${artworkKey}_${bucket.id}_$kind"
    }

    private fun decodeCachedPng(file: File): Bitmap? {
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            )
        }.getOrNull()
    }

    private fun savePng(dest: File, bitmap: Bitmap) {
        runCatching {
            FileOutputStream(dest).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
            }
        }
    }

    private fun touchQuietly(file: File) {
        runCatching { file.setLastModified(System.currentTimeMillis()) }
    }

    private fun pruneDiskCache(dir: File) {
        runCatching {
            val files = dir.listFiles()?.filter { it.isFile } ?: return
            if (files.size <= MAX_DISK_CACHE_FILES) return
            files.sortedBy { it.lastModified() }
                .take(files.size - MAX_DISK_CACHE_FILES)
                .forEach { it.delete() }
        }
    }

    private fun decodeSourceArtwork(
        context: Context,
        artUriString: String?,
        mediaUriString: String?,
        targetPx: Int
    ): Bitmap? {
        if (!artUriString.isNullOrBlank()) {
            val artUri = runCatching { Uri.parse(artUriString) }.getOrNull()
            if (artUri != null) {
                val scheme = artUri.scheme?.lowercase().orEmpty()
                when (scheme) {
                    "file" -> {
                        val path = artUri.path
                        if (!path.isNullOrBlank()) {
                            decodeSampledFile(path, targetPx)?.let { return it }
                        }
                    }
                    "content" -> {
                        val mime = runCatching { context.contentResolver.getType(artUri) }.getOrNull().orEmpty()
                        if (mime.startsWith("video/")) {
                            decodeVideoThumbnail(context, artUri, targetPx)?.let { return it }
                        } else {
                            decodeSampledContentUri(context, artUri, targetPx)?.let { return it }
                            decodeVideoThumbnail(context, artUri, targetPx)?.let { return it }
                        }
                    }
                    // Skip remote HTTP fetches in AppWidget to stay local-first, offline-safe, and low-battery.
                }
            }
        }

        if (!mediaUriString.isNullOrBlank()) {
            val mediaUri = runCatching { Uri.parse(mediaUriString) }.getOrNull()
            if (mediaUri != null && mediaUri.scheme.equals("content", ignoreCase = true)) {
                decodeEmbeddedAudioArt(context, mediaUri, targetPx)?.let { return it }
                val mime = runCatching { context.contentResolver.getType(mediaUri) }.getOrNull().orEmpty()
                if (mime.startsWith("video/")) {
                    decodeVideoThumbnail(context, mediaUri, targetPx)?.let { return it }
                }
            }
        }

        return null
    }

    private fun decodeSampledFile(path: String, targetPx: Int): Bitmap? {
        val file = File(path)
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetPx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    private fun decodeSampledContentUri(context: Context, uri: Uri, targetPx: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return null
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetPx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }.getOrNull()
    }

    private fun decodeEmbeddedAudioArt(context: Context, mediaUri: Uri, targetPx: Int): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, mediaUri)
            val bytes = retriever.embeddedPicture ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetPx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodeVideoThumbnail(context: Context, videoUri: Uri, targetPx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val thumb = runCatching {
                context.contentResolver.loadThumbnail(videoUri, Size(targetPx, targetPx), null)
            }.getOrNull()
            if (thumb != null) return thumb
        }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, videoUri)
            retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, targetPx: Int): Int {
        var inSampleSize = 1
        val minDim = min(width, height)
        if (minDim > targetPx) {
            val halfMin = minDim / 2
            while (halfMin / inSampleSize >= targetPx) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun renderRoundedCover(
        source: Bitmap,
        sizePx: Int,
        cornerRadiusPx: Float
    ): Bitmap? {
        return runCatching {
            val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)

            val srcW = source.width.toFloat().coerceAtLeast(1f)
            val srcH = source.height.toFloat().coerceAtLeast(1f)
            val scale = max(sizePx / srcW, sizePx / srcH)
            val dx = (sizePx - srcW * scale) * 0.5f
            val dy = (sizePx - srcH * scale) * 0.5f

            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            val shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(matrix)
            }
            val rect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
            val artPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.shader = shader
            }
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, artPaint)

            // Crisp Liquid Glass 2.0 specular rim around the cover
            val inset = 1.2f
            val borderRect = RectF(inset, inset, sizePx - inset, sizePx - inset)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.0f
                this.shader = LinearGradient(
                    0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                    intArrayOf(
                        Color.argb(185, 255, 255, 255),
                        Color.argb(90, 128, 232, 255),
                        Color.argb(135, 168, 130, 255)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(borderRect, cornerRadiusPx - inset, cornerRadiusPx - inset, borderPaint)
            out
        }.getOrNull()
    }

    private fun renderBlurredBackdrop(
        source: Bitmap,
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float
    ): Bitmap? {
        return runCatching {
            // Downscale to tiny buffer before blurring: super fast (< 0.5 ms on budget CPUs)
            val tinyW = BLUR_SAMPLE_SIZE
            val tinyH = max(24, (BLUR_SAMPLE_SIZE * heightPx.toFloat() / widthPx.toFloat()).roundToInt())
            val cropRatio = widthPx.toFloat() / heightPx.toFloat()
            val srcW = source.width
            val srcH = source.height
            val srcRatio = srcW.toFloat() / srcH.toFloat()

            val cropped = if (srcRatio > cropRatio) {
                val targetW = (srcH * cropRatio).roundToInt().coerceIn(1, srcW)
                val x = ((srcW - targetW) / 2).coerceAtLeast(0)
                Bitmap.createBitmap(source, x, 0, targetW, srcH)
            } else {
                val targetH = (srcW / cropRatio).roundToInt().coerceIn(1, srcH)
                val y = ((srcH - targetH) / 2).coerceAtLeast(0)
                Bitmap.createBitmap(source, 0, y, srcW, targetH)
            }

            val tiny = Bitmap.createScaledBitmap(cropped, tinyW, tinyH, true)
            if (cropped !== source && !cropped.isRecycled) cropped.recycle()

            val blurred = fastBoxBlurAndTint(tiny, radius = 4, passes = 2)
            if (tiny !== blurred && !tiny.isRecycled) tiny.recycle()

            val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)

            val scaleX = widthPx.toFloat() / blurred.width.toFloat()
            val scaleY = heightPx.toFloat() / blurred.height.toFloat()
            val matrix = Matrix().apply { setScale(scaleX, scaleY) }
            val shader = BitmapShader(blurred, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(matrix)
            }
            val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.shader = shader
            }
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, bgPaint)

            if (!blurred.isRecycled) blurred.recycle()
            out
        }.getOrNull()
    }

    /**
     * Pure-Kotlin separable box blur run on a tiny (~40x24..40x32) buffer.
     * Slightly boosts saturation and dims luminance for a vibrant yet legible Liquid Glass backdrop.
     */
    private fun fastBoxBlurAndTint(src: Bitmap, radius: Int, passes: Int): Bitmap {
        val w = src.width
        val h = src.height
        val size = w * h
        var curr = IntArray(size)
        var temp = IntArray(size)
        src.getPixels(curr, 0, w, 0, 0, w, h)

        val window = radius * 2 + 1
        repeat(passes) {
            // Horizontal pass
            for (y in 0 until h) {
                val rowOffset = y * w
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (dx in -radius..radius) {
                    val x = dx.coerceIn(0, w - 1)
                    val p = curr[rowOffset + x]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                for (x in 0 until w) {
                    temp[rowOffset + x] = Color.rgb(rSum / window, gSum / window, bSum / window)
                    val outX = (x - radius).coerceIn(0, w - 1)
                    val inX = (x + radius + 1).coerceIn(0, w - 1)
                    val pOut = curr[rowOffset + outX]
                    val pIn = curr[rowOffset + inX]
                    rSum += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
                    gSum += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
                    bSum += (pIn and 0xFF) - (pOut and 0xFF)
                }
            }
            // Vertical pass
            for (x in 0 until w) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (dy in -radius..radius) {
                    val y = dy.coerceIn(0, h - 1)
                    val p = temp[y * w + x]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                for (y in 0 until h) {
                    curr[y * w + x] = Color.rgb(rSum / window, gSum / window, bSum / window)
                    val outY = (y - radius).coerceIn(0, h - 1)
                    val inY = (y + radius + 1).coerceIn(0, h - 1)
                    val pOut = temp[outY * w + x]
                    val pIn = temp[inY * w + x]
                    rSum += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
                    gSum += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
                    bSum += (pIn and 0xFF) - (pOut and 0xFF)
                }
            }
        }

        // Gentle saturation enrichment + legibility dim
        val hsv = FloatArray(3)
        for (i in 0 until size) {
            Color.colorToHSV(curr[i], hsv)
            hsv[1] = (hsv[1] * 1.22f).coerceIn(0f, 0.92f)
            hsv[2] = (hsv[2] * 0.62f).coerceIn(0.08f, 0.66f)
            curr[i] = Color.HSVToColor(hsv)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(curr, 0, w, 0, 0, w, h)
        return out
    }

    private fun sha256Short(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        val hex = StringBuilder(16)
        for (i in 0 until 8) {
            val b = digest[i].toInt() and 0xFF
            if (b < 0x10) hex.append('0')
            hex.append(b.toString(16))
        }
        return hex.toString()
    }
}
