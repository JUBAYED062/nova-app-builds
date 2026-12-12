package com.novaapp.mgfebehdc

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var count = 0
    private var target = 33
    private val targets = arrayOf(33, 100, 500, 1000)
    private val bengaliDigits = arrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private lateinit var prefs: SharedPreferences
    private lateinit var tvCount: TextView
    private lateinit var tvTargetDisplay: TextView
    private lateinit var tvGoalStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("CounterPrefs", Context.MODE_PRIVATE)
        count = prefs.getInt("CURRENT_COUNT", 0)
        target = prefs.getInt("CURRENT_TARGET", 33)

        tvCount = findViewById(R.id.tvCount)
        tvTargetDisplay = findViewById(R.id.tvTargetDisplay)
        tvGoalStatus = findViewById(R.id.tvGoalStatus)

        val circleContainer: FrameLayout = findViewById(R.id.layoutCircleContainer)
        val btnIncrement: Button = findViewById(R.id.btnIncrement)
        val btnDecrement: Button = findViewById(R.id.btnDecrement)
        val btnReset: Button = findViewById(R.id.btnReset)
        val btnChangeTarget: Button = findViewById(R.id.btnChangeTarget)

        circleContainer.setOnClickListener {
            incrementCount()
        }

        btnIncrement.setOnClickListener {
            incrementCount()
        }

        btnDecrement.setOnClickListener {
            if (count > 0) {
                count--
                vibratePhone(20)
                updateUI()
                saveData()
            }
        }

        btnReset.setOnClickListener {
            showResetDialog()
        }

        btnChangeTarget.setOnClickListener {
            showTargetSelectionDialog()
        }

        updateUI()
    }

    private fun incrementCount() {
        count++
        vibratePhone(35)
        if (count == target) {
            vibratePhone(150)
            Toast.makeText(this, getString(R.string.target_achieved), Toast.LENGTH_SHORT).show()
        }
        updateUI()
        saveData()
    }

    private fun updateUI() {
        tvCount.text = toBengaliNumber(count)
        tvTargetDisplay.text = toBengaliNumber(target)

        if (count >= target) {
            tvGoalStatus.text = "অভিনন্দন! লক্ষ্য পূরণ হয়েছে।"
            tvGoalStatus.setTextColor(getColor(R.color.primaryDarkColor))
        } else {
            val remaining = target - count
            tvGoalStatus.text = "আর মাত্র ${toBengaliNumber(remaining)} বার বাকি"
            tvGoalStatus.setTextColor(getColor(R.color.textColorSecondary))
        }
    }

    private fun toBengaliNumber(num: Int): String {
        val s = num.toString()
        val sb = java.lang.StringBuilder()
        for (c in s) {
            if (c in '0'..'9') {
                sb.append(bengaliDigits[c - '0'])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun vibratePhone(duration: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    v.vibrate(duration)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun showResetDialog() {
        AlertDialog.Builder(this)
            .setTitle("পুনরায় শুরু করবেন?")
            .setMessage("আপনি কি গণনার সংখ্যা শূন্য (০) করতে চান?")
            .setPositiveButton("হ্যাঁ") { _, _ ->
                count = 0
                updateUI()
                saveData()
            }
            .setNegativeButton("না", null)
            .show()
    }

    private fun showTargetSelectionDialog() {
        val bengaliTargets = targets.map { "${toBengaliNumber(it)} বার" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("নতুন লক্ষ্যমাত্রা নির্বাচন করুন")
            .setItems(bengaliTargets) { _, which ->
                target = targets[which]
                updateUI()
                saveData()
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun saveData() {
        prefs.edit()
            .putInt("CURRENT_COUNT", count)
            .putInt("CURRENT_TARGET", target)
            .apply()
    }
}