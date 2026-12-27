package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class RemoteFragment : Fragment() {

    private var isConnected = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_remote, container, false)

        val tvStatus = view.findViewById<TextView>(R.id.tvRemoteStatus)
        val btnToggle = view.findViewById<Button>(R.id.btnToggleRemote)

        btnToggle.setOnClickListener {
            isConnected = !isConnected
            if (isConnected) {
                tvStatus.text = "Status: SECURELY CONNECTED (Authorized)"
                tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_light, null))
                btnToggle.text = "Disconnect Device"
            } else {
                tvStatus.text = "Status: DISCONNECTED (Safe Mode)"
                tvStatus.setTextColor(resources.getColor(R.color.zx_red, null))
                btnToggle.text = "Request Connection"
            }
        }

        return view
    }
}