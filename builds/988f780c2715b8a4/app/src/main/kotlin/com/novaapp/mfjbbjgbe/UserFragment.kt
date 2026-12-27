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
        val etRank = view.findViewById<EditText>(R.id.etUserRank)
        val btnSave = view.findViewById<Button>(R.id.btnSaveUser)
        val tvSaved = view.findViewById<TextView>(R.id.tvSavedInfo)

        etName.setText(prefs.getString("user_name", "ZXFIRE PRO"))
        etRank.setText(prefs.getString("user_rank", "Grandmaster"))
        updateSavedText(tvSaved)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val rank = etRank.text.toString()
            prefs.edit().putString("user_name", name).putString("user_rank", rank).apply()
            updateSavedText(tvSaved)
        }

        return view
    }

    private fun updateSavedText(tv: TextView) {
        val n = prefs.getString("user_name", "ZXFIRE PRO")
        val r = prefs.getString("user_rank", "Grandmaster")
        tv.text = "Current Profile:\nName: $n\nRank: $r"
    }
}