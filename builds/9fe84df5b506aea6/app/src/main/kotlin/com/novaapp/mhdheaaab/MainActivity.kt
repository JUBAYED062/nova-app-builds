package com.novaapp.mhdheaaab

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private var chocolateCount = 0

    private lateinit var tvChocoCount: TextView
    private lateinit var tvMood: TextView
    private lateinit var btnEatChoco: Button
    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("JUBAIR_PREFS", Context.MODE_PRIVATE)
        chocolateCount = sharedPreferences.getInt("CHOCO_COUNT", 0)

        tvChocoCount = findViewById(R.id.tvChocoCount)
        tvMood = findViewById(R.id.tvMood)
        btnEatChoco = findViewById(R.id.btnEatChoco)
        btnReset = findViewById(R.id.btnReset)

        updateUI()

        btnEatChoco.setOnClickListener {
            chocolateCount++
            saveCount()
            updateUI()
            showMoodMessage()
        }

        btnReset.setOnClickListener {
            chocolateCount = 0
            saveCount()
            updateUI()
            Toast.makeText(this, "تم إعادة تعيين العداد يا جوبير!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveCount() {
        sharedPreferences.edit().putInt("CHOCO_COUNT", chocolateCount).apply()
    }

    private fun updateUI() {
        tvChocoCount.text = chocolateCount.toString()
        when {
            chocolateCount == 0 -> tvMood.text = "في انتظار القطعة الأولى"
            chocolateCount < 5 -> tvMood.text = "بداية حلوة 🍫"
            chocolateCount < 15 -> tvMood.text = "مزاج عالي وسعيد ✨"
            else -> tvMood.text = "ملك الشوكولاتة المتوج 👑"
        }
    }

    private fun showMoodMessage() {
        val messages = listOf(
            "صحة وعافية يا جوبير!",
            "طعمها رائع أليس كذلك؟",
            "المزيد من السعادة والشوكولاتة!",
            "طاقة إيجابية جديدة!"
        )
        val randomMessage = messages.random()
        Toast.makeText(this, randomMessage, Toast.LENGTH_SHORT).show()
    }
}