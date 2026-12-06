package com.example.seniorenbeheerder.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.seniorenbeheerder.R
import java.util.concurrent.TimeUnit

/**
 * Checks GitHub once a day for a newer release and shows a notification for it (once per version).
 * Tapping it opens the release page in the browser.
 */
class UpdateCheckWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val release = try {
            UpdateChecker.newerRelease()
        } catch (e: Exception) {
            Log.w(TAG, "update check failed", e)
            return Result.retry()
        }
        if (release == null) cancel(applicationContext) else notifyAvailable(applicationContext, release)
        return Result.success()
    }

    companion object {
        private const val TAG = "UpdateCheckWorker"
        private const val WORK = "update_check_daily"
        private const val CHANNEL = "updates"
        private const val NOTIF_ID = 47200
        private const val PREFS = "senioren_beheerder"
        private const val KEY_NOTIFIED = "update_notified_version"

        /** Daily background check; KEEP, so calling it on every start does not reset the schedule. */
        fun schedule(context: Context) {
            val net = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<UpdateCheckWorker>(1, TimeUnit.DAYS).setConstraints(net).build()
            )
        }

        /** Shows "version X is available" unless it was already shown for that version. */
        fun notifyAvailable(context: Context, release: Release) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getString(KEY_NOTIFIED, null) == release.version) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(NotificationChannel(CHANNEL, context.getString(R.string.update_channel), NotificationManager.IMPORTANCE_DEFAULT))
            }
            // Without the permission (Android 13+) nothing would show: try again on a later check.
            if (!nm.areNotificationsEnabled()) return
            val open = Intent(Intent.ACTION_VIEW, Uri.parse(release.pageUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val pi = PendingIntent.getActivity(context, NOTIF_ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val n = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(context.getString(R.string.update_notif_title, release.version))
                .setContentText(context.getString(R.string.update_notif_text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build()
            try {
                nm.notify(NOTIF_ID, n)
                prefs.edit().putString(KEY_NOTIFIED, release.version).apply()
            } catch (e: SecurityException) {
                Log.w(TAG, "notify refused", e)
            }
        }

        /** Up to date (e.g. just updated): an old "new version" notification is no longer true. */
        fun cancel(context: Context) {
            context.getSystemService(NotificationManager::class.java)?.cancel(NOTIF_ID)
        }
    }
}
