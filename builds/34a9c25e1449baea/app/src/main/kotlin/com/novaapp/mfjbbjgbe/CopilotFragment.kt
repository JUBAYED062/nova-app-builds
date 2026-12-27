package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class CopilotFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_copilot, container, false)

        val etInput = view.findViewById<EditText>(R.id.etAiInput)
        val btnSend = view.findViewById<Button>(R.id.btnAiSend)
        val tvChatLog = view.findViewById<TextView>(R.id.tvChatLog)

        var chatHistory = "ZXFIRE AI Assistant Online.\nকিভাবে সাহায্য করতে পারি?\n"
        tvChatLog.text = chatHistory

        btnSend.setOnClickListener {
            val query = etInput.text.toString().trim()
            if (query.isNotEmpty()) {
                chatHistory += "\nUser: $query\nZXFIRE AI: Gaming Protocol activated for '$query'. All systems optimal!"
                tvChatLog.text = chatHistory
                etInput.setText("")
            }
        }

        return view
    }
}