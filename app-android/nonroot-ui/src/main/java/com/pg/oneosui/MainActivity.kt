package com.pg.oneosui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

data class UiProfile(
    val id: String, val name: String, val subtitle: String,
    val background: Int, val surface: Int, val accent: Int, val radius: Int
)

object UiProfiles {
    val all = listOf(
        UiProfile("nothing", "NothingOS", "Monochrome / dot-matrix / minimal", Color.rgb(12,12,12), Color.rgb(34,34,34), Color.WHITE, 18),
        UiProfile("hyper", "HyperOS", "Vivid accents / rounded control cards", Color.rgb(17,22,34), Color.rgb(35,45,65), Color.rgb(100,190,255), 24),
        UiProfile("pixel", "PixelOS", "Material-inspired / adaptive colour", Color.rgb(25,27,36), Color.rgb(47,51,65), Color.rgb(190,180,255), 28),
        UiProfile("origin", "OriginOS", "Layered cards / widget-led layout", Color.rgb(17,25,38), Color.rgb(35,52,72), Color.rgb(105,210,195), 22),
        UiProfile("oxygen", "OxygenOS", "Clean spacing / crisp contrast", Color.rgb(15,19,27), Color.rgb(35,43,57), Color.rgb(235,85,75), 16),
        UiProfile("color", "ColorOS", "Soft colour / rounded surfaces", Color.rgb(27,20,35), Color.rgb(49,37,61), Color.rgb(205,145,255), 26),
        UiProfile("ios", "iOS", "Cupertino-inspired / translucent glass / widgets", Color.rgb(17,25,42), Color.rgb(42,57,78), Color.rgb(130,190,255), 30),
        UiProfile("oneui", "One UI", "Samsung-inspired / calm spacing / rounded panels", Color.rgb(13,22,39), Color.rgb(31,47,70), Color.rgb(115,180,255), 25),
        UiProfile("original", "Original", "Return EightOS to the Galaxy's original Samsung-style look", Color.rgb(18,24,34), Color.rgb(38,48,64), Color.rgb(125,185,255), 22)
    )

    fun get(context: android.content.Context): UiProfile {
        val id = context.getSharedPreferences("oneos_ui", 0).getString("profile", "nothing")
        return all.firstOrNull { it.id == id } ?: all.first()
    }
}

class MainActivity : Activity() {
    private lateinit var page: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::page.isInitialized) render()
    }

    private fun render() {
        val profile = UiProfiles.get(this)
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(25), dp(22), dp(28))
            setBackgroundColor(profile.background)
        }
        page.addView(label("EIGHTOS  /  UI STUDIO", 11f, profile.accent, true))
        page.addView(label("Eight interfaces.\nOne Android phone.", 32f, Color.WHITE, true).apply {
            setPadding(0, dp(17), 0, dp(8))
        })
        page.addView(label("Pick a visual profile. Original restores EightOS to a Samsung-style look; your installed operating system remains unchanged.", 14f, muted(), false))
        page.addView(section("ACTIVE PROFILE", profile.accent))
        page.addView(profilePreview(profile))
        page.addView(section("CHOOSE YOUR INTERFACE", profile.accent))

        UiProfiles.all.forEach { item ->
            val selected = item.id == profile.id
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(15), dp(14), dp(15), dp(14))
                background = rounded(item.surface, item.radius, if (selected) item.accent else Color.TRANSPARENT, if (selected) 1 else 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    getSharedPreferences("oneos_ui", 0).edit().putString("profile", item.id).apply()
                    render()
                }
            }
            val swatch = View(this@MainActivity).apply {
                background = rounded(item.accent, item.radius / 2, Color.TRANSPARENT, 0)
            }
            tile.addView(swatch, LinearLayout.LayoutParams(dp(9), dp(38)))
            val labels = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), 0, 0, 0)
                addView(label(item.name, 16f, Color.WHITE, true))
                addView(label(item.subtitle, 11f, muted(), false).apply { setPadding(0, dp(4), 0, 0) })
            }
            tile.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            tile.addView(label(if (selected) "SELECTED" else "›", 10f, item.accent, true))
            val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
            page.addView(tile, lp)
        }

        page.addView(section("LOCK SCREEN EXPERIENCE", profile.accent))
        page.addView(label("Preview a lock-screen design inspired by the selected profile. This is an in-app preview and does not replace Android's secure keyguard.", 13f, muted(), false))
        page.addView(action("Preview ${profile.name} lock screen", profile) {
            startActivity(Intent(this, LockScreenPreviewActivity::class.java))
        })

        page.addView(section("FLOATING SYSTEM UI", profile.accent))
        page.addView(label("Open a movable panel styled with the selected profile. It includes shortcuts to Android settings and an optional notification count.", 13f, muted(), false))
        page.addView(action("Launch floating panel", profile) { launchFloatingPanel() })
        page.addView(action("Grant display-over-apps permission", profile) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        page.addView(action("Configure notification access", profile) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        page.addView(section("WHAT THIS APP CAN AND CANNOT DO", profile.accent))
        page.addView(label(
            "EightOS provides nine app-level visual profiles, including Original, which returns the app's appearance to a Samsung-style Galaxy profile. It does not install or contain the official NothingOS, HyperOS, PixelOS, OriginOS, OxygenOS, ColorOS, iOS or One UI operating systems. Android's native Samsung System UI, secure lock screen and notification shade remain unchanged. Floating panels are overlays, not system replacements.",
            12f, muted(), false
        ))
        page.addView(label("EIGHTOS  •  NON-ROOT  •  NINE PROFILES", 10f, 0xFF858D9A.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(28), 0, 0)
        })
        page.addView(label("By Pratham Tech", 9f, 0xFF68717F.toInt(), false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, 0)
            letterSpacing = 0.04f
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(page)
        }
        window.statusBarColor = profile.background
        window.navigationBarColor = profile.background
        setContentView(scroll)
    }

    private fun profilePreview(profile: UiProfile) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(profile.surface, profile.radius, profile.accent, 1)
        addView(label(profile.name.uppercase(), 10f, profile.accent, true))
        addView(label("10:08", 34f, Color.WHITE, true).apply { setPadding(0, dp(10), 0, 0) })
        addView(label("Tuesday  •  Wi-Fi connected  •  82% battery", 11f, muted(), false).apply {
            setPadding(0, dp(3), 0, dp(14))
        })
        val row = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("Internet", "Bluetooth", "Focus").forEach { value ->
            val chip = label(value, 11f, Color.WHITE, true).apply {
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(11), dp(10), dp(11))
                background = rounded(profile.background, profile.radius / 2, Color.TRANSPARENT, 0)
            }
            row.addView(chip, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(5) })
        }
        addView(row)
    }

    private fun section(value: String, color: Int) = label(value, 10f, color, true).apply {
        letterSpacing = 0.13f
        setPadding(0, dp(23), 0, dp(10))
    }

    private fun action(value: String, profile: UiProfile, click: () -> Unit) = TextView(this).apply {
        text = value + "   ›"
        textSize = 14f
        setTextColor(profile.accent)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(3), dp(15), dp(3), dp(15))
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

    private fun rounded(color: Int, radius: Int, stroke: Int, strokeWidth: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeWidth > 0) setStroke(dp(strokeWidth), stroke)
        }

    private fun launchFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startService(Intent(this, FloatingPanelService::class.java))
    }

    private fun muted() = 0xFFB8BEC9.toInt()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
