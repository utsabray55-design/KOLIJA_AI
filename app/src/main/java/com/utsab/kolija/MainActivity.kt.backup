package com.utsab.kolija

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech
    private var torchOn = false
    private val micRequest = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply { text = "হ্যালো! আমি কলিজা। নিচের বোতামে চাপ দিয়ে কথা বলো।"; textSize = 18f }
        layout.addView(status)
        layout.addView(makeButton("কথা বলো", ::listen))
        layout.addView(makeButton("মেসেজ", { launchPackage("com.google.android.apps.messaging") }))
        layout.addView(makeButton("Facebook", { launchPackage("com.facebook.katana") }))
        layout.addView(makeButton("Facebook Lite", { launchPackage("com.facebook.lite") }))
        layout.addView(makeButton("Messenger", { launchPackage("com.facebook.orca") }))
        layout.addView(makeButton("Chrome", { launchPackage("com.android.chrome") }))
        layout.addView(makeButton("TikTok", { launchPackage("com.zhiliaoapp.musically") }))
        layout.addView(makeButton("ফ্ল্যাশলাইট চালু/বন্ধ", ::toggleTorch))
        layout.addView(makeButton("মোবাইল ডেটা সেটিংস", {
            try { startActivity(Intent("android.settings.panel.action.INTERNET_CONNECTIVITY")) }
            catch (_: Exception) { startActivity(Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS)) }
        }))
        layout.addView(makeButton("নম্বর ডায়াল করো", { dialNumber("01700000000") }))
        setContentView(layout)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), micRequest)
        }
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun listen() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), micRequest)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বলুন, কী করতে হবে?")
        }
        try { startActivityForResult(intent, 42) }
        catch (_: Exception) { say("ভয়েস সার্ভিস পাওয়া যাচ্ছে না।") }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 42 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "তুমি বলেছ: $spoken"
            handleCommand(spoken.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        when {
            "মেসেজ" in command || "sms" in command -> launchPackage("com.google.android.apps.messaging")
            "ফেসবুক লাইট" in command -> launchPackage("com.facebook.lite")
            "ফেসবুক" in command -> launchPackage("com.facebook.katana")
            "মেসেঞ্জার" in command -> launchPackage("com.facebook.orca")
            "ক্রোম" in command || "chrome" in command -> launchPackage("com.android.chrome")
            "টিকটক" in command || "tiktok" in command -> launchPackage("com.zhiliaoapp.musically")
            "ফ্ল্যাশ" in command || "torch" in command -> toggleTorch()
            "ডেটা" in command || "ইন্টারনেট" in command -> {
                try { startActivity(Intent("android.settings.panel.action.INTERNET_CONNECTIVITY")) }
                catch (_: Exception) { say("ইন্টারনেট সেটিংস খুলছি।") }
            }
            "কল" in command || "ফোন" in command -> dialNumber("")
            else -> say("এই কমান্ডটি এখনো শেখানো হয়নি।")
        }
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch) else say("অ্যাপটি ফোনে ইনস্টল করা নেই।")
    }

    private fun dialNumber(number: String) {
        val uri = if (number.isBlank()) "tel:" else "tel:$number"
        startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse(uri)))
    }

    private fun toggleTorch() {
        try {
            val camera = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = camera.cameraIdList.firstOrNull { camera.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            if (id == null) { say("এই ফোনে ফ্ল্যাশ পাওয়া যায়নি।"); return }
            torchOn = !torchOn
            camera.setTorchMode(id, torchOn)
            say(if (torchOn) "ফ্ল্যাশলাইট চালু করেছি।" else "ফ্ল্যাশলাইট বন্ধ করেছি।")
        } catch (_: Exception) { say("ফ্ল্যাশলাইট চালু করা যায়নি।") }
    }

    private fun say(message: String) {
        status.text = message
        if (::tts.isInitialized) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "kolija")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale("bn", "BD")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
