package com.novaapp.mhdehahff

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnCheckUpdate = findViewById<Button>(R.id.btnCheckUpdate)
        btnCheckUpdate.setOnClickListener {
            Toast.makeText(this, "আপনি লেটেস্ট ভার্সন (1.0.0) ব্যবহার করছেন।", Toast.LENGTH_LONG).show()
        }
    }
}