package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

class LoginScreen : AppCompatActivity() {

    private lateinit var emailText: EditText
    private lateinit var passwordText: EditText
    private lateinit var loginText: TextView
    private lateinit var lowhead: TextView
    private lateinit var mover2: TextView
    private lateinit var login: Button
    private lateinit var mAuth: FirebaseAuth
    private lateinit var progressbar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_login_screen)

        emailText = findViewById(R.id.email)
        passwordText = findViewById(R.id.editTextTextPassword2)
        loginText = findViewById(R.id.textView)
        login = findViewById(R.id.button)
        progressbar = findViewById(R.id.progressBar1)
        lowhead = findViewById(R.id.lowhead2)
        mover2 = findViewById(R.id.mover2)

        mAuth = FirebaseAuth.getInstance()

        mover2.setOnClickListener {
            startActivity(Intent(this@LoginScreen, Register::class.java))
            finish()
        }

        login.setOnClickListener {
            val email = emailText.text.toString()
            val password = passwordText.text.toString()

            if (TextUtils.isEmpty(email)) {
                emailText.error = "email is required"
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(password)) {
                passwordText.error = "password is required !"
                return@setOnClickListener
            }

            progressbar.visibility = View.VISIBLE
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { _: AuthResult? ->
                    startActivity(Intent(this@LoginScreen, MainActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this@LoginScreen,
                        "Login Failed! Failed to fetch User data",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
