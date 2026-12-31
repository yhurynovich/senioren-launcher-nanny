package com.example.seniorenbeheerder.data

/** A contact on the senior's phone; [id] is the launcher's number for it (two can have the same name). */
data class SeniorContact(val id: Long, val name: String, val number: String, val sos: Boolean = false, val hasPhoto: Boolean = false)

data class SeniorAlarm(val id: Long, val time: String, val label: String)

/** What the senior's phone said is on it. Null: not asked for yet. Only kept while the app is open. */
data class SeniorLists(
    val contacts: Pages<SeniorContact>? = null,
    val alarms: List<SeniorAlarm>? = null,
    val blocked: Pages<String>? = null
)

/** A list that can come in several messages, in any order. */
data class Pages<T>(val count: Int, val total: Int, val pages: Map<Int, List<T>>) {
    val items get() = pages.toSortedMap().values.flatten()
    val isWhole get() = pages.size == count

    /** Page [n] of [count]; when it is there already, this is the start of a new answer. */
    fun plus(n: Int, count: Int, total: Int, page: List<T>) =
        if (count != this.count || total != this.total || n in pages) Pages(count, total, mapOf(n to page)) else copy(pages = pages + (n to page))

    /** The same list, changed here because the launcher said that it changed one entry. */
    fun with(items: List<T>) = if (isWhole) Pages(1, items.size, mapOf(1 to items)) else this
}

/**
 * Reads the answers of the launcher's `remote/ListCommands.kt`, whatever the language of the words:
 * ```
 * 👥 Contacts: 14 (1/2)
 * 👤 12 🆘 📷 Anna: +31612345678
 * ↕️ 12: 2
 * 8:30 (Pills) [7]
 * 🚫 Blocked numbers: 1
 * ⛔ +31612345678
 * 🗑️ 👤 12: Anna    🗑️ ⏰ 7: 8:30    🗑️ ⛔ +31612345678
 * ```
 */
object ListReplies {
    private val HEADER = Regex("^(👥|🚫) .*: (\\d+)(?: \\((\\d+)/(\\d+)\\))?$")
    private val CONTACT = Regex("^👤 (\\d+) (🆘 )?(📷 )?(.*): (\\S*)$")
    private val MOVED = Regex("^↕ (\\d+): (\\d+)$")
    private val ALARM = Regex("(\\d{1,2}:\\d{2}) \\((.*)\\) \\[(\\d+)]$")
    private val REMOVED_CONTACT = Regex("^🗑 👤 (\\d+): .*$")
    private val REMOVED_ALARM = Regex("^🗑 ⏰ (\\d+): .*$")

    /** The lists after [text], and what is left of the text for the other readers. */
    fun read(text: String, old: SeniorLists): Pair<SeniorLists, String> {
        var lists = old
        val rest = mutableListOf<String>()
        var header: MatchResult? = null
        val people = mutableListOf<SeniorContact>()
        val numbers = mutableListOf<String>()
        var alarms: MutableList<SeniorAlarm>? = null

        fun endOfPage() {
            val h = header ?: return
            val total = h.groupValues[2].toInt()
            val n = h.groupValues[3].toIntOrNull() ?: 1
            val count = h.groupValues[4].toIntOrNull() ?: 1
            lists = if (h.groupValues[1] == "👥") lists.copy(contacts = lists.contacts.page(n, count, total, people.toList()))
                else lists.copy(blocked = lists.blocked.page(n, count, total, numbers.toList()))
            header = null; people.clear(); numbers.clear()
        }

        for (raw in text.lines()) {
            // Some emoji come with a mark that says "in colour".
            val line = raw.trim().replace("\uFE0F", "")
            HEADER.find(line)?.let { endOfPage(); header = it; alarms = null; return@let } ?: run {
                val contact = CONTACT.find(line)?.destructured?.let { (id, sos, photo, name, number) -> SeniorContact(id.toLong(), name, number, sos.isNotEmpty(), photo.isNotEmpty()) }
                val alarm = ALARM.find(line)?.destructured?.let { (time, label, id) -> SeniorAlarm(id.toLong(), time.padStart(5, '0'), label) }
                val blocked = line.removePrefix("⛔ ").takeIf { it != line && it.isNotBlank() }
                when {
                    contact != null -> if (header != null) people += contact else lists = lists.copy(contacts = lists.contacts?.let { p ->
                        p.with(if (p.items.any { it.id == contact.id }) p.items.map { if (it.id == contact.id) contact else it } else p.items + contact)
                    })
                    blocked != null -> if (header != null) numbers += blocked else lists = lists.copy(blocked = lists.blocked?.let { p -> p.with(p.items - blocked + blocked) })
                    line.startsWith("🗑 ⛔ ") -> { val gone = line.removePrefix("🗑 ⛔ "); lists = lists.copy(blocked = lists.blocked?.let { p -> p.with(p.items - gone) }) }
                    REMOVED_CONTACT.matches(line) -> { val id = REMOVED_CONTACT.find(line)!!.groupValues[1].toLong(); lists = lists.copy(contacts = lists.contacts?.let { p -> p.with(p.items.filter { it.id != id }) }) }
                    REMOVED_ALARM.matches(line) -> { val id = REMOVED_ALARM.find(line)!!.groupValues[1].toLong(); lists = lists.copy(alarms = lists.alarms?.filter { it.id != id }) }
                    MOVED.matches(line) -> {
                        val (id, place) = MOVED.find(line)!!.destructured
                        lists = lists.copy(contacts = lists.contacts?.let { p ->
                            val one = p.items.firstOrNull { it.id == id.toLong() } ?: return@let p
                            p.with((p.items - one).toMutableList().apply { add((place.toInt() - 1).coerceIn(0, size), one) })
                        })
                    }
                    else -> {
                        endOfPage()
                        if (line.startsWith("⏰")) alarms = mutableListOf()
                        if (alarm != null) {
                            // "✅ Alarm at 8:30 (Pills) [7]" is a new one, a line by itself belongs to the list.
                            if (line.startsWith("✅")) lists = lists.copy(alarms = lists.alarms?.let { a -> (a.filter { it.id != alarm.id } + alarm).sortedBy { it.time } })
                            else alarms?.add(alarm)
                            rest += raw.replace(Regex(" \\[\\d+]$"), "")
                        } else rest += raw
                    }
                }
            }
        }
        endOfPage()
        alarms?.let { lists = lists.copy(alarms = it) }
        return lists to rest.joinToString("\n")
    }

    private fun <T> Pages<T>?.page(n: Int, count: Int, total: Int, page: List<T>) = this?.plus(n, count, total, page) ?: Pages(count, total, mapOf(n to page))
}
