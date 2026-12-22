package com.temproot.nova

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 12, 23)
    private val surface = Color.rgb(17, 27, 45)
    private val surface2 = Color.rgb(22, 36, 57)
    private val cyan = Color.rgb(54, 218, 255)
    private val white = Color.rgb(239, 246, 255)
    private val muted = Color.rgb(150, 170, 197)
    private val green = Color.rgb(75, 220, 160)
    private lateinit var rootStatus: TextView
    private lateinit var details: LinearLayout

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun card(title: String, body: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface)
            setPadding(dp(16), dp(13), dp(16), dp(13))
        }
        box.addView(text(title, 14f, cyan, true))
        box.addView(text(body, 14f, white))
        val p = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        details.addView(box, p)
        return box
    }

    private fun value(path: String): Boolean = try { File(path).exists() } catch (_: Exception) { false }

    private fun refreshScan() {
        details.removeAllViews()
        val indicators = listOf(
            "/system/bin/su", "/system/xbin/su", "/sbin/su",
            "/su/bin/su", "/system/bin/.ext/.su", "/data/adb/magisk",
            "/data/adb/ksu", "/data/adb/ap"
        ).filter { value(it) }

        rootStatus.text = if (indicators.isEmpty()) "BELUM DAPAT DIPASTIKAN" else "INDIKASI ROOT DITEMUKAN"
        rootStatus.setTextColor(if (indicators.isEmpty()) cyan else green)

        card("STATUS ROOT", if (indicators.isEmpty())
            "Tidak ada indikator yang dapat dibaca oleh aplikasi. Ini bukan bukti bahwa perangkat tidak memiliki root."
        else "Ada indikator pada lokasi sistem yang dapat dibaca. Pemeriksaan ini belum memverifikasi hak akses root.")

        card("MAGISK", if (indicators.any { it.contains("magisk") || it.endsWith("/su") }) "Ada indikator terkait; perlu verifikasi lanjutan." else "Belum terdeteksi dari pemeriksaan aman.")
        card("KERNELSU", if (indicators.any { it.contains("ksu") }) "Ada indikator terkait; perlu verifikasi lanjutan." else "Belum terdeteksi dari pemeriksaan aman.")
        card("APATCH", if (indicators.any { it.contains("/ap") }) "Ada indikator terkait; perlu verifikasi lanjutan." else "Belum terdeteksi dari pemeriksaan aman.")
        card("PERANGKAT", "Model: ${Build.MANUFACTURER} ${Build.MODEL}\nDevice: ${Build.DEVICE}\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        card("KERNEL", System.getProperty("os.version") ?: "Informasi kernel tidak tersedia")
        card("KEAMANAN", "Pemeriksaan hanya membaca informasi yang tersedia. Tidak menjalankan perintah shell, tidak meminta izin root, dan tidak mengubah boot, kernel, partisi, atau modul.")
        card("HASIL PEMINDAIAN", "Diperbarui saat tombol Pindai ulang ditekan. Pemeriksaan indikator dapat menghasilkan false positive atau false negative.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(20), dp(22), dp(20), dp(20))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(text("NOVA / ANDROID TOOLKIT", 11f, cyan, true))
        content.addView(text("TEMPROOT NOVA", 28f, white, true))
        content.addView(text("DEVICE INTELLIGENCE  •  v1.0.0", 12f, muted))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface2, 22)
            setPadding(dp(18), dp(17), dp(18), dp(17))
        }
        hero.addView(text("ROOT DIAGNOSTICS", 11f, muted, true))
        rootStatus = text("MEMERIKSA…", 17f, cyan, true)
        hero.addView(rootStatus)
        hero.addView(text("Mode aman • Pemeriksaan read-only", 12f, muted))
        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16); bottomMargin = dp(14) })

        val scan = Button(this).apply {
            text = "Pindai ulang perangkat"
            isAllCaps = false
            setTextColor(Color.rgb(5, 18, 30))
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(cyan, 14)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { refreshScan() }
        }
        content.addView(scan, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(16) })
        content.addView(text("RINGKASAN SISTEM", 11f, muted, true))
        details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(details)
        content.addView(text("TEMPROOT NOVA tidak melakukan rooting. Status root tidak dapat dipastikan hanya dari nama aplikasi manager atau satu indikator file.", 12f, muted))
        content.addView(text("Made for Android • Local diagnostics only", 11f, muted).apply { gravity = Gravity.CENTER; setPadding(0, dp(18), 0, dp(8)) })
        scroll.addView(content)
        page.addView(scroll, ViewGroup.LayoutParams(-1, -1))
        setContentView(page)
        refreshScan()
    }
}
