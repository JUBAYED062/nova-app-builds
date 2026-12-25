package com.novaapp.mcicefbjd

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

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
            val welcomeMsg = Message("হ্যালো! আমি আপনার সম্পূর্ণ ফোন কন্ট্রোল করতে সক্ষম এআই। বলুন কোন অ্যাপ বা কাজটি করে দেব?", false)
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

        // Execute phone action based on user input
        executePhoneAction(text)

        val replyText = aiBrain.generateReply(text)
        val aiMessage = Message(replyText, false)
        
        recyclerView.postDelayed({
            messageList.add(aiMessage)
            chatAdapter.notifyItemInserted(messageList.size - 1)
            recyclerView.scrollToPosition(messageList.size - 1)
            saveMessages()
        }, 400)
    }

    private fun executePhoneAction(input: String) {
        val query = input.lowercase(Locale.ROOT)
        try {
            when {
                query.contains("ক্যামেরা") || query.contains("camera") -> {
                    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "ক্যামেরা অ্যাপ পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
                    }
                }
                query.contains("ইউটিউব") || query.contains("youtube") -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
                    startActivity(intent)
                }
                query.contains("ব্রাউজার") || query.contains("গুগল") || query.contains("google") -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                    startActivity(intent)
                }
                query.contains("গ্যালারি") || query.contains("photo") -> {
                    val intent = Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    startActivity(intent)
                }
                query.contains("কল") || query.contains("call") -> {
                    val intent = Intent(Intent.ACTION_DIAL)
                    startActivity(intent)
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "এই কাজটি সরাসরি সম্পন্ন করা সম্ভব হয়নি", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveMessages() {
        val editor = sharedPreferences.edit()
        editor.clear()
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