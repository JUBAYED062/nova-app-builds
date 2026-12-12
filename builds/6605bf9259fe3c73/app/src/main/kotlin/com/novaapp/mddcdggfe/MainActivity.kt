package com.novaapp.mddcdggfe

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GunGameView
    private lateinit var scoreText: TextView
    private lateinit var timerText: TextView
    private lateinit var highScoreText: TextView
    private lateinit var ammoText: TextView
    private lateinit var reloadBtn: Button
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
            ammoText.text = "AMMO: $current / $max"
        }

        gameView.onGameOver = { score ->
            finalScoreText.text = "Final Score: $score"
            gameOverOverlay.visibility = View.VISIBLE
        }

        reloadBtn.setOnClickListener {
            gameView.reload()
        }

        restartBtn.setOnClickListener {
            startNewRound()
        }

        startNewRound()
    }

    private fun startNewRound() {
        gameOverOverlay.visibility = View.GONE
        gameTimer?.cancel()
        gameView.startGame()

        gameTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                timerText.text = "${seconds}s"
            }

            override fun onFinish() {
                timerText.text = "0s"
                gameView.stopGame()
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        gameTimer?.cancel()
    }
}