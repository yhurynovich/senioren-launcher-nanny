package com.example.seniorenbeheerder.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.seniorenbeheerder.secure.SecureLink
import java.io.File

/** One of the seniors this phone looks after, as the list of them shows it. */
data class Senior(
    val id: Int, val name: String, val number: String, val photo: String? = null,
    val battery: Int? = null, val lastReplyAt: Long? = null, val pinOutdated: Boolean = false
) {
    /** The name, or the number while there is no name. */
    val title get() = name.ifBlank { number }
}

/**
 * The seniors and what is remembered of each. All of it is in one settings file that is not backed up: the first senior
 * has the plain names there ("pin"), so that what was entered before there could be more is theirs; another one
 * has its number behind them ("pin.3").
 */
object Seniors {
    const val PREFS = "senioren_beheerder"
    const val PHONE = "phone_number"
    const val PIN = "pin"
    const val PIN_OUTDATED = "pin_outdated"
    const val CHANNEL = "channel"
    const val COMMAND_TIMES = "command_times"
    const val LOCATION_ASKED = "location_asked"
    const val NAME = "name"
    const val PHOTO = "photo"
    const val BATTERY = "battery"
    const val LAST_REPLY = "last_reply"
    private val OF_ONE = listOf(PHONE, PIN, PIN_OUTDATED, CHANNEL, COMMAND_TIMES, LOCATION_ASKED, NAME, PHOTO, BATTERY, LAST_REPLY)

    private const val IDS = "seniors"
    private const val CURRENT = "senior_shown"
    private const val NEXT = "senior_next"

    fun prefs(c: Context): SharedPreferences = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun key(name: String, id: Int) = if (id == 0) name else "$name.$id"

    fun ids(c: Context): List<Int> = prefs(c).getString(IDS, null)?.split(',')?.mapNotNull { it.toIntOrNull() }?.ifEmpty { null } ?: listOf(0)

    fun current(c: Context): Int = prefs(c).getInt(CURRENT, 0).let { shown -> ids(c).let { if (shown in it) shown else it.first() } }
    fun setCurrent(c: Context, id: Int) = prefs(c).edit { putInt(CURRENT, id) }

    fun read(c: Context, id: Int): Senior = prefs(c).let { p ->
        Senior(id, p.getString(key(NAME, id), "") ?: "", p.getString(key(PHONE, id), "") ?: "", p.getString(key(PHOTO, id), null),
            p.getInt(key(BATTERY, id), -1).takeIf { it >= 0 }, p.getLong(key(LAST_REPLY, id), 0L).takeIf { it > 0 }, p.getBoolean(key(PIN_OUTDATED, id), false))
    }

    fun all(c: Context): List<Senior> = ids(c).map { read(c, it) }

    /** A number of its own that no senior had before: nothing of a removed one can turn up again. */
    fun add(c: Context): Int {
        val ids = ids(c)
        val id = maxOf(prefs(c).getInt(NEXT, 1), ids.max() + 1)
        prefs(c).edit { putString(IDS, (ids + id).joinToString(",")); putInt(NEXT, id + 1) }
        return id
    }

    /** Forgets a senior: number, PIN, encrypted connection and photo. The last one stays. */
    fun remove(c: Context, id: Int) {
        val left = ids(c) - id
        if (left.isEmpty()) return
        read(c, id).photo?.let { File(it).delete() }
        SecureLink.forget(c, id)
        prefs(c).edit { OF_ONE.forEach { remove(key(it, id)) }; putString(IDS, left.joinToString(",")) }
    }

    /** Whose phone sent this: the numbers are compared in full. */
    fun bySender(c: Context, sender: String?): Senior? = all(c).firstOrNull { PhoneMatch.same(c, sender, it.number) }
}
