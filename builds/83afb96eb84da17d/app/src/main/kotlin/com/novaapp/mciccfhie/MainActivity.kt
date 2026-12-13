package com.novaapp.mciccfhie

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private var currentCount = 0
    private var stepSize = 1

    private lateinit var tvCounter: TextView
    private lateinit var btnIncrement: MaterialButton
    private lateinit var btnDecrement: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var btnSettings: MaterialButton

    companion object {
        private const val PREF_NAME = "counter_prefs"
        private const val KEY_COUNT = "key_count"
        private const val KEY_STEP = "key_step"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        currentCount = sharedPreferences.getInt(KEY_COUNT, 0)
        stepSize = sharedPreferences.getInt(KEY_STEP, 1)

        tvCounter = findViewById(R.id.tvCounter)
        btnIncrement = findViewById(R.id.btnIncrement)
        btnDecrement = findViewById(R.id.btnDecrement)
        btnReset = findViewById(R.id.btnReset)
        btnSettings = findViewById(R.id.btnSettings)

        updateCounterDisplay()

        btnIncrement.setOnClickListener {
            currentCount += stepSize
            saveAndRefresh()
        }

        btnDecrement.setOnClickListener {
            currentCount -= stepSize
            saveAndRefresh()
        }

        btnReset.setOnClickListener {
            currentCount = 0
            saveAndRefresh()
            Toast.makeText(this, getString(R.string.toast_reset), Toast.LENGTH_SHORT).show()
        }

        btnSettings.setOnClickListener {
            showSettingsDialog()
        }
    }

    private fun saveAndRefresh() {
        sharedPreferences.edit().putInt(KEY_COUNT, currentCount).apply()
        updateCounterDisplay()
    }

    private fun updateCounterDisplay() {
        tvCounter.text = currentCount.toString()
    }

    private fun showSettingsDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null)
        val etStep = dialogView.findViewById<TextInputEditText>(R.id.etStep)
        etStep.setText(stepSize.toString())

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_save) { _, _ ->
                val stepStr = etStep.text.toString()
                if (stepStr.isNotEmpty()) {
                    val parsedStep = stepStr.toIntOrNull()
                    if (parsedStep != null && parsedStep > 0) {
                        stepSize = parsedStep
                        sharedPreferences.edit().putInt(KEY_STEP, stepSize).apply()
                    }
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }
}