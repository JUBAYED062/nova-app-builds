package com.novaapp.mhecdcebg

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PanelShopActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panel_shop)

        val btnBuy1 = findViewById<Button>(R.id.btnBuy1)
        val btnBuy2 = findViewById<Button>(R.id.btnBuy2)
        val btnAddBikash = findViewById<Button>(R.id.btnAddBikash)

        btnBuy1.setOnClickListener {
            Toast.makeText(this, "ভিআইপি ইনজেক্টর প্যানেল অর্ডার সফল হয়েছে!", Toast.LENGTH_LONG).show()
        }

        btnBuy2.setOnClickListener {
            Toast.makeText(this, "আল্ট্রা হ্যাক মোড প্যানেল অর্ডার সফল হয়েছে!", Toast.LENGTH_LONG).show()
        }

        btnAddBikash.setOnClickListener {
            val intent = Intent(this, BikashAddActivity::class.java)
            startActivity(intent)
        }
    }
}