package com.novaapp.mhfdgiidb

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class ChatActivity : AppCompatActivity() {

    private lateinit var listMessages: ListView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button
    private lateinit var sharedPreferences: SharedPreferences
    private val messageList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        listMessages = findViewById(R.id.listMessages)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        sharedPreferences = getSharedPreferences("chat_pref", Context.MODE_PRIVATE)

        loadMessages()

        adapter = ArrayAdapter(this, R.layout.item_chat_message, R.id.tvMessage, messageList)
        listMessages.adapter = adapter

        btnSend.setOnClickListener {
            val msg = etMessage.text.toString().trim()
            if (msg.isNotEmpty()) {
                messageList.add(msg)
                saveMessages()
                adapter.notifyDataSetChanged()
                etMessage.setText("")
                listMessages.setSelection(messageList.size - 1)
            }
        }
    }

    private fun loadMessages() {
        messageList.clear()
        val jsonString = sharedPreferences.getString("chat_list", "[]") ?: "[]"
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            messageList.add(jsonArray.getString(i))
        }
    }

    private fun saveMessages() {
        val jsonArray = JSONArray()
        for (msg in messageList) {
            jsonArray.put(msg)
        }
        sharedPreferences.edit().putString("chat_list", jsonArray.toString()).apply()
    }
}