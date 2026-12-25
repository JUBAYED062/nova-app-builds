package com.novaapp.mhecdcebg

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BikashAddActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bikash_add)

        val etBikashNumber = findViewById<EditText>(R.id.etBikashNumber)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val btnSubmitBikash = findViewById<Button>(R.id.btnSubmitBikash)

        val sharedPrefs = getSharedPreferences("BikashPrefs", Context.MODE_PRIVATE)

        btnSubmitBikash.setOnClickListener {
            val number = etBikashNumber.text.toString().trim()
            val amount = etAmount.text.toString().trim()

            if (number.isEmpty() || amount.isEmpty()) {
                Toast.makeText(this, "দয়া করে বিকাশ নাম্বার এবং টাকার পরিমাণ লিখুন", Toast.LENGTH_SHORT).show()
            } else {
                sharedPrefs.edit().putString("last_bikash", number).putString("last_amount", amount).apply()
                Toast.makeText(this, "টাকা এড করার রিকোয়েস্ট সফলভাবে পাঠানো হয়েছে!", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }
}