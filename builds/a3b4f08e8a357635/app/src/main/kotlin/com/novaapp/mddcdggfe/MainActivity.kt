package com.novaapp.mddcdggfe

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GunGameView
    private lateinit var scoreText: TextView
    private lateinit var timerText: TextView
    private lateinit var highScoreText: TextView
    private lateinit var ammoText: TextView
    private lateinit var reloadBtn: Button
    private lateinit var settingsBtn: Button
    private lateinit var gameOverOverlay: View
    private lateinit var finalScoreText: TextView
    private lateinit var restartBtn: Button

    private lateinit var prefs: SharedPreferences
    private var gameTimer: CountDownTimer? = null
    private var bestScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("gun_game_prefs", Context.MODE_PRIVATE)
        bestScore = prefs.getInt("high_score", 0)

        gameView = findViewById(R.id.gameView)
        scoreText = findViewById(R.id.scoreText)
        timerText = findViewById(R.id.timerText)
        highScoreText = findViewById(R.id.highScoreText)
        ammoText = findViewById(R.id.ammoText)
        reloadBtn = findViewById(R.id.reloadBtn)
        settingsBtn = findViewById(R.id.settingsBtn)
        gameOverOverlay = findViewById(R.id.gameOverOverlay)
        finalScoreText = findViewById(R.id.finalScoreText)
        restartBtn = findViewById(R.id.restartBtn)

        highScoreText.text = bestScore.toString()

        gameView.onScoreChanged = { score ->
            scoreText.text = score.toString()
            if (score > bestScore) {
                bestScore = score
                highScoreText.text = bestScore.toString()
                prefs.edit().putInt("high_score", bestScore).apply()
            }
        }

        gameView.onAmmoChanged = { current, max ->
            ammoText.text = "গোলাবারুদ: $current / $max"
        }

        gameView.onGameOver = { score ->
            finalScoreText.text = "চূড়ান্ত স্কোর: $score"
            gameOverOverlay.visibility = View.VISIBLE
        }

        reloadBtn.setOnClickListener {
            gameView.reload()
        }

        settingsBtn.setOnClickListener {
            showSettingsDialog()
        }

        restartBtn.setOnClickListener {
            startNewRound()
        }

        startNewRound()
    }

    private fun showSettingsDialog() {
        // Pause game timer while in settings
        gameTimer?.cancel()

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null)
        val accountNameInput = dialogView.findViewById<EditText>(R.id.accountNameInput)
        val saveAccountBtn = dialogView.findViewById<Button>(R.id.saveAccountBtn)
        val resetDataBtn = dialogView.findViewById<Button>(R.id.resetDataBtn)

        val savedName = prefs.getString("account_name", "")
        accountNameInput.setText(savedName)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        saveAccountBtn.setOnClickListener {
            val name = accountNameInput.text.toString().trim()
            prefs.edit().putString("account_name", name).apply()
            Toast.makeText(this, "একাউন্ট সফলভাবে সংরক্ষিত হয়েছে!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            startNewRound()
        }

        resetDataBtn.setOnClickListener {
            prefs.edit().clear().apply()
            bestScore = 0
            highScoreText.text = "0"
            Toast.makeText(this, "সব ডেটা রিসেট করা হয়েছে!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            startNewRound()
        }

        dialog.setOnDismissListener {
            startNewRound()
        }

        dialog.show()
    }

    private fun startNewRound() {
        gameOverOverlay.visibility = View.GONE
        gameTimer?.cancel()
        gameView.startGame()

        gameTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                timerText.text = "${seconds}সে"
            }

            override fun onFinish() {
                timerText.text = "০সে"
                gameView.stopGame()
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        gameTimer?.cancel()
    }
}