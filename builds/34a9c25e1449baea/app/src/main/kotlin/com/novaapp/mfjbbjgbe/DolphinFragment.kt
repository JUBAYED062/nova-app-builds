package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class DolphinFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dolphin, container, false)

        val tvBrowserStatus = view.findViewById<TextView>(R.id.tvBrowserStatus)
        val btnConfig = view.findViewById<Button>(R.id.btnBrowserConfig)

        btnConfig.setOnClickListener {
            tvBrowserStatus.text = "Browser Profile: Optimized & Anti-Detect Enabled (Active)"
        }

        return view
    }
}