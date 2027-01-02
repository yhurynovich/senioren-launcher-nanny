package com.example.seniorenbeheerder

import com.example.seniorenbeheerder.data.FallDetection
import android.app.Application
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.SafetyContent
import com.example.seniorenbeheerder.ui.SettingsContent
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en", application = Application::class)
class SeniorenViewModelTest {
    private val model = SeniorenViewModel(RuntimeEnvironment.getApplication())
    private val location = "Sionro Remote: 📍 Location: https://www.google.com/maps/search/?api=1&query=52.123,4.567"

    @Test fun nothingIsKnownBeforeTheFirstReport() {
        assertNull(model.state.batteryLevel)
        assertNull(model.state.volumeLevel)
        model.handleIncomingSms("Sionro Remote: 📊 Status:\n🔋 0%\n🔊 Volume: 0/15")
        assertEquals(0, model.state.batteryLevel)
        assertEquals(0, model.state.volumeLevel)
    }

    @Test fun settingsAreUnknownUntilThePhoneReportsThem() {
        with(model.state) { assertTrue(listOf(mediaVolumeLevel, brightnessLevel, textSizeLevel, fallDetection, fallSeconds, batterySms, homeLocked).all { it == null }) }
        model.handleIncomingSms("Sionro Remote:\n📊 Статус:\n🔋 50%\n🔊 Громкость: 5/15\n🎵 Мультимедиа: 6/15\n🔆 Яркость: 4/10\n🔠 Размер текста: 2/5\n" +
            "🩹 Определение падения: ✅ вкл, 45 s\n📨 СМС о батарее: 🚫 выкл\n🏠 Главный экран закреплён: ✅ вкл")
        with(model.state) {
            assertEquals(listOf(4, 4, 2), listOf(mediaVolumeLevel, brightnessLevel, textSizeLevel))
            assertEquals(FallDetection.ON to 45, fallDetection to fallSeconds)
            assertEquals(false to true, batterySms to homeLocked)
            assertEquals("the ring volume is another line", 3, volumeLevel)
        }
    }

    @Test fun aReplyToACommandUpdatesOnlyThatSetting() {
        model.handleIncomingSms("Sionro Remote: ✅ 🔆 Brightness: 7/10")
        model.handleIncomingSms("Sionro Remote:\n🩹 Fall detection: ⚠️ on, 30 s, but it isn't working")
        model.handleIncomingSms("Sionro Remote:\n🔆 Brightness: unknown")
        with(model.state) {
            assertEquals(7, brightnessLevel)
            assertEquals(FallDetection.NOT_WORKING to 30, fallDetection to fallSeconds)
            assertNull(mediaVolumeLevel)
            assertNull(homeLocked)
        }
        model.handleIncomingSms("Sionro Remote:\n🩹 Fall detection: 🚫 off, 60 s")
        assertEquals(FallDetection.OFF to 60, model.state.fallDetection to model.state.fallSeconds)
    }

    @Test fun aRefusedBrightnessGoesBackToTheRealOne() {
        val status = "Sionro Remote:\n📊 Status:\n🔆 Brightness: 2/10\n⚙️ Brightness and screen timeout: "
        model.handleIncomingSms(status + "✅")
        assertEquals(true, model.state.displayAllowed)
        val before = model.state.brightnessReports
        model.handleIncomingSms("Sionro Remote:\n❌ Not allowed: switch it on\n⚙️ Brightness and screen timeout: 🚫 not allowed\n🔆 Brightness: 2/10")
        with(model.state) {
            assertEquals(false to 2, displayAllowed to brightnessLevel)
            assertTrue("the slider has to move back, though the level is the same", brightnessReports > before)
        }
        model.handleIncomingSms("Sionro Remote: ✅ 🔆 Brightness: 9/10")
        assertEquals("it worked, so it is allowed", true to 9, model.state.displayAllowed to model.state.brightnessLevel)
    }

    @Test fun theAnswerToStopTheSosIsShown() {
        model.handleIncomingSms("Sionro Remote:\n🛑 SOS остановлен. Все, кто получил тревогу, получат сообщение.")
        assertEquals("🛑 SOS остановлен. Все, кто получил тревогу, получат сообщение.", model.state.sosReply)
        model.handleIncomingSms("Sionro Remote: 📊 Status:\n🔋 50%")
        assertTrue("another answer leaves it", model.state.sosReply!!.startsWith("🛑"))
        model.sendCommand("#SOS_STOP")
        assertEquals("asked again: the old answer is gone", null, model.state.sosReply)
    }

    @Test fun positionKeepsTheTimeItWasSent() {
        val anHourAgo = System.currentTimeMillis() - 3_600_000
        model.handleIncomingSms(location, anHourAgo)
        assertEquals(52.123, model.state.latitude!!, 0.0)
        assertEquals(anHourAgo, model.state.locationSentAt)
        model.handleIncomingSms("Sionro Remote: 📊 Status:\n🔋 50%")
        assertEquals("another reply doesn't make the position newer", anHourAgo, model.state.locationSentAt)
        model.handleIncomingSms("Locatie: ")
        assertNull(model.state.locationSentAt)
    }

    @Test fun clockThatRunsAheadIsNotBelieved() {
        model.handleIncomingSms(location, System.currentTimeMillis() + 3_600_000)
        assertTrue(model.state.locationSentAt!! <= System.currentTimeMillis())
    }

    @Test fun reportStaysWhenTheActivityIsRecreated() {
        Robolectric.buildActivity(MainActivity::class.java).use { controller ->
            controller.setup()
            fun shown() = MainActivity::class.java.getDeclaredMethod("getViewModel").apply { isAccessible = true }.invoke(controller.get()) as SeniorenViewModel
            shown().handleIncomingSms("Sionro Remote: 🔋 73%")
            val before = controller.get()
            controller.recreate()
            assertTrue("a new activity", before !== controller.get())
            assertEquals(73, shown().state.batteryLevel)
        }
    }
}

/** Every setting that the senior's phone doesn't report can be turned off as well as on. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-w360dp-h2600dp", application = Application::class)
class OnOffButtonsTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val sent = mutableListOf<String>()

    private fun tapAll(text: String, count: Int) {
        val nodes = rule.onAllNodesWithText(text)
        assertEquals(count, nodes.fetchSemanticsNodes().size)
        repeat(count) { nodes[it].performScrollTo().performClick() }
    }

    @Test fun settings() {
        rule.setContent { SeniorenBeheerderTheme { SettingsContent(SeniorState(), { sent += it }) } }
        tapAll("Off", 3); tapAll("On", 3)
        assertEquals(listOf("#WIFI OFF", "#BT OFF", "#STIL OFF", "#WIFI ON", "#BT ON", "#STIL ON"), sent)
    }

    @Test fun safety() {
        rule.setContent { SeniorenBeheerderTheme { SafetyContent(SeniorState(), { sent += it }, {}) } }
        tapAll("Off", 5); tapAll("On", 5)
        val commands = listOf("#VEILIG", "#SLOT", "#VAL", "#ACCU", "#HOME_SLOT")
        assertEquals(commands.map { "$it OFF" } + commands.map { "$it ON" }, sent)
    }
}
