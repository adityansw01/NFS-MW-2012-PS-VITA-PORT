package com.example.nfsmwandroid

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** Lightweight placeholder renderer. This is not the original NFS game renderer. */
class GameRenderer : GLSurfaceView.Renderer {
    private var program = 0
    private var positionHandle = -1
    private var colorHandle = -1
    private var matrixHandle = -1
    private val projection = FloatArray(16)
    private val vertexBuffer: FloatBuffer = ByteBuffer
        .allocateDirect(6 * 3 * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()

    @Volatile private var steeringInput = 0f
    @Volatile private var throttleInput = 0f
    private var carX = 0f
    private var speed = 0f
    private var lastFrameNanos = 0L
    private var nativePhysicsAvailable = false

    private val vertexShader = """
        attribute vec4 aPosition;
        uniform mat4 uMatrix;
        void main() { gl_Position = uMatrix * aPosition; }
    """.trimIndent()

    private val fragmentShader = """
        precision mediump float;
        uniform vec4 uColor;
        void main() { gl_FragColor = uColor; }
    """.trimIndent()

    fun setInput(steering: Float, throttle: Float) {
        steeringInput = steering.coerceIn(-1f, 1f)
        throttleInput = throttle.coerceIn(0f, 1f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.07f, 0.08f, 0.10f, 1f)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        program = createProgram(vertexShader, fragmentShader)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        matrixHandle = GLES20.glGetUniformLocation(program, "uMatrix")
        check(positionHandle >= 0 && colorHandle >= 0 && matrixHandle >= 0) {
            "Required shader attribute/uniform was not found"
        }

        nativePhysicsAvailable = try {
            NativeBridge.reset()
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        }
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val safeHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, width, safeHeight)
        val aspect = width.toFloat() / safeHeight.toFloat()
        Matrix.orthoM(projection, 0, -aspect, aspect, -1f, 1f, -1f, 1f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val deltaSeconds = ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrameNanos = now

        if (nativePhysicsAvailable) {
            NativeBridge.step(steeringInput, throttleInput, deltaSeconds)
            speed = (NativeBridge.getSpeed() / 55f).coerceIn(0f, 1f)
            carX = (NativeBridge.getLateral() / 4f * 0.68f).coerceIn(-0.68f, 0.68f)
        } else {
            speed = (speed + throttleInput * deltaSeconds * 0.7f -
                (if (throttleInput == 0f) deltaSeconds * 0.35f else 0f)).coerceIn(0f, 1f)
            carX = (carX + steeringInput * deltaSeconds * (0.25f + speed * 0.5f))
                .coerceIn(-0.68f, 0.68f)
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Simple geometric placeholder scene; no original game assets are loaded.
        drawRect(-0.62f, -1f, 0.62f, 1f, 0.19f, 0.20f, 0.22f)
        drawRect(-0.012f, -1f, 0.012f, 1f, 0.80f, 0.80f, 0.75f)
        drawRect(-0.42f, -1f, -0.40f, 1f, 0.70f, 0.70f, 0.68f)
        drawRect(0.40f, -1f, 0.42f, 1f, 0.70f, 0.70f, 0.68f)
        drawRect(carX - 0.13f, -0.62f, carX + 0.13f, -0.30f, 0.78f, 0.12f, 0.08f)
        drawRect(carX - 0.075f, -0.52f, carX + 0.075f, -0.34f, 0.13f, 0.17f, 0.20f)
    }

    private fun drawRect(
        left: Float, bottom: Float, right: Float, top: Float,
        red: Float, green: Float, blue: Float
    ) {
        val vertices = floatArrayOf(
            left, bottom, 0f, right, bottom, 0f, left, top, 0f,
            left, top, 0f, right, bottom, 0f, right, top, 0f
        )
        vertexBuffer.clear()
        vertexBuffer.put(vertices)
        vertexBuffer.position(0)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, projection, 0)
        GLES20.glUniform4f(colorHandle, red, green, blue, 1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun createProgram(vertexSource: String, fragmentSource: String): Int {
        fun compileShader(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                val log = GLES20.glGetShaderInfoLog(shader)
                GLES20.glDeleteShader(shader)
                error("Shader compilation failed: $log")
            }
            return shader
        }

        val vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val linkedProgram = GLES20.glCreateProgram()
        GLES20.glAttachShader(linkedProgram, vertex)
        GLES20.glAttachShader(linkedProgram, fragment)
        GLES20.glLinkProgram(linkedProgram)

        val status = IntArray(1)
        GLES20.glGetProgramiv(linkedProgram, GLES20.GL_LINK_STATUS, status, 0)
        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)
        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(linkedProgram)
            GLES20.glDeleteProgram(linkedProgram)
            error("Shader program link failed: $log")
        }
        return linkedProgram
    }
}
