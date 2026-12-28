package com.novaapp.mhfdgiidb

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class MainActivity : AppCompatActivity() {

    private lateinit var btnProducts: Button
    private lateinit var btnChat: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnProducts = findViewById(R.id.btnProducts)
        btnChat = findViewById(R.id.btnChat)

        btnProducts.setOnClickListener {
            startActivity(Intent(this, ProductActivity::class.java))
        }

        btnChat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
    }
}