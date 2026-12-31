package com.example.seniorenbeheerder.secure

import android.app.Application
import android.content.Context
import android.telephony.SmsManager
import com.example.seniorenbeheerder.SeniorenViewModel
import com.example.seniorenbeheerder.secure.Link.Status
import com.example.seniorenbeheerder.sms.DividingSmsManager
import com.example.seniorenbeheerder.telegram.NannyTelegram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/** The Nanny against a launcher played by this test, and against someone who fakes the senior's number. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en", application = Application::class, shadows = [DividingSmsManager::class])
class EncryptedCommandsTest {
    private val app = RuntimeEnvironment.getApplication()
    private val senior = "+31612345678"
    private lateinit var model: SeniorenViewModel
    private val here = "📍 Location: https://www.google.com/maps/search/?api=1&query=52.123,4.567"
    private val elsewhere = "Sionro Remote:\n📍 Location: https://www.google.com/maps/search/?api=1&query=1.5,2.5"

    @Before fun start() {
        for (p in listOf(SecureLink.PREFS, "senioren_beheerder")) app.getSharedPreferences(p, Context.MODE_PRIVATE).edit().clear().commit()
        model = SeniorenViewModel(app).apply { updatePhoneNumber(senior); updatePin("4826") }
    }

    private val sms get() = shadowOf(app.getSystemService(SmsManager::class.java))
    /** The SMS sent by [action], or null. */
    private fun sentBy(action: () -> Unit): String? {
        sms.clearLastSentTextMessageParams(); sms.clearLastSentMultipartTextMessageParams()
        action()
        ShadowLooper.idleMainLooper()
        return sms.lastSentTextMessageParams?.text ?: sms.lastSentMultipartTextMessageParams?.parts?.joinToString("")
    }
    private fun receive(text: String, telegram: Boolean = false) = "Sionro Remote:\n$text".let {
        if (telegram) NannyTelegram.onSeniorReply!!(NannyTelegram.digitsOf(app, senior), it, System.currentTimeMillis()) else model.onSms(senior, it, System.currentTimeMillis())
    }

    /** The launcher's side. */
    private inner class Launcher(val pin: String = "4826") {
        val own = PairCrypto.newKeyPair()
        lateinit var keys: PairCrypto.Keys
        var number = 0L
        fun reply(text: String) = PairCrypto.sealedMessage(PairCrypto.seal(keys.toNanny, keys.id, ++number, text))
        fun open(message: String?) = PairCrypto.open(keys.toLauncher, PairCrypto.sealedPayload(message!!)!!)!!.text
        fun connect(): Launcher {
            assertEquals("#KEY", sentBy { model.connect() })
            val request = PairCrypto.keyPayload(sentBy { receive(PairCrypto.keyMessage(own.publicKey)) }!!)!!
            val nanny = request.copyOf(PairCrypto.PUBLIC_SIZE)
            keys = PairCrypto.agree(own.privateKey, nanny, nanny, own.publicKey)!!
            assertEquals(pin, PairCrypto.open(keys.toLauncher, request.copyOfRange(PairCrypto.PUBLIC_SIZE, request.size))!!.text)
            receive(reply(PairCrypto.CONFIRMED))
            return this
        }
    }

    @Test fun connectingAndCommands() {
        assertEquals("before: readable", "#4826 #VEILIG ON", sentBy { model.sendCommand("#VEILIG ON") })
        val launcher = Launcher().connect()
        assertEquals(Link(Status.ON, launcher.keys.code), model.state.link)
        val sent = sentBy { model.sendCommand("#VEILIG ON") }
        assertFalse("4826" in sent!!)
        assertEquals("#4826 #VEILIG ON", launcher.open(sent))
        receive(launcher.reply("Sionro Remote:\n🔋 73%"))
        assertEquals(73, model.state.batteryLevel)
        assertEquals("after a restart too", model.state.link, SeniorenViewModel(app).state.link)
    }

    @Test fun onlyTheLauncherIsBelieved() {
        val launcher = Launcher().connect()
        sentBy { model.sendCommand("#WAAR") }
        model.onSms(senior, elsewhere, System.currentTimeMillis())
        assertNull("a faked SMS", model.state.latitude)
        val stranger = PairCrypto.seal(ByteArray(32), launcher.keys.id, 9, elsewhere)
        receive(PairCrypto.sealedMessage(stranger))
        assertNull(model.state.latitude)

        val answer = launcher.reply("Sionro Remote:\n$here")
        receive(answer)
        assertEquals(52.123, model.state.latitude!!, 0.0)
        assertTrue(model.state.locationConfirmed)
        model.handleIncomingSms("Locatie: ")
        receive(answer)
        assertNull("the same answer again", model.state.latitude)
        receive(here, telegram = true)
        assertEquals("Telegram vouches for the sender", 52.123, model.state.latitude!!, 0.0)
    }

    @Test fun withoutEncryptionALocationMustBeAskedFor() {
        model.onSms(senior, elsewhere, System.currentTimeMillis())
        assertNull(model.state.latitude)
        sentBy { model.sendCommand("#WAAR") }
        model.onSms(senior, elsewhere, System.currentTimeMillis())
        assertEquals(1.5, model.state.latitude!!, 0.0)
        assertFalse("and is marked", model.state.locationConfirmed)
        receive("🔋 50%")
        assertEquals("other answers work as before", 50, model.state.batteryLevel)
    }

    @Test fun neverBackToReadableByItself() {
        val old = Launcher().connect()
        receive(PairCrypto.UNKNOWN)
        assertEquals(Status.LOST, model.state.link.status)
        assertEquals("#4826 #SLOT ON", old.open(sentBy { model.sendCommand("#SLOT ON") }))
        receive(old.reply("Sionro Remote:\n🔋 40%"))
        assertEquals("it was a fake", Status.ON, model.state.link.status)

        receive(PairCrypto.UNKNOWN)
        assertEquals("#KEY", sentBy { model.connect() })
        assertEquals("while connecting anew", "#4826 #SLOT ON", old.open(sentBy { model.sendCommand("#SLOT ON") }))
        ShadowLooper.idleMainLooper(4, java.util.concurrent.TimeUnit.MINUTES)
        assertNotEquals(Status.CONNECTING, model.state.link.status)
        assertEquals("and when nobody answers", "#4826 #SLOT ON", old.open(sentBy { model.sendCommand("#SLOT ON") }))
        val new = Launcher().connect()
        assertEquals("#4826 #SLOT ON", new.open(sentBy { model.sendCommand("#SLOT ON") }))

        model.stopEncrypting()
        assertEquals("only when the caregiver says so", "#4826 #SLOT ON", sentBy { model.sendCommand("#SLOT ON") })
    }

    @Test fun whenItDoesNotWork() {
        assertEquals("#KEY", sentBy { model.connect() })
        ShadowLooper.idleMainLooper(4, java.util.concurrent.TimeUnit.MINUTES)
        assertEquals("an old launcher says nothing", Status.FAILED, model.state.link.status)
        assertEquals("#4826 #SLOT ON", sentBy { model.sendCommand("#SLOT ON") })

        sentBy { model.connect() }
        receive("🔒 ❌ Wrong PIN")
        assertEquals(Status.FAILED, model.state.link.status)
        assertTrue(model.state.remoteStatus!!.contains("Wrong PIN"))
    }

    @Test fun aSecondKeyIsIgnored() {
        sentBy { model.connect() }
        val key = PairCrypto.keyMessage(PairCrypto.newKeyPair().publicKey)
        assertTrue(PairCrypto.isMine(sentBy { receive(key) }!!))
        assertNull(sentBy { receive(PairCrypto.keyMessage(PairCrypto.newKeyPair().publicKey)) })
        model.stopEncrypting()
        assertNull("nobody asked", sentBy { receive(key) })
    }

    @Test fun theNoticeOfANewPin() {
        Launcher().connect()
        receive("🔐 The helper PIN of this phone was changed. PIN: go to evil.example")
        assertTrue(model.state.pinOutdated)
        assertNull("its text isn't shown", model.state.remoteStatus)
    }

    @Test fun anotherPhoneNeedsAnotherConnection() {
        Launcher().connect()
        model.updatePhoneNumber("+31 6 1234 5678")
        assertEquals("the same number", Status.ON, model.state.link.status)
        model.updatePhoneNumber("+31687654321")
        assertEquals(Status.OFF, model.state.link.status)
        assertEquals("#4826 #SLOT ON", sentBy { model.sendCommand("#SLOT ON") })
    }

    @Test fun theWholeNumberCounts() {
        for ((sender, battery) in listOf("+31612345678" to 51, "0031612345678" to 52)) {
            model.onSms(sender, "Sionro Remote:\n🔋 $battery%", 1)
            assertEquals(battery, model.state.batteryLevel)
        }
        for (other in listOf("+32612345678", "12345678", "+491612345678", "Bank", "", null)) model.onSms(other, "Sionro Remote:\n🔋 1%", 1)
        assertEquals(52, model.state.batteryLevel)
    }
}
