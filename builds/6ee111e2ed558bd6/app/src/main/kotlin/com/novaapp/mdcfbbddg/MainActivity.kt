package com.novaapp.mdcfbbddg

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatItem(val id: String, val name: String, val lastMessage: String, val time: String, val unread: Int)
data class MessageItem(val text: String, val isSent: Boolean, val time: String)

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
                setPadding(24, 20, 24, 20)
                isClickable = true
                isFocusable = true
                setBackgroundColor(Color.WHITE)
            }

            // Avatar ImageView
            val avatar = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(110, 110).apply {
                    marginEnd = 24
                }
                setImageResource(R.drawable.pic1)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundResource(R.drawable.circle_avatar)
                clipToOutline = true
            }

            // Info Column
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
                textSize = 16.5f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, android.graphics.Typeface.BOLD)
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
                ).apply { topMargin = 6 }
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
                    layoutParams = LinearLayout.LayoutParams(48, 48)
                    text = "${chat.unread}"
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    textSize = 11f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setBackgroundResource(R.drawable.bg_send_button)
                }
                msgRow.addView(badge)
            }

            infoLayout.addView(titleRow)
            infoLayout.addView(msgRow)

            itemView.addView(avatar)
            itemView.addView(infoLayout)

            // Separator
            val line = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1
                ).apply {
                    marginStart = 150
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
            setPadding(8, 12, 8, 16)
        }

        val myAvatar = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(110, 110).apply { marginEnd = 24 }
            setImageResource(R.drawable.pic1)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundResource(R.drawable.circle_avatar)
            clipToOutline = true
        }

        val myStatusInfo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val myStatusTitle = TextView(this).apply {
            text = "আমার স্ট্যাটাস"
            textSize = 16f
            setTextColor(Color.parseColor("#111B21"))
            setTypeface(null, android.graphics.Typeface.BOLD)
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
        statusListLayout.addView(myStatus)

        myStatus.setOnClickListener {
            Toast.makeText(this, "নতুন স্ট্যাটাস পোস্ট করা হয়েছে!", Toast.LENGTH_SHORT).show()
        }

        val sectionTitle = TextView(this).apply {
            text = "সাম্প্রতিক আপডেটসমূহ"
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#667781"))
            setPadding(8, 20, 8, 10)
        }
        statusListLayout.addView(sectionTitle)

        val sampleStatuses = listOf(
            "সাকিব আল হাসান" to "আজ দুপুর ২:১০",
            "তানভীর রহমান" to "আজ সকাল ১১:৪৫",
            "ফাতেমা জান্নাত" to "গতকাল রাত ৯:১৫"
        )

        for ((name, time) in sampleStatuses) {
            val statusRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(8, 14, 8, 14)
            }
            val img = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(110, 110).apply { marginEnd = 24 }
                setImageResource(R.drawable.pic1)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundResource(R.drawable.circle_avatar)
                clipToOutline = true
            }
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val tName = TextView(this).apply {
                text = name
                textSize = 16f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            val tTime = TextView(this).apply {
                text = time
                textSize = 13f
                setTextColor(Color.parseColor("#667781"))
            }
            info.addView(tName)
            info.addView(tTime)
            statusRow.addView(img)
            statusRow.addView(info)

            statusRow.setOnClickListener {
                Toast.makeText(this, "$name এর স্ট্যাটাস দেখা হচ্ছে...", Toast.LENGTH_SHORT).show()
            }
            statusListLayout.addView(statusRow)
        }
    }

    private fun renderCallsList() {
        callsListLayout.removeAllViews()

        val sampleCalls = listOf(
            Triple("তানভীর রহমান", "আজ ১০:১৫ AM", "ইনকামিং কল"),
            Triple("সাকিব আল হাসান", "গতকাল রাত ৮:০০ PM", "আউটগোয়িং কল"),
            Triple("এনপিআই গ্রুপ", "১৬ মে ৩:৩০ PM", "মিসড ভিডিও কল")
        )

        for ((name, time, type) in sampleCalls) {
            val callRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(8, 16, 8, 16)
            }
            val img = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(110, 110).apply { marginEnd = 24 }
                setImageResource(R.drawable.pic1)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundResource(R.drawable.circle_avatar)
                clipToOutline = true
            }

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tName = TextView(this).apply {
                text = name
                textSize = 16f
                setTextColor(Color.parseColor("#111B21"))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val tType = TextView(this).apply {
                text = "↗ $type • $time"
                textSize = 13f
                setTextColor(Color.parseColor("#667781"))
            }

            info.addView(tName)
            info.addView(tType)

            val callIcon = TextView(this).apply {
                text = "📞"
                textSize = 20sp()
                setPadding(12, 12, 12, 12)
            }

            callRow.addView(img)
            callRow.addView(info)
            callRow.addView(callIcon)

            callRow.setOnClickListener {
                Toast.makeText(this, "$name কে কল করা হচ্ছে...", Toast.LENGTH_SHORT).show()
            }

            callsListLayout.addView(callRow)
        }
    }

    private fun openChat(chat: ChatItem) {
        activeChatId = chat.id
        tvDetailName.text = chat.name
        chatDetailOverlay.visibility = View.VISIBLE
        loadMessages(chat.id)
    }

    private fun setupChatDetailActions() {
        btnBack.setOnClickListener {
            chatDetailOverlay.visibility = View.GONE
            activeChatId = null
            renderChatList()
        }

        findViewById<TextView>(R.id.btnMakeCall).setOnClickListener {
            Toast.makeText(this, "ভয়েস কল শুরু হচ্ছে...", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.btnMakeVideo).setOnClickListener {
            Toast.makeText(this, "ভিডিও কল শুরু হচ্ছে...", Toast.LENGTH_SHORT).show()
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty() && activeChatId != null) {
                val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                saveMessage(activeChatId!!, text, true, currentTime)
                addMessageBubble(text, true, currentTime)
                etMessage.setText("")

                // Auto reply simulation after 1 second
                messageListContainer.postDelayed({
                    val reply = "আপনার বার্তাটি গ্রহণ করা হয়েছে।"
                    val replyTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    saveMessage(activeChatId!!, reply, false, replyTime)
                    addMessageBubble(reply, false, replyTime)
                }, 1000)
            }
        }
    }

    private fun loadMessages(chatId: String) {
        messageListContainer.removeAllViews()
        val raw = prefs.getString("chat_messages_$chatId", null)

        if (raw.isNullOrEmpty()) {
            // Default sample messages
            val defaultMsg = MessageItem("আসসালামু আলাইকুম! কেমন আছেন?", false, "১০:০০ AM")
            addMessageBubble(defaultMsg.text, defaultMsg.isSent, defaultMsg.time)
        } else {
            val items = raw.split(";;;").filter { it.isNotEmpty() }
            for (item in items) {
                val parts = item.split("|||")
                if (parts.size >= 3) {
                    val text = parts[0]
                    val isSent = parts[1] == "1"
                    val time = parts[2]
                    addMessageBubble(text, isSent, time)
                }
            }
        }
    }

    private fun saveMessage(chatId: String, text: String, isSent: Boolean, time: String) {
        val existing = prefs.getString("chat_messages_$chatId", "") ?: ""
        val entry = "$text|||${if (isSent) "1" else "0"}|||$time;;;"
        prefs.edit().putString("chat_messages_$chatId", existing + entry).apply()
        prefs.edit().putString("last_msg_$chatId", text).apply()
    }

    private fun getSavedLastMessage(chatId: String, defaultMsg: String): String {
        return prefs.getString("last_msg_$chatId", defaultMsg) ?: defaultMsg
    }

    private fun addMessageBubble(text: String, isSent: Boolean, time: String) {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 6
                bottomMargin = 6
            }
            gravity = if (isSent) Gravity.END else Gravity.START
        }

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(if (isSent) R.drawable.bg_message_sent else R.drawable.bg_message_received)
            setPadding(18, 12, 18, 8)
            elevation = 1f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                maxWidth = (resources.displayMetrics.widthPixels * 0.75).toInt()
            }
        }

        val msgText = TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor("#111B21"))
            textSize = 15f
        }

        val timeText = TextView(this).apply {
            this.text = "$time ${if (isSent) "✓✓" else ""}"
            setTextColor(Color.parseColor("#667781"))
            textSize = 10f
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.END
                topMargin = 4
            }
        }

        bubble.addView(msgText)
        bubble.addView(timeText)
        wrapper.addView(bubble)
        messageListContainer.addView(wrapper)

        messageScrollView.post {
            messageScrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun showMenuDialog() {
        val options = arrayOf("নতুন গ্রুপ", "নতুন ব্রডকাস্ট", "লিংকড ডিভাইস", "স্টার করা বার্তা", "সেটিংস")
        AlertDialog.Builder(this)
            .setTitle("NPI Chat")
            .setItems(options) { _, which ->
                Toast.makeText(this, "${options[which]} নির্বাচিত হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton("ঠিক আছে", null)
            .show()
    }

    private fun 20sp(): Float = 20f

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