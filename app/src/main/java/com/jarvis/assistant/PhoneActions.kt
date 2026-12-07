package com.jarvis.assistant

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object PhoneActions {

    private fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Contact ka number dhoondo: pehle exact naam, nahi mila to partial match
    fun findPhoneNumber(context: Context, name: String): String? {
        if (!hasContactsPermission(context)) return null

        val resolver = context.contentResolver
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val numberCol = ContactsContract.CommonDataKinds.Phone.NUMBER
        val nameCol = ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
        val columns = arrayOf(numberCol, nameCol)

        // 1) Exact naam (LIKE bina % ke case-insensitive exact match hai)
        val exactCursor = resolver.query(uri, columns, "$nameCol LIKE ?", arrayOf(name), null)
        exactCursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndexOrThrow(numberCol))
            }
        }

        // 2) Nahi mila to partial match, jiska naam sabse chhota ho
        var bestNumber: String? = null
        var bestNameLength = Int.MAX_VALUE
        val partialCursor = resolver.query(uri, columns, "$nameCol LIKE ?", arrayOf("%$name%"), null)
        partialCursor?.use {
            while (it.moveToNext()) {
                val displayName = it.getString(it.getColumnIndexOrThrow(nameCol)) ?: continue
                if (displayName.length < bestNameLength) {
                    bestNameLength = displayName.length
                    bestNumber = it.getString(it.getColumnIndexOrThrow(numberCol))
                }
            }
        }
        return bestNumber
    }

    fun sendSms(context: Context, name: String, message: String): String {
        if (!hasContactsPermission(context)) return "Contacts ki permission do, phir try karo."
        val number = findPhoneNumber(context, name)
            ?: return "Contact '$name' nahi mila."
        return try {
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                SmsManager.getDefault()
            }
            // Lamba message automatically multiple parts mein jaayega
            val parts = smsManager.divideMessage(message)
            smsManager.sendMultipartTextMessage(number, null, parts, null, null)
            "Message '$message' $name ko bhej diya."
        } catch (e: SecurityException) {
            "SMS ki permission nahi hai."
        } catch (e: Exception) {
            "Message bhejne mein error: ${e.message}"
        }
    }

    fun openWhatsAppChat(context: Context, name: String, message: String): String {
        if (!hasContactsPermission(context)) return "Contacts ki permission do, phir try karo."
        val number = findPhoneNumber(context, name)
            ?: return "Contact '$name' nahi mila."
        return try {
            // Sirf digits rakho, WhatsApp link mein + ya space nahi chahiye
            var digits = number.replace(Regex("[^0-9]"), "")
            // 10 digit ka number hai to India ka code 91 laga do
            if (digits.length == 10) digits = "91$digits"
            val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            "$name ke liye WhatsApp khol raha hoon. Message pehle se likha hai, bas Send dabao."
        } catch (e: Exception) {
            "WhatsApp kholne mein error: ${e.message}"
        }
    }

    fun makeCall(context: Context, name: String): String {
        if (!hasContactsPermission(context)) return "Contacts ki permission do, phir try karo."
        val number = findPhoneNumber(context, name)
            ?: return "Contact '$name' nahi mila."
        return try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
            "$name ko call kar raha hoon."
        } catch (e: SecurityException) {
            "Call karne ki permission nahi hai."
        } catch (e: Exception) {
            "Call lagane mein error: ${e.message}"
        }
    }

    fun openApp(context: Context, appName: String): String {
        val pm = context.packageManager
        val wanted = appName.lowercase()
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        // Pehle exact naam wale app ko check karo (jaise WhatsApp), phir "contains" wale ko
        val sortedApps = apps.sortedBy { pm.getApplicationLabel(it).toString().lowercase() != wanted }
        for (app in sortedApps) {
            val label = pm.getApplicationLabel(app).toString()
            if (label.lowercase().contains(wanted)) {
                val launchIntent = pm.getLaunchIntentForPackage(app.packageName)
                if (launchIntent != null) {
                    launchIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(launchIntent)
                    return "$label khol raha hoon."
                }
            }
        }
        return "'$appName' naam ka app nahi mila."
    }
}
