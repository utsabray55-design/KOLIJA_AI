package com.utsab.kolija

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import com.k2fsa.sherpa.onnx.*
import java.util.Locale

class WakeWordService : Service(), TextToSpeech.OnInitListener {

    companion object {
        const val CHANNEL_ID = "kolija_wake_word"
        const val NOTIFICATION_ID = 101
        const val SAMPLE_RATE = 16000
        const val MODEL_DIR =
            "sherpa-onnx-streaming-zipformer-bn-vosk-2026-02-09"
    }

    @Volatile
    private var running = false

    private var audioRecord: AudioRecord? = null
    private var recognizer: OnlineRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    private val prefs by lazy {
        getSharedPreferences("kolija_state", MODE_PRIVATE)
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        tts = TextToSpeech(this, this)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("KOLIJA AI PRO")
            .setContentText("মাইক্রোফোন চালু — হাই কলিজা বলুন")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        if (!running) {
            running = true
            prefs.edit().putBoolean("enabled", true).apply()

            speak("জি বস, আমি কলিজা। চালু হয়ে গেছি।")

            Thread {
                runRecognition()
            }.start()
        }

        return START_STICKY
    }

    private fun runRecognition() {
        var stream: OnlineStream? = null

        try {
            val dir = MODEL_DIR + "/"

            val modelConfig = OnlineModelConfig(
                transducer = OnlineTransducerModelConfig(
                    encoder = dir + "encoder.onnx",
                    decoder = dir + "decoder.onnx",
                    joiner = dir + "joiner.onnx"
                ),
                tokens = dir + "tokens.txt",
                numThreads = 1,
                modelType = "zipformer2",
                modelingUnit = "cjkchar"
            )

            val config = OnlineRecognizerConfig(
                featConfig = FeatureConfig(
                    sampleRate = SAMPLE_RATE,
                    featureDim = 80
                ),
                modelConfig = modelConfig,
                enableEndpoint = true
            )

            recognizer = OnlineRecognizer(
                assetManager = assets,
                config = config
            )

            val minBuffer = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            if (minBuffer <= 0) {
                throw IllegalStateException("Invalid microphone buffer")
            }

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer * 2
            )

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                throw IllegalStateException("Microphone initialization failed")
            }

            audioRecord = recorder
            recorder.startRecording()

            stream = recognizer!!.createStream()

            val buffer = ShortArray(1600)

            while (running) {
                val count = recorder.read(buffer, 0, buffer.size)

                if (count > 0) {
                    val samples = FloatArray(count) {
                        buffer[it] / 32768.0f
                    }

                    stream.acceptWaveform(
                        samples,
                        sampleRate = SAMPLE_RATE
                    )

                    while (recognizer!!.isReady(stream)) {
                        recognizer!!.decode(stream)
                    }

                    if (recognizer!!.isEndpoint(stream)) {
                        val text = recognizer!!.getResult(stream).text

                        if (text.isNotBlank()) {
                            checkWakeWord(text)
                        }

                        recognizer!!.reset(stream)
                    }
                }
            }

        } catch (e: Exception) {
            android.util.Log.e(
                "KOLIJA",
                "Voice service error",
                e
            )
            updateNotification("ভয়েস সার্ভিসে সমস্যা হয়েছে")
        } finally {
            try {
                stream?.release()
            } catch (_: Exception) {}

            try {
                audioRecord?.stop()
            } catch (_: Exception) {}

            try {
                audioRecord?.release()
            } catch (_: Exception) {}

            audioRecord = null

            try {
                recognizer?.release()
            } catch (_: Exception) {}

            recognizer = null
            running = false
            prefs.edit().putBoolean("enabled", false).apply()
        }
    }

    private fun checkWakeWord(text: String) {
        val normalized = text
            .lowercase(Locale.ROOT)
            .replace(" ", "")
            .replace("।", "")
            .replace(",", "")

        if (
            normalized.contains("হাইকলিজা") ||
            normalized.contains("হেইকলিজা") ||
            normalized.contains("হ্যালোকলিজা")
        ) {
            speak("জি বস, বলুন।")
        }
    }

    private fun speak(message: String) {
        if (ttsReady) {
            tts?.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "kolija_voice"
            )
        } else {
            pendingSpeech = message
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("bn", "BD"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("bn", "IN"))
            }

            ttsReady = true
            pendingSpeech?.let {
                speak(it)
                pendingSpeech = null
            }
        }
    }

    private fun updateNotification(message: String) {
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("KOLIJA AI PRO")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "KOLIJA AI Microphone",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        running = false

        try {
            audioRecord?.stop()
        } catch (_: Exception) {}

        prefs.edit().putBoolean("enabled", false).apply()

        tts?.stop()
        tts?.shutdown()

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
