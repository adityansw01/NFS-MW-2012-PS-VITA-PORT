package com.example.nfsmwandroid

import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import android.view.WindowManager

class MainActivity : Activity() {
    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        val root = FrameLayout(this)
        gameView = GameView()
        root.addView(gameView, FrameLayout.LayoutParams(-1, -1))
        val hud = TextView(this).apply {
            text = "NFS MW ANDROID • PROTOTYPE\nLeft/right: steer • Lower screen: accelerate"
            textSize = 12f
            setTextColor(Color.WHITE)
            setBackgroundColor(0x77000000)
            setPadding(18, 12, 18, 12)
        }
        root.addView(hud, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        setContentView(root)
    }

    override fun onPause() { super.onPause(); gameView.onPause() }
    override fun onResume() { super.onResume(); gameView.onResume() }

    inner class GameView : GLSurfaceView(this@MainActivity) {
        private val gameRenderer = GameRenderer()
        init {
            setEGLContextClientVersion(2)
            setRenderer(gameRenderer)
            renderMode = RENDERMODE_CONTINUOUSLY
            preserveEGLContextOnPause = false
        }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            val w = width.toFloat().coerceAtLeast(1f)
            val h = height.toFloat().coerceAtLeast(1f)
            val steering = when {
                event.x < w * 0.34f -> -1f
                event.x > w * 0.66f -> 1f
                else -> 0f
            }
            val throttle = if (event.y > h * 0.52f) 1f else 0f
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    queueEvent { gameRenderer.setInput(steering, throttle) }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    queueEvent { gameRenderer.setInput(0f, 0f) }
            }
            return true
        }
    }
}
