package com.example.seniorenbeheerder

import com.example.seniorenbeheerder.update.UpdateChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
    @Test fun higherVersionIsNewer() {
        assertTrue(UpdateChecker.isNewer("1.2", "1.1"))
        assertTrue(UpdateChecker.isNewer("v1.2", "1.1"))
        assertTrue(UpdateChecker.isNewer("1.10", "1.9"))
        assertTrue(UpdateChecker.isNewer("1.1.1", "1.1"))
        assertTrue(UpdateChecker.isNewer("2.0", "1.9.9"))
    }

    @Test fun sameOrLowerVersionIsNotNewer() {
        assertFalse(UpdateChecker.isNewer("1.1", "1.1"))
        assertFalse(UpdateChecker.isNewer("v1.1", "1.1"))
        assertFalse(UpdateChecker.isNewer("1.1.0", "1.1"))
        assertFalse(UpdateChecker.isNewer("1.0", "1.1"))
        assertFalse(UpdateChecker.isNewer("1.9", "1.10"))
        assertFalse(UpdateChecker.isNewer("nightly", "1.1"))
    }
}
