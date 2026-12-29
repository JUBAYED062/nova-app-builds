package com.novaapp.maaeefdba

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var tvStatus: TextView

    private val messageList = mutableListOf<Message>()
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private val handler = Handler(Looper.getMainLooper())

    private val botReplies = listOf(
        "হাই! কেমন আছো বলো?",
        "খুব ভালো লাগলো তোমার সাথে কথা বলে। তোমার বাসা কোথায়?",
        "আমিও ঠিক এই মুহূর্তে একা বসে চ্যাট করছিলাম। সারাদিন কী করলা?",
        "সত্যিই তোমার চ্যাটিং স্টাইলটা বেশ মিষ্টি! ❤️",
        "আজ আবহাওয়াটা দারুণ, তোমার ওদিকে কেমন?",
        "আমাকে কি তোমার পছন্দ হয়েছে?",
        "সারাদিন অনলাইনে কার সাথে কথা বলো?",
        "আমার সাথে এভাবে কথা বলতে তোমার কেমন লাগছে?",
        "অবশ্যই! পরে আবার কথা হবে, আমার খুব ভালো লাগলো। 😊",
        "আহা, কি যে বলো না! আমি লজ্জা পাচ্ছি।"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)

        recyclerView = findViewById(R.id.recyclerViewChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        tvStatus = findViewById(R.id.tvStatus)

        chatAdapter = ChatAdapter(messageList)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = chatAdapter

        loadMessages()

        if (messageList.isEmpty()) {
            addInitialGreeting()
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text, true)
                etMessage.setText("")
                triggerBotReply()
            }
        }
    }

    private fun addInitialGreeting() {
        val greeting = "হ্যালো! আমি নিলা। তোমার সাথে পরিচিত হয়ে খুব ভালো লাগলো। কেমন আছো তুমি?"
        sendMessage(greeting, false)
    }

    private fun sendMessage(text: String, isMe: Boolean) {
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val message = Message(System.currentTimeMillis(), text, isMe, timeStr)
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        recyclerView.scrollToPosition(messageList.size - 1)
        saveMessages()
    }

    private fun triggerBotReply() {
        tvStatus.text = "টাইপ করছে..."
        val delay = (1200..2200).random().toLong()

        handler.postDelayed({
            tvStatus.text = "অনলাইন"
            val randomReply = botReplies.random()
            sendMessage(randomReply, false)
        }, delay)
    }

    private fun saveMessages() {
        val editor = sharedPreferences.edit()
        val count = messageList.size
        editor.putInt("msg_count", count)
        for (i in 0 until count) {
            val m = messageList[i]
            editor.putString("msg_text_$i", m.text)
            editor.putBoolean("msg_isme_$i", m.isMe)
            editor.putString("msg_time_$i", m.time)
        }
        editor.apply()
    }

    private fun loadMessages() {
        messageList.clear()
        val count = sharedPreferences.getInt("msg_count", 0)
        for (i in 0 until count) {
            val text = sharedPreferences.getString("msg_text_$i", "") ?: ""
            val isMe = sharedPreferences.getBoolean("msg_isme_$i", false)
            val time = sharedPreferences.getString("msg_time_$i", "১০:০০ AM") ?: "১০:০০ AM"
            messageList.add(Message(i.toLong(), text, isMe, time))
        }
        chatAdapter.notifyDataSetChanged()
        if (messageList.isNotEmpty()) {
            recyclerView.scrollToPosition(messageList.size - 1)
        }
    }
}