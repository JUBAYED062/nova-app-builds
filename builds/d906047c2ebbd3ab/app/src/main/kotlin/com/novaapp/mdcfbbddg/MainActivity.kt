package com.novaapp.mdcfbbddg

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatItem(val id: String, val name: String, val lastMessage: String, val time: String, val unread: Int)
data class CallItem(val name: String, val time: String, val isVideo: Boolean, val isIncoming: Boolean)
data class StatusItem(val name: String, val time: String)

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private var activeChatId: String? = null

    private lateinit var tabChats: TextView
    private lateinit var tabStatus: TextView
    private lateinit var tabCalls: TextView

    private lateinit var chatsContainer: ScrollView
    private lateinit var statusContainer: ScrollView
    private lateinit var callsContainer: ScrollView

    private lateinit var chatListLayout: LinearLayout
    private lateinit var statusListLayout: LinearLayout
    private lateinit var callsListLayout: LinearLayout

    private lateinit var chatDetailOverlay: View
    private lateinit var btnBack: TextView
    private lateinit var tvDetailName: TextView
    private lateinit var messageListContainer: LinearLayout
    private lateinit var etMessage: EditText
    private lateinit var btnSend: TextView
    private lateinit var messageScrollView: ScrollView

    private val contacts = listOf(
        ChatItem("1", "এনপিআই অফিশিয়াল গ্রুপ", "আগামীকাল ক্লাসের সময়সূচী প্রকাশ করা হয়েছে।", "১০:৪৫ AM", 2),
        ChatItem("2", "সাকিব আল হাসান", "দোস্ত, আজকে বিকালে আড্ডা হবে?", "০৯:৩০ AM", 0),
        ChatItem("3", "তানভীর রহমান", "প্রজেক্টের ফাইল পাঠিয়ে দিয়েছি।", "গতকাল", 1),
        ChatItem("4", "ফাতেমা জান্নাত", "ধন্যবাদ ভাইয়া!", "গতকাল", 0),
        ChatItem("5", "কম্পিউটার ডিপার্টমেন্ট", "নোটিশ: সেমিস্টার ফি জমা দেওয়ার শেষ তারিখ।", "১৭/০৫/২৪", 0),
        ChatItem("6", "রাকিবুল ইসলাম", "কল দিও ফ্রি হলে।", "১৬/০৫/২৪", 0)
    )

    private val sampleCalls = listOf(
        CallItem("সাকিব আল হাসান", "আজ, ১১:২০ AM", isVideo = false, isIncoming = true),
        CallItem("তানভীর রহমান", "গতকাল, ০৪:১৫ PM", isVideo = true, isIncoming = false),
        CallItem("ফাতেমা জান্নাত", "১৮ মে, ০৮:৪৫ PM", isVideo = false, isIncoming = true)
    )

    private val sampleStatuses = listOf(
        StatusItem("সাকিব আল হাসান", "১০ মিনিট আগে"),
        StatusItem("তানভীর রহমান", "৩৫ মিনিট আগে"),
        StatusItem("রাকিবুল ইসলাম", "আজ, ০৮:০০ AM")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("npi_chat_prefs", Context.MODE_PRIVATE)

        initializeViews()
        setupTabs()
        renderChatList()
        renderStatusList()
        renderCallsList()
        setupChatDetailActions()
    }

    private fun initializeViews() {
        tabChats = findViewById(R.id.tabChats)
        tabStatus = findViewById(R.id.tabStatus)
        tabCalls = findViewById(R.id.tabCalls)

        chatsContainer = findViewById(R.id.chatsContainer)
        statusContainer = findViewById(R.id.statusContainer)
        callsContainer = findViewById(R.id.callsContainer)

        chatListLayout = findViewById(R.id.chatListLayout)
        statusListLayout = findViewById(R.id.statusListLayout)
        callsListLayout = findViewById(R.id.callsListLayout)

        chatDetailOverlay = findViewById(R.id.chatDetailOverlay)
        btnBack = findViewById(R.id.btnBack)
        tvDetailName = findViewById(R.id.tvDetailName)
        messageListContainer = findViewById(R.id.messageListContainer)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        messageScrollView = findViewById(R.id.messageScrollView)

        findViewById<TextView>(R.id.btnSearch).setOnClickListener {
            Toast.makeText(this, "অনুসন্ধান ফিচার শীঘ্রই আসছে...", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.btnMenu).setOnClickListener {
            showMenuDialog()
        }
    }

    private fun setupTabs() {
        tabChats.setOnClickListener { switchTab(0) }
        tabStatus.setOnClickListener { switchTab(1) }
        tabCalls.setOnClickListener { switchTab(2) }
    }

    private fun switchTab(tabIndex: Int) {
        val selectedColor = Color.parseColor("#054D44")
        val transparent = Color.TRANSPARENT

        tabChats.setBackgroundColor(if (tabIndex == 0) selectedColor else transparent)
        tabStatus.setBackgroundColor(if (tabIndex == 1) selectedColor else transparent)
        tabCalls.setBackgroundColor(if (tabIndex == 2) selectedColor else transparent)

        chatsContainer.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
        statusContainer.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
        callsContainer.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
    }

    private fun renderChatList() {
        chatListLayout.removeAllViews()
        for (chat in contacts) {
            val itemView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12))
                isClickable = true
                isFocusable = true
                setBackgroundColor(Color.WHITE)
            }

            val avatar = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)).apply {
                    marginEnd = dpToPx(12)
                }
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.circle_avatar)
                text = chat.name.firstOrNull()?.toString() ?: "👤"
                setTextColor(Color.WHITE)
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val nameView = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = chat.name
                textSize = 16f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, Typeface.BOLD)
            }

            val timeView = TextView(this).apply {
                text = chat.time
                textSize = 12f
                setTextColor(Color.parseColor("#667781"))
            }

            titleRow.addView(nameView)
            titleRow.addView(timeView)

            val msgRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dpToPx(4) }
            }

            val lastMsgView = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = getSavedLastMessage(chat.id, chat.lastMessage)
                textSize = 14f
                maxLines = 1
                setTextColor(Color.parseColor("#667781"))
            }

            msgRow.addView(lastMsgView)

            if (chat.unread > 0) {
                val badge = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dpToPx(20), dpToPx(20))
                    text = "${chat.unread}"
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setBackgroundResource(R.drawable.bg_send_button)
                }
                msgRow.addView(badge)
            }

            infoLayout.addView(titleRow)
            infoLayout.addView(msgRow)

            itemView.addView(avatar)
            itemView.addView(infoLayout)

            val line = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1
                ).apply {
                    marginStart = dpToPx(72)
                }
                setBackgroundColor(Color.parseColor("#F0F2F5"))
            }

            itemView.setOnClickListener {
                openChat(chat)
            }

            chatListLayout.addView(itemView)
            chatListLayout.addView(line)
        }
    }

    private fun renderStatusList() {
        statusListLayout.removeAllViews()

        // My Status
        val myStatus = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(8), dpToPx(12), dpToPx(8), dpToPx(12))
            isClickable = true
            isFocusable = true
        }

        val myAvatar = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)).apply {
                marginEnd = dpToPx(12)
            }
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.circle_avatar)
            text = "➕"
            setTextColor(Color.WHITE)
            textSize = 20f
        }

        val myStatusInfo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val myStatusTitle = TextView(this).apply {
            text = "আমার স্ট্যাটাস"
            textSize = 16f
            setTextColor(Color.parseColor("#111B21"))
            setTypeface(null, Typeface.BOLD)
        }
        val myStatusSub = TextView(this).apply {
            text = "স্ট্যাটাস আপডেট যোগ করতে স্পর্শ করুন"
            textSize = 13f
            setTextColor(Color.parseColor("#667781"))
        }
        myStatusInfo.addView(myStatusTitle)
        myStatusInfo.addView(myStatusSub)
        myStatus.addView(myAvatar)
        myStatus.addView(myStatusInfo)

        myStatus.setOnClickListener {
            Toast.makeText(this, "স্ট্যাটাস আপলোড ফিচার নির্বাচন করা হয়েছে", Toast.LENGTH_SHORT).show()
        }

        statusListLayout.addView(myStatus)

        val header = TextView(this).apply {
            text = "সাম্প্রতিক আপডেটসমূহ"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#667781"))
            setPadding(dpToPx(8), dpToPx(16), dpToPx(8), dpToPx(8))
        }
        statusListLayout.addView(header)

        for (item in sampleStatuses) {
            val statusRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dpToPx(8), dpToPx(10), dpToPx(8), dpToPx(10))
            }

            val icon = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(44), dpToPx(44)).apply {
                    marginEnd = dpToPx(12)
                }
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.circle_avatar)
                text = item.name.firstOrNull()?.toString() ?: "👤"
                setTextColor(Color.WHITE)
                textSize = 16f
            }

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            val title = TextView(this).apply {
                text = item.name
                textSize = 15f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, Typeface.BOLD)
            }
            val time = TextView(this).apply {
                text = item.time
                textSize = 13f
                setTextColor(Color.parseColor("#667781"))
            }

            info.addView(title)
            info.addView(time)
            statusRow.addView(icon)
            statusRow.addView(info)

            statusRow.setOnClickListener {
                Toast.makeText(this, "${item.name}-এর স্ট্যাটাস দেখানো হচ্ছে", Toast.LENGTH_SHORT).show()
            }

            statusListLayout.addView(statusRow)
        }
    }

    private fun renderCallsList() {
        callsListLayout.removeAllViews()

        for (call in sampleCalls) {
            val callRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dpToPx(8), dpToPx(12), dpToPx(8), dpToPx(12))
            }

            val icon = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(44), dpToPx(44)).apply {
                    marginEnd = dpToPx(12)
                }
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.circle_avatar)
                text = call.name.firstOrNull()?.toString() ?: "👤"
                setTextColor(Color.WHITE)
                textSize = 16f
            }

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val title = TextView(this).apply {
                text = call.name
                textSize = 15f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, Typeface.BOLD)
            }
            val time = TextView(this).apply {
                val direction = if (call.isIncoming) "↙ ইনকামিং" else "↗ আউটগোয়িং"
                text = "$direction, ${call.time}"
                textSize = 13f
                setTextColor(Color.parseColor("#667781"))
            }

            info.addView(title)
            info.addView(time)

            val callAction = TextView(this).apply {
                text = if (call.isVideo) "📹" else "📞"
                textSize = 20f
                setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8))
            }

            callAction.setOnClickListener {
                Toast.makeText(this, "${call.name}-কে কল করা হচ্ছে...", Toast.LENGTH_SHORT).show()
            }

            callRow.addView(icon)
            callRow.addView(info)
            callRow.addView(callAction)

            callsListLayout.addView(callRow)
        }
    }

    private fun setupChatDetailActions() {
        btnBack.setOnClickListener {
            chatDetailOverlay.visibility = View.GONE
            activeChatId = null
            renderChatList()
        }

        findViewById<TextView>(R.id.btnMakeCall).setOnClickListener {
            Toast.makeText(this, "অডিও কল চালু হচ্ছে...", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.btnMakeVideo).setOnClickListener {
            Toast.makeText(this, "ভিডিও কল চালু হচ্ছে...", Toast.LENGTH_SHORT).show()
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val currentChat = activeChatId ?: return@setOnClickListener
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                saveMessage(currentChat, text, true, timeNow)
                addMessageBubble(text, true, timeNow)
                etMessage.text.clear()

                messageScrollView.post {
                    messageScrollView.fullScroll(ScrollView.FOCUS_DOWN)
                }

                // Simulate reply after delay
                messageScrollView.postDelayed({
                    val replyText = "আপনার বার্তাটি পেয়েছি।"
                    val replyTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    saveMessage(currentChat, replyText, false, replyTime)
                    if (activeChatId == currentChat) {
                        addMessageBubble(replyText, false, replyTime)
                        messageScrollView.fullScroll(ScrollView.FOCUS_DOWN)
                    }
                }, 1000)
            }
        }
    }

    private fun openChat(chat: ChatItem) {
        activeChatId = chat.id
        tvDetailName.text = chat.name
        chatDetailOverlay.visibility = View.VISIBLE
        messageListContainer.removeAllViews()

        loadSavedMessages(chat.id, chat.lastMessage)

        messageScrollView.post {
            messageScrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun addMessageBubble(text: String, isSent: Boolean, time: String) {
        val bubbleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(4)
                bottomMargin = dpToPx(4)
            }
            gravity = if (isSent) Gravity.END else Gravity.START
        }

        val msgCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(if (isSent) R.drawable.bg_message_sent else R.drawable.bg_message_received)
            setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(6))
        }

        val msgTextView = TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(Color.parseColor("#111B21"))
        }

        val timeTextView = TextView(this).apply {
            this.text = "$time ${if (isSent) "✓✓" else ""}"
            textSize = 10f
            setTextColor(Color.parseColor("#667781"))
            gravity = Gravity.END
            setPadding(0, dpToPx(2), 0, 0)
        }

        msgCard.addView(msgTextView)
        msgCard.addView(timeTextView)
        bubbleLayout.addView(msgCard)
        messageListContainer.addView(bubbleLayout)
    }

    private fun loadSavedMessages(chatId: String, defaultInitialMessage: String) {
        val raw = prefs.getString("chat_history_$chatId", null)
        if (raw.isNullOrEmpty()) {
            addMessageBubble(defaultInitialMessage, false, "১০:০০ AM")
        } else {
            val lines = raw.split("|||")
            for (line in lines) {
                if (line.isNotEmpty()) {
                    val parts = line.split(";;;")
                    if (parts.size >= 3) {
                        val text = parts[0]
                        val isSent = parts[1] == "1"
                        val time = parts[2]
                        addMessageBubble(text, isSent, time)
                    }
                }
            }
        }
    }

    private fun saveMessage(chatId: String, text: String, isSent: Boolean, time: String) {
        val raw = prefs.getString("chat_history_$chatId", "") ?: ""
        val entry = "${text.replace(";", "").replace("|", "")};;;${if (isSent) "1" else "0"};;;$time"
        val updated = if (raw.isEmpty()) entry else "$raw|||$entry"
        prefs.edit().putString("chat_history_$chatId", updated).apply()
        prefs.edit().putString("last_msg_$chatId", text).apply()
    }

    private fun getSavedLastMessage(chatId: String, fallback: String): String {
        return prefs.getString("last_msg_$chatId", fallback) ?: fallback
    }

    private fun showMenuDialog() {
        val options = arrayOf("নতুন গ্রুপ", "নতুন ব্রডকাস্ট", "লিংক করা ডিভাইস", "সেটিংস")
        AlertDialog.Builder(this)
            .setTitle("মেনু")
            .setItems(options) { _, which ->
                Toast.makeText(this, "${options[which]} নির্বাচিত হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("বন্ধ করুন", null)
            .show()
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (chatDetailOverlay.visibility == View.VISIBLE) {
            chatDetailOverlay.visibility = View.GONE
            activeChatId = null
            renderChatList()
        } else {
            super.onBackPressed()
        }
    }
}