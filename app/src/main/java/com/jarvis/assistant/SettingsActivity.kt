package com.jarvis.assistant

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("jarvis_prefs", Context.MODE_PRIVATE)

        val geminiKeyInput = findViewById<EditText>(R.id.geminiKeyInput)
        val openAiKeyInput = findViewById<EditText>(R.id.openAiKeyInput)
        val radioGroup = findViewById<RadioGroup>(R.id.apiRadioGroup)

        geminiKeyInput.setText(prefs.getString("gemini_key", ""))
        openAiKeyInput.setText(prefs.getString("openai_key", ""))

        val useGemini = prefs.getBoolean("use_gemini", true)
        radioGroup.check(if (useGemini) R.id.radioGemini else R.id.radioOpenAi)

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            val isGeminiSelected = radioGroup.checkedRadioButtonId == R.id.radioGemini
            prefs.edit()
                .putString("gemini_key", geminiKeyInput.text.toString().trim())
                .putString("openai_key", openAiKeyInput.text.toString().trim())
                .putBoolean("use_gemini", isGeminiSelected)
                .apply()

            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
