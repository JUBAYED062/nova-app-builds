package com.novaapp.mfjbbjgbe

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class UserFragment : Fragment() {

    private lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_user, container, false)

        prefs = requireActivity().getSharedPreferences("zx_user_prefs", Context.MODE_PRIVATE)

        val etName = view.findViewById<EditText>(R.id.etUserName)
        val etLevel = view.findViewById<EditText>(R.id.etUserLevel)
        val btnSave = view.findViewById<Button>(R.id.btnSaveUser)
        val tvSavedInfo = view.findViewById<TextView>(R.id.tvSavedInfo)

        val savedName = prefs.getString("user_name", "ZXFIRE PRO")
        val savedLevel = prefs.getString("user_level", "99")

        etName.setText(savedName)
        etLevel.setText(savedLevel)
        tvSavedInfo.text = "Current: $savedName (Level $savedLevel)"

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val level = etLevel.text.toString()
            prefs.edit().putString("user_name", name).putString("user_level", level).apply()
            tvSavedInfo.text = "Saved: $name (Level $level)"
        }

        return view
    }
}