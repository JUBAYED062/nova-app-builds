package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class AdminFragment : Fragment() {

    private var isAdminUnlocked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin, container, false)

        val tvAdminLog = view.findViewById<TextView>(R.id.tvAdminLog)
        val btnAdminAction = view.findViewById<Button>(R.id.btnAdminAction)

        btnAdminAction.setOnClickListener {
            isAdminUnlocked = !isAdminUnlocked
            if (isAdminUnlocked) {
                tvAdminLog.text = "Admin Access Granted.\n- Panel Management: ACTIVE\n- Services Management: UNLOCKED\n- Settings & Logs: FULL ACCESS"
                btnAdminAction.text = "Lock Admin Panel"
            } else {
                tvAdminLog.text = "Admin Panel Locked. Enter credentials to unlock."
                btnAdminAction.text = "Unlock Admin Panel"
            }
        }

        return view
    }
}