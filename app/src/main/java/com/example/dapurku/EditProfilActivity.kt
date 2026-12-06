
package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class EditProfilActivity : Activity() {

    private lateinit var ivFoto: ImageView
    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var etProdi: EditText
    private lateinit var etFakultas: EditText
    private lateinit var etUniversitas: EditText

    private val REQUEST_FOTO = 100
    private val PREF_NAME = "ProfilDapurKu"

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profil)

        // Menghubungkan komponen XML
        ivFoto = findViewById(R.id.ivFotoProfil)
        etNama = findViewById(R.id.etNamaProfil)
        etNim = findViewById(R.id.etNimProfil)
        etProdi = findViewById(R.id.etProdiProfil)
        etFakultas = findViewById(R.id.etFakultasProfil)
        etUniversitas = findViewById(R.id.etUniversitasProfil)

        val prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)

        // Mengambil data yang sudah tersimpan
        etNama.setText(prefs.getString("nama", ""))
        etNim.setText(prefs.getString("nim", ""))
        etProdi.setText(prefs.getString("prodi", ""))
        etFakultas.setText(prefs.getString("fakultas", ""))
        etUniversitas.setText(prefs.getString("universitas", ""))

        // Mengambil foto profil
        val foto = prefs.getString("foto", "")

        if (!foto.isNullOrEmpty()) {
            try {
                ivFoto.setImageURI(Uri.parse(foto))
            } catch (e: Exception) {
                ivFoto.setImageResource(android.R.drawable.ic_menu_camera)
            }
        }

        // Memilih foto
        findViewById<TextView>(R.id.btnPilihFoto).setOnClickListener {

            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }

            startActivityForResult(intent, REQUEST_FOTO)
        }

        // Menyimpan profil
        findViewById<Button>(R.id.btnSimpanProfil).setOnClickListener {

            val nama = etNama.text.toString().trim()

            if (nama.isEmpty()) {
                etNama.error = "Nama tidak boleh kosong"
                etNama.requestFocus()
                return@setOnClickListener
            }

            prefs.edit()
                .putString("nama", nama)
                .putString("nim", etNim.text.toString().trim())
                .putString("prodi", etProdi.text.toString().trim())
                .putString("fakultas", etFakultas.text.toString().trim())
                .putString("universitas", etUniversitas.text.toString().trim())
                .apply()

            Toast.makeText(
                this,
                "Profil berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    // Hasil pemilihan foto
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (
            requestCode == REQUEST_FOTO &&
            resultCode == RESULT_OK &&
            data?.data != null
        ) {
            val uri = data.data!!

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Izin foto sudah tersedia
            }

            ivFoto.setImageURI(uri)

            getSharedPreferences(PREF_NAME, MODE_PRIVATE)
                .edit()
                .putString("foto", uri.toString())
                .apply()
        }
    }
}
