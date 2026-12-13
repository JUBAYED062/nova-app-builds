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
    private lateinit var btnReload: Button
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
            onStatsUpdateListener = { hp, ammo, day, biryaniKits, score ->
                runOnUiThread {
                    val currentSector = gameView.sectors[(day - 1).coerceIn(0, 3)].sectorName
                    tvSector.text = "Sector: $currentSector (Wave $day)"
                    tvStatus.text = "HP: $hp%  |  Bullets: $ammo/30  |  Biryani Packs: $biryaniKits  |  Score: $score"
                }
            }
        ).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        rootLayout.addView(gameView)

        // Setup top/bottom HUD overlay
        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Top info bar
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
            text = "Loading outposts..."
        }

        hudLayout.addView(tvSector)
        hudLayout.addView(tvStatus)
        overlay.addView(hudLayout)

        // Bottom action buttons
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 32)
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            ).apply {
                gravity = Gravity.BOTTOM
            }
            layoutParams = p
        }

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
        }
        overlay.addView(spacer)

        val actionsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val p = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutParams = p
            setPadding(24, 0, 24, 24)
        }

        btnReload = Button(this).apply {
            text = "RELOAD AMMO"
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_blood)
            val btnParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(10, 0, 10, 0)
            }
            layoutParams = btnParams
            setOnClickListener {
                gameView.reloadWeapon()
            }
        }

        btnBiryani = Button(this).apply {
            text = "EAT BIRYANI (+HP)"
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_blood)
            val btnParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(10, 0, 10, 0)
            }
            layoutParams = btnParams
            setOnClickListener {
                gameView.consumeBiryani()
            }
        }

        actionsContainer.addView(btnReload)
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
            .setMessage("The city of lights has fallen to a zombie infestation across Saddar, Clifton, and Lyari.\n\n" +
                    "- Drag your finger anywhere to steer your survivor\n" +
                    "- Auto-targeting shoots nearest mutants\n" +
                    "- Eat Karachi Biryani to heal wounds\n" +
                    "- Tap reload when your clips run dry\n\n" +
                    "Best Record: $high pts")
            .setPositiveButton("DEFEND KARACHI") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun handleGameOver(finalScore: Int, day: Int) {
        val high = prefs.getInt("high_score", 0)
        val isNewBest = finalScore > high
        if (isNewBest) {
            prefs.edit().putInt("high_score", finalScore).apply()
        }

        val msg = if (isNewBest) {
            "NEW BEST RECORD!\nScore: $finalScore\nKarachi waves held: $day"
        } else {
            "Karachi over-run!\nFinal Score: $finalScore\nBest Record: $high"
        }

        AlertDialog.Builder(this)
            .setTitle("YOU FELL IN ACTION")
            .setMessage(msg)
            .setPositiveButton("RETRY SURVIVAL") { dialog, _ ->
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