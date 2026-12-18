package com.example.seniorenbeheerder.sms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.seniorenbeheerder.MainActivity
import com.example.seniorenbeheerder.R

/**
 * The launcher's notice that the helper PIN was changed in Settings on the senior's phone: a line starting with
 * [MARKER] (the PIN itself is not in it). The PIN stored here is then out of date, so commands that need it are
 * refused until the helper enters the new one. Not 🔑: that is the reply to this app's own #PIN command.
 */
object PinChangedNotice {
    private const val TAG = "PinChangedNotice"
    const val MARKER = "🔐"
    const val PREFS = "senioren_beheerder"
    const val KEY_OUTDATED = "pin_outdated"
    private const val CHANNEL = "pin_changed"
    private const val NOTIF_ID = 4712

    fun isNotice(body: String): Boolean = body.lines().any { it.trim().startsWith(MARKER) }

    fun isOutdated(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_OUTDATED, false)

    /** Remembers that the stored PIN is out of date and shows a notification that opens the app. */
    fun handle(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_OUTDATED, true).apply()
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, context.getString(R.string.pin_changed_channel), NotificationManager.IMPORTANCE_HIGH))
        }
        val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(context, NOTIF_ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val text = context.getString(R.string.pin_changed_text)
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(context.getString(R.string.pin_changed_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try { nm.notify(NOTIF_ID, n) } catch (e: SecurityException) { Log.w(TAG, "notify refused", e) }
    }

    /** The helper entered a PIN: no longer out of date. */
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_OUTDATED).apply()
        context.getSystemService(NotificationManager::class.java)?.cancel(NOTIF_ID)
    }
}
