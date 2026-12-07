package com.jarvis.assistant

import android.content.Context

object CommandProcessor {

    sealed class Result {
        data class Direct(val reply: String) : Result()
        data class AskAi(val prompt: String) : Result()
    }

    fun process(context: Context, text: String): Result {
        val t = text.lowercase().trim()

        // "message <name> saying <text>" or "send message to <name> saying <text>"
        val sayingRegex = Regex("(?:send )?message (?:to )?(.+?) saying (.+)")
        val sayingMatch = sayingRegex.find(t)
        if (sayingMatch != null) {
            val name = sayingMatch.groupValues[1].trim()
            val message = sayingMatch.groupValues[2].trim()
            return Result.Direct(PhoneActions.sendSms(context, name, message))
        }

        // "call <name>"
        val callRegex = Regex("call (.+)")
        val callMatch = callRegex.find(t)
        if (callMatch != null) {
            val name = callMatch.groupValues[1].trim()
            return Result.Direct(PhoneActions.makeCall(context, name))
        }

        // "open <app>"
        val openRegex = Regex("open (.+)")
        val openMatch = openRegex.find(t)
        if (openMatch != null) {
            val appName = openMatch.groupValues[1].trim()
            return Result.Direct(PhoneActions.openApp(context, appName))
        }

        // Anything else -> send to AI
        return Result.AskAi(text)
    }
}
