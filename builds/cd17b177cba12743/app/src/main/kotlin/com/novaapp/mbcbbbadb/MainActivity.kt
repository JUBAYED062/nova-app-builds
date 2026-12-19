package com.novaapp.mbcbbbadb

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pDeviceList
import android.net.wifi.p2p.WifiP2pGroup
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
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

    private lateinit var tvStatus: TextView
    private lateinit var tvSelectedFile: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSend: Button
    private lateinit var btnModeSend: Button
    private lateinit var btnModeReceive: Button
    private lateinit var cardSendActions: LinearLayout
    private lateinit var lvPeers: ListView

    private val peers = mutableListOf<WifiP2pDevice>()
    private val deviceNames = mutableListOf<String>()
    private lateinit var listAdapter: ArrayAdapter<String>

    private var selectedFileUri: Uri? = null
    private var targetHostAddress: String? = null
    private var currentMode: String = "" // "SEND" or "RECEIVE"

    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedFileUri = uri
            tvSelectedFile.text = "নির্বাচিত ফাইল: ${uri.lastPathSegment ?: "ফাইল প্রস্তুত"}"
            updateSendButtonState()
            Toast.makeText(this, "ফাইল নির্বাচিত হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION -> {
                    val state = intent.getIntExtra(WifiP2pManager.EXTRA_WIFI_STATE, -1)
                    if (state != WifiP2pManager.WIFI_P2P_STATE_ENABLED) {
                        updateStatus("ওয়াইফাই ডাইরেক্ট নিষ্ক্রিয়! ওয়াইফাই চালু করুন")
                    }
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
        btnModeSend = findViewById(R.id.btnModeSend)
        btnModeReceive = findViewById(R.id.btnModeReceive)
        cardSendActions = findViewById(R.id.cardSendActions)
        lvPeers = findViewById(R.id.lvPeers)

        val btnSearchReceiver: Button = findViewById(R.id.btnSearchReceiver)
        val btnSelectFile: Button = findViewById(R.id.btnSelectFile)

        manager = getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
        channel = manager.initialize(this, mainLooper, null)

        listAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceNames)
        lvPeers.adapter = listAdapter

        checkAndRequestPermissions()

        btnModeSend.setOnClickListener {
            setupSendMode()
        }

        btnModeReceive.setOnClickListener {
            setupReceiveMode()
        }

        btnSelectFile.setOnClickListener {
            selectFileLauncher.launch("*/*")
        }

        btnSearchReceiver.setOnClickListener {
            discoverPeers()
        }

        lvPeers.setOnItemClickListener { _, _, position, _ ->
            if (position < peers.size) {
                connectToPeer(peers[position])
            }
        }

        btnSend.setOnClickListener {
            val uri = selectedFileUri
            val host = targetHostAddress
            if (uri == null) {
                Toast.makeText(this, "অনুগ্রহ করে আগে ফাইল নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (host.isNullOrEmpty()) {
                Toast.makeText(this, "রিসিভারের সাথে সংযুক্ত হননি", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            updateStatus("ফাইল ট্রান্সফার শুরু হচ্ছে...")
            progressBar.visibility = View.VISIBLE
            TransferService.sendFile(this, host, uri) { message ->
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    updateStatus(message)
                }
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

    override fun onDestroy() {
        super.onDestroy()
        TransferService.stopServer()
    }

    private fun setupSendMode() {
        currentMode = "SEND"
        cardSendActions.visibility = View.VISIBLE
        btnSend.visibility = View.VISIBLE
        updateStatus("সেন্ড মোড চালু হয়েছে। ফাইল নির্বাচন করুন এবং রিসিভার খুঁজুন")

        // In send mode, prompt user to select file immediately for fast flow
        if (selectedFileUri == null) {
            selectFileLauncher.launch("*/*")
        }
        discoverPeers()
    }

    @SuppressLint("MissingPermission")
    private fun setupReceiveMode() {
        currentMode = "RECEIVE"
        cardSendActions.visibility = View.GONE
        btnSend.visibility = View.GONE
        updateStatus("রিসিভ মোড প্রস্তুত হচ্ছে...")
        progressBar.visibility = View.VISIBLE

        if (!ensureWifiAndLocation()) return

        // Receiver acts as an autonomous Group Owner (Hotspot P2P)
        manager.createGroup(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("রিসিভার হটস্পট গ্রুপ তৈরি হয়েছে! প্রেরকের অপেক্ষা করা হচ্ছে...")
                TransferService.startServer(this@MainActivity) { msg ->
                    runOnUiThread { updateStatus(msg) }
                }
            }

            override fun onFailure(reason: Int) {
                // If group already existed, fetch info
                manager.requestConnectionInfo(channel, this@MainActivity)
                updateStatus("রিসিভার গ্রুপ সক্রিয় আছে। প্রেরকের জন্য অপেক্ষা করা হচ্ছে...")
                TransferService.startServer(this@MainActivity) { msg ->
                    runOnUiThread { updateStatus(msg) }
                }
            }
        })
    }

    private fun ensureWifiAndLocation(): Boolean {
        if (!hasPermissions()) {
            checkAndRequestPermissions()
            return false
        }

        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (!wifiManager.isWifiEnabled) {
            Toast.makeText(this, "ওয়াইফাই চালু করা প্রয়োজন", Toast.LENGTH_SHORT).show()
        }

        val locManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        if (!isGpsEnabled) {
            Toast.makeText(this, "সঠিকভাবে ডিভাইস খোঁজার জন্য লোকেশন (GPS) চালু করুন", Toast.LENGTH_LONG).show()
            try {
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            } catch (_: Exception) {}
            return false
        }
        return true
    }

    @SuppressLint("MissingPermission")
    private fun discoverPeers() {
        if (!ensureWifiAndLocation()) return

        progressBar.visibility = View.VISIBLE
        updateStatus("কাছাকাছি রিসিভার ডিভাইস খোঁজা হচ্ছে...")
        peers.clear()
        deviceNames.clear()
        listAdapter.notifyDataSetChanged()

        manager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("ডিভাইস খোঁজা হচ্ছে... অনুগ্রহ করে অপর ফোনে 'রিসিভ' চাপুন")
            }

            override fun onFailure(reasonCode: Int) {
                progressBar.visibility = View.GONE
                updateStatus("ডিভাইস খোঁজা ব্যর্থ হয়েছে (কোড: $reasonCode)। ওয়াইফাই ও লোকেশন নিশ্চিত করুন")
            }
        })
    }

    override fun onPeersAvailable(peerList: WifiP2pDeviceList?) {
        progressBar.visibility = View.GONE
        peers.clear()
        deviceNames.clear()

        val list = peerList?.deviceList
        if (list != null && list.isNotEmpty()) {
            peers.addAll(list)
            for (p in peers) {
                val dName = if (p.deviceName.isNullOrBlank()) "ডিভাইস" else p.deviceName
                val statusText = when (p.status) {
                    WifiP2pDevice.AVAILABLE -> "পাওয়া গেছে (ট্যাপ করুন)"
                    WifiP2pDevice.INVITED -> "আমন্ত্রণ পাঠানো হয়েছে"
                    WifiP2pDevice.CONNECTED -> "সংযুক্ত"
                    else -> "উপলব্ধ"
                }
                deviceNames.add("📱 $dName\n$statusText")
            }
            updateStatus("${peers.size} টি ডিভাইস পাওয়া গেছে! তালিকায় ট্যাপ করে কানেক্ট করুন")
        } else {
            if (currentMode == "SEND") {
                updateStatus("কাছাকাছি কোনো ডিভাইস পাওয়া যায়নি। অন্য ফোনে 'রিসিভ' চালু আছে কি?")
            }
        }
        listAdapter.notifyDataSetChanged()
    }

    @SuppressLint("MissingPermission")
    private fun connectToPeer(device: WifiP2pDevice) {
        val config = WifiP2pConfig().apply {
            deviceAddress = device.deviceAddress
        }
        val targetName = if (device.deviceName.isNullOrEmpty()) "ডিভাইসের" else device.deviceName
        updateStatus("$targetName সাথে সংযোগ স্থাপন করা হচ্ছে...")
        progressBar.visibility = View.VISIBLE

        manager.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("সংযোগের অনুরোধ পাঠানো হয়েছে। সংযোগ হচ্ছে...")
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
            val ownerIp = info.groupOwnerAddress?.hostAddress
            if (info.isGroupOwner) {
                updateStatus("এই মোবাইলটি রিসিভার হিসেবে প্রস্তুত আছে")
                TransferService.startServer(this) { msg ->
                    runOnUiThread { updateStatus(msg) }
                }
            } else {
                targetHostAddress = ownerIp
                updateStatus("রিসিভারের সাথে সংযুক্ত হয়েছে! এখন ফাইল পাঠাতে সেন্ড চাপুন")
                updateSendButtonState()
            }
        } else {
            targetHostAddress = null
            updateSendButtonState()
        }
    }

    private fun updateSendButtonState() {
        btnSend.isEnabled = (selectedFileUri != null && !targetHostAddress.isNullOrEmpty())
    }

    private fun updateStatus(text: String) {
        tvStatus.text = "অবস্থা: $text"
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
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 101)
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
}