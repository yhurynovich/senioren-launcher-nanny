package com.example.seniorenbeheerder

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
        tapAll("Off", 2); tapAll("On", 2)
        assertEquals(listOf("#VEILIG OFF", "#SLOT OFF", "#VEILIG ON", "#SLOT ON"), sent)
    }
}
