package com.example.seniorenbeheerder.sms

import com.example.seniorenbeheerder.R
import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast

class SmsSender(private val context: Context) {
    // getSystemService(SmsManager) exists only from Android 12; before that it returns null.
    private val smsManager: SmsManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(SmsManager::class.java)
        else @Suppress("DEPRECATION") SmsManager.getDefault()

    fun sendSms(phoneNumber: String, message: String) {
        if (phoneNumber.isBlank()) {
            Toast.makeText(context, context.getString(R.string.set_phone_first), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val sms = smsManager ?: error("no SMS")
            // Long commands (a screen message) go as one multipart SMS instead of failing.
            val parts = sms.divideMessage(message)
            if (parts.size > 1) sms.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
            else sms.sendTextMessage(phoneNumber, null, message, null, null)
        } catch (e: Exception) {
            Toast.makeText(context, context.getString(R.string.send_error, e.message ?: ""), Toast.LENGTH_SHORT).show()
        }
    }
}
