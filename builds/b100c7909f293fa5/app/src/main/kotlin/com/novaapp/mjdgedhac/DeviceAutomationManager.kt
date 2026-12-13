package com.novaapp.mjdgedhac

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast

class DeviceAutomationManager(private val context: Context) {

    fun executeCommand(command: String): String {
        val lower = command.lowercase().trim()

        return when {
            lower.contains("settings") || lower.contains("সেটিংস") -> {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
                "আমি ফোনের সেটিংস ওপেন করে দিয়েছি।"
            }

            lower.contains("camera") || lower.contains("ক্যামেরা") || lower.contains("ছবি") -> {
                context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
                "ক্যামেরা চালু করা হয়েছে।"
            }

            lower.contains("wifi") || lower.contains("ওয়াইফাই") -> {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
                "ওয়াইফাই সেটিংস খোলা হয়েছে।"
            }

            lower.contains("alarm") || lower.contains("অ্যালার্ম") -> {
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_MESSAGE, "Gemini AI Alarm")
                    putExtra(AlarmClock.EXTRA_HOUR, 7)
                    putExtra(AlarmClock.EXTRA_MINUTES, 0)
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                try {
                    context.startActivity(intent)
                    "অ্যালার্ম সেট করার স্ক্রিন খুলেছি।"
                } catch (e: Exception) {
                    "অ্যালার্ম অপশন খুঁজে পাওয়া যায়নি।"
                }
            }

            lower.contains("youtube") || lower.contains("ইউটিউব") -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                "ইউটিউব ব্রাউজারে চালু হয়েছে।"
            }

            lower.contains("call") || lower.contains("ডায়াল") || lower.contains("কল") -> {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                "ডায়াল প্যাড চালু করা হয়েছে।"
            }

            lower.contains("battery") || lower.contains("ব্যাটারি") -> {
                context.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
                "ব্যাটারি ব্যবহারের তথ্য প্রদর্শন করা হচ্ছে।"
            }

            else -> ""
        }
    }
}