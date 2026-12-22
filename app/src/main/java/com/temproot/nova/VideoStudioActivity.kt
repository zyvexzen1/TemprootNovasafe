package com.temproot.nova

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class VideoStudioActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(4, 8, 18)
    private val cyan = Color.rgb(0, 211, 255)
    private val white = Color.rgb(239, 247, 255)
    private val muted = Color.rgb(145, 166, 198)
    private lateinit var script: EditText
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }

    private fun action(value: String, onClick: () -> Unit) {
        val b = Button(this).apply {
            text = value
            isAllCaps = false
            setTextColor(Color.rgb(0, 18, 30))
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(cyan, Color.rgb(25, 111, 255))).apply { cornerRadius = dp(14).toFloat() }
            setOnClickListener { onClick() }
        }
        content.addView(b, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
    }

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        tts = TextToSpeech(this, this)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
            setBackgroundColor(bg)
        }
        scroll.addView(content)
        setContentView(scroll)

        content.addView(label("NOVA AI VIDEO", 23f, white, true))
        content.addView(label("VIDEO STUDIO • BETA", 10f, cyan, true))
        content.addView(label(
            "Ruang kerja video dalam satu aplikasi. Fitur AI online memerlukan layanan AI/server yang akan dihubungkan pada tahap berikutnya.",
            13f, muted).apply { setPadding(0, dp(12), 0, dp(18)) })

        content.addView(label("IDE / ARAHAN VIDEO", 12f, cyan, true))
        val prompt = EditText(this).apply {
            hint = "Contoh: cerita misteri 60 detik di kota tua..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            minLines = 3
            gravity = android.view.Gravity.TOP
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = GradientDrawable().apply {
                setColor(Color.rgb(12, 23, 43)); cornerRadius = dp(15).toFloat()
                setStroke(dp(1), Color.rgb(31, 70, 111))
            }
        }
        content.addView(prompt, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        content.addView(label("DRAFT NASKAH", 12f, cyan, true).apply { setPadding(0, dp(18), 0, dp(8)) })
        script = EditText(this).apply {
            hint = "Naskah video akan ditulis di sini..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            minLines = 7
            gravity = android.view.Gravity.TOP
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = GradientDrawable().apply {
                setColor(Color.rgb(12, 23, 43)); cornerRadius = dp(15).toFloat()
                setStroke(dp(1), Color.rgb(31, 70, 111))
            }
        }
        content.addView(script, LinearLayout.LayoutParams(-1, -2))

        status = label("Status: siap", 12f, muted).apply { setPadding(0, dp(12), 0, dp(4)) }
        content.addView(status)

        action("SUSUN DRAFT DARI IDE") {
            val idea = prompt.text.toString().trim()
            if (idea.isBlank()) {
                status.text = "Isi ide video terlebih dahulu."
            } else {
                script.setText("JUDUL: $idea\n\nPEMBUKA\nMulai dengan satu kalimat yang membuat penonton penasaran.\n\nADEGAN 1\nPerkenalkan tokoh, tempat, dan situasi utama.\n\nADEGAN 2\nBangun konflik dan berikan detail penting.\n\nPENUTUP\nAkhiri dengan kesimpulan atau kejutan yang sesuai dengan ide.\n\nCatatan: ini kerangka draft lokal, belum merupakan hasil generasi AI.")
                status.text = "Kerangka draft lokal dibuat. AI online belum tersambung."
            }
        }
        action("BACA NASKAH • TEXT TO SPEECH") {
            val text = script.text.toString().trim()
            if (!ttsReady) status.text = "Mesin suara sedang disiapkan."
            else if (text.isBlank()) status.text = "Tulis naskah terlebih dahulu."
            else {
                tts?.language = Locale("id", "ID")
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nova_script")
                status.text = "Membacakan naskah dengan mesin suara perangkat."
            }
        }
        action("IMPOR GAMBAR / VIDEO") {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*", "audio/*"))
            }
            startActivityForResult(pick, 41)
        }
        action("KEMBALI KE TEMPROOT NOVA") { finish() }

        content.addView(label(
            "Tahap beta: editor timeline, generator gambar/video AI, subtitle otomatis, dan ekspor MP4 akan ditambahkan setelah integrasi layanan dan pengujian. Tidak ada biaya kredit internal di aplikasi; layanan AI eksternal dapat memiliki batas gratis atau biaya sendiri.",
            11f, muted).apply { setPadding(0, dp(18), 0, 0) })
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = Locale("id", "ID")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
