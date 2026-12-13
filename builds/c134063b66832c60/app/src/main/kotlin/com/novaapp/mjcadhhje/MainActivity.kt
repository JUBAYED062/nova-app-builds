package com.novaapp.mjcadhhje

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: KarachiSurvivorView
    private lateinit var hudLayout: LinearLayout
    private lateinit var tvStatus: TextView
    private lateinit var tvSector: TextView
    private lateinit var btnBiryani: Button
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("KarachiZombiePrefs", Context.MODE_PRIVATE)

        val rootLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.BLACK)
        }

        gameView = KarachiSurvivorView(
            context = this,
            onGameEndListener = { finalScore, waveSurvived ->
                handleGameOver(finalScore, waveSurvived)
            },
            onStatsUpdateListener = { hp, wave, biryaniKits, score ->
                runOnUiThread {
                    val currentSector = gameView.sectors[(wave - 1).coerceIn(0, 3)].sectorName
                    tvSector.text = "এলাকা: $currentSector | তরঙ্গ: $wave"
                    tvStatus.text = "জীবন: $hp%  |  স্কোর: $score  |  অসীম কুড়াল"
                    btnBiryani.text = "খাবার ($biryaniKits)"
                    btnBiryani.isEnabled = biryaniKits > 0 && hp < 100
                }
            }
        )

        hudLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.hud_panel)
            val pad = (12 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            val lp = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP
                val m = (12 * resources.displayMetrics.density).toInt()
                setMargins(m, (36 * resources.displayMetrics.density).toInt(), m, 0)
            }
            layoutParams = lp
        }

        tvSector = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            isFakeBoldText = true
            text = "করাচী রাতের আঁধার"
        }

        tvStatus = TextView(this).apply {
            setTextColor(0xFFFFD54F.toInt())
            textSize = 14f
            text = "জীবন: 100% | স্কোর: 0 | কুড়াল প্রস্তুত"
        }

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (6 * resources.displayMetrics.density).toInt() }
            layoutParams = lp
        }

        btnBiryani = Button(this).apply {
            setBackgroundResource(R.drawable.btn_blood)
            setTextColor(Color.WHITE)
            textSize = 13f
            text = "খাবার (২)"
            setOnClickListener {
                gameView.consumeBiryani()
            }
        }

        val tvTips = TextView(this).apply {
            setTextColor(0xCCB0BEC5.toInt())
            textSize = 12f
            text = "বাম জয়স্টিকে দৌড়ান | ডান জয়স্টিকে কুড়াল ঢিল দিন"
            val tipLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (10 * resources.displayMetrics.density).toInt()
            }
            layoutParams = tipLp
        }

        actionRow.addView(btnBiryani)
        actionRow.addView(tvTips)

        hudLayout.addView(tvSector)
        hudLayout.addView(tvStatus)
        hudLayout.addView(actionRow)

        rootLayout.addView(gameView)
        rootLayout.addView(hudLayout)

        setContentView(rootLayout)
    }

    private fun handleGameOver(finalScore: Int, wave: Int) {
        val highScore = prefs.getInt("high_score", 0)
        val isNewHigh = finalScore > highScore
        if (isNewHigh) {
            prefs.edit().putInt("high_score", finalScore).apply()
        }

        AlertDialog.Builder(this)
            .setTitle("আপনি পরাস্ত হয়েছেন!")
            .setMessage(
                "করাচীর রাতের অন্ধকারের জম্বিরা আপনাকে ঘিরে ফেলেছে!\n\n" +
                "টিকলেন: তরঙ্গ $wave\n" +
                "আপনার স্কোর: $finalScore\n" +
                "সর্বোচ্চ স্কোর: ${if (isNewHigh) finalScore else highScore}"
            )
            .setCancelable(false)
            .setPositiveButton("আবার খেলুন") { _, _ ->
                gameView.restart()
            }
            .setNegativeButton("প্রস্থান") { _, _ ->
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