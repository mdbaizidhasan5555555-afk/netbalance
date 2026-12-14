package com.baizid.netbalance

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Small floating bubble showing live download / upload speed over other apps. */
class FloatingService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var job: Job? = null
    private var windowManager: WindowManager? = null
    private var bubble: TextView? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val view = TextView(this).apply {
            text = "↓ 0 KB/s\n↑ 0 KB/s"
            setTextColor(Color.WHITE)
            textSize = 12f
            setPadding(24, 14, 24, 14)
            background = GradientDrawable().apply {
                cornerRadius = 28f
                setColor(Color.argb(200, 20, 24, 32))
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 200
        }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX - (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    windowManager?.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }
        windowManager?.addView(view, params)
        bubble = view

        job = scope.launch {
            var lastRx = Prefs.mobileRx()
            var lastTx = Prefs.mobileTx()
            while (true) {
                delay(1000)
                val rx = Prefs.mobileRx()
                val tx = Prefs.mobileTx()
                val down = (rx - lastRx).coerceAtLeast(0)
                val up = (tx - lastTx).coerceAtLeast(0)
                lastRx = rx
                lastTx = tx
                bubble?.text = "↓ ${formatSpeed(down)}\n↑ ${formatSpeed(up)}"
            }
        }
    }

    override fun onDestroy() {
        job?.cancel()
        bubble?.let { windowManager?.removeView(it) }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            context.startService(Intent(context, FloatingService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingService::class.java))
        }
    }
}
