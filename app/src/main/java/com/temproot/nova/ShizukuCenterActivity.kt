package com.temproot.nova

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class ShizukuCenterActivity : Activity() {
    private val bg = Color.rgb(5, 9, 19)
    private val surface = Color.rgb(13, 24, 43)
    private val surface2 = Color.rgb(17, 34, 59)
    private val cyan = Color.rgb(0, 220, 255)
    private val blue = Color.rgb(42, 112, 255)
    private val white = Color.rgb(241, 247, 255)
    private val muted = Color.rgb(151, 171, 199)
    private val green = Color.rgb(52, 220, 157)
    private val amber = Color.rgb(255, 190, 78)
    private lateinit var content: LinearLayout
    private var permissionRequested = false

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            permissionRequested = false
            render()
            Toast.makeText(
                this,
                if (grantResult == PackageManager.PERMISSION_GRANTED) "Izin Shizuku diberikan" else "Izin Shizuku belum diberikan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val binderReceived = Shizuku.OnBinderReceivedListener { render() }
    private val binderDead = Shizuku.OnBinderDeadListener { render() }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radius: Int = 20, stroke: Int = 0) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }

    private fun gradient() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.rgb(9, 65, 103), Color.rgb(13, 29, 57), Color.rgb(11, 18, 35))
    ).apply {
        cornerRadius = dp(25).toFloat()
        setStroke(dp(1), Color.rgb(29, 102, 160))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }

    private fun card(title: String, value: String, detail: String, accent: Int = cyan) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(surface, 19, Color.rgb(31, 57, 88))
            setPadding(dp(16), dp(15), dp(16), dp(15))
        }
        box.addView(label(title.uppercase(), 10f, accent, true))
        box.addView(label(value, 17f, white, true).apply { setPadding(0, dp(8), 0, dp(5)) })
        box.addView(label(detail, 12f, muted))
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(11) })
    }

    private fun action(title: String, secondary: Boolean = false, callback: () -> Unit) {
        val b = Button(this).apply {
            text = title
            isAllCaps = false
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (secondary) white else Color.rgb(3, 19, 35))
            background = if (secondary) shape(surface2, 15, Color.rgb(40, 91, 139))
                else GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(cyan, blue)).apply { cornerRadius = dp(15).toFloat() }
            setOnClickListener { callback() }
        }
        content.addView(b, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(10) })
    }

    private fun binderAvailable(): Boolean = try { Shizuku.pingBinder() } catch (_: Exception) { false }

    private fun hasPermission(): Boolean = try {
        binderAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) { false }

    private fun requestShizukuPermission() {
        if (!binderAvailable()) {
            Toast.makeText(this, "Jalankan Shizuku terlebih dahulu.", Toast.LENGTH_LONG).show()
            openShizukuManager()
            return
        }
        if (permissionRequested) return
        permissionRequested = true
        try {
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (e: Exception) {
            permissionRequested = false
            Toast.makeText(this, "Permintaan izin gagal: ${e.message ?: "periksa Shizuku"}", Toast.LENGTH_LONG).show()
            render()
        }
    }

    private fun openShizukuManager() {
        val launch = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launch != null) {
            startActivity(launch)
        } else {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/")))
            } catch (_: Exception) {
                Toast.makeText(this, "Shizuku Manager tidak ditemukan.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun render() {
        content.removeAllViews()
        val connected = binderAvailable()
        val granted = hasPermission()

        content.addView(label("NOVA  /  CONNECTION CENTER", 10f, cyan, true))
        content.addView(label("Shizuku", 31f, white, true).apply { setPadding(0, dp(5), 0, dp(3)) })
        content.addView(label("Jembatan izin Android untuk fitur NOVA yang didukung.", 13f, muted))
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient()
            setPadding(dp(18), dp(19), dp(18), dp(19))
            addView(label("CONNECTION STATUS", 10f, cyan, true))
            addView(label(
                when { !connected -> "Belum terhubung"; granted -> "Terhubung • Izin diberikan"; else -> "Terhubung • Menunggu izin" },
                21f, white, true
            ).apply { setPadding(0, dp(10), 0, dp(7)) })
            addView(label(
                when { !connected -> "Buka Shizuku Manager dan mulai layanan melalui metode yang didukung perangkat."; granted -> "NOVA sudah memperoleh izin Shizuku. Fitur tetap dibatasi pada tindakan yang dijelaskan dan disetujui."; else -> "Berikan izin Shizuku kepada NOVA untuk mengaktifkan fitur integrasi yang kompatibel." },
                12f, muted
            ))
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(19); bottomMargin = dp(13) })

        card("Binder service", if (connected) "Terdeteksi" else "Tidak aktif",
            "Status koneksi layanan Shizuku saat ini.", if (connected) green else amber)
        card("NOVA permission", if (granted) "Granted" else "Belum diberikan",
            "Izin diminta melalui dialog resmi Shizuku, bukan diam-diam.", if (granted) green else amber)
        card("Mode akses", "User-approved API",
            "NOVA tidak menjalankan exploit, tidak memperoleh root sendiri, dan tidak mengubah partisi boot atau kernel.")

        if (!connected) {
            action("BUKA SHIZUKU MANAGER") { openShizukuManager() }
        } else if (!granted) {
            action(if (permissionRequested) "MENUNGGU PERSETUJUAN…" else "BERIKAN IZIN SHIZUKU") { requestShizukuPermission() }
            action("BUKA SHIZUKU MANAGER", true) { openShizukuManager() }
        } else {
            action("PERIKSA KONEKSI ULANG") { render() }
            action("BUKA SHIZUKU MANAGER", true) { openShizukuManager() }
        }

        content.addView(label("CARA MENGHUBUNGKAN", 11f, cyan, true).apply {
            setPadding(0, dp(14), 0, dp(9))
        })
        card("01  •  Mulai layanan",
            "Aktifkan Shizuku dari aplikasi resminya menggunakan metode Wireless debugging atau metode lain yang didukung perangkat.",
            "NOVA tidak dapat memulai layanan dari kondisi mati.")
        card("02  •  Berikan izin",
            "Kembali ke NOVA lalu tekan tombol izin. Konfirmasi permintaan pada dialog Shizuku.",
            "Izin dapat dicabut kembali dari pengelola Shizuku.")
        card("03  •  Gunakan fitur kompatibel",
            "Status koneksi akan dibaca oleh NOVA. Setiap fitur lanjutan harus meminta izin dan menjelaskan efeknya.",
            "Koneksi berhasil tidak berarti semua operasi sistem tersedia.")

        content.addView(label(
            "Catatan: Shizuku bukan metode universal untuk temporary root. Ketersediaan akses bergantung pada cara layanan dijalankan, versi Android, dan izin yang diberikan.",
            11f, muted
        ).apply { setPadding(dp(2), dp(8), dp(2), dp(15)) })
        action("KEMBALI KE NOVA", true) { finish() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(24), dp(19), dp(28))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { clipToPadding = false; addView(content) }
        setContentView(scroll)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        render()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
        super.onDestroy()
    }

    companion object { private const val REQUEST_CODE = 7314 }
}
