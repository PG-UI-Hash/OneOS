package com.pg.oneosui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val background = Color.rgb(16, 18, 15)
    private val surface = Color.rgb(30, 34, 28)
    private val accent = Color.rgb(185, 243, 106)
    private lateinit var notificationSummary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(24))
            setBackgroundColor(background)
        }
        root.addView(text("ONEOS", 13f, accent, true).apply { letterSpacing = .22f })
        root.addView(text("Your phone.\nYour interface.", 34f, Color.WHITE, true).apply {
            setPadding(0, dp(24), 0, dp(8))
        })
        root.addView(text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), 14f, 0xFFB8BDB2.toInt(), false))
        root.addView(section("AT A GLANCE"))
        val systemCard = card()
        systemCard.addView(text("SYSTEM", 11f, accent, true))
        systemCard.addView(text("Running on One UI", 20f, Color.WHITE, true).apply { setPadding(0, dp(8), 0, dp(4)) })
        systemCard.addView(text("OneOS UI is a companion interface. Your Samsung system remains untouched.", 13f, 0xFFB8BDB2.toInt(), false))
        root.addView(systemCard)
        root.addView(section("NOTIFICATIONS"))
        val notificationCard = card()
        notificationSummary = text("Notification access is not enabled.", 14f, Color.WHITE, false)
        notificationCard.addView(notificationSummary)
        notificationCard.addView(action("Configure notification access") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        root.addView(notificationCard)
        root.addView(section("QUICK ACCESS"))
        val quickCard = card()
        quickCard.addView(text("Add the OneOS UI tile from your Quick Settings editor to open this dashboard quickly.", 13f, 0xFFB8BDB2.toInt(), false))
        quickCard.addView(action("Open Quick Settings settings") {
            startActivity(Intent(Settings.ACTION_QUICK_SETTINGS_SETTINGS))
        })
        root.addView(quickCard)
        root.addView(section("BOUNDARIES"))
        root.addView(text(
            "This app does not use root, modify boot images, replace SystemUI, or alter firmware. Android reserves the real status bar, lock screen and notification shade for the operating system. OneOS UI provides its own dashboard and user-authorised integrations.",
            13f, 0xFFB8BDB2.toInt(), false
        ))
        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        root.addView(text("ONEOS UI  •  NON-ROOT EDITION 0.1.0", 10f, 0xFF747B70.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        })
        setContentView(root)
        updateNotificationSummary()
    }

    override fun onResume() {
        super.onResume()
        if (::notificationSummary.isInitialized) updateNotificationSummary()
    }

    private fun updateNotificationSummary() {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
            ?.contains(packageName) == true
        notificationSummary.text = if (enabled) {
            "Notification access enabled • " + OneOsNotificationListener.notificationCount + " active notifications detected."
        } else {
            "Notification access is off. Enable it only if you want OneOS UI to display notification counts."
        }
    }

    private fun section(label: String) = text(label, 11f, accent, true).apply {
        setPadding(dp(2), dp(25), 0, dp(10))
        letterSpacing = .12f
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(16), dp(17), dp(14))
        setBackgroundColor(surface)
    }.also {
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(2)
        it.layoutParams = params
    }
    private fun action(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 13f
        setTextColor(accent)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(17), 0, dp(2))
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }
    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setLineSpacing(dp(3).toFloat(), 1f)
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
