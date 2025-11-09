package com.example.smartpantrylist

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailField: EditText
    private lateinit var passwordField: EditText
    private lateinit var loginBtn: Button
    private lateinit var goToRegisterBtn: Button

    private lateinit var veggie: ImageView
    private lateinit var fruit: ImageView
    private lateinit var meat: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        emailField = findViewById(R.id.emailField)
        passwordField = findViewById(R.id.passwordField)
        loginBtn = findViewById(R.id.loginBtn)
        goToRegisterBtn = findViewById(R.id.goToRegisterBtn)

        fruit = findViewById(R.id.fruitImage)

        fruit.visibility = View.VISIBLE

        startFloatingAnimation(fruit, 400)


        loginBtn.setOnClickListener {
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi email dan password dulu ya", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }

        goToRegisterBtn.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login berhasil ✅", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity2::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Login gagal: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun startFloatingAnimation(item: ImageView, delay: Long) {
        item.animate()
            .translationYBy(-20f) // naik sedikit
            .setStartDelay(delay)
            .setDuration(1200)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                item.animate()
                    .translationYBy(20f) // turun lagi
                    .setDuration(1200)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        startFloatingAnimation(item, 0)
                    }.start()
            }.start()
    }

}
