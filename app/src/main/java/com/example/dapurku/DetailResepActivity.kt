
package com.example.dapurku

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class DetailResepActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private var idResep: Int = -1
    private var resep: HashMap<String, String>? = null

    private lateinit var btnFavorit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_resep)

        db = DatabaseHelper(this)
        idResep = intent.getIntExtra("id", -1)

        btnFavorit = findViewById(R.id.btnFavoritDetail)

        findViewById<TextView>(R.id.btnKembaliDetail)
            .setOnClickListener {
                finish()
            }

        findViewById<Button>(R.id.btnEditDetail)
            .setOnClickListener {
                val intent = Intent(this, EditResepActivity::class.java)
                intent.putExtra("id", idResep)
                startActivity(intent)
            }

        findViewById<Button>(R.id.btnHapusDetail)
            .setOnClickListener {
                konfirmasiHapus()
            }

        btnFavorit.setOnClickListener {
            ubahStatusFavorit()
        }

        muatDetail()
    }

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized) {
            muatDetail()
        }
    }

    private fun muatDetail() {
        resep = db.tampilResep().find {
            it["id"]?.toIntOrNull() == idResep
        }

        val data = resep

        if (data == null) {
            Toast.makeText(
                this,
                "Resep tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        findViewById<TextView>(R.id.tvNamaDetail).text =
            data["nama_resep"]

        findViewById<TextView>(R.id.tvKategoriDetail).text =
            data["kategori"]

        findViewById<TextView>(R.id.tvWaktuDetail).text =
            "⏱ ${data["waktu"]}"

        findViewById<TextView>(R.id.tvBahanDetail).text =
            data["bahan"]

        findViewById<TextView>(R.id.tvLangkahDetail).text =
            data["langkah"]

        val foto = findViewById<ImageView>(R.id.ivFotoDetail)
        val fotoUri = data["foto_uri"].orEmpty()

        if (fotoUri.isNotEmpty()) {
            try {
                foto.setImageURI(Uri.parse(fotoUri))
            } catch (e: Exception) {
                foto.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
        } else {
            foto.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        perbaruiTombolFavorit(data["favorit"] == "1")
    }

    private fun perbaruiTombolFavorit(favorit: Boolean) {
        if (favorit) {
            btnFavorit.text = "♥  Hapus dari Favorit"
        } else {
            btnFavorit.text = "♡  Tambahkan ke Favorit"
        }
    }

    private fun ubahStatusFavorit() {
        val data = resep ?: return
        val statusSekarang = data["favorit"] == "1"
        val statusBaru = !statusSekarang

        if (db.ubahFavorit(idResep, statusBaru)) {
            Toast.makeText(
                this,
                if (statusBaru) {
                    "Resep ditambahkan ke favorit"
                } else {
                    "Resep dihapus dari favorit"
                },
                Toast.LENGTH_SHORT
            ).show()

            muatDetail()
        } else {
            Toast.makeText(
                this,
                "Gagal mengubah favorit",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // DIALOG KONFIRMASI HAPUS
    private fun konfirmasiHapus() {

        val darkMode = ThemeManager.isDarkMode(this)

        val warnaLatar = if (darkMode) {
            Color.rgb(48, 37, 42)
        } else {
            Color.WHITE
        }

        val warnaJudul = if (darkMode) {
            Color.rgb(248, 237, 239)
        } else {
            Color.rgb(53, 37, 34)
        }

        val warnaPesan = if (darkMode) {
            Color.rgb(189, 169, 174)
        } else {
            Color.rgb(120, 110, 105)
        }

        val warnaBatal = if (darkMode) {
            Color.rgb(81, 68, 72)
        } else {
            Color.rgb(240, 240, 240)
        }

        val warnaTeksBatal = if (darkMode) {
            Color.WHITE
        } else {
            Color.rgb(80, 80, 80)
        }

        val warnaAksen = if (darkMode) {
            Color.rgb(168, 50, 80)
        } else {
            Color.rgb(128, 0, 32)
        }

        val isiDialog = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(24))

            background = GradientDrawable().apply {
                setColor(warnaLatar)
                cornerRadius = dp(22).toFloat()
            }
        }

        // Ikon tempat sampah
        val ikon = TextView(this).apply {
            text = "🗑️"
            textSize = 30f
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                setColor(Color.rgb(255, 235, 238))
                shape = GradientDrawable.OVAL
            }
        }

        isiDialog.addView(
            ikon,
            LinearLayout.LayoutParams(dp(68), dp(68))
        )

        // Judul dialog
        val judul = TextView(this).apply {
            text = "Hapus Resep?"
            textSize = 21f
            setTextColor(warnaJudul)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(8))
        }

        isiDialog.addView(judul)

        // Pesan konfirmasi
        val pesan = TextView(this).apply {
            text = "Apakah kamu yakin ingin menghapus resep ini? Resep yang sudah dihapus tidak dapat dikembalikan."
            textSize = 14f
            setTextColor(warnaPesan)
            gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(4), dp(24))
        }

        isiDialog.addView(pesan)

        // Baris tombol
        val barisTombol = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        // Tombol Batal
        val btnBatal = TextView(this).apply {
            text = "Batal"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(warnaTeksBatal)
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                setColor(warnaBatal)
                cornerRadius = dp(12).toFloat()
            }

            isClickable = true
            isFocusable = true
        }

        // Tombol Ya, Hapus
        val btnHapus = TextView(this).apply {
            text = "Ya, Hapus"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                setColor(warnaAksen)
                cornerRadius = dp(12).toFloat()
            }

            isClickable = true
            isFocusable = true
        }

        val parameterTombol = LinearLayout.LayoutParams(
            0,
            dp(48),
            1f
        ).apply {
            marginStart = dp(5)
            marginEnd = dp(5)
        }

        barisTombol.addView(btnBatal, parameterTombol)
        barisTombol.addView(btnHapus, parameterTombol)

        isiDialog.addView(barisTombol)

        // Membuat dialog
        val dialog = AlertDialog.Builder(this)
            .setView(isiDialog)
            .create()

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        // Aksi tombol Batal
        btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        // Aksi tombol Hapus
        btnHapus.setOnClickListener {
            dialog.dismiss()

            if (db.hapusResep(idResep)) {
                Toast.makeText(
                    this,
                    "Resep berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {
                Toast.makeText(
                    this,
                    "Gagal menghapus resep",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Mengubah ukuran dp
    private fun dp(nilai: Int): Int {
        return (nilai * resources.displayMetrics.density).toInt()
    }
}
