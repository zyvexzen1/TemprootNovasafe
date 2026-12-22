package com.temproot.nova

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 8, 0, 8)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val background = Color.rgb(10, 14, 24)
        val panel = Color.rgb(20, 28, 44)
        val cyan = Color.rgb(64, 220, 255)
        val white = Color.rgb(238, 244, 255)
        val muted = Color.rgb(160, 176, 198)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(background)
        }

        content.addView(label("TEMPROOT NOVA", 25f, cyan, true))
        content.addView(label("Universal Android Root Backend • v0.3.0", 13f, muted))
        content.addView(label("BACKEND OVERVIEW", 12f, cyan, true))

        listOf(
            "MAGISK" to "Adapter scaffold • Not verified",
            "KERNELSU" to "Adapter scaffold • Not verified",
            "APATCH" to "Adapter scaffold • Not verified"
        ).forEach { (name, status) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 12, 16, 12)
                setBackgroundColor(panel)
            }
            card.addView(label(name, 16f, white, true))
            card.addView(label(status, 13f, muted))
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 }
            content.addView(card, params)
        }

        content.addView(label("SAFETY STATUS", 12f, cyan, true))
        content.addView(label(
            "Read-only starter. This app does not request root, grant or revoke permissions, modify boot/kernel/partitions, or manage modules.",
            14f, white
        ))
        content.addView(label(
            "Important: detecting a manager app is not proof that root access is active. Official backend communication is not implemented yet.",
            13f, muted
        ))
        content.addView(label("Build: Debug APK • Version 0.3.0", 12f, muted))

        val scroll = ScrollView(this).apply {
            setBackgroundColor(background)
            addView(content)
        }
        setContentView(scroll)
    }
}
