package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val tvUsers = view.findViewById<TextView>(R.id.tvTotalUsers)
        val tvActive = view.findViewById<TextView>(R.id.tvActiveUsers)
        val tvServices = view.findViewById<TextView>(R.id.tvAvailableServices)
        val tvActivity = view.findViewById<TextView>(R.id.tvRecentActivities)

        tvUsers.text = "1,482,900"
        tvActive.text = "84,310"
        tvServices.text = "12 Active Cores"
        tvActivity.text = "• AI Copilot Core Synchronized\n• Remote Node #4 Connected\n• Dolphin Browser Profile Active\n• Security Protocol Verified"

        return view
    }
}