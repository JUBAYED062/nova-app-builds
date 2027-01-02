package com.novaapp.mdefdacjf

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvSpeed: TextView
    private lateinit var btnDrive: Button
    private var currentSpeed = 280
    private var isDriving = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("GtrGamePrefs", MODE_PRIVATE)
        currentSpeed = prefs.getInt("saved_speed", 315)

        tvSpeed = findViewById(R.id.tvSpeed)
        btnDrive = findViewById(R.id.btnDrive)

        updateSpeedDisplay()

        btnDrive.setOnClickListener {
            isDriving = !isDriving
            if (isDriving) {
                currentSpeed = 320
                btnDrive.text = getString(R.string.btn_drive)
            } else {
                currentSpeed = 0
                btnDrive.text = "ব্রেক করা হয়েছে"
            }
            updateSpeedDisplay()
            savePrefs()
        }
    }

    private fun updateSpeedDisplay() {
        tvSpeed.text = currentSpeed.toString()
    }

    private fun savePrefs() {
        prefs.edit().putInt("saved_speed", currentSpeed).apply()
    }
}