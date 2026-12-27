package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class RemoteFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_remote, container, false)

        val tvStatus = view.findViewById<TextView>(R.id.tvRemoteStatus)
        val btnConnect = view.findViewById<Button>(R.id.btnRemoteConnect)
        val btnOptimize = view.findViewById<Button>(R.id.btnRemoteOptimize)

        btnConnect.setOnClickListener {
            tvStatus.text = "Status: CONNECTED (Node #09 - Secure)"
        }

        btnOptimize.setOnClickListener {
            tvStatus.text = "Status: OPTIMIZED (Latency: 12ms)"
        }

        return view
    }
}