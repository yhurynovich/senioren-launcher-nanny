package com.example.seniorenbeheerder.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The answers of the launcher's ListCommands, as its own tests (ListCommandsTest) expect them to be written. */
class ListRepliesTest {
    private var lists = SeniorLists()
    private fun read(text: String): String { val (new, rest) = ListReplies.read(text, lists); lists = new; return rest.trim() }
    private val names get() = lists.contacts!!.items.map { it.name }

    @Test fun contactsInAnyLanguage() {
        assertEquals("", read("👥 Контакты: 3\n👤 1 🆘 TEST: +31612345678\n👤 12 🆘 📷 Anna: van Dam: +31687654321\n👤 5 📷 Taxi 555: 555"))
        assertEquals(listOf(SeniorContact(1, "TEST", "+31612345678", sos = true), SeniorContact(12, "Anna: van Dam", "+31687654321", sos = true, hasPhoto = true), SeniorContact(5, "Taxi 555", "555", hasPhoto = true)),
            lists.contacts!!.items)
        assertTrue(lists.contacts!!.isWhole)
        read("👥 Contacts: 0")
        assertTrue(lists.contacts!!.items.isEmpty() && lists.contacts!!.isWhole)
    }

    @Test fun severalMessagesInAnyOrder() {
        read("👥 Contacts: 3 (2/2)\n👤 3 C: 333")
        assertFalse(lists.contacts!!.isWhole)
        assertEquals("changes wait for the whole list", listOf("C"), names.also { read("👤 9 X: 999") })
        read("👥 Contacts: 3 (1/2)\n👤 1 A: 111\n👤 2 B: 222")
        assertEquals(listOf("A", "B", "C"), names)
        assertTrue(lists.contacts!!.isWhole)
        // Asked again: the first page starts over
        read("👥 Contacts: 3 (1/2)\n👤 1 A: 111\n👤 3 C: 333")
        assertFalse(lists.contacts!!.isWhole)
        read("👥 Contacts: 3 (2/2)\n👤 2 B: 222")
        assertEquals(listOf("A", "C", "B"), names)
    }

    @Test fun oneChangeAtATime() {
        read("👥 Contacts: 2\n👤 1 A: 111\n👤 2 B: 222")
        assertEquals("✅ Contact added", read("✅ Contact added\n👤 3 C: 333"))
        assertEquals("✅ Contact changed", read("✅ Contact changed\n👤 1 🆘 Ann: 111"))
        assertEquals(listOf("Ann", "B", "C"), names)
        assertTrue(lists.contacts!!.items[0].sos)
        assertEquals("", read("↕️ 3: 1"))
        assertEquals(listOf("C", "Ann", "B"), names)
        assertEquals("", read("🗑️ 👤 1: Ann"))
        assertEquals(listOf("C", "B"), names)
        assertEquals(2, lists.contacts!!.total)
    }

    @Test fun beforeTheListIsAskedNothingIsShown() {
        read("✅ Contact added\n👤 3 C: 333\n🗑️ 👤 1: A\n↕️ 3: 1\n⛔ 0612\n🗑️ ⏰ 4: 7:05")
        assertEquals(SeniorLists(), lists)
    }

    @Test fun alarms() {
        assertEquals("⏰ Wekkers:\n7:05 (Up (early))\n21:30 (Pills)", read("⏰ Wekkers:\n7:05 (Up (early)) [3]\n21:30 (Pills) [12]"))
        assertEquals(listOf(SeniorAlarm(3, "07:05", "Up (early)"), SeniorAlarm(12, "21:30", "Pills")), lists.alarms)
        assertEquals("✅ Alarm at 8:30 (Tea)", read("✅ Alarm at 8:30 (Tea) [13]"))
        assertEquals(listOf(3L, 13L, 12L), lists.alarms!!.map { it.id })
        read("🗑️ ⏰ 3: 7:05")
        assertEquals(listOf(13L, 12L), lists.alarms!!.map { it.id })
        read("⏰ No active alarms")
        assertEquals(emptyList<SeniorAlarm>(), lists.alarms)
    }

    @Test fun blockedNumbers() {
        read("🚫 Blocked numbers: 2\n⛔ +31612340000\n⛔ 0900")
        assertEquals(listOf("+31612340000", "0900"), lists.blocked!!.items)
        read("🗑️ ⛔ 0900")
        assertEquals("✅ Number +1 blocked", read("✅ Number +1 blocked\n⛔ +1"))
        assertEquals(listOf("+31612340000", "+1"), lists.blocked!!.items)
    }

    @Test fun otherAnswersStayAsTheyAre() {
        val status = "📊 Status:\n🔋 50%\n🔊 Volume: 5/15\n🩹 Fall detection: 🚫 off, 30 s\n🏠 Home locked: 🚫 off"
        assertEquals(status, read(status))
        assertEquals("📅 Today:\n14:00: Doctor (Room 3)", read("📅 Today:\n14:00: Doctor (Room 3)"))
        assertNull(lists.blocked)
    }
}
