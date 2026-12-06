package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class KategoriActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private lateinit var layoutDaftarKategori: LinearLayout

    private var kategoriDipilih: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kategori)

        db = DatabaseHelper(this)
        kategoriDipilih = intent.getStringExtra("kategori") ?: "Makanan"

        findViewById<TextView>(R.id.tvJudulKategori).text = kategoriDipilih
        layoutDaftarKategori = findViewById(R.id.layoutDaftarKategori)

        findViewById<TextView>(R.id.btnKembaliKategori).setOnClickListener {
            finish()
        }

        tampilkanResepKategori()
    }

    private fun tampilkanResepKategori() {
        layoutDaftarKategori.removeAllViews()

        val darkMode = ThemeManager.isDarkMode(this)

        val warnaKartu = if (darkMode) {
            Color.rgb(48, 37, 42)
        } else {
            Color.WHITE
        }

        val warnaGaris = if (darkMode) {
            Color.rgb(81, 68, 72)
        } else {
            Color.rgb(240, 231, 226)
        }

        val warnaJudul = if (darkMode) {
            Color.rgb(248, 237, 239)
        } else {
            Color.rgb(53, 37, 34)
        }

        val warnaSekunder = if (darkMode) {
            Color.rgb(189, 169, 174)
        } else {
            Color.rgb(150, 132, 125)
        }

        val warnaFoto = if (darkMode) {
            Color.rgb(62, 48, 54)
        } else {
            Color.rgb(248, 238, 233)
        }

        val hasil = db.tampilResep().filter {
            it["kategori"].equals(kategoriDipilih, ignoreCase = true)
        }

        if (hasil.isEmpty()) {
            val kosong = TextView(this).apply {
                text = "Belum ada resep dalam kategori ini."
                textSize = 14f
                setTextColor(warnaSekunder)
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(35), dp(20), dp(35))
            }

            layoutDaftarKategori.addView(kosong)
            return
        }

        for (resep in hasil) {

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))

                background = GradientDrawable().apply {
                    setColor(warnaKartu)
                    cornerRadius = dp(18).toFloat()
                    setStroke(dp(1), warnaGaris)
                }
            }

            val foto = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(95),
                    dp(95)
                )

                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(warnaFoto)
                setImageResource(android.R.drawable.ic_menu_gallery)

                val uri = resep["foto_uri"].orEmpty()

                if (uri.isNotEmpty()) {
                    try {
                        setImageURI(Uri.parse(uri))
                    } catch (e: Exception) {
                        setImageResource(android.R.drawable.ic_menu_gallery)
                    }
                }
            }

            val informasi = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), 0, 0, 0)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                )
            }

            val nama = TextView(this).apply {
                text = resep["nama_resep"].orEmpty()
                textSize = 15f
                setTextColor(warnaJudul)
                setTypeface(null, Typeface.BOLD)
            }

            val waktu = TextView(this).apply {
                text = "⏱ ${resep["waktu"].orEmpty()}"
                textSize = 12f
                setTextColor(warnaSekunder)
                setPadding(0, dp(7), 0, 0)
            }

            informasi.addView(nama)
            informasi.addView(waktu)

            kartu.addView(foto)
            kartu.addView(informasi)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = dp(12)
            kartu.layoutParams = params

            kartu.setOnClickListener {
                val intent = Intent(
                    this,
                    DetailResepActivity::class.java
                )

                intent.putExtra(
                    "id",
                    resep["id"]?.toIntOrNull() ?: -1
                )

                startActivity(intent)
            }

            layoutDaftarKategori.addView(kartu)
        }
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
