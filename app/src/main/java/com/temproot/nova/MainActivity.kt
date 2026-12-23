package com.temproot.nova

import android.app.Activity
import android.app.ActivityManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(4, 8, 18)
    private val panel = Color.rgb(12, 23, 43)
    private val panel2 = Color.rgb(17, 34, 60)
    private val cyan = Color.rgb(0, 211, 255)
    private val blue = Color.rgb(25, 111, 255)
    private val white = Color.rgb(239, 247, 255)
    private val muted = Color.rgb(145, 166, 198)
    private val green = Color.rgb(0, 220, 145)
    private val amber = Color.rgb(255, 190, 75)
    private val prefs by lazy { getSharedPreferences("nova_history", MODE_PRIVATE) }
    private var selectedTab = 0
    private var scanCount = 0
    private var lastResult = "Belum diperiksa"
    private var lastScanTime = "-"
    private lateinit var body: LinearLayout
    private lateinit var nav: LinearLayout
    private var monitorText: TextView? = null
    private val monitorHandler = Handler(Looper.getMainLooper())
    private var monitorSignature = ""
    private var scanInProgress = false
    private val monitorTask = object : Runnable {
        override fun run() {
            val signals = rootSignals() + integritySignals()
            val signature = signals.sorted().joinToString("|")
            if (signature != monitorSignature) {
                monitorSignature = signature
                monitorText?.text = if (signals.isEmpty())
                    "LIVE MONITOR: Tidak ada indikator root yang terbaca"
                else
                    "LIVE MONITOR: ${signals.size} indikator perlu diperiksa"
            }
            monitorHandler.postDelayed(this, 5000L)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bgShape(color: Int, radius: Int = 18, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }

    private fun card(title: String, value: String, note: String = "", accent: Int = cyan) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(17, 39, 68), Color.rgb(9, 19, 36))).apply { cornerRadius = dp(19).toFloat(); setStroke(dp(1), Color.rgb(31, 70, 111)) }
            setPadding(dp(17), dp(16), dp(17), dp(16))
        }
        box.addView(text("✦  " + title.uppercase(), 9f, accent, true))
        box.addView(text(value, 17f, white, true).apply { setPadding(0, dp(9), 0, dp(4)) })
        if (note.isNotBlank()) box.addView(text(note, 11f, muted))
        body.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun heading(value: String) {
        body.addView(text(value, 19f, white, true).apply {
            setPadding(dp(2), dp(18), 0, dp(10))
        })
    }

    private fun button(value: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = value
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.rgb(0, 18, 30))
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(cyan, blue)).apply { cornerRadius = dp(15).toFloat() }
            setOnClickListener { action() }
        }
        body.addView(b, LinearLayout.LayoutParams(-1, dp(49)).apply { bottomMargin = dp(12) })
    }

    private fun exists(path: String): Boolean = try { File(path).exists() } catch (_: Exception) { false }

    /** Reads a public Android system property without requesting root access. */
    private fun readProperty(key: String): String = try {
        val process = ProcessBuilder("getprop", key).redirectErrorStream(true).start()
        val value = process.inputStream.bufferedReader().use { it.readText().trim() }
        process.waitFor()
        value
    } catch (_: Exception) { "" }

    private fun integritySignals(): List<String> {
        val signals = mutableListOf<String>()
        if (Build.TAGS?.contains("test-keys", ignoreCase = true) == true) {
            signals.add("Build tags memuat test-keys")
        }
        if (Build.TYPE.equals("userdebug", true) || Build.TYPE.equals("eng", true)) {
            signals.add("Build type: ${Build.TYPE}")
        }
        return signals
    }

    private fun rootSignals(): List<String> {
        val paths = mapOf(
            "su: /system/bin/su" to "/system/bin/su",
            "su: /system/xbin/su" to "/system/xbin/su",
            "su: /sbin/su" to "/sbin/su",
            "su: /su/bin/su" to "/su/bin/su",
            "Magisk data path" to "/data/adb/magisk",
            "KernelSU data path" to "/data/adb/ksu",
            "APatch data path" to "/data/adb/ap",
            "debug ramdisk path" to "/debug_ramdisk"
        )
        val found = paths.filterValues { exists(it) }.keys.toMutableList()
        // These are configuration clues only; none independently proves active root.
        if (readProperty("ro.debuggable") == "1") found.add("System property: ro.debuggable=1")
        if (readProperty("ro.secure") == "0") found.add("System property: ro.secure=0")
        if (readProperty("service.adb.root") == "1") found.add("System property: service.adb.root=1")
        return found
    }

    private fun performScan() {
        val found = rootSignals()
        lastResult = if (found.isEmpty()) "Tidak ada indikator root terbaca" else "${found.size} indikator root ditemukan"
        lastScanTime = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date())
        scanCount++
        val old = prefs.getString("history", "") ?: ""
        val entry = "$lastScanTime|$lastResult"
        prefs.edit().putString("history", (entry + if (old.isBlank()) "" else "\n$old").take(12000))
            .putInt("scan_count", scanCount).apply()
        scanCount = prefs.getInt("scan_count", scanCount)
        render()
    }

    private fun memoryText(): String {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return "${formatBytes(info.availMem)} tersedia dari ${formatBytes(info.totalMem)}"
    }

    private fun storageText(): String {
        return try {
            val s = StatFs(Environment.getDataDirectory().path)
            "${formatBytes(s.availableBytes)} tersedia dari ${formatBytes(s.totalBytes)}"
        } catch (_: Exception) { "Tidak dapat dibaca" }
    }

    private fun formatUptime(): String {
        val total = android.os.SystemClock.elapsedRealtime() / 1000L
        val days = total / 86400L
        val hours = (total % 86400L) / 3600L
        val minutes = (total % 3600L) / 60L
        return "${days}h ${hours}j ${minutes}m"
    }

    private fun formatBytes(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return String.format(Locale.getDefault(), "%.2f GB", gb)
    }

    private fun addBackend(name: String, path: String) {
        val found = exists(path)
        card(name, if (found) "Indikator ditemukan" else "Tidak terdeteksi",
            "Pemeriksaan lokasi file; bukan bukti akses root aktif.", if (found) green else muted)
    }

    private fun renderHome() {
        heading("Dashboard")
        button("◈   SHIZUKU CONNECTION CENTER") {
            startActivity(android.content.Intent(this, ShizukuCenterActivity::class.java))
        }
        button("✦   OPEN NOVA AI VIDEO STUDIO") {
            startActivity(android.content.Intent(this, VideoStudioActivity::class.java))
        }
        button("⌘   NOVA SYSTEM MODULES") {
            startActivity(android.content.Intent(this, NovaModulesActivity::class.java))
        }
        body.addView(text("Pusat pemeriksaan perangkat • versi 7.0.0", 12f, muted))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(7, 54, 91), Color.rgb(10, 20, 42))).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), blue)
            }
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        hero.addView(text("✦  NOVA DEVICE INTELLIGENCE", 10f, cyan, true))
        hero.addView(text(if (lastResult == "Belum diperiksa") "Perangkat belum dipindai" else lastResult,
            20f, white, true).apply { setPadding(0, dp(8), 0, dp(5)) })
        hero.addView(text("Pemeriksaan lokal read-only. Tidak ditemukannya indikator bukan bukti perangkat bebas root.",
            12f, muted))
        body.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(15); bottomMargin = dp(12) })
        button("⟳   SCAN AGAIN") { performScan() }
        heading("Pemantauan langsung")
        monitorText = text("●  MONITOR AKTIF SAAT APLIKASI TERBUKA", 12f, cyan, true).apply {
            setPadding(dp(2), dp(5), 0, dp(12))
        }
        body.addView(monitorText)
        card("Passive Guard", "Pemantauan read-only",
            "Memeriksa ulang indikator saat aplikasi terbuka. Bukan perlindungan sistem menyeluruh.", green)
        card("Temproot Detection", "Indikator terbatas",
            "Android biasa tidak menyediakan cara universal untuk memastikan seluruh temproot tersembunyi.", amber)
        heading("Integritas build Android")
        val integrity = integritySignals()
        card("Build tags", Build.TAGS ?: "Tidak tersedia",
            "Metadata build bawaan Android; test-keys dapat muncul pada build pengembangan.",
            if (integrity.any { it.contains("test-keys") }) amber else green)
        card("Build type", Build.TYPE ?: "Tidak tersedia",
            "userdebug/eng menandakan varian pengembangan, bukan bukti root.",
            if (Build.TYPE.equals("userdebug", true) || Build.TYPE.equals("eng", true)) amber else green)
        card("Security patch", Build.VERSION.SECURITY_PATCH ?: "Tidak tersedia",
            "Tanggal patch keamanan yang dilaporkan sistem.")

        heading("Root detection")
        addBackend("Magisk", "/data/adb/magisk")
        addBackend("KernelSU", "/data/adb/ksu")
        addBackend("APatch", "/data/adb/ap")
        heading("Device information")
        val battery = registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "Tidak tersedia"
        val status = battery?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING || status == android.os.BatteryManager.BATTERY_STATUS_FULL
        card("Battery", percent, if (charging) "Sedang mengisi daya" else "Tidak sedang mengisi daya", green)
        card("Android version", "Android ${Build.VERSION.RELEASE}", "API level ${Build.VERSION.SDK_INT}")
        card("Model perangkat", "${Build.MANUFACTURER} ${Build.MODEL}", "Codename: ${Build.DEVICE}")
        card("Kernel", System.getProperty("os.version") ?: "Tidak tersedia", "Arsitektur: ${Build.SUPPORTED_ABIS.joinToString()}")
        card("Waktu aktif perangkat", formatUptime(), "Durasi sejak perangkat terakhir dinyalakan.")
        card("RAM", memoryText())
        card("Penyimpanan", storageText())
        heading("System integrity")
        val selinux = try {
            if (File("/sys/fs/selinux/enforce").readText().trim() == "1") "Enforcing" else "Permissive"
        } catch (_: Exception) { "Tidak dapat diverifikasi" }
        card("SELinux", selinux, "Status dibaca jika file sistem dapat diakses.")
        val verifiedBoot = readProperty("ro.boot.verifiedbootstate").ifBlank { "Tidak tersedia" }
        card("Verified Boot", verifiedBoot,
            "Nilai properti boot hanya petunjuk integritas; bukan pemeriksaan sertifikasi lengkap.",
            if (verifiedBoot.equals("green", true) || verifiedBoot == "Tidak tersedia") green else amber)
        val bootLocked = readProperty("ro.boot.flash.locked").ifBlank { "Tidak tersedia" }
        card("Bootloader state", when (bootLocked) { "1" -> "Locked"; "0" -> "Unlocked"; else -> bootLocked },
            "Status bootloader dibaca dari properti sistem yang tersedia.", if (bootLocked == "1") green else amber)
        card("Kondisi sistem", "Pemeriksaan terbatas", "Tidak menyatakan perangkat aman hanya berdasarkan indikator yang terbatas.", amber)
        if (integrity.isNotEmpty()) {
            card("Catatan integritas", integrity.joinToString(" • "),
                "Periksa asal firmware sebelum mengambil kesimpulan.", amber)
        }
        card("Privasi", "Read-only", "Tidak menjalankan perintah root, tidak mengubah boot, kernel, partisi, atau modul.", green)
    }

    private fun renderHistory() {
        heading("Scan history")
        body.addView(text("Catatan disimpan secara lokal di perangkat.", 12f, muted))
        val history = prefs.getString("history", "") ?: ""
        if (history.isBlank()) {
            card("Belum ada riwayat", "Belum ada pemindaian", "Tekan Scan Again pada halaman Beranda untuk memulai.")
        } else {
            history.lines().filter { it.contains("|") }.forEachIndexed { index, line ->
                val parts = line.split("|", limit = 2)
                card("Pemindaian #${index + 1}", parts.getOrElse(1) { "Tidak diketahui" },
                    parts.firstOrNull() ?: "-", if (parts.getOrNull(1)?.contains("ditemukan", true) == true) amber else cyan)
            }
        }
        button("HAPUS RIWAYAT") {
            prefs.edit().remove("history").apply()
            render()
        }
    }

    private fun renderStats() {
        heading("Security statistics")
        val history = (prefs.getString("history", "") ?: "").lines().filter { it.contains("|") }
        val found = history.count { it.substringAfter("|").contains("ditemukan", true) }
        card("Total pemindaian", prefs.getInt("scan_count", 0).toString(), "Jumlah pemeriksaan yang tercatat pada aplikasi.")
        card("Riwayat tersimpan", history.size.toString(), "Entri yang masih tersimpan secara lokal.")
        card("Indikator tercatat", found.toString(), "Angka ini bukan jumlah perangkat yang berhasil di-root.")
        card("Penyimpanan", storageText(), "Ruang tersedia pada partisi data.")
        card("Memori", memoryText(), "RAM tersedia saat ini.")
    }

    private fun renderAbout() {
        heading("About NOVA")
        card("Versi aplikasi", "7.0.0", "Universal Edition • Root & Device Security Monitor")
        card("Pengembang", "NOVA SYSTEMS", "Proyek diagnostik perangkat Android.")
        card("Mode operasi", "Read-only", "Aplikasi hanya membaca informasi yang dapat diakses oleh aplikasi biasa.")
        card("Privasi", "Data lokal", "Riwayat pemindaian disimpan di SharedPreferences pada perangkat dan dapat dihapus dari menu Riwayat.")
        card("Batasan", "Bukan alat root", "Aplikasi tidak memasang, mengaktifkan, atau menghapus root dan tidak memodifikasi sistem.")
        button("KEMBALI KE BERANDA") { selectedTab = 0; render() }
    }

    private fun render() {
        body.removeAllViews()
        when (selectedTab) {
            0 -> renderHome()
            1 -> renderHistory()
            2 -> renderStats()
            else -> renderAbout()
        }
        updateNav()
    }

    private fun updateNav() {
        nav.removeAllViews()
        val labels = listOf("⌂\nBeranda", "▤\nRiwayat", "▥\nStatistik", "◇\nTentang")
        labels.forEachIndexed { index, value ->
            val item = TextView(this).apply {
                text = value
                gravity = Gravity.CENTER
                textSize = 11f
                setTypeface(Typeface.DEFAULT, if (selectedTab == index) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (selectedTab == index) cyan else muted)
                setPadding(0, dp(10), 0, dp(9))
                setOnClickListener { selectedTab = index; render() }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    override fun onResume() {
        super.onResume()
        monitorHandler.removeCallbacks(monitorTask)
        monitorHandler.post(monitorTask)
    }

    override fun onPause() {
        monitorHandler.removeCallbacks(monitorTask)
        super.onPause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        scanCount = prefs.getInt("scan_count", 0)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this).apply { clipToPadding = false }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(20), dp(19), dp(22))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(19), dp(15), dp(19), dp(12))
        }
        val logo = TextView(this).apply {
            text = "N"
            gravity = Gravity.CENTER
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(bg)
            background = bgShape(cyan, 13)
        }
        top.addView(logo, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        brand.addView(text("NOVA ROOT UNIVERSAL", 15f, white, true))
        brand.addView(text("UNIVERSAL DEVICE INTELLIGENCE", 9f, muted, true))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(text("V7.0.0", 11f, cyan, true))
        root.addView(top)
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = bgShape(Color.rgb(8, 17, 32), 20, Color.rgb(31, 63, 99))
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); bottomMargin = dp(8)
        })
        setContentView(root)
        render()
    }
}
