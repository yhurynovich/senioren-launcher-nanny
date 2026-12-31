package com.example.seniorenbeheerder

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import com.example.seniorenbeheerder.data.Channel
import com.example.seniorenbeheerder.data.Seniors
import com.example.seniorenbeheerder.secure.SecureLink
import com.example.seniorenbeheerder.sms.DividingSmsManager
import com.example.seniorenbeheerder.sms.PinChangedNotice
import com.example.seniorenbeheerder.telegram.NannyTelegram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
import java.io.File

/** Several seniors: nothing of one may reach the phone or the screen of another. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en", application = Application::class, shadows = [DividingSmsManager::class])
class SeniorsTest {
    private val app = RuntimeEnvironment.getApplication()
    private val mum = "+31612345678"
    private val dad = "+31687654321"
    private val prefs = app.getSharedPreferences(Seniors.PREFS, Context.MODE_PRIVATE)
    private lateinit var model: SeniorenViewModel

    /** As an older version left it: one senior. */
    @Before fun oneSenior() {
        prefs.edit().clear().putString("phone_number", mum).putString("pin", "4826").putString("channel", "SMS").putBoolean("privacy_accepted", false).commit()
        app.getSharedPreferences(SecureLink.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        model = SeniorenViewModel(app)
    }

    private val sms get() = shadowOf(app.getSystemService(SmsManager::class.java))
    private fun sentBy(action: () -> Unit): Pair<String, String>? {
        sms.clearLastSentTextMessageParams()
        action()
        ShadowLooper.idleMainLooper()
        return sms.lastSentTextMessageParams?.let { it.destinationAddress to it.text }
    }
    private fun id(name: String) = model.seniors.single { it.name == name }.id
    private fun addDad(): Int { model.saveSenior(null, "Dad", dad, null); model.updatePin("1111"); return id("Dad") }

    @Test fun whatWasEnteredBeforeIsTheFirstSenior() {
        assertEquals(listOf(0 to mum), model.seniors.map { it.id to it.number })
        assertEquals("4826", model.state.pin)
        assertEquals("the number stands in for the name", mum, model.seniors[0].title)
        model.saveSenior(0, "Mum", mum, null)
        assertEquals("4826", SeniorenViewModel(app).state.pin)
        assertEquals("Mum", SeniorenViewModel(app).state.name)
    }

    @Test fun commandsGoToTheOneOnTheScreen() {
        addDad()
        assertEquals("the new one is shown", "Dad", model.state.name)
        assertEquals(dad to "#1111 #VEILIG ON", sentBy { model.sendCommand("#VEILIG ON") })
        model.show(0)
        assertEquals(mum to "#4826 #VEILIG ON", sentBy { model.sendCommand("#VEILIG ON") })
        assertEquals("after a restart too", 0, SeniorenViewModel(app).shownId)
    }

    @Test fun answersGoToTheOneTheyCameFrom() {
        val dadId = addDad()
        model.onSms(mum, "Sionro Remote:\n🔋 40%\n🔊 Volume: 3/15", 1)
        assertNull("Dad is on the screen", model.state.batteryLevel)
        assertEquals(mapOf(0 to 40, dadId to null), model.seniors.associate { it.id to it.battery })
        NannyTelegram.onSeniorReply!!("31687654321", "Sionro Remote:\n🔋 77%", 1)
        assertEquals(77, model.state.batteryLevel)
        model.show(0)
        assertEquals(40 to 2, model.state.batteryLevel to model.state.volumeLevel)
        assertEquals("kept for the overview", listOf(40, 77), SeniorenViewModel(app).seniors.map { it.battery })
    }

    @Test fun eachTheirOwnSettings() {
        val dadId = addDad()
        model.updateChannel(Channel.SMS)
        repeat(20) { model.sendCommand("#STATUS") }
        assertNull("the hour is full for Dad", sentBy { model.sendCommand("#STATUS") })
        model.show(0)
        assertNotNull("not for Mum", sentBy { model.sendCommand("#STATUS") })

        assertTrue(sentBy { model.connect() }!!.second.startsWith("#KEY"))
        val link = app.getSharedPreferences(SecureLink.PREFS, Context.MODE_PRIVATE)
        assertEquals(setOf("pending"), link.all.keys)
        model.show(dadId)
        assertTrue(sentBy { model.connect() }!!.first == dad)
        assertEquals(setOf("pending", "pending.$dadId"), link.all.keys)
        model.stopEncrypting()
        assertEquals("Mum's stays", setOf("pending"), link.all.keys)
    }

    @Test fun aNumberOnlyOnce() {
        addDad()
        assertTrue(model.isTaken("0031612345678", null))
        assertFalse("their own", model.isTaken(mum, 0))
        model.saveSenior(null, "Again", "0031612345678", null)
        assertEquals(2, model.seniors.size)
        model.saveSenior(0, "Mum", dad, null)
        assertEquals("nothing changed", mum to "", model.seniors[0].let { it.number to it.name })
    }

    @Test fun removingOne() {
        val dadId = addDad()
        val photo = File(app.filesDir, "dad.jpg").apply { writeText("x") }
        model.saveSenior(dadId, "Dad", dad, photo.path)
        model.onSms(dad, "Sionro Remote:\n🔐 The helper PIN was changed", 1)
        model.connect()
        model.removeSenior(dadId)
        assertEquals(listOf(0), model.seniors.map { it.id })
        assertEquals(0, model.shownId)
        assertFalse(photo.exists())
        assertEquals("nothing is left", emptyList<String>(), (prefs.all.keys + app.getSharedPreferences(SecureLink.PREFS, Context.MODE_PRIVATE).all.keys).filter { it.endsWith(".$dadId") })
        assertEquals(0, shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications.size)
        model.removeSenior(0)
        assertEquals("the last one stays", 1, model.seniors.size)
        assertTrue("never the same number again", addDad() > dadId)
    }

    @Test fun removingTheFirstOne() {
        val dadId = addDad()
        model.removeSenior(0)
        val again = SeniorenViewModel(app)
        assertEquals(listOf(dadId to dad), again.seniors.map { it.id to it.number })
        assertEquals("1111", again.state.pin)
        assertNull(prefs.getString("pin", null))
    }

    @Test fun anotherNumberIsAnotherPhone() {
        model.onSms(mum, "Sionro Remote:\n🔋 40%", 1)
        model.saveSenior(0, "Mum", dad, null)
        assertNull(model.state.batteryLevel)
        assertNull(SeniorenViewModel(app).state.batteryLevel)
        assertEquals("4826", model.state.pin)
    }

    @Test fun theNoticeNamesThem() {
        val dadId = addDad()
        PinChangedNotice.handle(app, dadId)
        PinChangedNotice.handle(app, 0)
        val shown = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
        val titles = shown.map { it.extras.getCharSequence(Notification.EXTRA_TITLE).toString() }
        assertEquals("one each", 2, shown.size)
        assertTrue("$titles", titles.any { it.startsWith("Dad: ") } && titles.any { it.startsWith("$mum: ") })
        val intents = shown.map { shadowOf(it.contentIntent).savedIntent as Intent }
        assertEquals(setOf(0, dadId), intents.map { it.getIntExtra(MainActivity.SENIOR, -1) }.toSet())
        assertEquals(listOf(true, true), SeniorenViewModel(app).seniors.map { it.pinOutdated })
    }

    @Test fun askingAll() {
        addDad()
        sentBy { model.askAll() }
        val times = listOf("command_times", "command_times.${id("Dad")}").map { prefs.getString(it, "")!!.split(',').size }
        assertEquals(listOf(1, 1), times)
    }

    @Test fun listsStayWithTheirPhone() {
        addDad()
        model.onSms(mum, "Sionro Remote:\n👥 Contacts: 1\n👤 1 🆘 Me: +31600000000", 1)
        assertNull(model.state.lists.contacts)
        model.show(0)
        assertEquals("Me", model.state.lists.contacts!!.items.single().name)
        model.onSms(mum, "Sionro Remote:\n🔒 This is the last SOS contact.", 1)
        assertEquals("🔒 This is the last SOS contact.", model.state.problem)
        model.sendCommand("#CONTACTEN")
        assertNull(model.state.problem)
    }
}
