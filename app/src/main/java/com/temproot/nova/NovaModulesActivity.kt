package com.temproot.nova

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Properties

class NovaModulesActivity : Activity() {
    private val bg = Color.rgb(4, 8, 18)
    private val panel = Color.rgb(12, 23, 43)
    private val cyan = Color.rgb(0, 211, 255)
    private val blue = Color.rgb(25, 111, 255)
    private val white = Color.rgb(239, 247, 255)
    private val muted = Color.rgb(145, 166, 198)
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("nova_history", MODE_PRIVATE) }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }

    private fun card(title: String, description: String, status: String = "TERSEDIA") {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(17, 39, 68), Color.rgb(9, 19, 36))
            ).apply {
                cornerRadius = dp(17).toFloat()
                setStroke(dp(1), Color.rgb(31, 70, 111))
            }
        }
        box.addView(label(title, 15f, cyan, true))
        box.addView(label(description, 12f, muted).apply { setPadding(0, dp(7), 0, dp(8)) })
        box.addView(label(status, 10f, Color.rgb(0, 220, 145), true))
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun action(title: String, callback: () -> Unit) {
        val button = Button(this).apply {
            text = title
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.rgb(0, 18, 30))
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(cyan, blue)
            ).apply { cornerRadius = dp(14).toFloat() }
            setOnClickListener { callback() }
        }
        content.addView(button, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(9) })
    }

    private fun heading(value: String) {
        content.addView(label(value, 19f, white, true).apply {
            setPadding(0, dp(18), 0, dp(10))
        })
    }

    private fun createBackup() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/x-nova-backup"
            putExtra(Intent.EXTRA_TITLE, "nova-backup.properties")
        }
        startActivityForResult(intent, 501)
    }

    private fun restoreBackup() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, 502)
    }

    private fun writeBackup(uri: Uri) {
        try {
            val properties = Properties()
            properties.setProperty("format", "TEMPROOT_NOVA_BACKUP_V1")
            properties.setProperty("scan_count", prefs.getInt("scan_count", 0).toString())
            properties.setProperty("history", prefs.getString("history", "") ?: "")
            contentResolver.openOutputStream(uri)?.use { properties.store(it, "TEMPROOT NOVA local backup") }
                ?: throw IllegalStateException("File tujuan tidak dapat dibuka")
            Toast.makeText(this, "Backup lokal berhasil disimpan.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Backup gagal: ${e.message ?: "kesalahan file"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun readBackup(uri: Uri) {
        try {
            val properties = Properties()
            contentResolver.openInputStream(uri)?.use { properties.load(it) }
                ?: throw IllegalStateException("File tidak dapat dibuka")
            require(properties.getProperty("format") == "TEMPROOT_NOVA_BACKUP_V1") {
                "Format backup tidak dikenali"
            }
            val count = properties.getProperty("scan_count", "0").toIntOrNull() ?: 0
            val history = properties.getProperty("history", "")
            prefs.edit().putInt("scan_count", count).putString("history", history).apply()
            Toast.makeText(this, "Riwayat dan statistik berhasil dipulihkan.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Restore gagal: ${e.message ?: "file tidak valid"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openUpdates() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/zyvexzen1/TemprootNovasafe/releases")))
        } catch (_: Exception) {
            Toast.makeText(this, "Browser tidak tersedia.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun render() {
        content.removeAllViews()
        content.addView(label("NOVA SYSTEM EXPANSION", 22f, white, true))
        content.addView(label("MODULE CENTER • V4.5.0", 10f, cyan, true))
        content.addView(label(
            "Modul tambahan TEMPROOT NOVA. Fitur yang memerlukan server atau layanan eksternal ditandai sebagai belum terhubung.",
            12f, muted
        ).apply { setPadding(0, dp(10), 0, dp(10)) })

        heading("NOVA Auto Backup")
        card("Local Backup & Restore",
            "Menyimpan dan memulihkan riwayat pemindaian serta statistik NOVA. Tidak mencadangkan seluruh file pribadi atau data aplikasi lain.")
        action("BUAT BACKUP") { createBackup() }
        action("PULIHKAN BACKUP") { restoreBackup() }

        heading("NOVA Plugin Center")
        card("Built-in Module Catalog",
            "Pusat informasi modul bawaan: Security Monitor, AI Video Studio, Backup, Update Center, dan Recovery Guide.")
        card("Plugin pihak ketiga",
            "Belum mendukung pemasangan kode plugin eksternal. Plugin hanya dapat ditambahkan setelah sistem izin, tanda tangan, dan pemeriksaan keamanan tersedia.",
            "INSTALL PLUGIN EKSTERNAL NONAKTIF")

        heading("NOVA Update Center")
        card("Official GitHub Releases",
            "Lihat rilis APK, catatan perubahan, dan file pembaruan dari repositori proyek.")
        action("BUKA HALAMAN UPDATE") { openUpdates() }

        heading("NOVA Recovery Guide")
        card("Aplikasi tidak bisa dibuka",
            "Mulai dari restart perangkat, periksa ruang penyimpanan, dan gunakan pembaruan resmi. Backup data penting sebelum reset.")
        card("Perangkat mengalami bootloop",
            "NOVA tidak mengubah bootloader, kernel, atau partisi. Gunakan panduan resmi produsen atau pusat servis; jangan mencoba file atau perintah yang tidak dipahami.")
        card("Peringatan root / integritas",
            "Hasil deteksi hanya indikator terbatas. Jangan menghapus file sistem secara manual berdasarkan satu hasil pemindaian.")
        card("Pemulihan data",
            "Restore di modul ini hanya mengembalikan riwayat dan statistik NOVA dari file backup yang dibuat oleh aplikasi.")

        heading("NOVA Security Suite")
        card("Root & Temproot Detection", "Pemeriksaan indikator Magisk, KernelSU, APatch, su, dan properti build. Hasil hanya indikator terbatas; deteksi tersembunyi tidak dijamin.", "PARTIAL • READ ONLY")
        card("Bootloader & Device Integrity", "Informasi integritas yang tersedia dari Android biasa. Status bootloader tidak tersedia secara universal tanpa API/vendor khusus.", "LIMITED")
        card("Kernel Information", "Versi kernel dan build perangkat ditampilkan pada Dashboard.", "AVAILABLE")
        card("Real-time Security Monitor", "Pemeriksaan indikator berkala saat aplikasi terbuka; bukan pemantauan sistem 24 jam.", "PARTIAL")
        card("Security History & Risk Analysis", "Riwayat scan tersimpan lokal. Analisis risiko lanjutan belum memakai mesin deteksi tersertifikasi.", "PARTIAL")

        heading("NOVA Device Tools")
        card("RAM, Storage & Battery Monitor", "Informasi RAM, penyimpanan, baterai, dan uptime melalui API Android.", "AVAILABLE • BASIC")
        card("CPU & Network Monitor", "Dashboard perangkat menampilkan info dasar; grafik penggunaan CPU/jaringan real-time belum tersedia.", "PARTIAL")
        card("Installed Apps & Permission Analyzer", "Pemindaian paket aplikasi dan izin terpasang memerlukan implementasi PackageManager serta deklarasi visibilitas aplikasi.", "PENDING")
        card("App Scanner", "Pemindaian reputasi malware membutuhkan basis data/layanan keamanan eksternal.", "PENDING")

        heading("NOVA Privacy Center")
        card("Permission Overview", "Ringkasan izin kamera, mikrofon, lokasi, dan akses sensitif aplikasi lain membutuhkan integrasi API khusus.", "PENDING")
        card("Camera & Microphone Privacy", "Status sensor dan riwayat akses lintas aplikasi bergantung versi Android dan izin sistem.", "LIMITED")
        card("Clipboard & Tracker Monitor", "Pemantauan clipboard dan pelacak aplikasi tidak dapat dijamin secara global oleh aplikasi biasa.", "LIMITED")
        card("Privacy Risk Report", "Laporan risiko otomatis belum terhubung ke database intelijen keamanan.", "PENDING")

        heading("NOVA AI Video Studio")
        card("AI Text-to-Video & Image-to-Video", "Memerlukan penyedia model video eksternal dan backend API; belum dapat menghasilkan video AI saat ini.", "PENDING • API REQUIRED")
        card("AI Script Generator & Storyboard", "Saat ini tersedia kerangka draft lokal; generasi AI sesungguhnya membutuhkan model AI.", "BASIC • LOCAL TEMPLATE")
        card("Indonesian Voice Generator", "Text-to-Speech memakai mesin suara Android. Pilihan suara dan kualitas bergantung mesin TTS perangkat.", "AVAILABLE • DEVICE TTS")
        card("Auto Subtitle, Translation & Captions", "Transkripsi, sinkronisasi subtitle, dan terjemahan otomatis belum diimplementasikan.", "PENDING")
        card("AI Image Generator & Editor", "Memerlukan layanan model gambar eksternal.", "PENDING • API REQUIRED")
        card("Background Removal & Video Enhancer", "Pengolahan gambar/video lanjutan belum diimplementasikan.", "PENDING")
        card("Noise Cleanup & Audio Tools", "Pembersihan noise dan pemrosesan audio belum diimplementasikan.", "PENDING")
        card("Thumbnail & Content Planner", "Belum tersedia sebagai alat interaktif.", "PENDING")

        heading("NOVA Advanced Video Editor")
        card("Multi-layer Timeline & Media Import", "Impor media dasar tersedia di Video Studio; timeline multi-layer belum tersedia.", "PARTIAL")
        card("Transitions, Keyframes & Chroma Key", "Belum tersedia.", "PENDING")
        card("Audio Mixer, Sound Effects & Animated Text", "Belum tersedia.", "PENDING")
        card("Color Grading, Stabilization & Scene Cut", "Belum tersedia.", "PENDING")
        card("MP4 Export 720p / 1080p", "Ekspor video belum tersedia; perlu pipeline encoding dan pengujian performa perangkat.", "PENDING")

        heading("Account & Tier")
        card("Free", "Status lokal saat ini. AI online belum tersedia pada tier Free.", "ROLE DISPLAY")
        card("Pro / Premium / Supreme", "Upgrade role dan validasi license key membutuhkan backend autentikasi. Belum diaktifkan agar role tidak dapat dipalsukan hanya dari perangkat.", "SERVER INTEGRATION PENDING")
        card("Galaxy Admin", "Panel admin dan pengelolaan tier akan memerlukan autentikasi server dengan hak akses khusus.", "ADMIN BACKEND PENDING")

        action("KEMBALI KE DASHBOARD") { finish() }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            501 -> writeBackup(uri)
            502 -> readBackup(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(22), dp(19), dp(28))
            setBackgroundColor(bg)
        }
        scroll.addView(content)
        setContentView(scroll)
        render()
    }
}
