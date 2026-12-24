package com.xanderai.lumaplayer.studio.engine

import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.os.Handler
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.xanderai.lumaplayer.studio.model.StudioFilterPreset
import com.xanderai.lumaplayer.studio.model.StudioVisualAdjustments
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun StudioGlPreviewView(
    adjustments: StudioVisualAdjustments,
    videoAspectRatio: Float,
    fallbackRotationDeg: Int,
    onVideoSurfaceAvailable: (Surface?) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestSurfaceCallback = rememberUpdatedState(onVideoSurfaceAvailable)
    val renderer = remember {
        StudioGlTextureRenderer { surface ->
            latestSurfaceCallback.value(surface)
        }
    }

    LaunchedEffect(adjustments, videoAspectRatio, fallbackRotationDeg) {
        renderer.updateRenderParams(
            adjustments = adjustments,
            videoAspect = videoAspectRatio,
            rotationDeg = fallbackRotationDeg
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            latestSurfaceCallback.value(null)
            renderer.stop()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                        renderer.start(st, width, height)
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                        renderer.updateViewport(width, height)
                    }

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        latestSurfaceCallback.value(null)
                        renderer.stop()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
            }
        }
    )
}

private class StudioGlTextureRenderer(
    private val onDecoderSurfaceChanged: (Surface?) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Object()
    private val running = AtomicBoolean(false)
    private var thread: Thread? = null

    @Volatile private var viewportW: Int = 1
    @Volatile private var viewportH: Int = 1
    @Volatile private var adjustments: StudioVisualAdjustments = StudioVisualAdjustments.DEFAULT
    @Volatile private var videoAspect: Float = 16f / 9f
    @Volatile private var rotationDeg: Int = 0
    @Volatile private var framePending: Boolean = true
    @Volatile private var redrawPending: Boolean = true

    fun start(outputTexture: SurfaceTexture, width: Int, height: Int) {
        stop()
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        running.set(true)
        thread = Thread({ renderLoop(outputTexture) }, "AureoStudioGlPreview").apply {
            start()
        }
    }

    fun updateViewport(width: Int, height: Int) {
        synchronized(lock) {
            viewportW = width.coerceAtLeast(1)
            viewportH = height.coerceAtLeast(1)
            redrawPending = true
            lock.notifyAll()
        }
    }

    fun updateRenderParams(
        adjustments: StudioVisualAdjustments,
        videoAspect: Float,
        rotationDeg: Int
    ) {
        synchronized(lock) {
            this.adjustments = adjustments
            this.videoAspect = videoAspect
            this.rotationDeg = rotationDeg
            redrawPending = true
            lock.notifyAll()
        }
    }

    fun stop() {
        running.set(false)
        synchronized(lock) {
            lock.notifyAll()
        }
        val t = thread
        thread = null
        if (t != null && t != Thread.currentThread()) {
            runCatching { t.join(700L) }
        }
    }

    private fun renderLoop(outputTexture: SurfaceTexture) {
        var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        var shader: StudioColorShaderSpec.ProgramHandle? = null
        var oesTexId = 0
        var decoderSurfaceTexture: SurfaceTexture? = null
        var decoderSurface: Surface? = null

        try {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay == EGL14.EGL_NO_DISPLAY) return
            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) return

            val configAttribs = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0) || configs[0] == null) {
                return
            }

            val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)
            if (eglContext == EGL14.EGL_NO_CONTEXT) return

            eglSurface = EGL14.eglCreateWindowSurface(
                eglDisplay,
                configs[0],
                outputTexture,
                intArrayOf(EGL14.EGL_NONE),
                0
            )
            if (eglSurface == EGL14.EGL_NO_SURFACE) return

            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) return

            val prog = StudioColorShaderSpec.ProgramHandle()
            if (!prog.init()) return
            shader = prog

            oesTexId = prog.createOesTexture()
            val inputSt = SurfaceTexture(oesTexId)
            decoderSurfaceTexture = inputSt
            val surf = Surface(inputSt)
            decoderSurface = surf

            inputSt.setOnFrameAvailableListener {
                synchronized(lock) {
                    framePending = true
                    lock.notifyAll()
                }
            }

            mainHandler.post {
                if (running.get()) {
                    onDecoderSurfaceChanged(surf)
                }
            }

            val texMatrix = FloatArray(16)
            val startNanos = System.nanoTime()

            while (running.get()) {
                val shouldUpdateTex: Boolean
                val shouldRedraw: Boolean
                val curAdj = adjustments
                val glitchActive = curAdj.filter == StudioFilterPreset.GLITCH_RGB

                synchronized(lock) {
                    while (running.get() && !framePending && !redrawPending && !glitchActive) {
                        lock.wait(250L)
                    }
                    shouldUpdateTex = framePending
                    shouldRedraw = framePending || redrawPending || glitchActive
                    framePending = false
                    redrawPending = false
                }

                if (!running.get()) break

                if (shouldUpdateTex) {
                    runCatching {
                        inputSt.updateTexImage()
                        inputSt.getTransformMatrix(texMatrix)
                    }
                }

                if (shouldRedraw) {
                    val elapsedSec = (System.nanoTime() - startNanos) / 1_000_000_000f
                    prog.drawFrame(
                        oesTextureId = oesTexId,
                        texMatrix = texMatrix,
                        viewportW = viewportW,
                        viewportH = viewportH,
                        videoAspect = videoAspect,
                        fallbackRotationDeg = rotationDeg,
                        adjustments = curAdj,
                        timeSec = elapsedSec
                    )
                    EGL14.eglSwapBuffers(eglDisplay, eglSurface)
                    if (glitchActive) {
                        Thread.sleep(45L)
                    }
                }
            }
        } catch (_: Throwable) {
            // Safe exit on surface destruction
        } finally {
            mainHandler.post { onDecoderSurfaceChanged(null) }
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
        }
    }
}
