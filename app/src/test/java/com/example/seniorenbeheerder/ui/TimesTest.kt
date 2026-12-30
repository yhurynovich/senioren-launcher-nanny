package com.example.seniorenbeheerder.ui

import android.app.Application
import android.app.TimePickerDialog
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.ui.theme.SeniorenBeheerderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

/** Times and dates look the way this phone writes them; the commands stay "HH:MM" and "DD-MM". */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rUS-w360dp-h2600dp-xhdpi", application = Application::class)
class TimesTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val sent = mutableListOf<String>()

    private fun care() = rule.setContent {
        SeniorenBeheerderTheme { ZorgAgendaContent(SeniorState(agendaToday = listOf("14:05: Doctor")), { sent += it }, {}) }
    }

    @Test fun twelveAndTwentyFourHours() {
        assertEquals("2:05 PM: Doctor", Times.show("14:05: Doctor", false, Locale.US))
        assertEquals("14:05: Doctor", Times.show("14:05: Doctor", true, Locale.US))
        assertEquals("7:05 AM (Pills)", Times.show("7:05 (Pills)", false, Locale.US))
        assertEquals("12:00 AM", Times.show("00:00", false, Locale.US))
        assertEquals("nothing planned", Times.show("nothing planned", false, Locale.US))
        assertEquals("25:00", Times.show("25:00", false, Locale.US))
    }

    @Test fun datesInTheOrderOfTheRegion() {
        val day = GregorianCalendar(2026, Calendar.DECEMBER, 3).timeInMillis
        assertEquals("Thu, December 3", Times.showDate(day, Locale.US))
        assertTrue(Times.showDate(day, Locale.UK), "3 December" in Times.showDate(day, Locale.UK))
        assertEquals("do 3 december", Times.showDate(day, Locale.forLanguageTag("nl-NL")))
        assertEquals("03-12", Times.dateForCommand(day))
        assertEquals("08:05", Times.timeForCommand(8, 5))
    }

    @Test fun anAmericanPhoneShowsPmAndSendsTwentyFourHours() {
        care()
        rule.onNodeWithText("• 2:05 PM: Doctor").assertExists()
        rule.onNodeWithText("7:30 AM").performScrollTo().performClick()
        val dialog = ShadowDialog.getLatestDialog() as TimePickerDialog
        rule.runOnUiThread { dialog.updateTime(21, 15); dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).performClick() }
        rule.onNodeWithText("9:15 PM").assertExists()
        rule.onNodeWithText("Set Alarm").performScrollTo().performClick()
        assertEquals(listOf("#WEKKER 21:15 Wake up"), sent)
    }

    @Test fun anAppointmentIsForTomorrowUntilADayIsChosen() {
        care()
        rule.onNodeWithText("Schedule").performScrollTo().performClick()
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        assertEquals("#AGENDA %02d-%02d 10:00 ".format(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1), sent.single())
    }
}
