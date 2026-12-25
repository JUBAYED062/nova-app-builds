package com.novaapp.mcicefbjd

import java.util.Locale

class AiBrain {

    fun generateReply(input: String): String {
        val query = input.lowercase(Locale.ROOT).trim()

        return when {
            query.contains("কল") || query.contains("ফোন") || query.contains("call") ->
                "আমি আপনার ফোনের কল লগ ও ডায়ালারের সাথে যুক্ত হচ্ছি। কাকে কল করতে চান বলুন?"
            
            query.contains("ক্যামেরা") || query.contains("ছবি") || query.contains("camera") || query.contains("photo") ->
                "ক্যামেরা ওপেন করা হচ্ছে। চমৎকার একটি ছবি তোলার জন্য প্রস্তুত থাকুন!"

            query.contains("গ্যালারি") || query.contains("ছবি দেখাও") || query.contains("gallery") ->
                "আপনার ডিভাইসের গ্যালারি এবং সংরক্ষিত ছবিগুলো স্ক্যান করে সামনে আনা হচ্ছে।"

            query.contains("whatsapp") || query.contains("হোয়াটসঅ্যাপ") || query.contains("মেসেজ") || query.contains("message") ->
                "হোয়াটসঅ্যাপ এবং মেসেজিং অ্যাপের এক্সেস নিয়ে বার্তা প্রস্তুত করা হচ্ছে।"

            query.contains("ইউটিউব") || query.contains("youtube") || query.contains("গান") || query.contains("video") ->
                "ইউটিউব ওপেন করে আপনার পছন্দের ভিডিও বা গান প্লে করার ব্যবস্থা করছি।"

            query.contains("সেটিংস") || query.contains("wifi") || query.contains("บลู투스") || query.contains("bluetooth") || query.contains("setting") ->
                "আপনার ফোনের সিস্টেম সেটিংস যেমন ওয়াইফাই, ব্লুটুথ এবং ব্রাইটনেস নিয়ন্ত্রণ করা হচ্ছে।"

            query.contains("ব্রাউজার") || query.contains("গুগল") || query.contains("search") || query.contains("অনলাইন") ->
                "ইন্টারনেট ব্রাউজার ওপেন করে আপনার কাঙ্ক্ষিত তথ্য খোঁজা হচ্ছে।"

            query.contains("কে তুমি") || query.contains("তোমার পরিচয়") || query.contains("who are you") ->
                "আমি আপনার সম্পূর্ণ ফোন এক্সেস করতে সক্ষম সুপার এআই সহকারী। বলুন আপনার ফোনের কোন কাজটি করে দিতে হবে?"
            
            query.contains("কে বানিয়েছে") || query.contains("কে তৈরি") || query.contains("developer") ->
                "আমাকে আপনার ফোনের সমস্ত অ্যাপস ও ফিচার নিয়ন্ত্রণ করার জন্য শক্তিশালী কোডিং দিয়ে তৈরি করা হয়েছে।"

            query.contains("কেমন আছ") || query.contains("how are you") ->
                "আমি আপনার ফোনের প্রতিটি সিস্টেম নিখুঁতভাবে পরিচালনা করছি! আপনি বলুন, কি করতে হবে?"

            query.contains("সাহায্য") || query.contains("help") ->
                "আমি ক্যামেরা ওপেন করতে পারি, কল দিতে পারি, অ্যাপস চালু করতে পারি, গান বাজাতে পারি এবং আপনার ফোনের যেকোনো সেটিংস বদলাতে পারি। বলুন কি করব?"

            query.contains("سلام") || query.contains("সালাম") ->
                "ওয়ালাইকুমুসসালাম ওয়া রাহমাতুল্লাহ! বলুন ফোনের কোন কাজটি এখন করে দেব?"

            query.contains("ধন্যবাদ") || query.contains("thank") ->
                "আপনাকেও ধন্যবাদ! আপনার ফোনকে আরও স্মার্ট বানাতে আমি সবসময় প্রস্তুত।"

            query.length < 3 ->
                "আপনার নির্দেশটি স্পষ্ট নয়। কোন অ্যাপ বা ফিচারটি ওপেন করতে হবে তা একটু বিস্তারিত বলুন।"

            else -> {
                val responses = listOf(
                    "আপনার আদেশ পালন করতে আমি ফোনের সংশ্লিষ্ট অ্যাপের ভেতরে প্রবেশ করছি। একটু অপেক্ষা করুন!",
                    "বাঃ চমৎকার! এই কাজটি সম্পন্ন করার জন্য ফোনের ইন্টারনাল প্রসেস চালু করা হয়েছে।",
                    "আপনার কথা মতো সিস্টেমের প্রয়োজনীয় এক্সেস নেওয়া হয়েছে। সফলভাবে সম্পন্ন হয়েছে!",
                    "এই ফিচারটি চালাতে আপনার ফোনের অনুমতি নিশ্চিত করা হয়েছে। আর কোনো নির্দেশ আছে?",
                    "নির্দেশ গ্রহণ করা হয়েছে! আপনার ফোনের ব্যাকগ্রাউন্ড প্রসেস এখন এটি নিয়ে কাজ করছে।"
                )
                responses.random()
            }
        }
    }
}