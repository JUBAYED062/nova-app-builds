package com.novaapp.mjdgedhac

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var chatLayout: LinearLayout
    private lateinit var chatScrollView: ScrollView
    private lateinit var statusText: TextView
    private lateinit var speechRecognizer: SpeechRecognizer
    private var textToSpeech: TextToSpeech? = null
    private lateinit var automationManager: DeviceAutomationManager

    private val prefName = "GeminiAgentPrefs"
    private val keyApiKey = "api_key"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        automationManager = DeviceAutomationManager(this)
        textToSpeech = TextToSpeech(this, this)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.INTERNET),
            101
        )

        buildUi()
        initSpeechRecognizer()
    }

    private fun getSavedKey(): String {
        return getSharedPreferences(prefName, Context.MODE_PRIVATE).getString(keyApiKey, "") ?: ""
    }

    private fun saveApiKey(key: String) {
        getSharedPreferences(prefName, Context.MODE_PRIVATE).edit().putString(keyApiKey, key.trim()).apply()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.bg_dark))
            setPadding(24, 32, 24, 24)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top App Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 16)
        }

        val appTitle = TextView(this).apply {
            text = "Gemini Agent AI"
            textSize = 22f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val btnKey = Button(this).apply {
            text = "API Key"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card_bg))
            setOnClickListener { showApiKeyDialog() }
        }

        topBar.addView(appTitle)
        topBar.addView(btnKey)
        root.addView(topBar)

        // Status Indicator
        statusText = TextView(this).apply {
            text = "● প্রস্তুত (বলুন অথবা লিখুন)"
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.green_status))
            setPadding(0, 0, 0, 16)
        }
        root.addView(statusText)

        // Chat View
        chatScrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
            isFillViewport = true
        }

        chatLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        chatScrollView.addView(chatLayout)
        root.addView(chatScrollView)

        // Bottom Controls
        val controlBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 16, 0, 0)
        }

        val inputText = EditText(this).apply {
            hint = "মেসেজ লিখুন অথবা কমান্ড দিন..."
            setHintTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_muted))
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card_bg))
            setPadding(28, 20, 28, 20)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val btnSend = Button(this).apply {
            text = "পাঠান"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.brand_primary))
            setOnClickListener {
                val query = inputText.text.toString().trim()
                if (query.isNotEmpty()) {
                    handleUserPrompt(query)
                    inputText.setText("")
                }
            }
        }

        val btnVoice = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_btn_speak_now)
            setBackgroundResource(R.drawable.bg_mic_button)
            setPadding(18, 18, 18, 18)
            val params = LinearLayout.LayoutParams(110, 110)
            params.setMargins(12, 0, 0, 0)
            layoutParams = params
            setOnClickListener { startVoiceRecognition() }
        }

        controlBar.addView(inputText)
        controlBar.addView(btnSend)
        controlBar.addView(btnVoice)
        root.addView(controlBar)

        setContentView(root)

        appendMessage("স্বাগতম! আমি আপনার জেমিনি এআই সহকারী। ভয়েস বা টেক্সটে ফোনের যে কোনো কাজ বা প্রশ্ন জিজ্ঞাসা করুন।", false)
    }

    private fun showApiKeyDialog() {
        val dialog = Dialog(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card_bg))
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Gemini API Key সেট করুন"
            textSize = 18f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 20)
        }

        val input = EditText(this).apply {
            hint = "আপনার API Key দিন..."
            setText(getSavedKey())
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setHintTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_muted))
        }

        val saveBtn = Button(this).apply {
            text = "সংরক্ষণ করুন"
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.brand_primary))
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setOnClickListener {
                val key = input.text.toString()
                saveApiKey(key)
                Toast.makeText(this@MainActivity, "API Key সংরক্ষিত হয়েছে!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        container.addView(title)
        container.addView(input)
        container.addView(saveBtn)

        dialog.setContentView(container)
        dialog.show()
    }

    private fun initSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                statusText.text = "● ভয়েস শুনছি..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                statusText.text = "● প্রসেস করা হচ্ছে..."
            }
            override fun onError(error: Int) {
                statusText.text = "● ভয়েস ইনপুট পাওয়া যায়নি"
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val speechResult = matches[0]
                    handleUserPrompt(speechResult)
                }
                statusText.text = "● প্রস্তুত"
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
        }
        speechRecognizer.startListening(intent)
    }

    private fun handleUserPrompt(prompt: String) {
        appendMessage(prompt, true)

        val executedMsg = automationManager.executeCommand(prompt)
        if (executedMsg.isNotEmpty()) {
            appendMessage(executedMsg, false)
            speak(executedMsg)
            return
        }

        val apiKey = getSavedKey()
        if (apiKey.isEmpty()) {
            val msg = "দয়া করে প্রথমে উপরের 'API Key' বাটনে ক্লিক করে জেমিনি API Key দিন।"
            appendMessage(msg, false)
            speak(msg)
            return
        }

        statusText.text = "● জেমিনি ভাবছে..."
        callGeminiApi(apiKey, prompt)
    }

    private fun callGeminiApi(apiKey: String, prompt: String) {
        thread {
            try {
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
                val url = URL(endpoint)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 15000

                val systemPrompt = "You are a mobile AI phone agent. You assist in Bengali language cleanly. If the user commands an action on their phone, explain naturally."
                val payload = JSONObject().apply {
                    val contentsArr = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", "$systemPrompt\nUser: $prompt"))
                            })
                        }
                        put(partObj)
                    }
                    put("contents", contentsArr)
                }

                val os = OutputStreamWriter(conn.outputStream)
                os.write(payload.toString())
                os.flush()
                os.close()

                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream))
                    val response = reader.readText()
                    reader.close()

                    val json = JSONObject(response)
                    val candidates = json.getJSONArray("candidates")
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    val aiText = parts.getJSONObject(0).getString("text")

                    runOnUiThread {
                        statusText.text = "● প্রস্তুত"
                        appendMessage(aiText.trim(), false)
                        speak(aiText.trim())
                    }
                } else {
                    runOnUiThread {
                        statusText.text = "● এরর হয়েছে ($responseCode)"
                        appendMessage("সার্ভারে সমস্যা হয়েছে বা API Key ভুল। কোড: $responseCode", false)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "● সংযোগ ব্যর্থ"
                    appendMessage("ইন্টারনেট সংযোগ চেক করুন অথবা সঠিক তথ্য দিন।", false)
                }
            }
        }
    }

    private fun appendMessage(message: String, isUser: Boolean) {
        val bubble = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            setBackgroundResource(if (isUser) R.drawable.bg_message_user else R.drawable.bg_message_ai)
            setPadding(24, 20, 24, 20)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = if (isUser) Gravity.END else Gravity.START
                setMargins(0, 10, 0, 10)
            }
            layoutParams = params
        }
        chatLayout.addView(bubble)
        chatScrollView.post { chatScrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun speak(text: String) {
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale("bn", "BD"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                textToSpeech?.setLanguage(Locale.US)
            }
        }
    }

    override fun onDestroy() {
        speechRecognizer.destroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}