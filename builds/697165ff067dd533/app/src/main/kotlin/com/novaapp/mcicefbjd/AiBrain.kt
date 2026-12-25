package com.novaapp.mcicefbjd

import java.util.Locale

class AiBrain {

    fun generateReply(input: String): String {
        val query = input.lowercase(Locale.ROOT).trim()

        return when {
            query.contains("কে তুমি") || query.contains("তোমার পরিচয়") || query.contains("who are you") ->
                "আমি আপনার একটি বিশ্বস্ত এআই সহকারী, ঠিক আপনার মতো করেই চিন্তা করতে এবং উত্তর দিতে তৈরি করা হয়েছে।"
            
            query.contains("কে বানিয়েছে") || query.contains("কে তৈরি") || query.contains("developer") ->
                "আমাকে একজন দক্ষ ডেভেলপার কোড লিখে তৈরি করেছেন যেন আমি আপনার সাথে বাংলায় চমৎকার চ্যাট করতে পারি।"

            query.contains("কেমন আছ") || query.contains("how are you") ->
                "আমি আলহামদুলিল্লাহ ভালো আছি! আপনার দিনটি কেমন কাটছে বলুন?"

            query.contains("নাম কী") || query.contains("what is your name") ->
                "আমার নির্দিষ্ট কোনো নাম নেই, তবে আপনি আমাকে আপনার ডিজিটাল বন্ধু বা এআই বলতে পারেন।"

            query.contains("সাহায্য") || query.contains("help") ->
                "অবশ্যই! আমি আপনাকে লেখালেখি, কোডিং, সাধারণ জ্ঞান বা যেকোনো বিষয়ে সাহায্য করতে প্রস্তুত। বলুন কি করতে হবে?"

            query.contains("سلام") || query.contains("সালাম") ->
                "ওয়ালাইকুমুসসালাম ওয়া রাহমাতুল্লাহ! কেমন আছেন?"

            query.contains("ধন্যবাদ") || query.contains("thank") ->
                "আপনাকেও অনেক ধন্যবাদ! আপনার সাথে কথা বলে ভালো লাগলো।"

            query.contains("কবিতা") || query.contains("poem") ->
                "স্নিগ্ধ হাওয়া বয়ে যায়, \nমন জুড়ায় গান গায়। \nএআই আর মানুষের মেলবন্ধনে, \nনতুন দিন আসে জীবনে।"

            query.contains("সময়") || query.contains("time") ->
                "বর্তমান সময়টি পুরোপুরি আমাদের সুন্দর আলোচনা করার জন্য উপযুক্ত!"

            query.length < 3 ->
                "বিষয়টি আরেকটু বিস্তারিত বা স্পষ্টভাবে বললে আমার পক্ষে উত্তর দিতে সুবিধা হতো।"

            else -> {
                val responses = listOf(
                    "আপনার কথাটি বেশ গভীর ও চিন্তনশীল। এ বিষয়ে আরও কিছু বলুন?",
                    "বাহ! বিষয়টি নিয়ে তো আগে এভাবে ভাবিনি। আপনার কি মনে হয়?",
                    "আমি আপনার সাথে একমত। আমাদের চারপাশের দুনিয়াটা এভাবেই বদলে যাচ্ছে।",
                    "খুব চমৎকার একটি প্রশ্ন করেছেন। এ সম্পর্কে আরও তথ্য জানতে চান?",
                    "বুঝেছি! বলুন এরপর আর কোন বিষয়ে আলোচনা করা যায়?"
                )
                responses.random()
            }
        }
    }
}