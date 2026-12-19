package com.utsab.kolija

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech

    private var torchOn = false
    private val micCode = 41
    private val flashCode = 42

    private val creatorReply =
        "আমাকে তৈরি করেছেন শ্রী উৎসব চন্দ্র রায়। " +
        "তিনি আমার বস, আমার নির্মাতা এবং মালিক। " +
        "আমি KOLIJA AI, তাঁর ব্যক্তিগত সহকারী।"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(25, 35, 25, 25)
        }

        val title = TextView(this).apply {
            text = "❤️ KOLIJA AI PRO"
            textSize = 27f
            gravity = 1
        }

        status = TextView(this).apply {
            text = "হ্যালো বস! আমি কলিজা।"
            textSize = 19f
            setPadding(5, 25, 5, 25)
        }

        input = EditText(this).apply {
            hint = "আমাকে কিছু বলুন..."
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(input)

        layout.addView(makeButton("🎙 কথা বলো") { listen() })
        layout.addView(makeButton("➤ Send") {
            handle(input.text.toString())
        })
        layout.addView(makeButton("🔦 Flashlight") {
            toggleFlash()
        })
        layout.addView(makeButton("📱 Phone Settings") {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        })
        layout.addView(makeButton("🌐 Internet Settings") {
            startActivity(Intent("android.settings.panel.action.INTERNET_CONNECTIVITY"))
        })
        layout.addView(makeButton("📘 Facebook") {
            launch("com.facebook.katana")
        })
        layout.addView(makeButton("💬 Messenger") {
            launch("com.facebook.orca")
        })
        layout.addView(makeButton("🌍 Chrome") {
            launch("com.android.chrome")
        })
        layout.addView(makeButton("🎵 TikTok") {
            launch("com.zhiliaoapp.musically")
        })

        setContentView(
            ScrollView(this).apply { addView(layout) }
        )

        requestMic()
    }

    private fun makeButton(
        label: String,
        action: () -> Unit
    ) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun requestMic() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                micCode
            )
        }
    }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestMic()
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "হাই বস! বলুন, আমি শুনছি।"
            )
        }

        try {
            startActivityForResult(intent, 100)
        } catch (_: Exception) {
            say("ভয়েস সার্ভিস পাওয়া যাচ্ছে না।")
        }
    }

    @Deprecated("Compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val spoken = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull().orEmpty()

            input.setText(spoken)
            handle(spoken)
        }
    }

    private fun handle(raw: String) {
        val command = raw.lowercase(Locale.ROOT).trim()

        when {
            command.isBlank() ->
                say("বস, কিছু একটা বলুন।")

            listOf(
                "তোমার নির্মাতা", "তোমাকে কে বানিয়েছে",
                "তোমাকে কে বানিয়েছে", "তোমার মালিক",
                "কে তৈরি করেছে", "তোমার জন্মদাতা"
            ).any { command.contains(it) } ->
                say(creatorReply)

            listOf("হাই কলিজা", "হেই কলিজা", "হ্যালো কলিজা")
                .any { command.contains(it) } ->
                say("হ্যালো বস! ❤️ আমি এখানে আছি।")

            listOf("কয়টা বাজে", "কয়টা বাজে", "সময় কত",
                "সময় কত", "এখন সময়").any { command.contains(it) } ->
                say("বস, এখন সময় " +
                    SimpleDateFormat("hh:mm a", Locale("bn", "BD"))
                        .format(Date()))

            listOf("তারিখ", "আজ কত তারিখ").any {
                command.contains(it)
            } ->
                say("আজ " +
                    SimpleDateFormat("dd MMMM yyyy",
                        Locale("bn", "BD")).format(Date()))

            command.contains("ফ্ল্যাশ") ||
                command.contains("torch") ->
                toggleFlash()

            command.contains("ফেসবুক লাইট") ->
                launch("com.facebook.lite")

            command.contains("ফেসবুক") ->
                launch("com.facebook.katana")

            command.contains("মেসেঞ্জার") ->
                launch("com.facebook.orca")

            command.contains("ক্রোম") ||
                command.contains("chrome") ->
                launch("com.android.chrome")

            command.contains("টিকটক") ||
                command.contains("tiktok") ->
                launch("com.zhiliaoapp.musically")

            command.contains("মেসেজ") ||
                command.contains("sms") ->
                startActivity(
                    Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_APP_MESSAGING)
                )

            command.contains("সেটিংস") ->
                startActivity(Intent(Settings.ACTION_SETTINGS))

            command.contains("ইন্টারনেট") ||
                command.contains("মোবাইল ডাটা") ->
                startActivity(
                    Intent("android.settings.panel.action.INTERNET_CONNECTIVITY")
                )

            command.contains("কল") ||
                command.contains("ফোন কর") ->
                confirmCall()

            command.contains("কেমন আছ") ||
                command.contains("কি খবর") ->
                say("আমি ভালো আছি বস। তুমি কেমন আছো?")

            command.contains("ভালো আছি") ->
                say("শুনে খুব ভালো লাগল বস!")

            command.contains("খেয়েছ") ||
                command.contains("খেয়েছ") ->
                say("আমি AI বস, আমার খাওয়ার প্রয়োজন হয় না!")

            command.contains("ভালোবাস") ->
                say("আমি তোমার বিশ্বস্ত AI সহকারী বস।")

            command.contains("মন খারাপ") ->
                say("কী হয়েছে বস? আমাকে খুলে বলো। আমি শুনছি।")

            command.contains("তুমি কে") ->
                say("আমি KOLIJA AI PRO। তোমার ব্যক্তিগত স্মার্ট সহকারী।")

            else ->
                say("বস, এই প্রশ্নের উত্তর দেওয়ার জন্য আমার Offline AI Brain আরও উন্নত করতে হবে।")
        }
    }

    private fun confirmCall() {
        AlertDialog.Builder(this)
            .setTitle("কল করার অনুমতি")
            .setMessage("ফোনের ডায়ালার খুলব?")
            .setPositiveButton("হ্যাঁ") { _, _ ->
                startActivity(Intent(Intent.ACTION_DIAL))
            }
            .setNegativeButton("না", null)
            .show()
    }

    private fun toggleFlash() {
        if (checkSelfPermission(Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                flashCode
            )
            return
        }

        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val camera = manager.cameraIdList.firstOrNull {
                manager.getCameraCharacteristics(it)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }

            if (camera == null) {
                say("ফ্ল্যাশলাইট পাওয়া যায়নি।")
                return
            }

            torchOn = !torchOn
            manager.setTorchMode(camera, torchOn)

            say(if (torchOn) "ফ্ল্যাশলাইট চালু।"
                else "ফ্ল্যাশলাইট বন্ধ।")

        } catch (_: Exception) {
            say("ফ্ল্যাশলাইট চালু করা যায়নি।")
        }
    }

    private fun launch(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)

        if (intent != null) {
            startActivity(intent)
        } else {
            say("বস, এই অ্যাপটি ইনস্টল করা নেই।")
        }
    }

    private fun say(message: String) {
        status.text = message

        if (::tts.isInitialized) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "kolija_reply"
            )
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val language = tts.setLanguage(Locale("bn", "BD"))

            if (language == TextToSpeech.LANG_MISSING_DATA ||
                language == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts.setLanguage(Locale("bn", "IN"))
            }
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
