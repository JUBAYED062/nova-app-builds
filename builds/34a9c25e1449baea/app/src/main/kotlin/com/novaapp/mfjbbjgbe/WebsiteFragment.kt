package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class WebsiteFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_website, container, false)

        val tvWebContent = view.findViewById<TextView>(R.id.tvWebContent)
        val btnHome = view.findViewById<Button>(R.id.btnWebHome)
        val btnAbout = view.findViewById<Button>(R.id.btnWebAbout)
        val btnServices = view.findViewById<Button>(R.id.btnWebServices)
        val btnContact = view.findViewById<Button>(R.id.btnWebContact)

        btnHome.setOnClickListener {
            tvWebContent.text = "ZXFIRE.COM ONE - Official Homepage\nWelcome to the ultimate gaming portal. Fast loading, secure authentication, and robust performance."
        }
        btnAbout.setOnClickListener {
            tvWebContent.text = "About ZXFIRE\nWe build high-performance gaming dashboards, AI copilot integrations, and advanced remote management tools for modern players."
        }
        btnServices.setOnClickListener {
            tvWebContent.text = "Our Services\n1. Pro Gaming Dashboard\n2. Copilot AI Assistant\n3. Secure Remote Management\n4. Dolphin Browser Integration"
        }
        btnContact.setOnClickListener {
            tvWebContent.text = "Contact Us\nEmail: support@zxfire.com\nWeb: www.zxfire.com.one\nLocation: Dhaka, Bangladesh"
        }

        return view
    }
}