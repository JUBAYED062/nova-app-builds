package com.novaapp.mbcbbbadb

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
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
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var manager: WifiP2pManager
    private lateinit var channel: WifiP2pManager.Channel
    private lateinit var receiver: BroadcastReceiver
    private val intentFilter = IntentFilter()

    private lateinit var btnDiscover: Button
    private lateinit var btnSelectFile: Button
    private lateinit var btnSend: Button
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSelectedFile: TextView
    private lateinit var lvPeers: ListView

    private var peerList = mutableListOf<WifiP2pDevice>()
    private var selectedDevice: WifiP2pDevice? = null
    private var selectedFileUri: Uri? = null

    companion object {
        private const val REQUEST_PERMISSIONS = 100
        private const val REQUEST_FILE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // UI references
        btnDiscover = findViewById(R.id.btnDiscover)
        btnSelectFile = findViewById(R.id.btnSelectFile)
        btnSend = findViewById(R.id.btnSend)
        tvStatus = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.progressBar)
        tvSelectedFile = findViewById(R.id.tvSelectedFile)
        lvPeers = findViewById(R.id.lvPeers)

        // Wi‑Fi P2P setup
        manager = getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
        channel = manager.initialize(this, mainLooper, null)

        // Intent filter for Wi‑Fi P2P events
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
        intentFilter.addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION)

        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
                        manager.requestPeers(channel) { peers: WifiP2pDeviceList ->
                            updatePeerList(peers.deviceList)
                        }
                    }
                    WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                        manager.requestConnectionInfo(channel) { info: WifiP2pInfo ->
                            handleConnectionInfo(info)
                        }
                    }
                    WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION -> {
                        // Not used for now
                    }
                }
            }
        }

        // Button listeners
        btnDiscover.setOnClickListener { startDiscovery() }
        btnSelectFile.setOnClickListener { selectFile() }
        btnSend.setOnClickListener { initiateTransfer() }

        // ListView click handling
        lvPeers.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            selectedDevice = peerList[position]
            tvStatus.text = "ডিভাইস নির্বাচিত: ${selectedDevice?.deviceName}"
            updateSendButtonState()
        }

        // Permissions
        if (!hasAllPermissions()) {
            requestNecessaryPermissions()
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(receiver, intentFilter)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }

    // -------------------- Permission handling --------------------
    private fun hasAllPermissions(): Boolean {
        val needed = mutableListOf<String>()
        needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
        return needed.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestNecessaryPermissions() {
        val perms = mutableListOf<String>()
        perms.add(Manifest.permission.ACCESS_FINE_LOCATION)
        perms.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
        ActivityCompat.requestPermissions(this, perms.toTypedArray(), REQUEST_PERMISSIONS)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_PERMISSIONS) {
            if (!hasAllPermissions()) {
                Toast.makeText(this, "প্রয়োজনীয় অনুমতি দেয়া হয়নি। অ্যাপ চালু রাখা যাবে না।", Toast.LENGTH_LONG).show()
                finish()
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    // -------------------- UI & Peer handling --------------------
    private fun startDiscovery() {
        manager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("ডিভাইস স্ক্যান চালু হয়েছে...")
            }

            override fun onFailure(reason: Int) {
                updateStatus("ডিভাইস স্ক্যান ব্যর্থ: $reason")
            }
        })
    }

    private fun updatePeerList(devices: Collection<WifiP2pDevice>) {
        peerList.clear()
        peerList.addAll(devices)
        val names = peerList.map { "${it.deviceName} (${it.deviceAddress})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        lvPeers.adapter = adapter
        updateStatus("ডিভাইস তালিকা আপডেট হয়েছে (${peerList.size})")
    }

    private fun selectFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
        }
        startActivityForResult(Intent.createChooser(intent, "ফাইল নির্বাচন করুন"), REQUEST_FILE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_FILE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                selectedFileUri = uri
                val fileName = getFileName(uri)
                tvSelectedFile.text = "নির্বাচিত ফাইল: $fileName"
                updateSendButtonState()
            }
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "unknown"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex("_display_name")
            if (idx != -1 && cursor.moveToFirst()) {
                name = cursor.getString(idx)
            }
        }
        return name
    }

    private fun updateSendButtonState() {
        btnSend.isEnabled = selectedDevice != null && selectedFileUri != null
    }

    // -------------------- Connection & Transfer --------------------
    private fun initiateTransfer() {
        val device = selectedDevice ?: run {
            Toast.makeText(this, "কোনো ডিভাইস নির্বাচিত হয়নি", Toast.LENGTH_SHORT).show()
            return
        }
        val config = WifiP2pConfig().apply {
            deviceAddress = device.deviceAddress
        }
        manager.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                updateStatus("ডিভাইসের সঙ্গে সংযোগের চেষ্টা হচ্ছে...")
            }

            override fun onFailure(reason: Int) {
                updateStatus("সংযোগ ব্যর্থ: $reason")
            }
        })
    }

    private fun handleConnectionInfo(info: WifiP2pInfo) {
        if (info.groupFormed) {
            if (info.isGroupOwner) {
                updateStatus("গ্রুপের মালিক, সার্ভার শুরু হচ্ছে...")
                startServer()
            } else {
                val host = info.groupOwnerAddress.hostAddress ?: ""
                updateStatus("গ্রুপের মালিকের ঠিকানা: $host, ফাইল পাঠাচ্ছি...")
                sendFileToHost(host)
            }
        } else {
            updateStatus("সংযোগ গঠিত হয়নি")
        }
    }

    private fun startServer() {
        progressBar.visibility = View.VISIBLE
        TransferService.startServer(this) { status ->
            runOnUiThread {
                progressBar.visibility = View.GONE
                updateStatus(status)
            }
        }
    }

    private fun sendFileToHost(hostAddress: String) {
        val uri = selectedFileUri ?: run {
            updateStatus("ফাইল নির্বাচিত হয়নি")
            return
        }
        progressBar.visibility = View.VISIBLE
        TransferService.sendFile(this, hostAddress, uri) { status ->
            runOnUiThread {
                progressBar.visibility = View.GONE
                updateStatus(status)
            }
        }
    }

    // -------------------- UI helper --------------------
    @SuppressLint("SetTextI18n")
    private fun updateStatus(message: String) {
        runOnUiThread {
            tvStatus.text = "অবস্থা: $message"
        }
    }
}