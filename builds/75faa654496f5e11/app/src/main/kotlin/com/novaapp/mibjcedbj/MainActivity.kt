package com.novaapp.mibjcedbj

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var prefs: SharedPreferences
    private var highScore = 0f

    private lateinit var txtScore: TextView
    private lateinit var txtHighScore: TextView
    private lateinit var txtSpeed: TextView
    private lateinit var gameOverOverlay: LinearLayout
    private lateinit var txtFinalScore: TextView
    private lateinit var btnRestart: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("cyber_drive_prefs", Context.MODE_PRIVATE)
        highScore = prefs.getFloat("high_score", 0f)

        val container = findViewById<FrameLayout>(R.id.gameContainer)
        txtScore = findViewById(R.id.txtScore)
        txtHighScore = findViewById(R.id.txtHighScore)
        txtSpeed = findViewById(R.id.txtSpeed)
        gameOverOverlay = findViewById(R.id.gameOverOverlay)
        txtFinalScore = findViewById(R.id.txtFinalScore)
        btnRestart = findViewById(R.id.btnRestart)

        txtHighScore.text = "সেরা রেকর্ড: ${highScore.toInt()} মি."

        gameView = GameView(
            context = this,
            onUpdateDashboard = { distance, speed ->
                txtScore.text = "দূরত্ব: ${distance.toInt()} মি."
                txtSpeed.text = "${speed.toInt()} কিমি/ঘন্টা"
            },
            onCrash = { finalDistance ->
                if (finalDistance > highScore) {
                    highScore = finalDistance
                    prefs.edit().putFloat("high_score", highScore).apply()
                    txtHighScore.text = "সেরা রেকর্ড: ${highScore.toInt()} মি."
                }
                txtFinalScore.text = "মোট অতিক্রান্ত দূরত্ব: ${finalDistance.toInt()} মিটার"
                gameOverOverlay.visibility = View.VISIBLE
            }
        )

        container.addView(gameView)
        setupControls()

        btnRestart.setOnClickListener {
            gameOverOverlay.visibility = View.GONE
            gameView.restartGame()
        }
    }

    private fun setupControls() {
        val btnLeft = findViewById<Button>(R.id.btnLeft)
        val btnRight = findViewById<Button>(R.id.btnRight)
        val btnAccel = findViewById<Button>(R.id.btnAccel)
        val btnBrake = findViewById<Button>(R.id.btnBrake)

        btnLeft.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.steerDirection = -1f
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (gameView.steerDirection < 0f) gameView.steerDirection = 0f
                }
            }
            true
        }

        btnRight.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.steerDirection = 1f
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (gameView.steerDirection > 0f) gameView.steerDirection = 0f
                }
            }
            true
        }

        btnAccel.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.isAccelerating = true
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> gameView.isAccelerating = false
            }
            true
        }

        btnBrake.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> gameView.isBraking = true
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> gameView.isBraking = false
            }
            true
        }
    }
}