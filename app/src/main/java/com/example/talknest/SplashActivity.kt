package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.talknest.utils.FirebaseUtil.isLoggedIn

class SplashActivity : AppCompatActivity() {
    var icon: ImageView? = null
    var text: TextView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        icon = findViewById(R.id.imageView2)
        text = findViewById(R.id.textView4)
        if (isLoggedIn && intent.extras != null && intent.extras!!.containsKey("id")) {
            val userId = intent.extras!!.getString("id")
        } else if (isLoggedIn) {
            // User logged in normally → go to MainActivity
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        } else {
            // User is NOT logged in → go to login
            Handler().postDelayed({
                startActivity(
                    Intent(
                        this@SplashActivity,
                        LoginScreen::class.java
                    )
                )
                finish()
            }, 1000)
        }
    }
}