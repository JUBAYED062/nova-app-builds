package com.novaapp.mhdehahff

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var aiEngine: OfflineAiEngine
    private lateinit var tvLiveLog: TextView

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val spokenText = matches[0]
                tvLiveLog.text = "শোনা গেছে: \"$spokenText\""
                aiEngine.processCommand(spokenText) { response ->
                    tvLiveLog.text = response
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        aiEngine = OfflineAiEngine(this)

        tvLiveLog = findViewById(R.id.tvLiveLog)
        val fabVoice = findViewById<ExtendedFloatingActionButton>(R.id.fabVoice)
        val btnSettings = findViewById<ImageView>(R.id.btnSettings)
        
        val btnFb = findViewById<Button>(R.id.btnFb)
        val btnYt = findViewById<Button>(R.id.btnYt)
        val btnWa = findViewById<Button>(R.id.btnWa)

        fabVoice.setOnClickListener {
            startVoiceRecognition()
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnFb.setOnClickListener {
            aiEngine.processCommand("facebook") { tvLiveLog.text = it }
        }

        btnYt.setOnClickListener {
            aiEngine.processCommand("youtube") { tvLiveLog.text = it }
        }

        btnWa.setOnClickListener {
            aiEngine.processCommand("whatsapp") { tvLiveLog.text = it }
        }
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "GW Salam Islam AI শুনছে... বলুন")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "ভয়েস রিকগনিশন উপলব্ধ নেই। সরাসরি বাটন ব্যবহার করুন।", Toast.LENGTH_SHORT).show()
        }
    }
}