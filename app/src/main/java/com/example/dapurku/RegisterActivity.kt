package com.example.dapurku

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class RegisterActivity : Activity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmailRegister)
        val etPassword = findViewById<EditText>(R.id.etPasswordRegister)
        val etKonfirmasi = findViewById<EditText>(R.id.etKonfirmasiPassword)
        val btnDaftar = findViewById<Button>(R.id.btnDaftar)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnDaftar.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val konfirmasi = etKonfirmasi.text.toString()

            if (nama.isEmpty() || email.isEmpty() ||
                password.isEmpty() || konfirmasi.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "Semua kolom harus diisi",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (password.length < 6) {

                Toast.makeText(
                    this,
                    "Kata sandi minimal 6 karakter",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (password != konfirmasi) {

                Toast.makeText(
                    this,
                    "Konfirmasi kata sandi tidak cocok",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                btnDaftar.isEnabled = false
                btnDaftar.text = "Memproses..."

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->

                        if (task.isSuccessful) {

                            val user = auth.currentUser

                            if (user != null) {

                                val profile = UserProfileChangeRequest.Builder()
                                    .setDisplayName(nama)
                                    .build()

                                user.updateProfile(profile)
                                    .addOnCompleteListener { profileTask ->

                                        // Logout setelah pendaftaran selesai
                                        auth.signOut()

                                        if (profileTask.isSuccessful) {
                                            Toast.makeText(
                                                this,
                                                "Pendaftaran berhasil! Silakan login.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                this,
                                                "Akun berhasil dibuat, tetapi nama profil gagal disimpan. Silakan login.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                        finish()
                                    }

                            } else {

                                auth.signOut()

                                Toast.makeText(
                                    this,
                                    "Akun berhasil dibuat. Silakan login.",
                                    Toast.LENGTH_LONG
                                ).show()

                                finish()
                            }

                        } else {

                            btnDaftar.isEnabled = true
                            btnDaftar.text = "Daftar"

                            Toast.makeText(
                                this,
                                task.exception?.localizedMessage
                                    ?: "Pendaftaran gagal",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }
}
