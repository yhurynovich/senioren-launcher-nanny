package com.example.seniorenbeheerder.data

/**
 * How a command must look for the Senioren Launcher (its `remote/RemoteCommands`), by SMS and Telegram alike:
 * - every command starts with "#" (messages that don't are not commands to the launcher);
 * - the launcher splits a message before every "#", so a "#" inside free text (a screen message, an app name)
 *   would cut it off or even start another command: it is replaced by "＃" (full-width), which looks the same;
 * - commands that change something need the helper PIN as the first word ("#1234 #VEILIG ON"); commands that
 *   only read information don't, and get no PIN, so it is not in more messages than needed.
 */
object CommandFormat {
    /** Read-only commands (the launcher's NO_PIN list): no PIN. Anything else gets the PIN, the safe default. */
    private val NO_PIN = listOf(
        "#WAAR", "#STATUS", "#STAPPEN", "#INFO_PLUS", "#NETWERK", "#PRIVACY", "#LAATSTE_OPROEP",
        "#AGENDA_VANDAAG", "#WEKKERS_LIJST", "#APP_LIJST", "#HULP", "#HELP", "#PING", "#BEL_TERUG",
        "#LAMP", "#FLASH", "#KNIPPER", "#ZOEK", "#GELUID"
    )

    /** Rule of the launcher: at most this many command messages an hour; more are ignored without a reply. */
    const val MAX_PER_HOUR = 20
    /** The same for encrypted messages. */
    const val MAX_ENCRYPTED_PER_HOUR = 60

    /** #LAMP_AUTO starts with #LAMP but keeps the light on for minutes: it needs the PIN. */
    fun needsPin(command: String): Boolean {
        val upper = command.trim().uppercase()
        return upper.startsWith("#LAMP_AUTO") || NO_PIN.none { upper.startsWith(it) }
    }

    /**
     * The text to send for one [command] ("#VEILIG ON", "#BERICHT Hello"), or null when it is not a command
     * (doesn't start with "#").
     */
    fun build(command: String, pin: String): String? {
        val trimmed = command.trim()
        if (!trimmed.startsWith("#") || trimmed.length < 2) return null
        val name = trimmed.substringBefore(' ')
        val args = trimmed.substringAfter(' ', "").replace('#', '＃').trim()
        val clean = if (args.isEmpty()) name else "$name $args"
        return if (pin.isNotBlank() && needsPin(clean)) "#$pin $clean" else clean
    }
}
