package com.novaapp.mjcadhhje

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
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
            onGameEndListener = { finalScore, daysSurvived ->
                handleGameOver(finalScore, daysSurvived)
            },
            onStatsUpdateListener = { hp, day, biryaniKits, score ->
                runOnUiThread {
                    val currentSector = gameView.sectors[(day - 1).coerceIn(0, 3)].sectorName
                    tvSector.text = "Sector: $currentSector (Wave $day)"
                    tvStatus.text = "HP: $hp%  |  Ammo: ∞ (Unlimited)  |  Biryani: $biryaniKits  |  Score: $score"
                }
            }
        ).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        rootLayout.addView(gameView)

        // Overlay with Top HUD & quick heal
        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        hudLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.hud_panel)
            setPadding(24, 18, 24, 18)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(20, 28, 20, 0)
            }
            layoutParams = params
        }

        tvSector = TextView(this).apply {
            setTextColor(0xFFFFD54F.toInt())
            textSize = 17f
            paint.isFakeBoldText = true
            text = "Karachi Defense: Starting..."
        }

        tvStatus = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            text = "HP: 100% | Ammo: ∞ | Score: 0"
        }

        hudLayout.addView(tvSector)
        hudLayout.addView(tvStatus)
        overlay.addView(hudLayout)

        // Middle spacer
        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
        }
        overlay.addView(spacer)

        // Center bottom heal button between joysticks
        val actionsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
            layoutParams = p
        }

        btnBiryani = Button(this).apply {
            text = "EAT BIRYANI (+HP)"
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_blood)
            val btnParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 0, 16, 0)
            }
            layoutParams = btnParams
            setOnClickListener {
                gameView.consumeBiryani()
            }
        }

        actionsContainer.addView(btnBiryani)
        overlay.addView(actionsContainer)

        rootLayout.addView(overlay)
        setContentView(rootLayout)

        showWelcomeDialog()
    }

    private fun showWelcomeDialog() {
        val high = prefs.getInt("high_score", 0)
        AlertDialog.Builder(this)
            .setTitle("KARACHI OUTBREAK: DEAD CITY")
            .setMessage("দুইটি স্থায়ী জয়স্টিক কন্ট্রোল:\n\n" +
                    "১. বাম পাশের জয়স্টিক: প্লেয়ার মুভমেন্ট করানোর জন্য।\n" +
                    "২. ডান পাশের জয়স্টিক: গুলির নিশানা এবং গুলি করার জন্য। (জয়স্টিক টানলে সাথে সাথে আনলিমিটেড ফায়ার শুরু হবে, ছেড়ে দিলে বন্ধ হবে)।\n" +
                    "৩. করাচি বিরিয়ানি খেয়ে লাইফ রিকভারি করুন।\n\n" +
                    "সর্বোচ্চ স্কোর: $high pts")
            .setPositiveButton("খেলুন") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun handleGameOver(finalScore: Int, daysSurvived: Int) {
        val high = prefs.getInt("high_score", 0)
        val isNew = finalScore > high
        if (isNew) {
            prefs.edit().putInt("high_score", finalScore).apply()
        }

        AlertDialog.Builder(this)
            .setTitle("তুমি শহীদ হয়েছ!")
            .setMessage("করাচি জম্বিদের কবলে পড়েছে!\n\n" +
                    "স্কোর: $finalScore\n" +
                    "ওয়েভ সারভাইভ: $daysSurvived\n" +
                    if (isNew) "নতুন রেকর্ড! অভিনন্দন!" else "সর্বোচ্চ স্কোর: $high")
            .setPositiveButton("আবার খেলুন") { dialog, _ ->
                dialog.dismiss()
                gameView.restart()
            }
            .setCancelable(false)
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