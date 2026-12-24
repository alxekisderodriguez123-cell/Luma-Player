package com.xanderai.lumaplayer.studio.engine

import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.Matrix
import com.xanderai.lumaplayer.studio.model.StudioVisualAdjustments
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.abs

internal object StudioColorShaderSpec {

    private const val VERTEX_SHADER = """
        attribute vec2 aPosition;
        attribute vec2 aTexCoord;
        uniform mat4 uTexMatrix;
        uniform vec2 uScale;
        uniform float uFallbackRotRad;
        varying vec2 vTexCoord;

        void main() {
            vec2 scaledPos = vec2(aPosition.x * uScale.x, aPosition.y * uScale.y);
            gl_Position = vec4(scaledPos, 0.0, 1.0);

            vec2 centered = aTexCoord - vec2(0.5, 0.5);
            float c = cos(uFallbackRotRad);
            float s = sin(uFallbackRotRad);
            vec2 rotatedTc = vec2(
                centered.x * c - centered.y * s,
                centered.x * s + centered.y * c
            ) + vec2(0.5, 0.5);

            vTexCoord = (uTexMatrix * vec4(rotatedTc, 0.0, 1.0)).xy;
        }
    """

    private const val FRAGMENT_SHADER = """
        #extension GL_OES_EGL_image_external : require
        precision mediump float;

        uniform samplerExternalOES sTexture;
        uniform float uBrightness;
        uniform float uContrast;
        uniform float uSaturation;
        uniform float uTemperature;
        uniform int uFilterMode;
        uniform float uTimeSec;
        uniform vec2 uTexelSize;

        varying vec2 vTexCoord;

        vec3 applyColorGrade(vec3 c) {
            // Brightness
            c += vec3(uBrightness);
            // Contrast around mid-gray
            c = (c - vec3(0.5)) * uContrast + vec3(0.5);
            // Saturation
            float luma = dot(c, vec3(0.299, 0.587, 0.114));
            c = mix(vec3(luma), c, uSaturation);
            // Temperature (-1 cool .. +1 warm)
            c.r += uTemperature * 0.12;
            c.g += uTemperature * 0.03;
            c.b -= uTemperature * 0.12;
            return clamp(c, 0.0, 1.0);
        }

        void main() {
            vec3 color;

            if (uFilterMode == 5) {
                // GLITCH_RGB: subtle horizontal scanline + chromatic split
                float band = sin(vTexCoord.y * 120.0 + uTimeSec * 14.0);
                float shift = (0.0055 + 0.0035 * band) * (0.65 + 0.35 * sin(uTimeSec * 7.0));
                float r = texture2D(sTexture, vec2(clamp(vTexCoord.x + shift, 0.0, 1.0), vTexCoord.y)).r;
                float g = texture2D(sTexture, vTexCoord).g;
                float b = texture2D(sTexture, vec2(clamp(vTexCoord.x - shift, 0.0, 1.0), vTexCoord.y)).b;
                color = vec3(r, g, b);
                if (band > 0.92) {
                    color *= 0.88;
                }
            } else if (uFilterMode == 6) {
                // SOFT_BLUR: crisp 9-tap separable-style Gaussian kernel
                vec2 stepUv = uTexelSize * 2.6;
                vec3 sum = texture2D(sTexture, vTexCoord).rgb * 0.24;
                sum += texture2D(sTexture, clamp(vTexCoord + vec2(stepUv.x, 0.0), 0.0, 1.0)).rgb * 0.12;
                sum += texture2D(sTexture, clamp(vTexCoord - vec2(stepUv.x, 0.0), 0.0, 1.0)).rgb * 0.12;
                sum += texture2D(sTexture, clamp(vTexCoord + vec2(0.0, stepUv.y), 0.0, 1.0)).rgb * 0.12;
                sum += texture2D(sTexture, clamp(vTexCoord - vec2(0.0, stepUv.y), 0.0, 1.0)).rgb * 0.12;
                sum += texture2D(sTexture, clamp(vTexCoord + vec2(stepUv.x, stepUv.y), 0.0, 1.0)).rgb * 0.07;
                sum += texture2D(sTexture, clamp(vTexCoord + vec2(-stepUv.x, stepUv.y), 0.0, 1.0)).rgb * 0.07;
                sum += texture2D(sTexture, clamp(vTexCoord + vec2(stepUv.x, -stepUv.y), 0.0, 1.0)).rgb * 0.07;
                sum += texture2D(sTexture, clamp(vTexCoord - vec2(stepUv.x, stepUv.y), 0.0, 1.0)).rgb * 0.07;
                color = sum;
            } else {
                color = texture2D(sTexture, vTexCoord).rgb;
            }

            color = applyColorGrade(color);

            if (uFilterMode == 1) {
                // Black & White
                float gray = dot(color, vec3(0.299, 0.587, 0.114));
                color = vec3(gray);
            } else if (uFilterMode == 2) {
                // Sepia
                color = vec3(
                    dot(color, vec3(0.393, 0.769, 0.189)),
                    dot(color, vec3(0.349, 0.686, 0.168)),
                    dot(color, vec3(0.272, 0.534, 0.131))
                );
            } else if (uFilterMode == 3) {
                // Vintage warm film + soft vignette
                color = vec3(
                    color.r * 1.06 + 0.03,
                    color.g * 0.99 + 0.015,
                    color.b * 0.84 + 0.02
                );
                float dist = distance(vTexCoord, vec2(0.5, 0.5));
                color *= smoothstep(0.95, 0.35, dist) * 0.32 + 0.68;
            } else if (uFilterMode == 4) {
                // Cool Cinema teal/blue shadow grade
                color = vec3(
                    color.r * 0.92,
                    color.g * 1.01,
                    color.b * 1.12 + 0.02
                );
            }

            gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
        }
    """

