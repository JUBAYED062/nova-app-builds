package com.novaapp.mffabbjhc

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.novaapp.mffabbjhc.R

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private var count: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        count = prefs.getInt("key_count", 0)

        val tvCount = findViewById<TextView>(R.id.tvCount)
        val btnIncrement = findViewById<Button>(R.id.btnIncrement)
        val btnReset = findViewById<Button>(R.id.btnReset)

        tvCount.text = count.toString()

        btnIncrement.setOnClickListener {
            count++
            prefs.edit().putInt("key_count", count).apply()
            tvCount.text = count.toString()
        }

        btnReset.setOnClickListener {
            count = 0
            prefs.edit().putInt("key_count", count).apply()
            tvCount.text = count.toString()
        }
    }
}