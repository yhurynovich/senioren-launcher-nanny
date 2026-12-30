package com.example.seniorenbeheerder

import com.example.seniorenbeheerder.data.CommandFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandFormatTest {
    @Test fun changingCommandsGetThePin() {
        assertEquals("#1234 #VEILIG ON", CommandFormat.build("#VEILIG ON", "1234"))
        assertEquals("#1234 #VOLUME 7", CommandFormat.build(" #VOLUME 7 ", "1234"))
        assertEquals("#1234 #UPGRADE", CommandFormat.build("#UPGRADE", "1234"))
        assertEquals("#1234 #LAMP_AUTO 5", CommandFormat.build("#LAMP_AUTO 5", "1234"))
        assertEquals("#1234 #PIN 5678", CommandFormat.build("#PIN 5678", "1234"))
        assertEquals("#1234 #SOS_BALK OFF", CommandFormat.build("#SOS_BALK OFF", "1234"))
        assertEquals("#1234 #VAL ON", CommandFormat.build("#VAL ON", "1234"))
        assertEquals("#1234 #ACCU OFF", CommandFormat.build("#ACCU OFF", "1234"))
        assertEquals("#1234 #HOME_SLOT ON", CommandFormat.build("#HOME_SLOT ON", "1234"))
    }

    @Test fun readOnlyCommandsGetNoPin() {
        for (c in listOf("#WAAR", "#STATUS", "#ZOEK", "#LAMP ON", "#BEL_TERUG", "#AGENDA_VANDAAG", "#WEKKERS_LIJST", "#PING")) {
            assertEquals(c, CommandFormat.build(c, "1234"))
        }
        assertFalse(CommandFormat.needsPin("#WEKKERS_LIJST"))
        assertTrue(CommandFormat.needsPin("#WEKKER 08:30 Opstaan"))
    }

    @Test fun noPinSetSendsCommandAsIs() {
        assertEquals("#VEILIG ON", CommandFormat.build("#VEILIG ON", ""))
    }

    @Test fun hashInFreeTextCannotStartAnotherCommand() {
        assertEquals("#1234 #BERICHT Bel ＃2 ＃SOS_NU", CommandFormat.build("#BERICHT Bel #2 #SOS_NU", "1234"))
        assertEquals("#1234 #OPEN ＃App", CommandFormat.build("#OPEN #App", "1234"))
    }

    @Test fun everyCommandStartsWithHash() {
        assertNull(CommandFormat.build("LAUN_ZOEK", "1234"))
        assertNull(CommandFormat.build("WAAR", ""))
        assertNull(CommandFormat.build("#", ""))
    }
}
