package com.novaapp.mjcadhhje

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var gameView: KarachiSurvivorView

    private lateinit var hpText: TextView
    private lateinit var waveText: TextView
    private lateinit var biryaniButton: MaterialButton
    private lateinit var scoreText: TextView
    private lateinit var sectorText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("karachi_survivor_prefs", Context.MODE_PRIVATE)

        val rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Game View
        gameView = KarachiSurvivorView(
            context = this,
            onGameEndListener = { score, wave ->
                showGameOverDialog(score, wave)
            },
            onStatsUpdateListener = { hp, wave, biryaniKits, score ->
                updateHud(hp, wave, biryaniKits, score)
            }
        )
        rootLayout.addView(
            gameView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // 2. HUD Overlay
        val hudOverlay = createHudOverlay()
        rootLayout.addView(hudOverlay)

        setContentView(rootLayout)
    }

    private fun createHudOverlay(): LinearLayout {
        val hudContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP
                setMargins(24, 48, 24, 0)
            }
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundResource(R.drawable.hud_panel)
            weightSum = 4f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        hpText = TextView(this).apply {
            text = "স্বাস্থ্য: ১০০%"
            setTextColor(Color.parseColor("#43A047"))
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.1f)
        }

        waveText = TextView(this).apply {
            text = "ওয়েভ: ১"
            setTextColor(Color.parseColor("#FFB300"))
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f)
        }

        scoreText = TextView(this).apply {
            text = "স্কোর: ০"
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.1f)
        }

        biryaniButton = MaterialButton(this).apply {
            text = "বিরিয়ানি (২)"
            setBackgroundColor(Color.parseColor("#B71C1C"))
            setTextColor(Color.WHITE)
            textSize = 12f
            setPadding(8, 0, 8, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                if (gameView.useBiryaniHeal()) {
                    val hp = gameView.playerHp
                    val packs = gameView.biryaniPacks
                    hpText.text = "স্বাস্থ্য: $hp%"
                    biryaniButton.text = "বিরিয়ানি ($packs)"
                }
            }
        }

        topRow.addView(hpText)
        topRow.addView(waveText)
        topRow.addView(scoreText)
        topRow.addView(biryaniButton)

        sectorText = TextView(this).apply {
            text = "এলাকা: সদ্দার এমপ্রেস মার্কেট"
            setTextColor(Color.parseColor("#E0E0E0"))
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(18, 8, 18, 8)
            gravity = Gravity.CENTER
            setBackgroundColor(0x77000000)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = 12
            }
        }

        hudContainer.addView(topRow)
        hudContainer.addView(sectorText)

        return hudContainer
    }

    private fun updateHud(hp: Int, wave: Int, biryaniKits: Int, score: Int) {
        val safeHp = hp.coerceAtLeast(0)
        hpText.text = "স্বাস্থ্য: $safeHp%"
        if (safeHp < 35) {
            hpText.setTextColor(Color.parseColor("#E53935"))
        } else {
            hpText.setTextColor(Color.parseColor("#43A047"))
        }

        waveText.text = "ওয়েভ: $wave"
        scoreText.text = "স্কোর: $score"
        biryaniButton.text = "বিরিয়ানি ($biryaniKits)"

        val sector = gameView.sectors[(wave - 1).coerceIn(0, gameView.sectors.size - 1)]
        sectorText.text = "এলাকা: ${sector.sectorName}"
    }

    private fun showGameOverDialog(finalScore: Int, wave: Int) {
        val bestScore = prefs.getInt("best_score", 0)
        val isNewRecord = finalScore > bestScore
        if (isNewRecord) {
            prefs.edit().putInt("best_score", finalScore).apply()
        }
        val high = if (isNewRecord) finalScore else bestScore

        val message = StringBuilder().apply {
            append("করাচির আঁধারে আপনি বীরদর্পে টিকে ছিলেন!\n\n")
            append("চূড়ান্ত স্কোর: $finalScore\n")
            append("টিকে থাকা ওয়েভ: $wave\n")
            append("সর্বোচ্চ রেকর্ড: $high\n")
            if (isNewRecord) {
                append("\n🎉 নতুন ঐতিহাসিক রেকর্ড তৈরি হয়েছে!")
            }
        }.toString()

        AlertDialog.Builder(this)
            .setTitle("শহীদ হয়েছেন!")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("আবার খেলুন") { dialog, _ ->
                dialog.dismiss()
                gameView.restartGame()
            }
            .setNegativeButton("বন্ধ করুন") { _, _ ->
                finish()
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        gameView.resumeGame()
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseGame()
    }
}