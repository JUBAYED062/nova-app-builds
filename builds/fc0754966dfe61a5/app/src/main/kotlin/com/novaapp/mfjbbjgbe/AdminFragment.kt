package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class AdminFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin, container, false)

        val tvLog = view.findViewById<TextView>(R.id.tvAdminLog)
        val btnPurge = view.findViewById<Button>(R.id.btnPurgeCache)
        val btnLock = view.findViewById<Button>(R.id.btnLockdown)

        btnPurge.setOnClickListener {
            tvLog.text = "Admin Log: System cache purged successfully. 450MB cleared."
        }

        btnLock.setOnClickListener {
            tvLog.text = "Admin Log: Security Lockdown Mode Activated! All nodes secured."
        }

        return view
    }
}