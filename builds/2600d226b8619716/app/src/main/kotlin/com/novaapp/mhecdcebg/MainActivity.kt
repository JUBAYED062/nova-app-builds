package com.novaapp.mhecdcebg

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnCart = findViewById<FrameLayout>(R.id.btnCart)
        btnCart.setOnClickListener {
            val intent = Intent(this, PanelShopActivity::class.java)
            startActivity(intent)
        }
    }
}