package com.novaapp.mcicefbjd

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var editMessage: EditText
    private lateinit var btnSend: Button
    
    private val messageList = mutableListOf<Message>()
    private lateinit var chatAdapter: ChatAdapter
    private val aiBrain = AiBrain()
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREF_NAME = "nova_ai_chat_prefs"
        private const val KEY_MSG_COUNT = "msg_count"
        private const val KEY_PREFIX_TEXT = "msg_text_"
        private const val KEY_PREFIX_USER = "msg_user_"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        recyclerView = findViewById(R.id.recyclerView)
        editMessage = findViewById(R.id.editMessage)
        btnSend = findViewById(R.id.btnSend)

        chatAdapter = ChatAdapter(messageList)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = chatAdapter

        loadMessages()

        if (messageList.isEmpty()) {
            val welcomeMsg = Message("হ্যালো! আমি আপনার মতো এআই। আজ আপনাকে কীভাবে সাহায্য করতে পারি?", false)
            messageList.add(welcomeMsg)
            chatAdapter.notifyItemInserted(0)
        }

        btnSend.setOnClickListener {
            val text = editMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text)
                editMessage.setText("")
            }
        }
    }

    private fun sendMessage(text: String) {
        val userMessage = Message(text, true)
        messageList.add(userMessage)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        recyclerView.scrollToPosition(messageList.size - 1)

        val replyText = aiBrain.generateReply(text)
        val aiMessage = Message(replyText, false)
        
        recyclerView.postDelayed({
            messageList.add(aiMessage)
            chatAdapter.notifyItemInserted(messageList.size - 1)
            recyclerView.scrollToPosition(messageList.size - 1)
            saveMessages()
        }, 400)
    }

    private fun saveMessages() {
        val editor = sharedPreferences.edit()
        editor.clear()
        // Save only last 50 messages to keep it efficient
        val startIdx = if (messageList.size > 50) messageList.size - 50 else 0
        val subList = messageList.subList(startIdx, messageList.size)
        
        editor.putInt(KEY_MSG_COUNT, subList.size)
        for (i in subList.indices) {
            editor.putString(KEY_PREFIX_TEXT + i, subList[i].text)
            editor.putBoolean(KEY_PREFIX_USER + i, subList[i].isUser)
        }
        editor.apply()
    }

    private fun loadMessages() {
        val count = sharedPreferences.getInt(KEY_MSG_COUNT, 0)
        messageList.clear()
        for (i in 0 until count) {
            val text = sharedPreferences.getString(KEY_PREFIX_TEXT + i, "") ?: ""
            val isUser = sharedPreferences.getBoolean(KEY_PREFIX_USER + i, false)
            if (text.isNotEmpty()) {
                messageList.add(Message(text, isUser))
            }
        }
        chatAdapter.notifyDataSetChanged()
    }
}