package com.novaapp.mfjbbjgbe

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android:widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class UserFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_user, container, false)

        val prefs = requireActivity().getSharedPreferences("zxfire_prefs", Context.MODE_PRIVATE)

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val btnSave = view.findViewById<Button>(R.id.btnSaveUser)
        val tvStatus = view.findViewById<TextView>(R.id.tvUserStatus)

        val savedUser = prefs.getString("username", "ZXFIRE_PLAYER")
        etUsername.setText(savedUser)
        tvStatus.text = "Current Profile: $savedUser (Verified)"

        btnSave.setOnClickListener {
            val name = etUsername.text.toString().trim()
            if (name.isNotEmpty()) {
                prefs.edit().putString("username", name).apply()
                tvStatus.text = "Profile Updated: $name"
            }
        }

        return view
    }
}