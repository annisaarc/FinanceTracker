package com.example.financetracker // Sesuaikan package kamu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class IntroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        val btnStart = findViewById<Button>(R.id.btnGetStarted)
        btnStart.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))

            finish()
        }
    }
}