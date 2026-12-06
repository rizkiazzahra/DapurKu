package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class HomeActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private lateinit var layoutResep: LinearLayout
    private lateinit var tvResepKosong: TextView
    private lateinit var etCariResep: EditText
    private lateinit var ivProfilIcon: ImageView

    private var daftarResep = ArrayList<HashMap<String, String>>()
    private var temaTerakhir = false

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        temaTerakhir = ThemeManager.isDarkMode(this)

        setContentView(R.layout.activity_home)

        db = DatabaseHelper(this)

        layoutResep = findViewById(R.id.layoutResepHome)
        tvResepKosong = findViewById(R.id.tvResepKosong)
        etCariResep = findViewById(R.id.etCariResep)
        ivProfilIcon = findViewById(R.id.tvProfilIcon)

        ivProfilIcon.setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        findViewById<Button>(R.id.btnTambahResep).setOnClickListener {
            startActivity(Intent(this, TambahResepActivity::class.java))
        }

        findViewById<Button>(R.id.btnDaftarResep).setOnClickListener {
            startActivity(Intent(this, DaftarResepActivity::class.java))
        }

        findViewById<Button>(R.id.btnPengaturan).setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        findViewById<TextView>(R.id.btnKategoriMakanan).setOnClickListener {
            bukaKategori("Makanan")
        }

        findViewById<TextView>(R.id.btnKategoriMinuman).setOnClickListener {
            bukaKategori("Minuman")
        }

        findViewById<TextView>(R.id.btnKategoriDessert).setOnClickListener {
            bukaKategori("Dessert")
        }

        findViewById<TextView>(R.id.btnKategoriSehat).setOnClickListener {
            bukaKategori("Makanan Sehat")
        }

        findViewById<TextView>(R.id.navHome).setOnClickListener {
            muatResep()
        }

        findViewById<TextView>(R.id.navResep).setOnClickListener {
            startActivity(Intent(this, DaftarResepActivity::class.java))
        }

        findViewById<TextView>(R.id.navFavorit).setOnClickListener {
            startActivity(Intent(this, FavoritActivity::class.java))
        }

        findViewById<TextView>(R.id.navProfil).setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        etCariResep.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                tampilkanResep(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        muatResep()
        muatFotoProfil()
    }

    override fun onResume() {
        super.onResume()

        val temaSekarang = ThemeManager.isDarkMode(this)

        if (temaTerakhir != temaSekarang) {
            temaTerakhir = temaSekarang
            recreate()
            return
        }

        if (::db.isInitialized) {
            muatResep()
        }

        if (::ivProfilIcon.isInitialized) {
            muatFotoProfil()
        }
    }

    private fun muatFotoProfil() {
        val prefs = getSharedPreferences("ProfilDapurKu", MODE_PRIVATE)
        val foto = prefs.getString("foto", "")

        if (!foto.isNullOrEmpty()) {
            try {
                ivProfilIcon.setImageURI(Uri.parse(foto))

                if (ivProfilIcon.drawable == null) {
                    ivProfilIcon.setImageResource(
                        android.R.drawable.ic_menu_camera
                    )
                }
            } catch (e: Exception) {
                ivProfilIcon.setImageResource(
                    android.R.drawable.ic_menu_camera
                )
            }
        } else {
            ivProfilIcon.setImageResource(
                android.R.drawable.ic_menu_camera
            )
        }
    }

    private fun muatResep() {
        daftarResep = db.tampilResep()
        tampilkanResep(etCariResep.text.toString())
    }

    private fun bukaKategori(kategori: String) {
        val intent = Intent(this, KategoriActivity::class.java)
        intent.putExtra("kategori", kategori)
        startActivity(intent)
    }

    private fun tampilkanResep(keyword: String) {
        layoutResep.removeAllViews()

        val hasil = daftarResep.filter { resep ->
            val nama = resep["nama_resep"] ?: ""
            val kategori = resep["kategori"] ?: ""
            val bahan = resep["bahan"] ?: ""

            nama.contains(keyword, ignoreCase = true) ||
                    kategori.contains(keyword, ignoreCase = true) ||
                    bahan.contains(keyword, ignoreCase = true)
        }

        if (hasil.isEmpty()) {
            tvResepKosong.visibility = View.VISIBLE

            tvResepKosong.text = if (keyword.isBlank()) {
                "Belum ada resep. Yuk, tambahkan resep pertamamu!"
            } else {
                "Resep tidak ditemukan."
            }

            return
        }

        tvResepKosong.visibility = View.GONE

        for (resep in hasil) {
            layoutResep.addView(buatKartuResep(resep))
        }
    }

    private fun buatKartuResep(
        resep: HashMap<String, String>
    ): View {

        val darkMode = ThemeManager.isDarkMode(this)

        val warnaNama = if (darkMode) {
            Color.rgb(255, 244, 240)
        } else {
            Color.rgb(53, 37, 34)
        }

        val warnaKategori = if (darkMode) {
            Color.rgb(200, 110, 135)
        } else {
            Color.rgb(128, 0, 32)
        }

        val warnaWaktu = if (darkMode) {
            Color.rgb(192, 170, 165)
        } else {
            Color.rgb(150, 132, 125)
        }

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = getDrawable(R.drawable.bg_card)
            isClickable = true
            isFocusable = true
        }

        val parameterKartu = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(116)
        ).apply {
            bottomMargin = dp(10)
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
                    foto.setImageResource(
                        android.R.drawable.ic_menu_gallery
                    )
                }
            } catch (e: Exception) {
                foto.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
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

        return kartu.apply {
            layoutParams = parameterKartu
        }
    }

    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
