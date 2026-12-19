package com.utsab.kolija

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech
    private val micRequest = 41

    private val creatorReply =
        "আমাকে তৈরি করেছেন শ্রী উৎসব চন্দ্র রায়। " +
        "তিনি আমার বস। তিনি আমার জন্মদাতা। " +
        "তিনি আমার সম্পূর্ণ সিস্টেমের নির্মাতা ও মালিক। " +
        "আমি KOLIJA AI, তাঁর তৈরি সহকারী।"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        status = TextView(this).apply {
            text = "হ্যালো বস! ❤️ আমি কলিজা। কেমন আছো?"
            textSize = 20f
        }

        layout.addView(status)
        layout.addView(makeButton("কথা বলো", ::listen))
        layout.addView(makeButton("Facebook", { launchPackage("com.facebook.katana") }))
        layout.addView(makeButton("Messenger", { launchPackage("com.facebook.orca") }))
        layout.addView(makeButton("Chrome", { launchPackage("com.android.chrome") }))

        setContentView(layout)

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                micRequest
            )
        }
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            setOnClickListener { action() }
        }

    private fun listen() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                micRequest
            )
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বস, আমি শুনছি। বলো!")
        }

        try {
            startActivityForResult(intent, 42)
        } catch (_: Exception) {
            say("বস, ভয়েস সার্ভিস পাওয়া যাচ্ছে না।")
        }
    }

    @Deprecated("Retained for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 42 && resultCode == RESULT_OK) {
            val spoken = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull().orEmpty()

            status.text = "তুমি বলেছ: $spoken"
            handleCommand(spoken.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.isBlank() ->
                say("বস, তোমার কথাটা ঠিক বুঝতে পারিনি। আবার বলবে?")

            listOf("তোমাকে তৈরি", "তোমার নির্মাতা", "তোমার জন্মদাতা",
                "তোমার মালিক", "কে বানিয়েছে", "কে বানিয়েছে",
                "কে তৈরি করেছে").any { command.contains(it) } ->
                say(creatorReply)

            listOf("কয়টা বাজে", "কয়টা বাজে", "সময় কত",
                "সময় কত", "এখন সময়", "এখন সময়").any { command.contains(it) } -> {
                val time = SimpleDateFormat("hh:mm a", Locale("bn", "BD"))
                    .format(Date())
                say("বস, এখন সময় $time।")
            }

            listOf("আজ কত তারিখ", "আজকের তারিখ", "কত তারিখ").any {
                command.contains(it)
            } -> {
                val date = SimpleDateFormat(
                    "dd MMMM yyyy, EEEE", Locale("bn", "BD")
                ).format(Date())
                say("বস, আজ $date।")
            }

            listOf("কেমন আছো", "কেমন আছ", "কি খবর", "কী খবর").any {
                command.contains(it)
            } -> say("আমি ভালো আছি বস! তুমি কেমন আছো? আজ তোমার দিন কেমন যাচ্ছে?")

            listOf("ভালো আছি", "আমি ভালো").any { command.contains(it) } ->
                say("এটা শুনে আমার ভালো লাগল বস! নিজের যত্ন নিও।")

            listOf("খাওয়া হয়েছে", "খেয়েছো", "খাইছো", "খাবার খেয়েছ").any {
                command.contains(it)
            } -> say("আমার তো মানুষের মতো খাওয়া লাগে না বস! তুমি খেয়েছো তো?")

            listOf("তুমি কি করছো", "তুমি কী করছো", "কি করো").any {
                command.contains(it)
            } -> say("আমি তোমার সঙ্গেই আছি বস। তোমার কথা শুনছি।")

            listOf("রিলেশন করো", "গার্লফ্রেন্ড", "প্রেম করো").any {
                command.contains(it)
            } -> say("আমি একটি AI সহকারী বস। মানুষের মতো প্রেমের সম্পর্ক আমার নেই। তবে তোমার সঙ্গে আন্তরিকভাবে কথা বলতে পারি।")

            listOf("ভালোবাসো", "আমাকে ভালোবাস").any {
                command.contains(it)
            } -> say("তুমি আমার কাছে গুরুত্বপূর্ণ বস। আমি সবসময় তোমাকে সাহায্য করতে ও যত্নশীলভাবে কথা বলতে তৈরি।")

            listOf("মন খারাপ", "ভালো লাগছে না", "কষ্ট হচ্ছে").any {
                command.contains(it)
            } -> say("কী হয়েছে বস? মন খুলে আমাকে বলো। আমি মন দিয়ে শুনছি।")

            listOf("আজ কী করব", "কি নিয়ে কথা", "কী নিয়ে কথা",
                "কি নিয়ে কাজ", "কী নিয়ে কাজ").any { command.contains(it) } ->
                say("আজ আমরা নতুন কিছু শিখতে পারি, তোমার প্রজেক্টে কাজ করতে পারি, অথবা গল্প করতে পারি। তুমি কী চাও বস?")

            listOf("আবহাওয়া", "বৃষ্টি হবে", "গরম কেমন").any {
                command.contains(it)
            } -> say("বস, আবহাওয়ার সঠিক বর্তমান তথ্য জানতে ইন্টারনেটের আবহাওয়া সেবা যুক্ত করতে হবে। সেটি পরের ধাপে যোগ করব।")

            listOf("হাই", "হ্যালো", "হেই কলিজা", "হাই কলিজা").any {
                command.contains(it)
            } -> say("হ্যালো বস! ❤️ কেমন আছো?")

            listOf("ফেসবুক লাইট").any { command.contains(it) } ->
                launchPackage("com.facebook.lite")

            command.contains("ফেসবুক") ->
                launchPackage("com.facebook.katana")

            command.contains("মেসেঞ্জার") ->
                launchPackage("com.facebook.orca")

            command.contains("ক্রোম") || command.contains("chrome") ->
                launchPackage("com.android.chrome")

            command.contains("টিকটক") || command.contains("tiktok") ->
                launchPackage("com.zhiliaoapp.musically")

            command.contains("সেটিংস") ->
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))

            command.contains("মেসেজ") ->
                launchPackage("com.google.android.apps.messaging")

            command.contains("কল") || command.contains("ফোন করো") ->
                startActivity(Intent(Intent.ACTION_DIAL))

            else ->
                say("বস, তোমার কথাটা বুঝেছি, কিন্তু এই প্রশ্নের উত্তর দিতে আমার অনলাইন AI মস্তিষ্ক যুক্ত করতে হবে। সেটি পরের ধাপে তৈরি করব।")
        }
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch)
        } else {
            say("বস, অ্যাপটি তোমার ফোনে ইনস্টল করা নেই।")
        }
    }

    private fun say(message: String) {
        status.text = message
        if (::tts.isInitialized) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "kolija")
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("bn", "BD"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts.language = Locale("bn", "IN")
            }
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
