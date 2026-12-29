package com.example.seniorenbeheerder.sms

import android.app.Activity
import android.app.Application
import android.app.PendingIntent
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.os.Looper
import android.telephony.SmsManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowSmsManager
import org.robolectric.shadows.ShadowToast

/** The simulated phone has no SMS service, which the real divideMessage needs. */
@Implements(SmsManager::class)
class DividingSmsManager : ShadowSmsManager() {
    @Implementation fun divideMessage(text: String): ArrayList<String> = ArrayList(text.chunked(160))
}

/** What happens when Android reports that an SMS was, or was not, sent; and how the app is closed off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en", application = Application::class, shadows = [DividingSmsManager::class])
class SmsSenderTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val sms = shadowOf(app.getSystemService(SmsManager::class.java))
    private var failures = 0

    private fun send(text: String) = SmsSender(app).sendSms("+15550100199", text) { failures++ }

    /** Reports the result the way the phone does after sending. */
    private fun report(sent: PendingIntent, code: Int) {
        app.sendOrderedBroadcast(shadowOf(sent).savedIntent, null, null, null, code, null, null)
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun waiting() = shadowOf(app).registeredReceivers.count { r -> r.intentFilter.actionsIterator().asSequence().any { "SMS_SENT" in it } }

    @Test fun sentIsNoFailure() {
        send("#STATUS")
        report(sms.lastSentTextMessageParams.sentIntent, Activity.RESULT_OK)
        assertEquals(0, failures)
        assertEquals("stopped listening", 0, waiting())
    }

    @Test fun refusedByTheNetwork() {
        send("#STATUS")
        assertEquals(1, waiting())
        report(sms.lastSentTextMessageParams.sentIntent, SmsManager.RESULT_ERROR_NO_SERVICE)
        assertEquals(1, failures)
        assertEquals("SMS not sent. Check this phone's mobile network, SIM card and credit.", ShadowToast.getTextOfLatestToast())
        assertEquals("stopped listening", 0, waiting())
    }

    @Test fun longMessageFailsOnce() {
        send("#BERICHT " + "x".repeat(400))
        val parts = sms.lastSentMultipartTextMessageParams.sentIntents
        assertEquals(true, parts.size > 1)
        report(parts[0], Activity.RESULT_OK)
        assertEquals("waits for the other parts", 1, waiting())
        parts.drop(1).forEach { report(it, SmsManager.RESULT_ERROR_GENERIC_FAILURE) }
        assertEquals(1, failures)
    }

    @Test fun noNumber() {
        SmsSender(app).sendSms("", "#STATUS") { failures++ }
        assertEquals(1, failures)
    }

    @Test fun noBackupAndOnlyTheSystemDeliversSms() {
        assertEquals(0, app.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        val receiver = app.packageManager.getReceiverInfo(ComponentName(app, SmsReceiver::class.java), 0)
        assertEquals("android.permission.BROADCAST_SMS", receiver.permission)
    }
}
