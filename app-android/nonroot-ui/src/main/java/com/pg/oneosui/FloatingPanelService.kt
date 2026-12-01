package com.pg.oneosui

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class FloatingPanelService : Service() {
    private lateinit var manager: WindowManager
    private var panel: View? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        removePanel()
        showPanel()
        return START_NOT_STICKY
    }

    private fun showPanel() {
        val profile = UiProfiles.get(this)
        manager = getSystemService(WINDOW_SERVICE) as WindowManager
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = rounded(profile.surface, profile.radius, profile.accent, 1)
            elevation = dp(18).toFloat()
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = TextView(this).apply {
            text = profile.name.uppercase()
            textSize = 13f
            letterSpacing = 0.12f
            setTextColor(profile.accent)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, dp(8), dp(12))
        }
        val close = TextView(this).apply {
            text = "✕"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, 0, dp(12))
            setOnClickListener { stopSelf() }
        }
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(close)
        shell.addView(header)

        val time = TextView(this).apply {
            text = "10:08"
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        shell.addView(time)
        shell.addView(text("OneOS floating controls", 12f, muted()))

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(sectionTitle("QUICK CONTROLS", profile.accent))
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        controls.addView(control("Internet", "Wi-Fi settings", profile) { openSettings(Settings.ACTION_WIFI_SETTINGS) }, weighted())
        controls.addView(control("Bluetooth", "Connection settings", profile) { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }, weighted())
        content.addView(controls)
        val secondRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        secondRow.addView(control("Display", "Screen settings", profile) { openSettings(Settings.ACTION_DISPLAY_SETTINGS) }, weighted())
        secondRow.addView(control("Sound", "Audio settings", profile) { openSettings(Settings.ACTION_SOUND_SETTINGS) }, weighted())
        content.addView(secondRow)

        content.addView(sectionTitle("NOTIFICATIONS", profile.accent))
        val count = OneOsNotificationListener.notificationCount
        content.addView(text(
            if (count == 0) "No active notifications detected. Enable notification access to show a count here."
            else "$count active notification(s) on your device.",
            13f, Color.WHITE
        ).apply {
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = rounded(profile.background, profile.radius / 2, Color.TRANSPARENT, 0)
        })
        content.addView(actionRow("Open notification settings", profile) {
            openSettings(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        })

        content.addView(sectionTitle("SWITCH INTERFACE", profile.accent))
        UiProfiles.all.forEach { item ->
            val selected = item.id == profile.id
            content.addView(actionRow(
                (if (selected) "✓  " else "") + item.name,
                profile,
                item.accent
            ) {
                getSharedPreferences("oneos_ui", 0).edit().putString("profile", item.id).apply()
                showPanelAgain()
            })
        }
        content.addView(text(
            "These controls open Android settings. Android does not allow a regular app to silently toggle protected radios or replace the native System UI.",
            11f, muted()
        ).apply { setPadding(0, dp(14), 0, 0) })

        scroll.addView(content)
        shell.addView(scroll, LinearLayout.LayoutParams(-1, dp(390)))

        val windowParams = WindowManager.LayoutParams(
            dp(330), WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(90)
        }
        var startX = 0f
        var startY = 0f
        var initialX = 0
        var initialY = 0
        heading.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY
                    initialX = windowParams.x; initialY = windowParams.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    windowParams.x = initialX - (event.rawX - startX).toInt()
                    windowParams.y = initialY + (event.rawY - startY).toInt()
                    try { manager.updateViewLayout(shell, windowParams) } catch (_: Exception) {}
                    true
                }
                else -> false
            }
        }
        panel = shell
        params = windowParams
        manager.addView(shell, windowParams)
    }

    private fun showPanelAgain() {
        removePanel()
        showPanel()
    }

    private fun removePanel() {
        panel?.let { try { manager.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun control(title: String, subtitle: String, profile: UiProfile, click: () -> Unit) =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(13), dp(8), dp(13))
            background = rounded(profile.background, profile.radius / 2, profile.accent, 1)
            addView(text(title, 14f, Color.WHITE, true))
            addView(text(subtitle, 10f, muted()).apply { setPadding(0, dp(4), 0, 0) })
            isClickable = true
            setOnClickListener { click() }
        }

    private fun actionRow(title: String, profile: UiProfile, color: Int = Color.WHITE, click: () -> Unit) =
        TextView(this).apply {
            text = title + "   ›"
            textSize = 13f
            setTextColor(color)
            setPadding(dp(10), dp(12), dp(8), dp(12))
            background = rounded(profile.background, profile.radius / 2, Color.TRANSPARENT, 0)
            isClickable = true
            setOnClickListener { click() }
        }

    private fun sectionTitle(value: String, color: Int) = text(value, 10f, color, true).apply {
        letterSpacing = 0.14f
        setPadding(0, dp(17), 0, dp(8))
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun rounded(color: Int, radius: Int, stroke: Int, strokeWidth: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeWidth > 0) setStroke(dp(strokeWidth), stroke)
        }

    private fun weighted() = LinearLayout.LayoutParams(0, -2, 1f).apply {
        marginEnd = dp(6)
        bottomMargin = dp(6)
    }

    private fun muted() = 0xFFB5BCC8.toInt()
    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    override fun onDestroy() {
        removePanel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
