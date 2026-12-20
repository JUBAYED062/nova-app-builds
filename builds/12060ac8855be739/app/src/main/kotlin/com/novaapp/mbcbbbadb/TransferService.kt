package com.novaapp.mbcbbbadb

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

object TransferService {
    private const val PORT = 8988

    fun startServer(context: Context, onStatusUpdate: (String) -> Unit) {
        thread {
            try {
                val serverSocket = ServerSocket(PORT)
                onStatusUpdate("রিসিভার প্রস্তুত... ফাইলের অপেক্ষায়")
                while (!serverSocket.isClosed) {
                    val client = serverSocket.accept()
                    onStatusUpdate("সংযোগ সম্পন্ন! ফাইল গ্রহণ করা হচ্ছে...")

                    val downloadsDir = context.getExternalFilesDir(null)
                    val receivedFile = File(downloadsDir, "received_${System.currentTimeMillis()}.dat")
                    val inputStream = client.getInputStream()
                    val outputStream = FileOutputStream(receivedFile)

                    copyStream(inputStream, outputStream)

                    outputStream.close()
                    client.close()
                    onStatusUpdate("ফাইল সফলভাবে গ্রহণ করা হয়েছে: ${receivedFile.name}")
                }
            } catch (e: Exception) {
                onStatusUpdate("রিসিভার সমস্যা: ${e.message}")
            }
        }
    }

    fun sendFile(context: Context, hostAddress: String, uri: Uri, onStatusUpdate: (String) -> Unit) {
        thread {
            val socket = Socket()
            try {
                onStatusUpdate("কানেকশন তৈরি করা হচ্ছে...")
                socket.bind(null)
                socket.connect(InetSocketAddress(hostAddress, PORT), 10000)

                onStatusUpdate("ফাইল ট্রান্সফার শুরু হয়েছে...")
                val outputStream: OutputStream = socket.getOutputStream()
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)

                if (inputStream != null) {
                    copyStream(inputStream, outputStream)
                    inputStream.close()
                }
                outputStream.close()
                onStatusUpdate("ফাইল সফলভাবে পাঠানো সম্পন্ন হয়েছে!")
            } catch (e: Exception) {
                onStatusUpdate("পাঠাতে সমস্যা হয়েছে: ${e.message}")
            } finally {
                if (socket.isConnected) {
                    try {
                        socket.close()
                    } catch (_: Exception) {}
                }
            }
        }
    }

    private fun copyStream(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(8192)
        var bytesRead: Int
        while (input.read(buffer).also { bytesRead = it } != -1) {
            output.write(buffer, 0, bytesRead)
        }
        output.flush()
    }
}