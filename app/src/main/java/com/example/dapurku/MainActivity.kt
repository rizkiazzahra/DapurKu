
package com.example.dapurku

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class MainActivity : Activity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Cek apakah pengguna sudah pernah login
        if (auth.currentUser != null) {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(
                    this,
                    "Email dan kata sandi harus diisi",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                btnLogin.isEnabled = false
                btnLogin.text = "Memproses..."

                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->

                        btnLogin.isEnabled = true
                        btnLogin.text = "Masuk"

                        if (task.isSuccessful) {

                            Toast.makeText(
                                this,
                                "Login berhasil! Selamat datang di DapurKu",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(
                                this,
                                HomeActivity::class.java
                            )

                            startActivity(intent)
                            finish()

                        } else {

                            Toast.makeText(
                                this,
                                "Email atau kata sandi salah. Silakan periksa kembali.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
        }

        tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}
