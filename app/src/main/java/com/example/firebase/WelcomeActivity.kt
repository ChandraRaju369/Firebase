package com.example.firebase

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val nickname = intent.getStringExtra("nickname") ?: "User"

        findViewById<TextView>(R.id.welcomeText).text = "Welcome, $nickname 🎉"
    }
}
