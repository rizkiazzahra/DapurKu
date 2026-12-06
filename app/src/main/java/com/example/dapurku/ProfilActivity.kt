
package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Switch
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class ProfilActivity : Activity() {

    private lateinit var auth: FirebaseAuth
    private val PREF_NAME = "ProfilDapurKu"

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        auth = FirebaseAuth.getInstance()

        val switchTema = findViewById<Switch>(R.id.switchTema)

        switchTema.isChecked = ThemeManager.isDarkMode(this)

        switchTema.setOnCheckedChangeListener { _, isChecked ->
            ThemeManager.setDarkMode(this, isChecked)
            recreate()
        }

        // Tombol Edit Akun
        findViewById<Button>(R.id.btnEditProfil).setOnClickListener {
            startActivity(
                Intent(this, EditProfilActivity::class.java)
            )
        }

        // Navigasi bawah
        findViewById<TextView>(R.id.navHome).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.navResep).setOnClickListener {
            startActivity(Intent(this, DaftarResepActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.navFavorit).setOnClickListener {
            startActivity(Intent(this, FavoritActivity::class.java))
            finish()
        }

        findViewById<TextView>(R.id.navProfil).setOnClickListener {
            // Tetap di halaman Profil
        }

        // Logout
        findViewById<Button>(R.id.btnKeluar).setOnClickListener {
            auth.signOut()

            Toast.makeText(
                this,
                "Berhasil keluar dari akun",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        val prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)

        // Nama akun
        findViewById<TextView>(R.id.tvNamaTampilan).text =
            prefs.getString(
                "nama",
                auth.currentUser?.displayName ?: "Pengguna DapurKu"
            )?.ifBlank { "Pengguna DapurKu" }

        // Email
        findViewById<TextView>(R.id.tvEmailProfil).text =
            auth.currentUser?.email ?: "Email tidak tersedia"

        // Informasi pribadi
        findViewById<TextView>(R.id.tvNimProfil).text =
            "NIM: ${prefs.getString("nim", "-")}"

        findViewById<TextView>(R.id.tvProdiProfil).text =
            "Program Studi: ${prefs.getString("prodi", "-")}"

        findViewById<TextView>(R.id.tvFakultasProfil).text =
            "Fakultas: ${prefs.getString("fakultas", "-")}"

        findViewById<TextView>(R.id.tvUniversitasProfil).text =
            "Universitas: ${prefs.getString("universitas", "-")}"

        // Foto profil
        val foto = prefs.getString("foto", "")

        if (!foto.isNullOrEmpty()) {
            try {
                findViewById<ImageView>(R.id.ivFotoProfil)
                    .setImageURI(Uri.parse(foto))
            } catch (e: Exception) {
                findViewById<ImageView>(R.id.ivFotoProfil)
                    .setImageResource(android.R.drawable.ic_menu_camera)
            }
        }
    }
}
