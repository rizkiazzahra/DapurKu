package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class DaftarResepActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private lateinit var layoutDaftarResep: LinearLayout
    private lateinit var tvKosong: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_daftar_resep)

        db = DatabaseHelper(this)

        layoutDaftarResep = findViewById(R.id.layoutDaftarResep)
        tvKosong = findViewById(R.id.tvKosong)

        findViewById<Button>(R.id.btnTambahResep).setOnClickListener {
            startActivity(Intent(this, TambahResepActivity::class.java))
        }

        // Navigasi bawah
        findViewById<TextView>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<TextView>(R.id.navResep).setOnClickListener {
            muatResep()
        }

        findViewById<TextView>(R.id.navFavorit).setOnClickListener {
            startActivity(Intent(this, FavoritActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.navProfil).setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
            finish()
        }

        muatResep()
    }

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized) {
            muatResep()
        }
    }

    private fun muatResep() {
        layoutDaftarResep.removeAllViews()

        val daftarData = db.tampilResep()

        if (daftarData.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            return
        }

        tvKosong.visibility = View.GONE

        for (resep in daftarData) {
            layoutDaftarResep.addView(buatKartuResep(resep))
        }
    }

    private fun buatKartuResep(
        resep: HashMap<String, String>
    ): View {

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

        val warnaNama = if (darkMode) {
            Color.rgb(248, 237, 239)
        } else {
            Color.rgb(53, 37, 34)
        }

        val warnaKategori = if (darkMode) {
            Color.rgb(217, 139, 160)
        } else {
            Color.rgb(128, 0, 32)
        }

        val warnaWaktu = if (darkMode) {
            Color.rgb(189, 169, 174)
        } else {
            Color.rgb(150, 132, 125)
        }

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(warnaKartu)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), warnaGaris)
            }

            isClickable = true
            isFocusable = true
        }

        val parameterKartu = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(116)
        ).apply {
            bottomMargin = dp(12)
        }

        val foto = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(96), dp(96))
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(android.R.drawable.ic_menu_gallery)
            contentDescription = "Foto resep"
        }

        val fotoUri = resep["foto_uri"]

        if (!fotoUri.isNullOrBlank()) {
            try {
                foto.setImageURI(Uri.parse(fotoUri))

                if (foto.drawable == null) {
                    foto.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } catch (e: Exception) {
                foto.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        val kolomTeks = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, 0, 0)

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            )
        }

        val nama = TextView(this).apply {
            text = resep["nama_resep"] ?: "Tanpa Nama"
            textSize = 15f
            setTextColor(warnaNama)
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
        }

        val kategori = TextView(this).apply {
            text = resep["kategori"] ?: ""
            textSize = 12f
            setTextColor(warnaKategori)
            setPadding(0, dp(5), 0, dp(4))
        }

        val waktu = TextView(this).apply {
            text = "⏱ ${resep["waktu"] ?: "-"}"
            textSize = 11f
            setTextColor(warnaWaktu)
        }

        kolomTeks.addView(nama)
        kolomTeks.addView(kategori)
        kolomTeks.addView(waktu)

        kartu.addView(foto)
        kartu.addView(kolomTeks)

        kartu.setOnClickListener {
            val intent = Intent(this, DetailResepActivity::class.java)
            intent.putExtra("id", resep["id"]?.toIntOrNull() ?: -1)
            startActivity(intent)
        }

        kartu.layoutParams = parameterKartu

        return kartu
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
