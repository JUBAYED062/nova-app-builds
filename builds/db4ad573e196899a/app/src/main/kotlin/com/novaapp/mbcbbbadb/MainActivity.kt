package com.novaapp.mbcbbbadb

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pDeviceList
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity(), WifiP2pManager.PeerListListener, WifiP2pManager.ConnectionInfoListener {

    private lateinit var manager: WifiP2pManager
    private lateinit var channel: WifiP2pManager.Channel
    private var isWifiP2pEnabled = false

    private lateinit var tvStatus: TextView
    private lateinit var tvSelectedFile: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSend: Button
    private lateinit var lvPeers: ListView

    private val peers = mutableListOf<WifiP2pDevice>()
    private val deviceNames = mutableListOf<String>()
    private lateinit var listAdapter: ArrayAdapter<String>

    private var selectedFileUri: Uri? = null
    private var hostAddress: String? = null
    private var isServerStarted = false

    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedFileUri = uri
            tvSelectedFile.text = "নির্বাচিত ফাইল: ${uri.lastPathSegment ?: "ফাইল প্রস্তুত"}"
            updateSendButtonState()
        }
    }

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION -> {
                    val state = intent.getIntExtra(WifiP2pManager.EXTRA_WIFI_STATE, -1)
                    isWifiP2pEnabled = (state == WifiP2pManager.WIFI_P2P_STATE_ENABLED)
                    updateStatus(if (isWifiP2pEnabled) "ওয়াইফাই ডাইরেক্ট সক্রিয় আছে" else "ওয়াইফাই ডাইরেক্ট নিষ্ক্রিয়")
                }
                WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
                    if (hasPermissions()) {
                        manager.requestPeers(channel, this@MainActivity)
                    }
                }
                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                    manager.requestConnectionInfo(channel, this@MainActivity)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvSelectedFile = findViewById(R.id.tvSelectedFile)
        progressBar = findViewById(R.id.progressBar)
        btnSend = findViewById(R.id.btnSend)
        lvPeers = findViewById(R.id.lvPeers)

        val btnDiscover: Button = findViewById(R.id.btnDiscover)
        val btnSelectFile: Button = findViewById(R.id.btnSelectFile)

        manager = getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
        channel = manager.initialize(this, mainLooper, null)

        listAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceNames)
        lvPeers.adapter = listAdapter

        checkAndRequestPermissions()

        btnDiscover.setOnClickListener {
            discoverPeers()
        }

        btnSelectFile.setOnClickListener {
            selectFileLauncher.launch("*/*")
        }

        lvPeers.setOnItemClickListener { _, _, position, _ ->
            if (position < peers.size) {
                connectToPeer(peers[position])
            }
        }

        btnSend.setOnClickListener {
            val uri = selectedFileUri
            val host = hostAddress
            if (uri != null && host != null) {
                updateStatus("ফাইল পাঠানো হচ্ছে...")
                TransferService.sendFile(this, host, uri) { message ->
                    runOnUiThread { updateStatus(message) }
                }
            } else {
                Toast.makeText(this, "ডিভাইস ও ফাইল নির্বাচন করুন", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter().apply {
            addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
        }
        registerReceiver(receiver, filter)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }

        val needed = permissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 100)
        }
    }

    private fun hasPermissions(): Boolean {
        val fineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            fineLocation && ActivityCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED
        } else {
            fineLocation
        }
    }

    @SuppressLint("MissingPermission")
    private fun discoverPeers() {
        if (!hasPermissions()) {
            checkAndRequestPermissions()
            return
        }
        progressBar.visibility = View.VISIBLE
        updateStatus("কাছাকাছি ফোন খোঁজা হচ্ছে...")
        manager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("ডিভাইস খোঁজা হচ্ছে...")
            }

            override fun onFailure(reasonCode: Int) {
                progressBar.visibility = View.GONE
                updateStatus("ডিভাইস খোঁজা ব্যর্থ হয়েছে (কোড: $reasonCode)")
            }
        })
    }

    override fun onPeersAvailable(peerList: WifiP2pDeviceList?) {
        progressBar.visibility = View.GONE
        peers.clear()
        deviceNames.clear()

        peerList?.deviceList?.let { peers.addAll(it) }
        for (peer in peers) {
            val name = if (peer.deviceName.isNullOrEmpty()) "নামহীন ডিভাইস" else peer.deviceName
            deviceNames.add("$name (${peer.deviceAddress})")
        }
        listAdapter.notifyDataSetChanged()

        if (peers.isEmpty()) {
            updateStatus("কাছাকাছি কোনো ডিভাইস পাওয়া যায়নি")
        } else {
            updateStatus("${peers.size} টি ডিভাইস পাওয়া গেছে")
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectToPeer(device: WifiP2pDevice) {
        val config = WifiP2pConfig().apply {
            deviceAddress = device.deviceAddress
        }
        updateStatus("${device.deviceName ?: "ডিভাইসের"} সাথে সংযোগ হচ্ছে...")
        progressBar.visibility = View.VISIBLE

        manager.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("সংযোগ অনুরোধ পাঠানো হয়েছে")
            }

            override fun onFailure(reason: Int) {
                progressBar.visibility = View.GONE
                updateStatus("সংযোগ স্থাপন করা যায়নি (কোড: $reason)")
            }
        })
    }

    override fun onConnectionInfoAvailable(info: WifiP2pInfo?) {
        progressBar.visibility = View.GONE
        if (info == null) return

        if (info.groupFormed) {
            if (info.isGroupOwner) {
                updateStatus("এই মোবাইলটি হোস্ট (রিসিভার)")
                if (!isServerStarted) {
                    isServerStarted = true
                    TransferService.startServer(this) { msg ->
                        runOnUiThread { updateStatus(msg) }
                    }
                }
            } else {
                hostAddress = info.groupOwnerAddress?.hostAddress
                updateStatus("সংযুক্ত! হোস্ট আইপি: $hostAddress")
                updateSendButtonState()
            }
        } else {
            updateStatus("সংযোগ বিচ্ছিন্ন হয়েছে")
            btnSend.enabled(false)
        }
    }

    private fun updateSendButtonState() {
        btnSend.isEnabled = (selectedFileUri != null && hostAddress != null)
    }

    private fun updateStatus(text: String) {
        tvStatus.text = "অবস্থা: $text"
    }

    private fun Button.enabled(state: Boolean) {
        this.isEnabled = state
    }
}