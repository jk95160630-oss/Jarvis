package com.jarvis.assistant

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object AiClient {

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    interface Callback {
        fun onResult(reply: String)
        fun onError(message: String)
    }

    fun ask(context: android.content.Context, prompt: String, callback: Callback) {
        val prefs = context.getSharedPreferences("jarvis_prefs", android.content.Context.MODE_PRIVATE)
        val useGemini = prefs.getBoolean("use_gemini", true)
        if (useGemini) {
            askGemini(prefs.getString("gemini_key", "") ?: "", prompt, callback)
        } else {
            askOpenAi(prefs.getString("openai_key", "") ?: "", prompt, callback)
        }
    }

    private fun askGemini(apiKey: String, prompt: String, callback: Callback) {
        if (apiKey.isBlank()) {
            callback.onError("Gemini API key set nahi hai. Settings mein jaake daalo.")
            return
        }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/ggemini-flash-lates:generateContent?key=$apiKey"

        val body = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().apply {
                        put("text", prompt)
                    }))
                }
            ))
        }

        val request = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON))
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback.onError("Network error: ${e.message}")
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                try {
                    val responseBody = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        callback.onError("API error: $responseBody")
                        return
                    }
                    val json = JSONObject(responseBody)
                    val text = json.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                    callback.onResult(text)
                } catch (e: Exception) {
                    callback.onError("Parse error: ${e.message}")
                }
            }
        })
    }

    private fun askOpenAi(apiKey: String, prompt: String, callback: Callback) {
        if (apiKey.isBlank()) {
            callback.onError("OpenAI API key set nahi hai. Settings mein jaake daalo.")
            return
        }
        val url = "https://api.openai.com/v1/chat/completions"

        val body = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put("messages", JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }
            ))
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body.toString().toRequestBody(JSON))
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback.onError("Network error: ${e.message}")
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                try {
                    val responseBody = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        callback.onError("API error: $responseBody")
                        return
                    }
                    val json = JSONObject(responseBody)
                    val text = json.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                    callback.onResult(text)
                } catch (e: Exception) {
                    callback.onError("Parse error: ${e.message}")
                }
            }
        })
    }
}
