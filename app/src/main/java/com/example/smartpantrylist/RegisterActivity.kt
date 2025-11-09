package com.example.smartpantrylist

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailField: EditText
    private lateinit var passwordField: EditText
    private lateinit var registerBtn: Button
    private lateinit var goToLoginBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        emailField = findViewById(R.id.emailField)
        passwordField = findViewById(R.id.passwordField)
        registerBtn = findViewById(R.id.registerBtn)
        goToLoginBtn = findViewById(R.id.goToLoginBtn)

        // 🔹 Tombol Register
        registerBtn.setOnClickListener {
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi email dan password dulu ya", Toast.LENGTH_SHORT).show()
            } else {
                registerUser(email, password)
            }
        }

        // 🔹 Pindah ke Login
        goToLoginBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Register berhasil ✅", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity2::class.java))
                    finish()
                } else {
                    val errorMessage = task.exception?.message
                    if (errorMessage?.contains("already in use") == true) {
                        // Jika email sudah terdaftar, arahkan ke login
                        Toast.makeText(
                            this,
                            "Email sudah terdaftar, silakan login",
                            Toast.LENGTH_LONG
                        ).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        // Error lain
                        Toast.makeText(this, "Gagal: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
            }
    }
}
