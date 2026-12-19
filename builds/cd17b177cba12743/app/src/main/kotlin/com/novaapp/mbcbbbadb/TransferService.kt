package com.novaapp.mbcbbbadb

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

object TransferService {
    const val PORT = 8988
    private var serverSocket: ServerSocket? = null
    private var isServerRunning = false

    fun startServer(context: Context, onStatusUpdate: (String) -> Unit) {
        if (isServerRunning) return
        isServerRunning = true

        thread {
            try {
                serverSocket?.close()
                val server = ServerSocket(PORT)
                serverSocket = server
                onStatusUpdate("রিসিভার প্রস্তুত! প্রেরকের সংযোগের অপেক্ষায়...")

                while (!server.isClosed) {
                    val client = server.accept()
                    onStatusUpdate("সংযোগ সংযুক্ত! ফাইল গ্রহণ শুরু হচ্ছে...")

                    val dataIn = DataInputStream(client.getInputStream())
                    val originalFileName = try {
                        dataIn.readUTF()
                    } catch (e: Exception) {
                        "file_${System.currentTimeMillis()}.dat"
                    }

                    val downloadsDir = context.getExternalFilesDir(null)
                    val safeName = originalFileName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
                    val receivedFile = File(downloadsDir, safeName)
                    val fileOut = FileOutputStream(receivedFile)

                    val buffer = ByteArray(16384)
                    var bytesRead: Int
                    while (dataIn.read(buffer).also { bytesRead = it } != -1) {
                        fileOut.write(buffer, 0, bytesRead)
                    }
                    fileOut.flush()
                    fileOut.close()
                    client.close()

                    onStatusUpdate("ফাইল সফলভাবে গ্রহণ করা হয়েছে: ${receivedFile.name} (${receivedFile.length() / 1024} KB)")
                }
            } catch (e: Exception) {
                isServerRunning = false
                onStatusUpdate("রিসিভার বন্ধ বা সম্পন্ন হয়েছে")
            }
        }
    }

    fun sendFile(context: Context, hostAddress: String, uri: Uri, onStatusUpdate: (String) -> Unit) {
        thread {
            val socket = Socket()
            try {
                onStatusUpdate("রিসিভারের সাথে যোগাযোগ স্থাপন করা হচ্ছে...")
                socket.bind(null)
                socket.connect(InetSocketAddress(hostAddress, PORT), 15000)

                val fileName = getFileName(context, uri)
                onStatusUpdate("ফাইল পাঠানো হচ্ছে: $fileName...")

                val dataOut = DataOutputStream(socket.getOutputStream())
                dataOut.writeUTF(fileName)

                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val buffer = ByteArray(16384)
                    var bytesRead: Int
                    var totalBytes = 0L
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        dataOut.write(buffer, 0, bytesRead)
                        totalBytes += bytesRead
                    }
                    dataOut.flush()
                    inputStream.close()
                    onStatusUpdate("সফলভাবে ফাইল পাঠানো সম্পন্ন হয়েছে! মোট: ${totalBytes / 1024} KB")
                } else {
                    onStatusUpdate("ফাইলটি পড়া সম্ভব হয়নি")
                }
                dataOut.close()
            } catch (e: Exception) {
                onStatusUpdate("পাঠাতে ব্যর্থ হয়েছে: ${e.message}")
            } finally {
                try {
                    socket.close()
                } catch (_: Exception) {}
            }
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "file_${System.currentTimeMillis()}"
        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        val valName = it.getString(index)
                        if (!valName.isNullOrEmpty()) {
                            name = valName
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return name
    }

    fun stopServer() {
        try {
            serverSocket?.close()
        } catch (_: Exception) {}
        isServerRunning = false
    }
}