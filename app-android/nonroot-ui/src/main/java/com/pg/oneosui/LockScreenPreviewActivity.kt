package com.pg.oneosui

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView

/**
 * Full-screen, in-app lock-screen concept preview.
 * It does not replace Android keyguard or handle device authentication.
 */
class LockScreenPreviewActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val profile = UiProfiles.get(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(25), dp(34), dp(25), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(profile.background, blend(profile.background, profile.accent, 0.20f), profile.background)
            )
        }

        root.addView(TextView(this).apply {
            text = "EIGHTOS  /  ${profile.name.uppercase()} LOCK SCREEN"
            textSize = 10f
            letterSpacing = 0.16f
            setTextColor(profile.accent)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        root.addView(View(this), LinearLayout.LayoutParams(1, dp(44)))

        root.addView(TextClock(this).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            textSize = if (profile.id == "ios") 76f else 68f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = when (profile.id) {
                "nothing" -> Typeface.create("sans-serif-light", Typeface.NORMAL)
                "ios" -> Typeface.create("sans-serif-thin", Typeface.NORMAL)
                "pixel" -> Typeface.create("sans-serif", Typeface.NORMAL)
                else -> Typeface.DEFAULT
            }
            letterSpacing = if (profile.id == "nothing") 0.08f else 0f
        })
        root.addView(TextClock(this).apply {
            format12Hour = "EEEE, d MMMM"
            format24Hour = "EEEE, d MMMM"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFFE3E8F0.toInt())
            setPadding(0, dp(5), 0, dp(24))
        })

        when (profile.id) {
            "ios" -> {
                root.addView(widgetCard("WEATHER", "☀   22°", "Clear conditions", profile))
                root.addView(widgetCard("CALENDAR", "No events today", "Your day is currently clear", profile))
                root.addView(widgetCard("ACTIVITY", "Move • Exercise • Stand", "Widget-style lock screen preview", profile))
            }
            "nothing" -> {
                root.addView(widgetCard("01  /  WEATHER", "22°  CLEAR", "DOT MATRIX • MINIMAL", profile))
                root.addView(widgetCard("02  /  STATUS", "BATTERY  82%", "CONNECTIVITY  •  ONLINE", profile))
            }
            "pixel" -> {
                root.addView(widgetCard("AT A GLANCE", "Clear skies · 22°", "No upcoming events", profile))
                root.addView(widgetCard("DEVICE", "Battery 82%", "Material-inspired card", profile))
            }
            "hyper" -> {
                root.addView(widgetCard("WEATHER", "22°  Sunny", "Air quality and daily summary", profile))
                root.addView(widgetCard("SHORTCUTS", "Home  •  Camera  •  Wallet", "Rounded information cards", profile))
            }
            "origin" -> {
                root.addView(widgetCard("LIVE WIDGET", "22°  Clear", "Layered information card", profile))
                root.addView(widgetCard("DAILY OVERVIEW", "No events scheduled", "Widget-led lock screen concept", profile))
            }
            "original" -> {
                root.addView(widgetCard("NOW BAR", "Music  •  Timer  •  Connected devices", "Original Galaxy-style glanceable status", profile))
                root.addView(widgetCard("WIDGETS", "Weather 22°  •  Calendar", "Samsung-style home and lock-screen cards", profile))
                root.addView(widgetCard("SHORTCUTS", "Phone  •  Camera", "Classic Galaxy-inspired layout", profile))
            }
            "oneui" -> {
                root.addView(widgetCard("NOW BAR", "Music  •  Timer  •  Connected devices", "One UI-inspired glanceable status", profile))
                root.addView(widgetCard("WIDGETS", "Weather 22°  •  Calendar", "Rounded Samsung-style information cards", profile))
                root.addView(widgetCard("SHORTCUTS", "Phone  •  Camera", "Clean, spacious lock-screen layout", profile))
            }
            "oxygen" -> {
                root.addView(widgetCard("WEATHER", "22°  Clear", "Simple, high-contrast information", profile))
                root.addView(widgetCard("QUICK STATUS", "Battery 82%  •  Online", "Clean and restrained layout", profile))
            }
            else -> {
                root.addView(widgetCard("WEATHER", "22°  Sunny", "Soft translucent card style", profile))
                root.addView(widgetCard("DAILY INFO", "No upcoming events", "Rounded lock-screen widgets", profile))
            }
        }

        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        root.addView(TextView(this).apply {
            text = if (profile.id == "ios") "◉                         ▣" else "●                         ▰"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(16))
        })
        root.addView(TextView(this).apply {
            text = "DESIGN PREVIEW ONLY  •  ANDROID DEVICE SECURITY UNCHANGED"
            textSize = 9f
            letterSpacing = 0.06f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8BEC9.toInt())
            setPadding(0, 0, 0, dp(16))
        })
        root.addView(TextView(this).apply {
            text = "Close preview"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(profile.accent)
            setPadding(dp(20), dp(12), dp(20), dp(12))
            background = rounded(profile.surface, profile.radius, profile.accent)
            isClickable = true
            isFocusable = true
            setOnClickListener { finish() }
        })
        window.statusBarColor = profile.background
        window.navigationBarColor = profile.background
        setContentView(root)
    }

    private fun widgetCard(title: String, value: String, detail: String, profile: UiProfile) =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(14), dp(17), dp(14))
            background = rounded(profile.surface, profile.radius, profile.accent)
            addView(TextView(this@LockScreenPreviewActivity).apply {
                text = title
                textSize = 9f
                letterSpacing = 0.12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(profile.accent)
            })
            addView(TextView(this@LockScreenPreviewActivity).apply {
                text = value
                textSize = 19f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(0, dp(7), 0, dp(3))
            })
            addView(TextView(this@LockScreenPreviewActivity).apply {
                text = detail
                textSize = 11f
                setTextColor(0xFFB8BEC9.toInt())
            })
        }.also {
            it.layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            }
        }

    private fun rounded(color: Int, radius: Int, stroke: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke and 0x66FFFFFF)
        }

    private fun blend(base: Int, accent: Int, amount: Float): Int {
        fun red(a: Int, b: Int) = (Color.red(a) * (1f - amount) + Color.red(b) * amount).toInt()
        fun green(a: Int, b: Int) = (Color.green(a) * (1f - amount) + Color.green(b) * amount).toInt()
        fun blue(a: Int, b: Int) = (Color.blue(a) * (1f - amount) + Color.blue(b) * amount).toInt()
        return Color.rgb(red(base, accent), green(base, accent), blue(base, accent))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
