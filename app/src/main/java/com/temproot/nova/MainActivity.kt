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
    private val bg = Color.rgb(6, 10, 20)
    private val panel = Color.rgb(15, 24, 40)
    private val panelAlt = Color.rgb(20, 34, 54)
    private val cyan = Color.rgb(61, 220, 255)
    private val white = Color.rgb(240, 247, 255)
    private val muted = Color.rgb(143, 163, 190)
    private val green = Color.rgb(83, 224, 164)
    private val amber = Color.rgb(255, 194, 92)
    private lateinit var rootStatus: TextView
    private lateinit var rootHint: TextView
    private lateinit var details: LinearLayout
    private lateinit var scanButton: Button

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun gradient(): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(15, 48, 76), Color.rgb(17, 27, 48))).apply { cornerRadius = dp(24).toFloat() }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            includeFontPadding = true
        }

    private fun sectionTitle(value: String) {
        val t = label(value.uppercase(), 11f, muted, true)
        t.letterSpacing = 0.12f
        t.setPadding(dp(2), dp(17), 0, dp(9))
        details.addView(t)
    }

    private fun infoCard(title: String, value: String, note: String, accent: Int = cyan) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panel, 17)
            setPadding(dp(15), dp(13), dp(15), dp(13))
        }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val dot = View(this).apply { background = shape(accent, 50) }
        head.addView(dot, LinearLayout.LayoutParams(dp(7), dp(7)).apply { rightMargin = dp(9) })
        head.addView(label(title, 13f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(head)
        row.addView(label(value, 14f, white, true).apply { setPadding(0, dp(9), 0, dp(2)) })
        row.addView(label(note, 11f, muted))
        details.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }

    private fun metric(title: String, value: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panelAlt, 15)
            setPadding(dp(12), dp(11), dp(12), dp(11))
        }
        box.addView(label(title, 10f, muted, true))
        box.addView(label(value, 13f, white, true).apply { setPadding(0, dp(5), 0, 0) })
        return box
    }

    private fun exists(path: String): Boolean = try { File(path).exists() } catch (_: Exception) { false }

    private fun refreshScan() {
        details.removeAllViews()
        val paths = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su",
            "/system/bin/.ext/.su", "/data/adb/magisk", "/data/adb/ksu", "/data/adb/ap")
        val found = paths.filter { exists(it) }
        val magisk = found.any { it.contains("magisk") }
        val ksu = found.any { it.contains("ksu") }
        val apatch = found.any { it.endsWith("/ap") }

        rootStatus.text = if (found.isEmpty()) "BELUM TERVERIFIKASI" else "INDIKATOR DITEMUKAN"
        rootStatus.setTextColor(if (found.isEmpty()) amber else green)
        rootHint.text = if (found.isEmpty())
            "Aplikasi tidak menemukan indikator yang bisa dibaca. Root belum bisa dipastikan."
        else "Ada jejak pada lokasi yang dapat dibaca. Ini belum membuktikan akses root aktif."

        sectionTitle("Pemeriksaan backend")
        infoCard("Magisk", if (magisk) "Indikator ditemukan" else "Tidak terdeteksi", "Pemeriksaan file saja; bukan verifikasi akses root.", if (magisk) green else muted)
        infoCard("KernelSU", if (ksu) "Indikator ditemukan" else "Tidak terdeteksi", "Pemeriksaan file saja; bukan verifikasi akses root.", if (ksu) green else muted)
        infoCard("APatch", if (apatch) "Indikator ditemukan" else "Tidak terdeteksi", "Pemeriksaan file saja; bukan verifikasi akses root.", if (apatch) green else muted)

        sectionTitle("Informasi perangkat")
        infoCard("Model perangkat", "${Build.MANUFACTURER} ${Build.MODEL}", "Codename: ${Build.DEVICE}")
        infoCard("Versi Android", "Android ${Build.VERSION.RELEASE}", "API level ${Build.VERSION.SDK_INT}")
        infoCard("Kernel & arsitektur", System.getProperty("os.version") ?: "Tidak tersedia", Build.SUPPORTED_ABIS.joinToString())
        sectionTitle("Privasi & keamanan")
        infoCard("Mode pemeriksaan", "Read-only", "Tidak meminta akses root, tidak menjalankan shell, dan tidak mengubah boot, kernel, partisi, atau modul.", green)
        infoCard("Batas pemeriksaan", "Hasil bersifat indikatif", "Android dapat membatasi akses aplikasi ke direktori sistem. Hasil bisa tidak lengkap.", amber)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val scroll = ScrollView(this).apply { setBackgroundColor(bg); clipToPadding = false }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
        }

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = TextView(this).apply {
            text = "N"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(bg)
            gravity = Gravity.CENTER
            background = shape(cyan, 13)
        }
        top.addView(logo, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(11), 0, 0, 0) }
        brand.addView(label("NOVA SYSTEMS", 12f, white, true))
        brand.addView(label("ANDROID DIAGNOSTICS", 9f, muted, true))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label("V 1.0.0", 10f, cyan, true))
        page.addView(top)

        page.addView(label("Device overview", 27f, white, true).apply { setPadding(0, dp(25), 0, dp(3)) })
        page.addView(label("Status perangkat dan pemeriksaan backend", 12f, muted))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient()
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        hero.addView(label("ROOT STATUS", 10f, cyan, true).apply { letterSpacing = 0.15f })
        rootStatus = label("SCANNING…", 21f, white, true).apply { setPadding(0, dp(8), 0, dp(4)) }
        hero.addView(rootStatus)
        rootHint = label("Menyiapkan pemeriksaan lokal…", 12f, muted)
        hero.addView(rootHint)
        page.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(19); bottomMargin = dp(13) })

        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metrics.addView(metric("ANDROID", Build.VERSION.RELEASE ?: "Unknown"), LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = dp(8) })
        metrics.addView(metric("DEVICE", Build.MODEL ?: "Unknown"), LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(8) })
        page.addView(metrics, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) })

        scanButton = Button(this).apply {
            text = "↻   SCAN AGAIN"
            isAllCaps = false
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(4, 19, 29))
            background = shape(cyan, 14)
            setOnClickListener {
                isEnabled = false
                text = "Scanning…"
                refreshScan()
                text = "↻   SCAN AGAIN"
                isEnabled = true
            }
        }
        page.addView(scanButton, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(5) })

        details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(details)
        page.addView(label("TEMPROOT NOVA • Local diagnostics only", 10f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, dp(5))
        })
        scroll.addView(page, ViewGroup.LayoutParams(-1, -2))
        setContentView(scroll)
        refreshScan()
    }
}
