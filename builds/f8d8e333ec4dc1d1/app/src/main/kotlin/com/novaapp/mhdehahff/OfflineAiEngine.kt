package com.novaapp.mhdehahff

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

class OfflineAiEngine(private val context: Context) {

    fun processCommand(command: String, onResponse: (String) -> Unit) {
        val lower = command.lowercase().trim()

        when {
            lower.contains("facebook") || lower.contains("ফেসবুক") -> {
                openAppByPackage("com.facebook.katana", "https://m.facebook.com", "ফেসবুক ওপেন করা হচ্ছে...")
                onResponse("ফেসবুক চালু করা হয়েছে।")
            }
            lower.contains("youtube") || lower.contains("ইউটিউব") || lower.contains("গান") -> {
                openAppByPackage("com.google.android.youtube", "https://m.youtube.com", "ইউটিউবে গান বাজানো হচ্ছে...")
                onResponse("ইউটিউব ওপেন করা হয়েছে। গান শুনতে থাকুন।")
            }
            lower.contains("whatsapp") || lower.contains("হোয়াটসঅ্যাপ") || lower.contains("msg") -> {
                openAppByPackage("com.whatsapp", "https://api.whatsapp.com", "হোয়াটসঅ্যাপ মেসেজ কন্ট্রোল খোলা হচ্ছে...")
                onResponse("হোয়াটসঅ্যাপ মেসেজ এক্সেস প্রস্তুত।")
            }
            lower.contains("hello") || lower.contains("হাই") || lower.contains("সালাম") -> {
                onResponse("ওয়ালাইকুম আসসালাম! আমি GW Salam Islam AI। বলুন আপনার ফোনে কি করতে হবে?")
            }
            else -> {
                onResponse("অফলাইন মোডে কমান্ড বুঝিনি: \"$command\"। ফেসবুক, ইউটিউব বা হোয়াটসঅ্যাপ বলুন।")
            }
        }
    }

    private fun openAppByPackage(packageName: String, webFallbackUrl: String, toastMessage: String) {
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            context.startActivity(intent)
        } else {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webFallbackUrl))
            context.startActivity(webIntent)
        }
    }
}