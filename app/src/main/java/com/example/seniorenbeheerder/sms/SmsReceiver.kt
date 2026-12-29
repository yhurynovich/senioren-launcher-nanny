package com.example.seniorenbeheerder.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_SMS_UPDATED = "com.example.seniorenbeheerder.SMS_UPDATED"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            // One SMS can arrive in several parts: join them (long replies such as a location are one message).
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            val sender = messages.firstOrNull()?.displayOriginatingAddress ?: return
            val body = messages.joinToString("") { it.displayMessageBody ?: "" }
            Log.d("SmsReceiver", "SMS received (${body.length} chars)")

            // "PIN changed on the senior's phone": handled here too, so the helper hears it with the app closed.
            val senior = context.getSharedPreferences(PinChangedNotice.PREFS, Context.MODE_PRIVATE).getString("phone_number", "") ?: ""
            if (senior.isNotBlank() && android.telephony.PhoneNumberUtils.compare(sender, senior) && PinChangedNotice.isNotice(body)) {
                PinChangedNotice.handle(context)
            }

            // Only to this app (explicit package): other apps must not see or fake these updates.
            val updateIntent = Intent(ACTION_SMS_UPDATED).setPackage(context.packageName)
            updateIntent.putExtra("sender", sender)
            updateIntent.putExtra("body", body)
            updateIntent.putExtra("sentAt", messages.first().timestampMillis)
            context.sendBroadcast(updateIntent)
        }
    }
}
