package com.utsab.kolija

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var toggle: Button

    private val prefs by lazy {
        getSharedPreferences("kolija_state", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 30, 28, 30)
        }

        val title = TextView(this).apply {
            text = "❤️ KOLIJA AI PRO"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(5, 35, 5, 35)
        }

        toggle = Button(this).apply {
            textSize = 22f
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                if (prefs.getBoolean("enabled", false)) {
                    stopAssistant()
                } else {
                    startAssistant()
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(toggle)

        setContentView(layout)
        refresh()
    }

    private fun startAssistant() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 41
            )
            return
        }

        val intent = Intent(this, WakeWordService::class.java)
        ContextCompat.startForegroundService(this, intent)
        refresh()
    }

    private fun stopAssistant() {
        stopService(Intent(this, WakeWordService::class.java))
        prefs.edit().putBoolean("enabled", false).apply()
        refresh()
    }

    private fun refresh() {
        val enabled = prefs.getBoolean("enabled", false)
        toggle.text = if (enabled) "🔴 OFF" else "🟢 ON"
        status.text = if (enabled)
            "কলিজা চালু আছে। বলুন: হাই কলিজা"
        else
            "বস, আমি প্রস্তুত। চালু করতে ON চাপুন।"
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 41 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startAssistant()
        }
    }
}
