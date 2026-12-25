package com.novaapp.mcicefbjd

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val bubbleLayout: LinearLayout = view.findViewById(R.id.bubbleLayout)
        val textSender: TextView = view.findViewById(R.id.textSender)
        val textMessage: TextView = view.findViewById(R.id.textMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        
        holder.textMessage.text = message.text

        val params = holder.bubbleLayout.layoutParams as LinearLayout.LayoutParams

        if (message.isUser) {
            holder.textSender.text = "আপনি"
            holder.bubbleLayout.setBackgroundResource(R.drawable.bg_user_bubble)
            params.gravity = android.view.Gravity.END
        } else {
            holder.textSender.text = "আমার মতো এআই"
            holder.bubbleLayout.setBackgroundResource(R.drawable.bg_ai_bubble)
            params.gravity = android.view.Gravity.START
        }
        holder.bubbleLayout.layoutParams = params
    }

    override fun getItemCount(): Int = messages.size
}