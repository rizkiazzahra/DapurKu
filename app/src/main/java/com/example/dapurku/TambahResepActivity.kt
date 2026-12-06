package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast

class TambahResepActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private lateinit var ivFoto: ImageView

    private var fotoUri: String? = null

    private val daftarKategori = arrayOf(
        "Makanan",
        "Minuman",
        "Dessert",
        "Makanan Sehat"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_tambah_resep)

        db = DatabaseHelper(this)

        val etNama = findViewById<EditText>(R.id.etNamaResep)
        val spKategori = findViewById<Spinner>(R.id.spKategori)
        val etBahan = findViewById<EditText>(R.id.etBahan)
        val etLangkah = findViewById<EditText>(R.id.etLangkah)
        val etWaktu = findViewById<EditText>(R.id.etWaktu)

        ivFoto = findViewById(R.id.ivFotoResep)

        val btnPilihFoto = findViewById<Button>(R.id.btnPilihFoto)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanResep)
        val btnBatal = findViewById<Button>(R.id.btnBatal)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spKategori.adapter = adapter

        btnPilihFoto.setOnClickListener {
            pilihFoto()
        }

        btnSimpan.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val kategori = spKategori.selectedItem.toString()
            val bahan = etBahan.text.toString().trim()
            val langkah = etLangkah.text.toString().trim()
            val waktu = etWaktu.text.toString().trim()

            if (nama.isEmpty() || bahan.isEmpty() ||
                langkah.isEmpty() || waktu.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Semua data resep harus diisi",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val berhasil = db.tambahResep(
                nama,
                kategori,
                bahan,
                langkah,
                waktu,
                fotoUri
            )

            if (berhasil) {
                Toast.makeText(
                    this,
                    "Resep berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Gagal menyimpan resep",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun pilihFoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "image/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)

        startActivityForResult(intent, 100)
    }

    @Deprecated("Menggunakan API bawaan Android tanpa library tambahan")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Izin mungkin sudah tersimpan.
            }

            fotoUri = uri.toString()
            ivFoto.setImageURI(uri)
        }
    }
}
