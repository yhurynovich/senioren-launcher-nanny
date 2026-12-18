package com.example.seniorenbeheerder

import com.example.seniorenbeheerder.sms.PinChangedNotice
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinChangedNoticeTest {
    @Test fun theLaunchersNoticeIsRecognisedInAnyLanguage() {
        assertTrue(PinChangedNotice.isNotice("Sionro Remote:\n🔐 The helper PIN of this phone was changed in Settings."))
        assertTrue(PinChangedNotice.isNotice("Sionro Remote:\n🔐 PIN помощника на этом телефоне изменили в настройках."))
    }

    @Test fun theReplyToOwnPinCommandIsNotTheNotice() {
        assertFalse(PinChangedNotice.isNotice("Sionro Remote:\n🔑 ✅ PIN changed"))
        assertFalse(PinChangedNotice.isNotice("Sionro Remote:\n🔒 ❌ Wrong PIN"))
    }
}
