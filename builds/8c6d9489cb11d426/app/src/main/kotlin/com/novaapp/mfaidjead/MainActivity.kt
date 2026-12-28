package com.novaapp.mfaidjead

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var messageContainer: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var inputEditText: EditText
    private val handler = Handler(Looper.getMainLooper())
    private val prefName = "ai_chat_pref"
    private val keyChatHistory = "chat_history"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(createScreenLayout())
        loadChatHistory()
    }

    private fun createScreenLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_dark))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top App Bar
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.card_bg))
            setPadding(dp(16), dp(16), dp(16), dp(16))
            gravity = Gravity.CENTER_VERTICAL
            elevation = dpF(4)
        }

        val aiIcon = ImageView(this).apply {
            val size = dp(36)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                marginEnd = dp(12)
            }
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ContextCompat.getColor(context, R.color.ai_accent))
            }
            background = drawable
        }

        val headerTextLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val appTitle = TextView(this).apply {
            text = "নোভা এআই সহকারী"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }

        val appStatus = TextView(this).apply {
            text = "অনলাইন • স্মার্ট অফলাইন ইঞ্জিন"
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            textSize = 12f
        }

        headerTextLayout.addView(appTitle)
        headerTextLayout.addView(appStatus)

        val clearButton = TextView(this).apply {
            text = "মুছুন"
            setTextColor(ContextCompat.getColor(context, R.color.ai_accent))
            textSize = 14f
            setPadding(dp(8), dp(4), dp(8), dp(4))
            setOnClickListener {
                clearHistory()
            }
        }

        header.addView(aiIcon)
        header.addView(headerTextLayout)
        header.addView(clearButton)
        root.addView(header)

        // Chat List (ScrollView + LinearLayout)
        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
            isFillViewport = true
        }

        messageContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        scrollView.addView(messageContainer)
        root.addView(scrollView)

        // Bottom Input Bar
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(8), dp(12), dp(12))
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_dark))
            gravity = Gravity.CENTER_VERTICAL
        }

        inputEditText = EditText(this).apply {
            hint = "এখানে কিছু লিখুন..."
            setHintTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setBackgroundResource(R.drawable.bg_message_input)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                marginEnd = dp(8)
            }
        }

        val sendButton = ImageButton(this).apply {
            val size = dp(46)
            layoutParams = LinearLayout.LayoutParams(size, size)
            setBackgroundResource(R.drawable.bg_send_button)
            setColorFilter(Color.WHITE)
            contentDescription = "পাঠান"
            setOnClickListener {
                val message = inputEditText.text.toString().trim()
                if (message.isNotEmpty()) {
                    sendMessage(message)
                    inputEditText.text.clear()
                }
            }
        }

        bottomBar.addView(inputEditText)
        bottomBar.addView(sendButton)
        root.addView(bottomBar)

        return root
    }

    private fun sendMessage(userText: String) {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val userMsg = ChatMessage(text = userText, isUser = true, timestamp = time)
        appendBubble(userMsg)
        saveMessage(userMsg)

        // Simulating AI thinking delay
        handler.postDelayed({
            val replyText = AiEngine.generateReply(userText)
            val replyTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            val botMsg = ChatMessage(text = replyText, isUser = false, timestamp = replyTime)
            appendBubble(botMsg)
            saveMessage(botMsg)
        }, 500)
    }

    private fun appendBubble(msg: ChatMessage) {
        val bubbleWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(6)
                bottomMargin = dp(6)
            }
            gravity = if (msg.isUser) Gravity.END else Gravity.START
        }

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val bubbleShape = GradientDrawable().apply {
                cornerRadius = dpF(16)
                setColor(
                    ContextCompat.getColor(
                        context,
                        if (msg.isUser) R.color.user_bubble else R.color.bot_bubble
                    )
                )
            }
            background = bubbleShape
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                val maxWidth = (resources.displayMetrics.widthPixels * 0.78).toInt()
                width = ViewGroup.LayoutParams.WRAP_CONTENT
            }
        }

        val textView = TextView(this).apply {
            text = msg.text
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 15f
            setLineSpacing(dpF(2), 1.1f)
        }

        val timeView = TextView(this).apply {
            text = msg.timestamp
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            textSize = 10f
            gravity = if (msg.isUser) Gravity.END else Gravity.START
            setPadding(0, dp(4), 0, 0)
        }

        bubble.addView(textView)
        bubble.addView(timeView)
        bubbleWrap.addView(bubble)
        messageContainer.addView(bubbleWrap)

        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun saveMessage(msg: ChatMessage) {
        val prefs = getSharedPreferences(prefName, Context.MODE_PRIVATE)
        val current = prefs.getString(keyChatHistory, "") ?: ""
        val entry = "${if (msg.isUser) "1" else "0"}|${msg.timestamp}|${msg.text.replace("\n", "___BR___")}"
        val updated = if (current.isEmpty()) entry else "$current###$entry"
        prefs.edit().putString(keyChatHistory, updated).apply()
    }

    private fun loadChatHistory() {
        messageContainer.removeAllViews()
        val prefs = getSharedPreferences(prefName, Context.MODE_PRIVATE)
        val data = prefs.getString(keyChatHistory, "") ?: ""
        if (data.isEmpty()) {
            val welcome = ChatMessage(
                text = "স্বাগতম! আমি আপনার মতো একটি সম্পূর্ণ নিজস্ব এআই অ্যাপ তৈরি করে দিতে প্রস্তুত। যেকোনো প্রশ্ন জিজ্ঞেস করতে পারেন!",
                isUser = false,
                timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            )
            appendBubble(welcome)
            return
        }

        val items = data.split("###")
        for (item in items) {
            val parts = item.split("|", limit = 3)
            if (parts.size == 3) {
                val isUser = parts[0] == "1"
                val time = parts[1]
                val text = parts[2].replace("___BR___", "\n")
                appendBubble(ChatMessage(text = text, isUser = isUser, timestamp = time))
            }
        }
    }

    private fun clearHistory() {
        val prefs = getSharedPreferences(prefName, Context.MODE_PRIVATE)
        prefs.edit().remove(keyChatHistory).apply()
        loadChatHistory()
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun dpF(value: Int): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        )
    }
}