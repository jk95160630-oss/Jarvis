package com.jarvis.assistant

import android.content.Context

object CommandProcessor {

    sealed class Result {
        data class Direct(val reply: String) : Result()
        data class AskAi(val prompt: String) : Result()
    }

    private val IC = RegexOption.IGNORE_CASE

    // Naam ke saath aane wale faltu shabd hata deta hai, jaise "JK ko" -> "JK"
    private fun cleanName(raw: String): String {
        return raw
            .replace(Regex("\\b(ko|karo|kar do|kardo|please|mujhe)\\b", IC), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun process(context: Context, text: String): Result {
        val t = text.trim()

        // 1) WhatsApp: "whatsapp <naam> saying <msg>" ya "message <naam> on whatsapp saying <msg>"
        val whatsappMatch = Regex("whatsapp (?:message )?(?:to )?(.+?) saying (.+)", IC).find(t)
            ?: Regex("message (?:to )?(.+?) on whatsapp saying (.+)", IC).find(t)
        if (whatsappMatch != null) {
            val name = cleanName(whatsappMatch.groupValues[1])
            val message = whatsappMatch.groupValues[2].trim()
            return Result.Direct(PhoneActions.openWhatsAppChat(context, name, message))
        }

        // 2) SMS: "message <naam> saying <msg>"
        val smsMatch = Regex("(?:send )?message (?:to )?(.+?) saying (.+)", IC).find(t)
        if (smsMatch != null) {
            val name = cleanName(smsMatch.groupValues[1])
            val message = smsMatch.groupValues[2].trim()
            return Result.Direct(PhoneActions.sendSms(context, name, message))
        }

        // 3) Call: "call <naam>" ya "<naam> ko call karo"
        val callMatch = Regex("^call (.+)$", IC).find(t)
            ?: Regex("^(.+?) (?:ko )?call(?: karo| kar do| kardo)?$", IC).find(t)
        if (callMatch != null) {
            val name = cleanName(callMatch.groupValues[1])
            return Result.Direct(PhoneActions.makeCall(context, name))
        }

        // 4) App kholna: "open <app>"
        val openMatch = Regex("open (.+)", IC).find(t)
        if (openMatch != null) {
            val appName = openMatch.groupValues[1].trim()
            return Result.Direct(PhoneActions.openApp(context, appName))
        }

        // Baaki sab AI ko bhejo
        return Result.AskAi(text)
    }
}
