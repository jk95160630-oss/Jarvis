package com.jarvis.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var conversationText: TextView

    private val requiredPermissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.SEND_SMS,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_CONTACTS
    )

    private val speechLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.get(0) ?: ""
            if (spokenText.isNotBlank()) {
                handleCommand(spokenText)
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        conversationText = findViewById(R.id.conversationText)
        tts = TextToSpeech(this, this)

        requestNeededPermissions()

        findViewById<Button>(R.id.micButton).setOnClickListener {
            startListening()
        }

        findViewById<Button>(R.id.settingsButton).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun requestNeededPermissions() {
        val notGranted = requiredPermissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            permissionLauncher.launch(notGranted.toTypedArray())
        }
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo Jarvis sun raha hai...")
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            appendText("Speech recognition available nahi hai is device par.")
        }
    }

    private fun handleCommand(spokenText: String) {
        appendText("Aap: $spokenText")

        when (val result = CommandProcessor.process(this, spokenText)) {
            is CommandProcessor.Result.Direct -> {
                appendText("Jarvis: ${result.reply}")
                speak(result.reply)
            }
            is CommandProcessor.Result.AskAi -> {
                appendText("Jarvis: Sochne de...")
                AiClient.ask(this, result.prompt, object : AiClient.Callback {
                    override fun onResult(reply: String) {
                        runOnUiThread {
                            appendText("Jarvis: $reply")
                            speak(reply)
                        }
                    }

                    override fun onError(message: String) {
                        runOnUiThread {
                            appendText("Jarvis: $message")
                            speak(message)
                        }
                    }
                })
            }
        }
    }

    private fun appendText(line: String) {
        conversationText.append("\n\n$line")
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.getDefault()
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
