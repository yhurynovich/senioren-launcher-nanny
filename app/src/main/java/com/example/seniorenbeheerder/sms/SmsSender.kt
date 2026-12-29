package com.example.seniorenbeheerder.sms

import com.example.seniorenbeheerder.R
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import java.util.UUID

class SmsSender(context: Context) {
    private val context = context.applicationContext

    // getSystemService(SmsManager) exists only from Android 12; before that it returns null.
    private val smsManager: SmsManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(SmsManager::class.java)
        else @Suppress("DEPRECATION") SmsManager.getDefault()

    /** Sends [message]. When it can't be sent, also when the network refuses it later, the user is told and [onFailed] runs once. */
    fun sendSms(phoneNumber: String, message: String, onFailed: () -> Unit = {}) {
        if (phoneNumber.isBlank()) {
            Toast.makeText(context, context.getString(R.string.set_phone_first), Toast.LENGTH_SHORT).show()
            onFailed()
            return
        }
        var results: BroadcastReceiver? = null
        try {
            val sms = smsManager ?: error("no SMS")
            // Long commands (a screen message) go as one multipart SMS instead of failing.
            val parts = sms.divideMessage(message)
            // Own action for every message, so results of different messages can't be mixed up.
            val action = "${context.packageName}.SMS_SENT.${UUID.randomUUID()}"
            results = SentResults(parts.size, onFailed)
            ContextCompat.registerReceiver(context, results, IntentFilter(action), ContextCompat.RECEIVER_NOT_EXPORTED)
            val sent = ArrayList(parts.indices.map { part ->
                PendingIntent.getBroadcast(context, part, Intent(action).setPackage(context.packageName), PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)
            })
            if (parts.size > 1) sms.sendMultipartTextMessage(phoneNumber, null, parts, sent, null)
            else sms.sendTextMessage(phoneNumber, null, message, sent[0], null)
        } catch (e: Exception) {
            results?.let { runCatching { context.unregisterReceiver(it) } }
            Toast.makeText(context, context.getString(R.string.send_error, e.message ?: ""), Toast.LENGTH_SHORT).show()
            onFailed()
        }
    }

    /** Android's result for each of the [parts] of one message; the first failure counts for the whole message. */
    private class SentResults(private val parts: Int, private val onFailed: () -> Unit) : BroadcastReceiver() {
        private var received = 0

        override fun onReceive(context: Context, intent: Intent) {
            val failed = resultCode != Activity.RESULT_OK
            if (!failed && ++received < parts) return
            context.unregisterReceiver(this)
            if (failed) {
                Toast.makeText(context, context.getString(R.string.sms_not_sent), Toast.LENGTH_LONG).show()
                onFailed()
            }
        }
    }
}
