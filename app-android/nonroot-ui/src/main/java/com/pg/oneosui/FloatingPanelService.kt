package com.pg.oneosui

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class FloatingPanelService : Service() {
    private lateinit var manager: WindowManager
    private var panel: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (panel == null) showPanel()
        return START_NOT_STICKY
    }

    private fun showPanel() {
        val profile = UiProfiles.get(this)
        manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            setBackgroundColor(profile.surface)
            elevation = dp(12).toFloat()
        }
        val heading = TextView(this).apply {
            text = profile.name.uppercase() + "   •   ONEOS"
            textSize = 12f
            setTextColor(profile.accent)
            setPadding(0, 0, 0, dp(12))
        }
        container.addView(heading)
        container.addView(item("Quick settings") { openSettings(android.provider.Settings.ACTION_SETTINGS) })
        container.addView(item("Wi-Fi & connectivity") { openSettings(android.provider.Settings.ACTION_WIFI_SETTINGS) })
        container.addView(item("Sound & display") { openSettings(android.provider.Settings.ACTION_SOUND_SETTINGS) })
        container.addView(item("Close panel") { stopSelf() })
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(14)
            y = dp(110)
        }
        var startX = 0f
        var startY = 0f
        var initialX = 0
        var initialY = 0
        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY
                    initialX = params.x; initialY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX - (event.rawX - startX).toInt()
                    params.y = initialY + (event.rawY - startY).toInt()
                    manager.updateViewLayout(container, params)
                    true
                }
                else -> false
            }
        }
        panel = container
        manager.addView(container, params)
    }

    private fun item(title: String, action: () -> Unit) = TextView(this).apply {
        text = title
        textSize = 14f
        setTextColor(Color.WHITE)
        setPadding(0, dp(11), dp(8), dp(11))
        isClickable = true
        setOnClickListener { action() }
    }

    private fun openSettings(action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        stopSelf()
    }

    override fun onDestroy() {
        panel?.let { try { manager.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
