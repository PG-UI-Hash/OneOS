package com.pg.oneosui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

data class UiProfile(val id: String, val name: String, val subtitle: String, val background: Int, val surface: Int, val accent: Int, val radius: Int)

object UiProfiles {
    val all = listOf(
        UiProfile("nothing", "NothingOS", "Monochrome • dot-matrix • minimal", Color.rgb(12,12,12), Color.rgb(34,34,34), Color.WHITE, 18),
        UiProfile("hyper", "HyperOS", "Xiaomi-inspired • vivid • rounded", Color.rgb(17,22,34), Color.rgb(35,45,65), Color.rgb(100,190,255), 24),
        UiProfile("pixel", "PixelOS", "Material-inspired • adaptive colour", Color.rgb(25,27,36), Color.rgb(47,51,65), Color.rgb(190,180,255), 28),
        UiProfile("origin", "OriginOS", "Cards • widgets • layered surfaces", Color.rgb(17,25,38), Color.rgb(35,52,72), Color.rgb(105,210,195), 22),
        UiProfile("oxygen", "OxygenOS", "Clean • crisp • restrained", Color.rgb(15,19,27), Color.rgb(35,43,57), Color.rgb(235,85,75), 16),
        UiProfile("color", "ColorOS", "Soft gradients • rounded controls", Color.rgb(27,20,35), Color.rgb(49,37,61), Color.rgb(205,145,255), 26)
    )
    fun get(context: android.content.Context): UiProfile {
        val id = context.getSharedPreferences("oneos_ui", 0).getString("profile", "nothing")
        return all.firstOrNull { it.id == id } ?: all.first()
    }
}

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var preview: LinearLayout
    private lateinit var selectedLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::root.isInitialized) render()
    }

    private fun render() {
        val profile = UiProfiles.get(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(profile.background)
        }
        root.addView(label("ONEOS UI", 12f, profile.accent, true))
        root.addView(label("Six interfaces.\nOne Android phone.", 32f, Color.WHITE, true).apply {
            setPadding(0, dp(20), 0, dp(8))
        })
        root.addView(label("Choose a visual profile. Your device's actual OS stays intact.", 14f, 0xFFB8BEC9.toInt(), false))
        root.addView(label("SELECT INTERFACE", 11f, profile.accent, true).apply { setPadding(0, dp(28), 0, dp(10)) })
        UiProfiles.all.forEach { item ->
            val isSelected = item.id == profile.id
            val button = card(item).apply {
                addView(label(item.name + if (isSelected) "   ✓" else "", 18f, Color.WHITE, true))
                addView(label(item.subtitle, 12f, 0xFFBEC5D0.toInt(), false).apply { setPadding(0, dp(5), 0, 0) })
                setOnClickListener {
                    getSharedPreferences("oneos_ui", 0).edit().putString("profile", item.id).apply()
                    render()
                }
            }
            root.addView(button)
        }
        root.addView(label("LIVE FLOATING PANEL", 11f, profile.accent, true).apply { setPadding(0, dp(24), 0, dp(10)) })
        preview = card(profile)
        preview.addView(label(profile.name.uppercase(), 11f, profile.accent, true))
        preview.addView(label("10:08     •     Wi-Fi     •     Battery", 18f, Color.WHITE, true).apply { setPadding(0, dp(12), 0, dp(5)) })
        preview.addView(label("Your quick panel preview adapts to the selected profile.", 13f, 0xFFBEC5D0.toInt(), false))
        root.addView(preview)
        root.addView(action("Launch floating panel", profile) { launchFloatingPanel() })
        root.addView(action("Grant overlay permission", profile) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        root.addView(action("Notification access settings", profile) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        root.addView(label(
            "Compatibility note: these are OneOS-created visual experiences, not official ROMs. Android does not let an ordinary app replace Samsung System UI, the secure lock screen, or native notification shade. Floating panels work over apps only after you grant overlay permission.",
            12f, 0xFFB8BEC9.toInt(), false
        ).apply { setPadding(0, dp(24), 0, 0) })
        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        root.addView(label("ONEOS UI • NON-ROOT • SIX PROFILES", 10f, 0xFF858D9A.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        })
        window.statusBarColor = profile.background
        window.navigationBarColor = profile.background
        setContentView(root)
    }

    private fun launchFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startService(Intent(this, FloatingPanelService::class.java))
    }

    private fun card(profile: UiProfile) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(15), dp(17), dp(15))
        setBackgroundColor(profile.surface)
        isClickable = true
        isFocusable = true
        val p = LinearLayout.LayoutParams(-1, -2)
        p.bottomMargin = dp(9)
        layoutParams = p
    }

    private fun action(title: String, profile: UiProfile, click: () -> Unit) = TextView(this).apply {
        text = title + "   ›"
        textSize = 14f
        setTextColor(profile.accent)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(4), dp(15), dp(4), dp(15))
        isClickable = true
        isFocusable = true
        setOnClickListener { click() }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
