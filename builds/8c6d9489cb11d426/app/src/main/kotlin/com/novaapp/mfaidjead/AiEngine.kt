package com.novaapp.mfaidjead

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AiEngine {

    fun generateReply(input: String): String {
        val query = input.trim().lowercase(Locale.ROOT)

        return when {
            query.contains("কেমন") || query.contains("ভালো") ->
                "আমি আপনার তৈরি এআই সহকারী! আমি সবসময় ভালো এবং আপনাকে সাহায্য করতে প্রস্তুত। আপনি কেমন আছেন?"

            query.contains("নাম") || query.contains("কে তুমি") ->
                "আমি নোভা এআই (Nova AI)। আপনার ব্যক্তিগত স্মার্ট সহকারী, সম্পূর্ণ অফলাইনে কাজ করতে পারি!"

            query.contains("বানাতে") || query.contains("তৈরি") || query.contains("এপ") ->
                "নিজের এআই অ্যাপ বানাতে নিচের বিষয়গুলো জানা জরুরি:\n১. অ্যান্ড্রয়েড অ্যাপ ডিজাইন (XML ও Kotlin)\n২. ইন্টেলিজেন্ট রুলস ইঞ্জিন ও প্যাটার্ন ম্যাচিং\n৩. ভবিষ্যতে ওপেনএআই বা স্থানীয় এলএলএম মডেল যুক্ত করার এপিআই!"

            query.contains("সময়") || query.contains("কয়টা") || query.contains("তারিখ") -> {
                val sdf = SimpleDateFormat("hh:mm a, dd MMMM yyyy", Locale("bn", "BD"))
                "বর্তমান সময় ও তারিখ হলো: " + sdf.format(Date())
            }

            query.contains("ধন্যবাদ") || query.contains("থ্যাংকস") ->
                "আপনাকেও অনেক অনেক ধন্যবাদ! আপনার জন্য যেকোনো সময় সাহায্য করতে প্রস্তুত।"

            query.contains("কি করতে পারো") || query.contains("সাহায্য") ->
                "আমি বিভিন্ন বিষয়ে পরামর্শ দিতে পারি, প্রযুক্তি ও এআই নিয়ে দিকনির্দেশনা দিতে পারি এবং আপনার সাথে প্রাণবন্ত কথোপকথন চালিয়ে যেতে পারি!"

            query.contains("সালাম") || query.contains("হাই") || query.contains("হ্যালো") ->
                "আসসালামু আলাইকুম! নোভা এআই-এ আপনাকে স্বাগতম। আজ আপনাকে কীভাবে সহায়তা করতে পারি?"

            query.length < 4 ->
                "একটু বিস্তারিত বলুন, আমি আপনার প্রশ্নের উত্তর দিতে আনন্দিত হব!"

            else -> {
                val suggestions = listOf(
                    "চমৎকার প্রশ্ন! এ বিষয়ে গভীরভাবে চিন্তা করলে দেখা যায় যে ধারাবাহিক অনুশীলনই যেকোনো এআই তৈরিতে সবচেয়ে বড় ভূমিকা রাখে।",
                    "আমি আপনার কথাটি বুঝতে পেরেছি। আপনার অ্যাপ ভাবনাটি আসলেই যুগান্তকারী!",
                    "একটি পূর্ণাঙ্গ এআই তৈরি করতে লজিক, ডেটাসেট এবং সুন্দর ইউজার ইন্টারফেস প্রয়োজন।"
                )
                suggestions.random()
            }
        }
    }
}