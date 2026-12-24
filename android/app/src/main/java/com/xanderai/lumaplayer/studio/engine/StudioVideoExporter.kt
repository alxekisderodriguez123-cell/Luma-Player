package com.xanderai.lumaplayer.studio.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.SurfaceTexture
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaScannerConnection
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.os.StatFs
import android.provider.MediaStore
import android.view.Surface
import com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioExportState
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.studio.model.StudioTimelineMath
import com.xanderai.lumaplayer.studio.model.StudioVisualAdjustments
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioVideoExporter(
    private val context: Context,
    private val notifier: StudioNotifier,
    private val onLibraryRefreshRequested: () -> Unit
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val exportActive = AtomicBoolean(false)
    private var currentJob: Job? = null

    private val _exportState = MutableStateFlow<StudioExportState>(StudioExportState.Idle)
    val exportState: StateFlow<StudioExportState> = _exportState.asStateFlow()

    fun resetStateIfTerminal() {
        val st = _exportState.value
        if (st is StudioExportState.Completed || st is StudioExportState.Cancelled || st is StudioExportState.Error) {
            _exportState.value = StudioExportState.Idle
        }
    }

    fun cancelExport() {
        currentJob?.cancel()
    }

    fun startExport(project: StudioProject): Boolean {
        if (project.clips.isEmpty()) {
            _exportState.value = StudioExportState.Error("Agrega al menos un clip de vídeo antes de exportar.")
            return false
        }
        if (!exportActive.compareAndSet(false, true)) {
            return false
        }

        val outputName = buildUniqueFileName()
        val totalClips = project.clips.size
        _exportState.value = StudioExportState.Exporting(
            progress = 0.01f,
            stageLabel = "Preparando exportación...",
            clipIndex = 0,
            totalClips = totalClips,
            outputName = outputName
        )

        currentJob = scope.launch {
            val workDir = File(appContext.cacheDir, "aureo_studio_export_${System.currentTimeMillis()}")
            val tempVideoFile = File(workDir, "video_pass.mp4")
            val tempAudioFile = File(workDir, "audio_pass.m4a")
            var createdMediaUri: Uri? = null

            try {
                workDir.mkdirs()

                // 1. Validate readable sources
                for ((idx, clip) in project.clips.withIndex()) {
                    ensureActive()
                    if (!isUriReadable(clip.sourceUri)) {
                        throw IllegalStateException("El clip ${idx + 1} («${clip.title}») no está disponible en el dispositivo.")
                    }
                }
                val audioItem = project.audioTrack
                if (audioItem != null && !audioItem.muted && audioItem.volume > 0.01f && !isUriReadable(audioItem.sourceUri)) {
                    throw IllegalStateException("La pista de música «${audioItem.title}» ya no es accesible.")
                }

                // 2. Check free storage space cleanly before encoding
                val totalDurationMs = StudioTimelineMath.totalDurationMs(project.clips).coerceAtLeast(500L)
                val videoBitrate = project.exportConfig.resolveVideoBitrateBps()
                val estBytes = (((totalDurationMs / 1000.0) * ((videoBitrate + 192_000) / 8.0)) * 2.3).toLong() + 48L * 1024L * 1024L
                val availBytes = availableSpaceBytes(appContext.cacheDir)
                if (availBytes in 1 until estBytes) {
                    val needMb = (estBytes / (1024L * 1024L)).coerceAtLeast(1L)
                    throw IllegalStateException("Espacio insuficiente en almacenamiento (se requieren ~$needMb MB libres).")
                }

                // 3. Video Pass (0.04 .. 0.68)
                val (outW, outH) = project.exportConfig.resolveOutputDimensions(project.clips.firstOrNull())
                val fps = project.exportConfig.fps.fps
                transcodeVideoPass(
                    clips = project.clips,
                    adjustments = project.adjustments,
                    outW = outW,
                    outH = outH,
                    fps = fps,
                    bitrateBps = videoBitrate,
                    outFile = tempVideoFile,
                    outputName = outputName
                ) { frac, clipIdx ->
                    ensureActive()
                    val mapped = (0.04f + frac.coerceIn(0f, 1f) * 0.64f)
                    _exportState.value = StudioExportState.Exporting(
                        progress = mapped,
                        stageLabel = "Renderizando vídeo (clip ${clipIdx + 1}/$totalClips)...",
                        clipIndex = clipIdx,
                        totalClips = totalClips,
                        outputName = outputName
                    )
                }

                ensureActive()

                // 4. Audio Pass (0.68 .. 0.90)
                val hasAudioTrackOutput = encodeMixedAudioPass(
                    clips = project.clips,
                    music = project.audioTrack,
                    totalDurationMs = totalDurationMs,
                    outFile = tempAudioFile
                ) { frac ->
                    ensureActive()
                    _exportState.value = StudioExportState.Exporting(
                        progress = 0.68f + frac.coerceIn(0f, 1f) * 0.22f,
                        stageLabel = "Mezclando pistas de audio...",
                        clipIndex = totalClips - 1,
                        totalClips = totalClips,
                        outputName = outputName
                    )
                }

                ensureActive()

                // 5. Final Mux & Publish to MediaStore Movies/AureoStudio (0.90 .. 1.00)
                _exportState.value = StudioExportState.Exporting(
                    progress = 0.92f,
                    stageLabel = "Guardando MP4 en Movies/AureoStudio...",
                    clipIndex = totalClips - 1,
                    totalClips = totalClips,
                    outputName = outputName
                )

                val (publishedUri, finalName, finalBytes) = publishMuxedMp4(
                    videoFile = tempVideoFile,
                    audioFile = if (hasAudioTrackOutput && tempAudioFile.exists() && tempAudioFile.length() > 0L) tempAudioFile else null,
                    requestedFileName = outputName
                ) { uri -> createdMediaUri = uri }

                onLibraryRefreshRequested()
                notifier.postExportCompleted(finalName)

                _exportState.value = StudioExportState.Completed(
                    outputUri = publishedUri,
                    displayName = finalName,
                    fileSizeBytes = finalBytes
                )
            } catch (_: CancellationException) {
                cleanupAbortedMediaStoreUri(createdMediaUri)
                _exportState.value = StudioExportState.Cancelled
            } catch (t: Throwable) {
                cleanupAbortedMediaStoreUri(createdMediaUri)
                val msg = t.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo completar la exportación local del vídeo."
                _exportState.value = StudioExportState.Error(msg)
            } finally {
                runCatching { workDir.deleteRecursively() }
                exportActive.set(false)
            }
        }
        return true
    }

    private fun transcodeVideoPass(
        clips: List<StudioClip>,
        adjustments: StudioVisualAdjustments,
        outW: Int,
        outH: Int,
        fps: Int,
        bitrateBps: Int,
        outFile: File,
        outputName: String,
        onProgress: (Float, Int) -> Unit
    ) {
        val totalEffectiveMs = StudioTimelineMath.totalDurationMs(clips).coerceAtLeast(1L)

        val encoderFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, outW, outH).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrateBps)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var muxerTrackIdx = -1

        var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        var shader: StudioColorShaderSpec.ProgramHandle? = null
        var oesTexId = 0
        var decoderSurfaceTexture: SurfaceTexture? = null
        var decoderSurface: Surface? = null
        var encoderInputSurface: Surface? = null
        val frameWaiterThread = HandlerThread("AureoStudioExportFrameWaiter").apply { start() }

        try {
            encoder.configure(encoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoderInputSurface = encoder.createInputSurface()
            encoder.start()

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            // EGL14 setup targeting MediaCodec encoder surface
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            check(eglDisplay != EGL14.EGL_NO_DISPLAY) { "No se pudo inicializar EGLDisplay." }
            val version = IntArray(2)
            check(EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) { "Error inicializando EGL14." }

            val eglRecordableAndroid = 0x3142
            val configAttribs = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                eglRecordableAndroid, 1,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            check(EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0) && configs[0] != null) {
                "No se encontró configuración EGL compatible para codificación."
            }
            eglContext = EGL14.eglCreateContext(
                eglDisplay,
                configs[0],
                EGL14.EGL_NO_CONTEXT,
                intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE),
                0
            )
            check(eglContext != EGL14.EGL_NO_CONTEXT) { "No se pudo crear contexto EGL." }

            eglSurface = EGL14.eglCreateWindowSurface(
                eglDisplay,
                configs[0],
                encoderInputSurface,
                intArrayOf(EGL14.EGL_NONE),
                0
            )
            check(eglSurface != EGL14.EGL_NO_SURFACE) { "No se pudo crear superficie EGL de codificación." }
            check(EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                "No se pudo activar contexto EGL."
            }

            val prog = StudioColorShaderSpec.ProgramHandle()
            check(prog.init()) { "No se pudo compilar el shader de vídeo." }
            shader = prog
            oesTexId = prog.createOesTexture()

            val frameLock = Object()
            var frameAvailable = false
            val st = SurfaceTexture(oesTexId)
            decoderSurfaceTexture = st
            st.setOnFrameAvailableListener({
                synchronized(frameLock) {
                    frameAvailable = true
                    frameLock.notifyAll()
                }
            }, Handler(frameWaiterThread.looper))
            val decSurf = Surface(st)
            decoderSurface = decSurf

            val texMatrix = FloatArray(16)
            val encoderBufInfo = MediaCodec.BufferInfo()
            var timelineBaseUs = 0L
            var lastEncodedPtsUs = -1_000L
            val minFrameIntervalUs = (1_000_000L / fps.coerceAtLeast(1)) - 2_000L

            for ((clipIndex, clip) in clips.withIndex()) {
                currentJob?.let { if (!it.isActive) throw CancellationException() }
                onProgress(timelineBaseUs.toFloat() / (totalEffectiveMs * 1000f), clipIndex)

                val trimStartUs = clip.safeTrimStartMs * 1000L
                val trimEndUs = clip.safeTrimEndMs * 1000L
                val clipSpeed = clip.safeSpeed
                val videoAspect = (clip.displayWidth.toFloat() / clip.displayHeight.toFloat()).coerceIn(0.25f, 4.0f)

                val extractor = MediaExtractor()
                var decoder: MediaCodec? = null
                try {
                    extractor.setDataSource(appContext, Uri.parse(clip.sourceUri), null)
                    val videoTrack = findTrackIndex(extractor, "video/")
                    if (videoTrack >= 0) {
                        extractor.selectTrack(videoTrack)
                        val trackFormat = extractor.getTrackFormat(videoTrack)
                        val mime = trackFormat.getString(MediaFormat.KEY_MIME)
                            ?: throw IllegalStateException("Formato de vídeo no soportado en «${clip.title}».")
                        extractor.seekTo(trimStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

                        decoder = MediaCodec.createDecoderByType(mime)
                        decoder.configure(trackFormat, decSurf, null, 0)
                        decoder.start()

                        val decInfo = MediaCodec.BufferInfo()
                        var extractorDone = false
                        var decoderDone = false
                        var lastRenderedClipPtsUs = Long.MIN_VALUE

                        while (!decoderDone) {
                            currentJob?.let { if (!it.isActive) throw CancellationException() }

                            if (!extractorDone) {
                                val inIdx = decoder.dequeueInputBuffer(10_000L)
                                if (inIdx >= 0) {
                                    val inBuf = decoder.getInputBuffer(inIdx)
                                    val sampleSize = if (inBuf != null) extractor.readSampleData(inBuf, 0) else -1
                                    val sampleTime = extractor.sampleTime
                                    if (sampleSize < 0 || sampleTime > trimEndUs + 250_000L) {
                                        decoder.queueInputBuffer(
                                            inIdx,
                                            0,
                                            0,
                                            0L,
                                            MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                        )
                                        extractorDone = true
                                    } else {
                                        decoder.queueInputBuffer(inIdx, 0, sampleSize, sampleTime, 0)
                                        extractor.advance()
                                    }
                                }
                            }

                            val outIdx = decoder.dequeueOutputBuffer(decInfo, 10_000L)
                            when {
                                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> Unit
                                outIdx >= 0 -> {
                                    val isEos = (decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                                    val ptsUs = decInfo.presentationTimeUs
                                    val inTrimWindow = decInfo.size > 0 && ptsUs in trimStartUs..trimEndUs
                                    val scaledLocalUs = ((ptsUs - trimStartUs).coerceAtLeast(0L) / clipSpeed).toLong()
                                    val targetOutPtsUs = timelineBaseUs + scaledLocalUs
                                    val keepFrameRate = inTrimWindow &&
                                        (lastRenderedClipPtsUs == Long.MIN_VALUE || (targetOutPtsUs - lastRenderedClipPtsUs) >= minFrameIntervalUs)

                                    if (keepFrameRate) {
                                        synchronized(frameLock) { frameAvailable = false }
                                        decoder.releaseOutputBuffer(outIdx, true)

                                        var gotFrame: Boolean
                                        synchronized(frameLock) {
                                            val deadline = System.currentTimeMillis() + 600L
                                            while (!frameAvailable) {
                                                val remain = deadline - System.currentTimeMillis()
                                                if (remain <= 0L) break
                                                frameLock.wait(remain)
                                            }
                                            gotFrame = frameAvailable
                                        }

                                        if (gotFrame) {
                                            st.updateTexImage()
                                            st.getTransformMatrix(texMatrix)
                                            val safePtsUs = max(targetOutPtsUs, lastEncodedPtsUs + 1_000L)
                                            lastEncodedPtsUs = safePtsUs
                                            lastRenderedClipPtsUs = safePtsUs

                                            prog.drawFrame(
                                                oesTextureId = oesTexId,
                                                texMatrix = texMatrix,
                                                viewportW = outW,
                                                viewportH = outH,
                                                videoAspect = videoAspect,
                                                fallbackRotationDeg = clip.rotationDeg,
                                                adjustments = adjustments,
                                                timeSec = safePtsUs / 1_000_000f
                                            )
                                            EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, safePtsUs * 1000L)
                                            EGL14.eglSwapBuffers(eglDisplay, eglSurface)

                                            drainEncoderToMuxer(
                                                encoder = encoder,
                                                bufInfo = encoderBufInfo,
                                                muxer = muxer,
                                                trackIndexRef = muxerTrackIdx,
                                                muxerStartedRef = muxerStarted,
                                                endOfStream = false
                                            ) { newIdx, started ->
                                                muxerTrackIdx = newIdx
                                                muxerStarted = started
                                            }

                                            onProgress(
                                                (safePtsUs.toFloat() / (totalEffectiveMs * 1000f)).coerceIn(0f, 1f),
                                                clipIndex
                                            )
                                        }
                                    } else {
                                        decoder.releaseOutputBuffer(outIdx, false)
                                    }

                                    if (isEos || (decInfo.size > 0 && ptsUs > trimEndUs)) {
                                        decoderDone = true
                                    }
                                }
                            }
                        }
                    }
                } finally {
                    runCatching { decoder?.stop() }
                    runCatching { decoder?.release() }
                    runCatching { extractor.release() }
                }

                timelineBaseUs += clip.effectiveDurationMs * 1000L
            }

            // Finish encoder stream cleanly
            encoder.signalEndOfInputStream()
            drainEncoderToMuxer(
                encoder = encoder,
                bufInfo = encoderBufInfo,
                muxer = muxer,
                trackIndexRef = muxerTrackIdx,
                muxerStartedRef = muxerStarted,
                endOfStream = true
            ) { newIdx, started ->
                muxerTrackIdx = newIdx
                muxerStarted = started
            }
            check(muxerStarted && muxerTrackIdx >= 0) { "No se generaron fotogramas de vídeo válidos ($outputName)." }
        } finally {
            runCatching { decoderSurface?.release() }
            runCatching { decoderSurfaceTexture?.release() }
            runCatching { shader?.release(oesTexId) }
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                runCatching {
                    EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                }
                if (eglSurface != EGL14.EGL_NO_SURFACE) runCatching { EGL14.eglDestroySurface(eglDisplay, eglSurface) }
                if (eglContext != EGL14.EGL_NO_CONTEXT) runCatching { EGL14.eglDestroyContext(eglDisplay, eglContext) }
                runCatching { EGL14.eglTerminate(eglDisplay) }
            }
            runCatching { frameWaiterThread.quitSafely() }
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            runCatching { encoderInputSurface?.release() }
            if (muxerStarted) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    private fun encodeMixedAudioPass(
        clips: List<StudioClip>,
        music: StudioAudioTrackItem?,
        totalDurationMs: Long,
        outFile: File,
        onProgress: (Float) -> Unit
    ): Boolean {
        val targetSampleRate = 44_100
        val targetChannels = 2
        val targetBitrate = 192_000

        val hasAnyClipAudio = clips.any { !it.originalMuted && it.originalVolume > 0.01f && hasTrackOfType(it.sourceUri, "audio/") }
        val musicActive = music != null && !music.muted && music.volume > 0.01f && hasTrackOfType(music.sourceUri, "audio/")

        if (!hasAnyClipAudio && !musicActive) {
            return false
        }

        val aacFormat = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            targetSampleRate,
            targetChannels
        ).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, targetBitrate)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 32 * 1024)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var audioTrackIdx = -1

        val musicReader: StreamingPcmReader? = if (musicActive && music != null) {
            StreamingPcmReader(
                context = appContext,
                uri = Uri.parse(music.sourceUri),
                trimStartMs = music.safeTrimStartMs,
                trimEndMs = music.safeTrimEndMs,
                targetSampleRate = targetSampleRate
            )
        } else null

        val placements = StudioTimelineMath.placements(clips)
        var activeClipIdx = -1
        var activeClipReader: StreamingPcmReader? = null

        try {
            encoder.configure(aacFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val encInfo = MediaCodec.BufferInfo()
            val totalSamples = ((totalDurationMs * targetSampleRate) / 1000L).coerceAtLeast(1L)
            val chunkFrames = 2048
            val mixShorts = ShortArray(chunkFrames * targetChannels)
            val tempShorts = ShortArray(chunkFrames * targetChannels)
            val musicShorts = ShortArray(chunkFrames * targetChannels)
            val pcmByteBuf = ByteBuffer.allocate(chunkFrames * targetChannels * 2).order(ByteOrder.LITTLE_ENDIAN)

            val musicStartSample = if (music != null) (music.timelineOffsetMs.coerceAtLeast(0L) * targetSampleRate) / 1000L else 0L
            val musicEndSample = if (music != null) musicStartSample + (music.effectiveDurationMs * targetSampleRate) / 1000L else 0L

            var cursorSample = 0L
            while (cursorSample < totalSamples) {
                currentJob?.let { if (!it.isActive) throw CancellationException() }

                val framesThisChunk = min(chunkFrames.toLong(), totalSamples - cursorSample).toInt()
                val sampleCount = framesThisChunk * targetChannels
                mixShorts.fill(0, 0, sampleCount)

                val chunkTimelineMs = (cursorSample * 1000L) / targetSampleRate
                val placementIdx = placements.indexOfFirst {
                    chunkTimelineMs >= it.timelineStartMs && chunkTimelineMs < it.timelineEndMs
                }.let { if (it >= 0) it else placements.lastIndex }

                if (placementIdx != activeClipIdx) {
                    activeClipReader?.release()
                    activeClipReader = null
                    activeClipIdx = placementIdx
                    val clip = placements[placementIdx].clip
                    if (!clip.originalMuted && clip.originalVolume > 0.01f && hasTrackOfType(clip.sourceUri, "audio/")) {
                        activeClipReader = StreamingPcmReader(
                            context = appContext,
                            uri = Uri.parse(clip.sourceUri),
                            trimStartMs = clip.safeTrimStartMs,
                            trimEndMs = clip.safeTrimEndMs,
                            targetSampleRate = targetSampleRate
                        )
                    }
                }

                val activeClip = placements[placementIdx].clip
                val origReader = activeClipReader
                if (origReader != null && !activeClip.originalMuted && activeClip.originalVolume > 0.01f) {
                    tempShorts.fill(0, 0, sampleCount)
                    origReader.readStereoFrames(
                        desiredFrames = framesThisChunk,
                        speed = activeClip.safeSpeed,
                        outBuffer = tempShorts
                    )
                    val gain = activeClip.originalVolume.coerceIn(0f, 1.5f)
                    for (i in 0 until sampleCount) {
                        mixShorts[i] = (tempShorts[i] * gain).toInt().coerceIn(-32767, 32767).toShort()
                    }
                }

                if (musicReader != null && music != null && !music.muted && music.volume > 0.01f) {
                    if (cursorSample + framesThisChunk > musicStartSample && cursorSample < musicEndSample) {
                        musicShorts.fill(0, 0, sampleCount)
                        musicReader.readStereoFrames(
                            desiredFrames = framesThisChunk,
                            speed = 1.0f,
                            outBuffer = musicShorts
                        )
                        val mGain = music.volume.coerceIn(0f, 1.5f)
                        for (i in 0 until sampleCount) {
                            val combined = mixShorts[i].toInt() + (musicShorts[i] * mGain).toInt()
                            mixShorts[i] = combined.coerceIn(-32767, 32767).toShort()
                        }
                    }
                }

                // Feed PCM chunk into AAC encoder (may require more than one input buffer if codec buffer is small)
                pcmByteBuf.clear()
                for (i in 0 until sampleCount) {
                    pcmByteBuf.putShort(mixShorts[i])
                }
                pcmByteBuf.flip()

                var offsetBytes = 0
                val totalBytes = sampleCount * 2
                while (offsetBytes < totalBytes) {
                    val inIdx = encoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val encIn = encoder.getInputBuffer(inIdx) ?: break
                        encIn.clear()
                        val chunkCopy = min(encIn.remaining(), totalBytes - offsetBytes)
                        val oldLimit = pcmByteBuf.limit()
                        pcmByteBuf.position(offsetBytes)
                        pcmByteBuf.limit(offsetBytes + chunkCopy)
                        encIn.put(pcmByteBuf)
                        pcmByteBuf.limit(oldLimit)

                        val frameOffset = offsetBytes / 4L
                        val ptsUs = ((cursorSample + frameOffset) * 1_000_000L) / targetSampleRate
                        encoder.queueInputBuffer(inIdx, 0, chunkCopy, ptsUs, 0)
                        offsetBytes += chunkCopy
                    }
                    drainEncoderToMuxer(
                        encoder = encoder,
                        bufInfo = encInfo,
                        muxer = muxer,
                        trackIndexRef = audioTrackIdx,
                        muxerStartedRef = muxerStarted,
                        endOfStream = false
                    ) { newIdx, started ->
                        audioTrackIdx = newIdx
                        muxerStarted = started
                    }
                }

                cursorSample += framesThisChunk
                onProgress((cursorSample.toFloat() / totalSamples.toFloat()).coerceIn(0f, 1f))
            }

            // Signal AAC EOS (drain output while waiting so input buffer acquisition cannot deadlock)
            var eosRetry = 0
            while (eosRetry < 200) {
                val inIdx = encoder.dequeueInputBuffer(10_000L)
                if (inIdx >= 0) {
                    val eosPtsUs = (totalSamples * 1_000_000L) / targetSampleRate
                    encoder.queueInputBuffer(inIdx, 0, 0, eosPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    break
                }
                drainEncoderToMuxer(
                    encoder = encoder,
                    bufInfo = encInfo,
                    muxer = muxer,
                    trackIndexRef = audioTrackIdx,
                    muxerStartedRef = muxerStarted,
                    endOfStream = false
                ) { newIdx, started ->
                    audioTrackIdx = newIdx
                    muxerStarted = started
                }
                eosRetry++
            }
            drainEncoderToMuxer(
                encoder = encoder,
                bufInfo = encInfo,
                muxer = muxer,
                trackIndexRef = audioTrackIdx,
                muxerStartedRef = muxerStarted,
                endOfStream = true
            ) { newIdx, started ->
                audioTrackIdx = newIdx
                muxerStarted = started
            }
            return muxerStarted && audioTrackIdx >= 0
        } finally {
            runCatching { activeClipReader?.release() }
            runCatching { musicReader?.release() }
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            if (muxerStarted) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    private fun drainEncoderToMuxer(
        encoder: MediaCodec,
        bufInfo: MediaCodec.BufferInfo,
        muxer: MediaMuxer?,
        trackIndexRef: Int,
        muxerStartedRef: Boolean,
        endOfStream: Boolean,
        onMuxerState: (Int, Boolean) -> Unit
    ) {
        var curTrackIdx = trackIndexRef
        var curStarted = muxerStartedRef
        val timeoutUs = if (endOfStream) 10_000L else 0L
        var tryAgainCount = 0

        while (true) {
            val outIdx = encoder.dequeueOutputBuffer(bufInfo, timeoutUs)
            when {
                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream || ++tryAgainCount > 300) break
                }
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    tryAgainCount = 0
                    if (!curStarted && muxer != null) {
                        curTrackIdx = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        curStarted = true
                        onMuxerState(curTrackIdx, curStarted)
                    }
                }
                outIdx >= 0 -> {
                    tryAgainCount = 0
                    val outBuf = encoder.getOutputBuffer(outIdx)
                    if (outBuf != null && bufInfo.size > 0 && (bufInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        if (curStarted && muxer != null && curTrackIdx >= 0) {
                            outBuf.position(bufInfo.offset)
                            outBuf.limit(bufInfo.offset + bufInfo.size)
                            muxer.writeSampleData(curTrackIdx, outBuf, bufInfo)
                        }
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((bufInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }

    private fun publishMuxedMp4(
        videoFile: File,
        audioFile: File?,
        requestedFileName: String,
        onUriCreated: (Uri?) -> Unit
    ): Triple<Uri, String, Long> {
        val resolver = appContext.contentResolver
        val vExtractor = MediaExtractor()
        val aExtractor = if (audioFile != null) MediaExtractor() else null
        var finalMuxer: MediaMuxer? = null

        try {
            vExtractor.setDataSource(videoFile.absolutePath)
            val vTrack = findTrackIndex(vExtractor, "video/")
            check(vTrack >= 0) { "La pista de vídeo renderizada está vacía." }
            vExtractor.selectTrack(vTrack)
            val vFormat = vExtractor.getTrackFormat(vTrack)

            var aTrack = -1
            var aFormat: MediaFormat? = null
            if (aExtractor != null && audioFile != null) {
                aExtractor.setDataSource(audioFile.absolutePath)
                aTrack = findTrackIndex(aExtractor, "audio/")
                if (aTrack >= 0) {
                    aExtractor.selectTrack(aTrack)
                    aFormat = aExtractor.getTrackFormat(aTrack)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, requestedFileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AureoStudio")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("No se pudo crear el destino en MediaStore.")
                onUriCreated(itemUri)

                resolver.openFileDescriptor(itemUri, "rw")?.use { pfd ->
                    finalMuxer = MediaMuxer(pfd.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                    val outV = finalMuxer!!.addTrack(vFormat)
                    val outA = aFormat?.let { finalMuxer!!.addTrack(it) } ?: -1
                    finalMuxer!!.start()

                    copyExtractorSamples(vExtractor, finalMuxer!!, outV)
                    if (aExtractor != null && outA >= 0) {
                        copyExtractorSamples(aExtractor, finalMuxer!!, outA)
                    }

                    finalMuxer!!.stop()
                    finalMuxer!!.release()
                    finalMuxer = null
                } ?: throw IllegalStateException("No se pudo abrir el descriptor del vídeo final.")

                val doneValues = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                resolver.update(itemUri, doneValues, null, null)

                val sizeBytes = resolver.openAssetFileDescriptor(itemUri, "r")?.use { it.length }?.coerceAtLeast(0L) ?: 0L
                return Triple(itemUri, requestedFileName, sizeBytes)
            } else {
                @Suppress("DEPRECATION")
                val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                val studioDir = File(moviesDir, "AureoStudio").apply { if (!exists()) mkdirs() }
                var outFile = File(studioDir, requestedFileName)
                if (outFile.exists()) {
                    val base = requestedFileName.substringBeforeLast('.')
                    outFile = File(studioDir, "${base}_${System.currentTimeMillis() % 1000}.mp4")
                }
                finalMuxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                val outV = finalMuxer!!.addTrack(vFormat)
                val outA = aFormat?.let { finalMuxer!!.addTrack(it) } ?: -1
                finalMuxer!!.start()

                copyExtractorSamples(vExtractor, finalMuxer!!, outV)
                if (aExtractor != null && outA >= 0) {
                    copyExtractorSamples(aExtractor, finalMuxer!!, outA)
                }

                finalMuxer!!.stop()
                finalMuxer!!.release()
                finalMuxer = null

                MediaScannerConnection.scanFile(
                    appContext,
                    arrayOf(outFile.absolutePath),
                    arrayOf("video/mp4"),
                    null
                )
                return Triple(Uri.fromFile(outFile), outFile.name, outFile.length())
            }
        } finally {
            runCatching { finalMuxer?.release() }
            runCatching { vExtractor.release() }
            runCatching { aExtractor?.release() }
        }
    }

    private fun copyExtractorSamples(
        extractor: MediaExtractor,
        muxer: MediaMuxer,
        muxTrackIdx: Int
    ) {
        val buf = ByteBuffer.allocateDirect(512 * 1024)
        val info = MediaCodec.BufferInfo()
        var lastPtsUs = -1L
        while (true) {
            buf.clear()
            val sampleSize = extractor.readSampleData(buf, 0)
            if (sampleSize < 0) break
            val ptsUs = max(extractor.sampleTime, lastPtsUs + 1L)
            lastPtsUs = ptsUs
            info.offset = 0
            info.size = sampleSize
            info.presentationTimeUs = ptsUs
            val sampleFlags = extractor.sampleFlags
            var codecFlags = 0
            if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_KEY_FRAME
            }
            if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
                codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
            }
            info.flags = codecFlags
            muxer.writeSampleData(muxTrackIdx, buf, info)
            extractor.advance()
        }
    }

    private fun cleanupAbortedMediaStoreUri(uri: Uri?) {
        if (uri != null && uri.scheme == "content") {
            runCatching { appContext.contentResolver.delete(uri, null, null) }
        }
    }

    private fun findTrackIndex(extractor: MediaExtractor, prefix: String): Int {
        for (i in 0 until extractor.trackCount) {
            val fmt = extractor.getTrackFormat(i)
            val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith(prefix)) return i
        }
        return -1
    }

    private fun hasTrackOfType(uriString: String, prefix: String): Boolean {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(appContext, Uri.parse(uriString), null)
            findTrackIndex(extractor, prefix) >= 0
        } catch (_: Throwable) {
            false
        } finally {
            runCatching { extractor.release() }
        }
    }

    private fun isUriReadable(uriString: String): Boolean {
        if (uriString.isBlank()) return false
        return runCatching {
            appContext.contentResolver.openAssetFileDescriptor(Uri.parse(uriString), "r")?.use { true } ?: false
        }.getOrDefault(false)
    }

    private fun availableSpaceBytes(dir: File): Long {
        return runCatching {
            val stat = StatFs(dir.absolutePath)
            stat.availableBytes
        }.getOrDefault(Long.MAX_VALUE)
    }

    private fun buildUniqueFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return "AureoStudio_$stamp.mp4"
    }

    /**
     * Memory-lightweight streaming PCM decoder & linear speed/rate resampler into 44.1kHz stereo.
     */
    private class StreamingPcmReader(
        private val context: Context,
        uri: Uri,
        trimStartMs: Long,
        trimEndMs: Long,
        private val targetSampleRate: Int
    ) {
        private val extractor = MediaExtractor()
        private var decoder: MediaCodec? = null
        private val trimStartUs = trimStartMs * 1000L
        private val trimEndUs = trimEndMs * 1000L

        private var sourceRate: Int = targetSampleRate
        private var sourceChannels: Int = 2
        private var extractorDone = false
        private var decoderDone = false
        private val decInfo = MediaCodec.BufferInfo()

        private var currentDecodedShorts = ShortArray(0)
        private var currentDecodedFrames = 0
        private var readCursorFrame: Double = 0.0

        init {
            runCatching {
                extractor.setDataSource(context, uri, null)
                var aTrack = -1
                for (i in 0 until extractor.trackCount) {
                    val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: continue
                    if (mime.startsWith("audio/")) {
                        aTrack = i
                        break
                    }
                }
                if (aTrack >= 0) {
                    extractor.selectTrack(aTrack)
                    val fmt = extractor.getTrackFormat(aTrack)
                    val mime = fmt.getString(MediaFormat.KEY_MIME)!!
                    sourceRate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                    sourceChannels = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                    extractor.seekTo(trimStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                    val dec = MediaCodec.createDecoderByType(mime)
                    dec.configure(fmt, null, null, 0)
                    dec.start()
                    decoder = dec
                } else {
                    decoderDone = true
                }
            }.onFailure {
                decoderDone = true
            }
        }

        fun readStereoFrames(
            desiredFrames: Int,
            speed: Float,
            outBuffer: ShortArray
        ) {
            val stepPerOutFrame = (sourceRate.toDouble() * speed.toDouble()) / targetSampleRate.toDouble()
            var written = 0
            while (written < desiredFrames) {
                if (readCursorFrame >= currentDecodedFrames) {
                    if (decoderDone || !pullNextDecodedBlock()) {
                        break
                    }
                }
                val idxFloor = readCursorFrame.toInt().coerceIn(0, max(0, currentDecodedFrames - 1))
                val base = idxFloor * sourceChannels
                val l: Short
                val r: Short
                if (sourceChannels == 1) {
                    l = currentDecodedShorts[base]
                    r = l
                } else if (base + 1 < currentDecodedShorts.size) {
                    l = currentDecodedShorts[base]
                    r = currentDecodedShorts[base + 1]
                } else {
                    break
                }
                val outPos = written * 2
                outBuffer[outPos] = l
                outBuffer[outPos + 1] = r
                written++
                readCursorFrame += stepPerOutFrame
            }
        }

        private fun pullNextDecodedBlock(): Boolean {
            val dec = decoder ?: return false
            var tryAgainCount = 0
            while (!decoderDone) {
                if (!extractorDone) {
                    val inIdx = dec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = dec.getInputBuffer(inIdx)
                        val size = if (inBuf != null) extractor.readSampleData(inBuf, 0) else -1
                        val ptsUs = extractor.sampleTime
                        if (size < 0 || ptsUs > trimEndUs + 250_000L) {
                            dec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            extractorDone = true
                        } else {
                            dec.queueInputBuffer(inIdx, 0, size, ptsUs, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = dec.dequeueOutputBuffer(decInfo, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        if (extractorDone) {
                            tryAgainCount++
                            if (tryAgainCount > 25) return false
                        }
                    }
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val newFmt = dec.outputFormat
                        if (newFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sourceRate = newFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                        }
                        if (newFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            sourceChannels = newFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                        }
                    }
                    outIdx >= 0 -> {
                        val isEos = (decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        val ptsUs = decInfo.presentationTimeUs
                        val buf = dec.getOutputBuffer(outIdx)
                        if (buf != null && decInfo.size > 0 && ptsUs in (trimStartUs - 40_000L)..trimEndUs) {
                            buf.position(decInfo.offset)
                            buf.limit(decInfo.offset + decInfo.size)
                            val shortCount = decInfo.size / 2
                            if (currentDecodedShorts.size < shortCount) {
                                currentDecodedShorts = ShortArray(shortCount)
                            }
                            val prevFrames = currentDecodedFrames
                            buf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(currentDecodedShorts, 0, shortCount)
                            currentDecodedFrames = shortCount / sourceChannels
                            readCursorFrame = if (prevFrames > 0) (readCursorFrame - prevFrames).coerceAtLeast(0.0) else 0.0
                            dec.releaseOutputBuffer(outIdx, false)
                            if (isEos) decoderDone = true
                            if (currentDecodedFrames > 0) return true
                        } else {
                            dec.releaseOutputBuffer(outIdx, false)
                            if (isEos || (decInfo.size > 0 && ptsUs > trimEndUs)) {
                                decoderDone = true
                                return false
                            }
                        }
                    }
                }
            }
            return false
        }

        fun release() {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
        }
    }
}
