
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

class EditResepActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private var idResep = -1
    private var fotoUri: String? = null

    private lateinit var ivFoto: ImageView
    private lateinit var etNama: EditText
    private lateinit var spKategori: Spinner
    private lateinit var etBahan: EditText
    private lateinit var etLangkah: EditText
    private lateinit var etWaktu: EditText

    private val daftarKategori = arrayOf(
        "Makanan",
        "Minuman",
        "Dessert",
        "Makanan Sehat"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_resep)

        db = DatabaseHelper(this)
        idResep = intent.getIntExtra("id", -1)

        ivFoto = findViewById(R.id.ivFotoEdit)
        etNama = findViewById(R.id.etNamaEdit)
        spKategori = findViewById(R.id.spKategoriEdit)
        etBahan = findViewById(R.id.etBahanEdit)
        etLangkah = findViewById(R.id.etLangkahEdit)
        etWaktu = findViewById(R.id.etWaktuEdit)

        val btnPilihFoto = findViewById<Button>(R.id.btnPilihFotoEdit)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanEdit)
        val btnBatal = findViewById<Button>(R.id.btnBatalEdit)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spKategori.adapter = adapter

        muatDataResep()

        btnPilihFoto.setOnClickListener {
            pilihFoto()
        }

        btnSimpan.setOnClickListener {
            simpanPerubahan()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun muatDataResep() {
        val resep = db.tampilResep().find {
            it["id"]?.toIntOrNull() == idResep
        }

        if (resep == null) {
            Toast.makeText(
                this,
                "Resep tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        etNama.setText(resep["nama_resep"] ?: "")
        etBahan.setText(resep["bahan"] ?: "")
        etLangkah.setText(resep["langkah"] ?: "")
        etWaktu.setText(resep["waktu"] ?: "")

        val kategori = resep["kategori"] ?: "Makanan"
        val posisi = daftarKategori.indexOf(kategori)

        if (posisi >= 0) {
            spKategori.setSelection(posisi)
        }

        fotoUri = resep["foto_uri"]

        if (!fotoUri.isNullOrEmpty()) {
            try {
                ivFoto.setImageURI(Uri.parse(fotoUri))
            } catch (e: Exception) {
                ivFoto.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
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

    @Deprecated("Deprecated in Android, tetap digunakan agar tidak perlu menambah library")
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
                // Izin mungkin sudah tersimpan sebelumnya.
            }

            fotoUri = uri.toString()
            ivFoto.setImageURI(uri)
        }
    }

    private fun simpanPerubahan() {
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
            return
        }

        val berhasil = db.editResep(
            idResep,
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
                "Resep berhasil diperbarui",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        } else {
            Toast.makeText(
                this,
                "Gagal memperbarui resep",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
