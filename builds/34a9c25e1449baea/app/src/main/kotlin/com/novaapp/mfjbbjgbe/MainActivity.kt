package com.novaapp.mfjbbjgbe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var splashLayout: View
    private lateinit var sidebarLayout: View
    private lateinit var btnMenuToggle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        splashLayout = findViewById(R.id.splashLayout)
        sidebarLayout = findViewById(R.id.sidebarLayout)
        btnMenuToggle = findViewById(R.id.btnMenuToggle)

        // Splash loading delay
        Handler(Looper.getMainLooper()).postDelayed({
            splashLayout.visibility = View.GONE
            loadFragment(HomeFragment())
        }, 1500)

        btnMenuToggle.setOnClickListener {
            if (sidebarLayout.visibility == View.VISIBLE) {
                sidebarLayout.visibility = View.GONE
            } else {
                sidebarLayout.visibility = View.VISIBLE
            }
        }

        findViewById<Button>(R.id.navHome).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(HomeFragment())
        }
        findViewById<Button>(R.id.navCopilot).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(CopilotFragment())
        }
        findViewById<Button>(R.id.navRemote).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(RemoteFragment())
        }
        findViewById<Button>(R.id.navDolphin).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(DolphinFragment())
        }
        findViewById<Button>(R.id.navUser).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(UserFragment())
        }
        findViewById<Button>(R.id.navAdmin).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(AdminFragment())
        }
        findViewById<Button>(R.id.navWebsite).setOnClickListener {
            sidebarLayout.visibility = View.GONE
            loadFragment(WebsiteFragment())
        }
    }

    private fun loadFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contentFrame, fragment)
            .commit()
    }
}