    private val FULL_QUAD_VERTICES = floatArrayOf(
        -1f, -1f, 0f, 0f,
        1f, -1f, 1f, 0f,
        -1f, 1f, 0f, 1f,
        1f, 1f, 1f, 1f
    )

    class ProgramHandle {
        private var programId: Int = 0
        private var aPositionLoc: Int = -1
        private var aTexCoordLoc: Int = -1
        private var uTexMatrixLoc: Int = -1
        private var uScaleLoc: Int = -1
        private var uFallbackRotRadLoc: Int = -1
        private var uBrightnessLoc: Int = -1
        private var uContrastLoc: Int = -1
        private var uSaturationLoc: Int = -1
        private var uTemperatureLoc: Int = -1
        private var uFilterModeLoc: Int = -1
        private var uTimeSecLoc: Int = -1
        private var uTexelSizeLoc: Int = -1

        private val vertexBuffer: FloatBuffer = ByteBuffer
            .allocateDirect(FULL_QUAD_VERTICES.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(FULL_QUAD_VERTICES)
                position(0)
            }

        private val identityMatrix = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }

        fun init(): Boolean {
            val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
            val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
            if (vs == 0 || fs == 0) return false

            val prog = GLES20.glCreateProgram()
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
            GLES20.glDeleteShader(vs)
            GLES20.glDeleteShader(fs)
            if (linkStatus[0] == 0) {
                GLES20.glDeleteProgram(prog)
                return false
            }

            programId = prog
            aPositionLoc = GLES20.glGetAttribLocation(prog, "aPosition")
            aTexCoordLoc = GLES20.glGetAttribLocation(prog, "aTexCoord")
            uTexMatrixLoc = GLES20.glGetUniformLocation(prog, "uTexMatrix")
            uScaleLoc = GLES20.glGetUniformLocation(prog, "uScale")
            uFallbackRotRadLoc = GLES20.glGetUniformLocation(prog, "uFallbackRotRad")
            uBrightnessLoc = GLES20.glGetUniformLocation(prog, "uBrightness")
            uContrastLoc = GLES20.glGetUniformLocation(prog, "uContrast")
            uSaturationLoc = GLES20.glGetUniformLocation(prog, "uSaturation")
            uTemperatureLoc = GLES20.glGetUniformLocation(prog, "uTemperature")
            uFilterModeLoc = GLES20.glGetUniformLocation(prog, "uFilterMode")
            uTimeSecLoc = GLES20.glGetUniformLocation(prog, "uTimeSec")
            uTexelSizeLoc = GLES20.glGetUniformLocation(prog, "uTexelSize")
            return true
        }

