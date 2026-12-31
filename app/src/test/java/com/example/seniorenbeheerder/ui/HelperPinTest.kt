package com.example.seniorenbeheerder.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.seniorenbeheerder.R
import com.example.seniorenbeheerder.data.SeniorState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HelperPinTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun save() = rule.onNodeWithText(rule.activity.getString(R.string.save)).performScrollTo()

    @Test fun anUnchangedPinNeedsNoSaving() {
        rule.setContent { SettingsContent(SeniorState(phoneNumber = "+12025550143", pin = "4321"), {}) }
        save().assertIsNotEnabled()
    }

    /** The PIN on the senior's phone was changed and then changed back: the stored one is right again. */
    @Test fun theSamePinCanBeSavedAfterThePinChanged() {
        val saved = mutableListOf<String>()
        rule.setContent { SettingsContent(SeniorState(phoneNumber = "+12025550143", pin = "4321", pinOutdated = true), {}, onSavePin = { saved += it }) }
        save().assertIsEnabled().performClick()
        assertEquals(listOf("4321"), saved)
    }
}