        fun createOesTexture(): Int {
            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            val texId = textures[0]
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texId)
            GLES20.glTexParameterf(
                GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                GLES20.GL_TEXTURE_MIN_FILTER,
                GLES20.GL_LINEAR.toFloat()
            )
            GLES20.glTexParameterf(
                GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                GLES20.GL_TEXTURE_MAG_FILTER,
                GLES20.GL_LINEAR.toFloat()
            )
            GLES20.glTexParameteri(
                GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                GLES20.GL_TEXTURE_WRAP_S,
                GLES20.GL_CLAMP_TO_EDGE
            )
            GLES20.glTexParameteri(
                GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                GLES20.GL_TEXTURE_WRAP_T,
                GLES20.GL_CLAMP_TO_EDGE
            )
            return texId
        }

        fun drawFrame(
            oesTextureId: Int,
            texMatrix: FloatArray?,
            viewportW: Int,
            viewportH: Int,
            videoAspect: Float,
            fallbackRotationDeg: Int,
            adjustments: StudioVisualAdjustments,
            timeSec: Float
        ) {
            if (programId == 0 || viewportW <= 0 || viewportH <= 0) return

            GLES20.glViewport(0, 0, viewportW, viewportH)
            GLES20.glClearColor(0.025f, 0.035f, 0.055f, 1.0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

            GLES20.glUseProgram(programId)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTextureId)

            val matrixToUse = texMatrix ?: identityMatrix
            GLES20.glUniformMatrix4fv(uTexMatrixLoc, 1, false, matrixToUse, 0)

            // Detect whether SurfaceTexture matrix already applies 90/270 rotation
            val stHas90Swap = abs(matrixToUse[0]) < 0.15f && abs(matrixToUse[1]) > 0.5f
            val appliedFallbackRad = if (fallbackRotationDeg % 180 != 0 && !stHas90Swap) {
                Math.toRadians(fallbackRotationDeg.toDouble()).toFloat()
            } else {
                0f
            }
            GLES20.glUniform1f(uFallbackRotRadLoc, appliedFallbackRad)

            val vpAspect = viewportW.toFloat() / viewportH.toFloat()
            val safeVideoAspect = videoAspect.coerceIn(0.25f, 4.0f)
            val scaleX: Float
            val scaleY: Float
            if (safeVideoAspect > vpAspect) {
                scaleX = 1f
                scaleY = vpAspect / safeVideoAspect
            } else {
                scaleX = safeVideoAspect / vpAspect
                scaleY = 1f
            }
            GLES20.glUniform2f(uScaleLoc, scaleX, scaleY)

            GLES20.glUniform1f(uBrightnessLoc, adjustments.brightness)
            GLES20.glUniform1f(uContrastLoc, adjustments.contrast)
            GLES20.glUniform1f(uSaturationLoc, adjustments.saturation)
            GLES20.glUniform1f(uTemperatureLoc, adjustments.temperature)
            GLES20.glUniform1i(uFilterModeLoc, adjustments.filter.shaderMode)
            GLES20.glUniform1f(uTimeSecLoc, timeSec)
            GLES20.glUniform2f(
                uTexelSizeLoc,
                1f / viewportW.coerceAtLeast(1),
                1f / viewportH.coerceAtLeast(1)
            )

            vertexBuffer.position(0)
            GLES20.glEnableVertexAttribArray(aPositionLoc)
            GLES20.glVertexAttribPointer(aPositionLoc, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)

            vertexBuffer.position(2)
            GLES20.glEnableVertexAttribArray(aTexCoordLoc)
            GLES20.glVertexAttribPointer(aTexCoordLoc, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            GLES20.glDisableVertexAttribArray(aPositionLoc)
            GLES20.glDisableVertexAttribArray(aTexCoordLoc)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, 0)
        }

        fun release(oesTextureId: Int) {
            if (oesTextureId != 0) {
                GLES20.glDeleteTextures(1, intArrayOf(oesTextureId), 0)
            }
            if (programId != 0) {
                GLES20.glDeleteProgram(programId)
                programId = 0
            }
        }

        private fun compileShader(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            if (shader == 0) return 0
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                GLES20.glDeleteShader(shader)
                return 0
            }
            return shader
        }
    }
}
