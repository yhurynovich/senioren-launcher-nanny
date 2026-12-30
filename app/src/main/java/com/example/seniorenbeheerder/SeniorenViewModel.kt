package com.example.seniorenbeheerder

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seniorenbeheerder.data.Channel
import com.example.seniorenbeheerder.data.CommandFormat
import com.example.seniorenbeheerder.data.PhoneMatch
import com.example.seniorenbeheerder.data.FallDetection
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.secure.Link
import com.example.seniorenbeheerder.secure.SecureLink
import com.example.seniorenbeheerder.sms.PinChangedNotice
import com.example.seniorenbeheerder.sms.SmsSender
import com.example.seniorenbeheerder.telegram.NannyTelegram
import com.example.seniorenbeheerder.telegram.TgSend
import com.example.seniorenbeheerder.update.UpdateCheckWorker
import com.example.seniorenbeheerder.update.UpdateChecker
import com.example.seniorenbeheerder.update.UpdateStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SeniorenViewModel(context: Context) : ViewModel() {
    private val prefs = context.applicationContext.getSharedPreferences("senioren_beheerder", Context.MODE_PRIVATE)

    var state by mutableStateOf(SeniorState(
        phoneNumber = prefs.getString("phone_number", "") ?: "",
        isPrivacyAccepted = prefs.getBoolean("privacy_accepted", false),
        pin = prefs.getString("pin", "") ?: "",
        pinOutdated = prefs.getBoolean(com.example.seniorenbeheerder.sms.PinChangedNotice.KEY_OUTDATED, false),
        channel = if (prefs.getString("channel", null) == Channel.TELEGRAM.name && NannyTelegram.isConfigured) Channel.TELEGRAM else Channel.SMS,
        link = SecureLink.load(context)
    ))

    /** New PIN sent with #PIN, saved once the phone confirms it. */
    private var pendingNewPin: String? = null
        private set

    private val appContext = context.applicationContext
    private val smsSender = SmsSender(context)
    /** Asked anew each time: the language can change while this view model lives. */
    private val res get() = appContext.resources

    /** Whether a newer Nanny is on GitHub (Settings shows it). */
    var updateStatus by mutableStateOf<UpdateStatus>(UpdateStatus.Idle)
        private set

    init {
        // Launcher replies over Telegram are the same texts as by SMS.
        NannyTelegram.onSeniorReply = { body, sentAt -> onReply(body, sentAt, overTelegram = true) }
        if (NannyTelegram.isConfigured) {
            NannyTelegram.start(appContext)
            NannyTelegram.setSeniorPhone(appContext, state.phoneNumber)
        }
        if (state.isPrivacyAccepted) startUpdateChecks()
    }

    /** After the privacy notice (it mentions the GitHub check): one check now, then daily in the background. */
    private fun startUpdateChecks() {
        UpdateCheckWorker.schedule(appContext)
        checkForUpdate()
    }

    /** Asks GitHub for a newer release; when there is one, the notification is shown too (once per version). */
    fun checkForUpdate() {
        if (updateStatus == UpdateStatus.Checking) return
        updateStatus = UpdateStatus.Checking
        viewModelScope.launch {
            updateStatus = try {
                val release = UpdateChecker.newerRelease()
                if (release == null) {
                    UpdateCheckWorker.cancel(appContext)
                    UpdateStatus.UpToDate
                } else {
                    UpdateCheckWorker.notifyAvailable(appContext, release)
                    UpdateStatus.Available(release)
                }
            } catch (e: Exception) {
                Log.w("SeniorenViewModel", "update check failed", e)
                UpdateStatus.Failed
            }
        }
    }

    fun acceptPrivacy() {
        state = state.copy(isPrivacyAccepted = true)
        prefs.edit().putBoolean("privacy_accepted", true).apply()
        startUpdateChecks()
    }

    fun updatePhoneNumber(number: String) {
        // Another phone: it can't read what is encrypted for this one.
        if (state.phoneNumber.isNotBlank() && !PhoneMatch.same(appContext, number, state.phoneNumber)) stopEncrypting()
        state = state.copy(phoneNumber = number)
        prefs.edit().putString("phone_number", number).apply()
        if (NannyTelegram.isConfigured) NannyTelegram.setSeniorPhone(appContext, number)
    }

    fun updateChannel(channel: Channel) {
        state = state.copy(channel = channel)
        prefs.edit().putString("channel", channel.name).apply()
    }

    fun updatePin(pin: String) {
        state = state.copy(pin = pin, pinOutdated = false)
        prefs.edit().putString("pin", pin).apply()
        com.example.seniorenbeheerder.sms.PinChangedNotice.clear(appContext)
    }

    /**
     * Sends a command by SMS or Telegram ([SeniorState.channel]) in the launcher's format ([CommandFormat]): it
     * starts with "#", commands that change something get the helper PIN in front ("#1234 #VEILIG ON"), and a
     * "#" in free text can't start another command. When Telegram can't be used (not signed in, the senior's
     * number not on Telegram) the command goes by SMS instead.
     */
    fun sendCommand(command: String) {
        val withPin = CommandFormat.build(command, state.pin)
        if (withPin == null) {
            Log.w("SeniorenViewModel", "not a command (must start with #): ignored")
            return
        }
        // The launcher ignores, without replying, more than MAX_PER_HOUR command messages an hour.
        val limit = if (encrypted) CommandFormat.MAX_ENCRYPTED_PER_HOUR else CommandFormat.MAX_PER_HOUR
        if (!countCommand(limit)) {
            Toast.makeText(appContext, appContext.getString(R.string.rate_limited, limit), Toast.LENGTH_LONG).show()
            return
        }
        val trimmed = command.trim()
        if (trimmed.uppercase().startsWith("#PIN ")) pendingNewPin = trimmed.substringAfter(" ").trim()
        Log.d("SeniorenViewModel", "Sending command: ${trimmed.substringBefore(' ')}")
        if (trimmed.uppercase().startsWith("#WAAR")) prefs.edit().putLong(LOCATION_ASKED, System.currentTimeMillis()).apply()
        state = state.copy(isSyncing = true)
        transmit(SecureLink.seal(appContext, withPin) ?: withPin) { sendFailed(trimmed) }
    }

    /** Sends [text] on the chosen channel; [onFailed] when it surely didn't go. */
    private fun transmit(text: String, onFailed: () -> Unit) {
        if (state.channel != Channel.TELEGRAM || !NannyTelegram.isConfigured) {
            smsSender.sendSms(state.phoneNumber, text, onFailed)
            return
        }
        val number = state.phoneNumber
        viewModelScope.launch {
            when (NannyTelegram.sendToSenior(text)) {
                TgSend.SENT -> Unit
                // Handed to Telegram, which keeps trying: sending it by SMS too could run it twice.
                TgSend.PENDING -> toast(R.string.tg_pending)
                TgSend.NOT_READY, TgSend.SENIOR_NOT_FOUND -> {
                    toast(R.string.tg_fallback_sms)
                    smsSender.sendSms(number, text, onFailed)
                }
            }
        }
    }

    // ---- encrypted commands

    private var connecting: Job? = null

    /** From what is stored, not from what the screen shows: while connecting anew the old connection stays in use, never readable commands. */
    private val encrypted get() = SecureLink.load(appContext).isEncrypted

    /** Asks the launcher to connect; it needs the helper PIN. The rest happens when its answers come in ([onReply]). */
    fun connect() {
        if (state.phoneNumber.isBlank() || state.pin.length != 4) return
        countCommand(Int.MAX_VALUE)
        state = state.copy(link = Link(Link.Status.CONNECTING))
        transmit(SecureLink.begin(appContext, state.pin)) { connectingFailed() }
        connecting?.cancel()
        connecting = viewModelScope.launch {
            delay(CONNECT_TIMEOUT_MS)
            // The keys are kept: an SMS that comes even later still completes it.
            if (state.link.status == Link.Status.CONNECTING) showFailed()
        }
    }

    private fun connectingFailed() {
        connecting?.cancel()
        SecureLink.cancel(appContext)
        showFailed()
    }

    private fun showFailed() {
        state = state.copy(link = SecureLink.load(appContext).takeIf { it.isEncrypted } ?: Link(Link.Status.FAILED))
    }

    /** Commands are readable again; the launcher takes both. */
    fun stopEncrypting() {
        connecting?.cancel()
        SecureLink.forget(appContext)
        state = state.copy(link = Link())
    }

    /**
     * A message from the senior's phone. The sender of an SMS can be faked, so once commands are encrypted only
     * encrypted answers count (and Telegram's, which vouches for the sender). Before that, a position by SMS is
     * believed only shortly after it was asked for, and is shown as not confirmed.
     */
    fun onReply(body: String, sentAt: Long, overTelegram: Boolean) {
        val text = body.trim().removePrefix(NannyTelegram.REPLY_PREFIX).trim()
        when (val message = SecureLink.receive(appContext, text)) {
            is SecureLink.Incoming.Send -> { countCommand(Int.MAX_VALUE); transmit(message.text) { connectingFailed() }; return }
            is SecureLink.Incoming.Reply -> { linked(); handleIncomingSms(message.text, sentAt); return }
            SecureLink.Incoming.Connected -> { linked(); toast(R.string.encrypt_on); return }
            SecureLink.Incoming.Lost -> {
                if (state.link.status == Link.Status.CONNECTING) connectingFailed() else state = state.copy(isSyncing = false, link = SecureLink.load(appContext))
                return
            }
            SecureLink.Incoming.Refused -> return
            null -> Unit
        }
        if (state.link.status == Link.Status.CONNECTING && text.startsWith("🔒")) connectingFailed() // the reason is shown as the last reply
        if (overTelegram) { handleIncomingSms(body, sentAt); return }
        if (encrypted) {
            // The launcher tells every SOS contact in readable text that the PIN was changed. Only that is taken from it, not the text.
            if (PinChangedNotice.isNotice(text)) { PinChangedNotice.handle(appContext); state = state.copy(pinOutdated = true) }
            return
        }
        val asked = System.currentTimeMillis() - prefs.getLong(LOCATION_ASKED, 0L) in 0..LOCATION_ANSWER_MS
        handleIncomingSms(body, sentAt, confirmed = false, withLocation = asked)
    }

    private fun linked() {
        connecting?.cancel()
        state = state.copy(link = SecureLink.load(appContext))
    }

    private companion object {
        const val LOCATION_ASKED = "location_asked"
        const val LOCATION_ANSWER_MS = 60 * 60 * 1000L
        const val CONNECT_TIMEOUT_MS = 3 * 60 * 1000L
    }

    /** The SMS with [command] was not sent: no reply will come, so stop waiting for one. */
    private fun sendFailed(command: String) {
        if (command.uppercase().startsWith("#PIN ")) pendingNewPin = null
        state = state.copy(isSyncing = false)
    }

    /** Counts a command message in the last hour (kept across restarts); false when the launcher's [limit] is reached. */
    private fun countCommand(limit: Int): Boolean {
        val now = System.currentTimeMillis()
        val hour = 60 * 60 * 1000L
        val recent = (prefs.getString("command_times", "") ?: "").split(',')
            .mapNotNull { it.toLongOrNull() }.filter { now - it in 0 until hour }
        if (recent.size >= limit) return false
        prefs.edit().putString("command_times", (recent + now).joinToString(",")).apply()
        return true
    }

    private fun toast(resId: Int) = Toast.makeText(appContext, resId, Toast.LENGTH_SHORT).show()

    /** True when an SMS comes from the senior's phone (other senders must not change what the app shows). */
    fun isFromSenior(sender: String?): Boolean =
        PhoneMatch.same(appContext, sender, state.phoneNumber)

    /** A reply from the senior's launcher, by SMS or Telegram, that was sent at [sentAt]: it can arrive much later. */
    /**
     * The settings in #STATUS and in the reply to the command that changes one, a line each: "🎵 Media: 5/15",
     * "🔆 Brightness: 4/10", "⚙️ Brightness and screen timeout: ✅" (🚫: not allowed on that phone), "🔠 Text size: 3/5", "🩹 Fall detection: ✅ on, 30 s" (⚠️: on but not working),
     * "📨 Battery SMS: ✅ on", "🏠 Home locked: 🚫 off". The words are in the senior's language.
     */
    private fun withReportedSettings(state: SeniorState, lines: List<String>): SeniorState {
        var s = state
        for (line in lines.map { it.removePrefix("✅").trim() }) {
            val level = Regex(":\\s*(\\d+)/(\\d+)$").find(line)?.destructured?.let { (value, max) -> value.toInt() to max.toInt() }?.takeIf { it.second > 0 }
            val on = when { ": ✅" in line -> true; ": 🚫" in line -> false; else -> null }
            when {
                line.startsWith("🎵") -> level?.let { (value, max) -> s = s.copy(mediaVolumeLevel = Math.round(value * 10f / max).coerceIn(0, 10)) }
                line.startsWith("🔆") -> level?.let { s = s.copy(brightnessLevel = it.first.coerceIn(1, 10), brightnessReports = s.brightnessReports + 1) }
                line.startsWith("⚙") -> on?.let { s = s.copy(displayAllowed = it) }
                line.startsWith("🔠") -> level?.let { s = s.copy(textSizeLevel = it.first.coerceIn(1, 5)) }
                line.startsWith("🩹") -> {
                    val fall = if (": ⚠" in line) FallDetection.NOT_WORKING else on?.let { if (it) FallDetection.ON else FallDetection.OFF }
                    if (fall != null) s = s.copy(fallDetection = fall, fallSeconds = Regex(", (\\d+) s").find(line)?.groupValues?.get(1)?.toInt() ?: s.fallSeconds)
                }
                line.startsWith("📨") -> on?.let { s = s.copy(batterySms = it) }
                line.startsWith("🏠") -> on?.let { s = s.copy(homeLocked = it) }
            }
        }
        // It worked, so it is allowed now
        if (lines.any { it.startsWith("✅") && "🔆" in it }) s = s.copy(displayAllowed = true)
        return s
    }

    fun handleIncomingSms(body: String, sentAt: Long = System.currentTimeMillis(), confirmed: Boolean = true, withLocation: Boolean = true) {
        // Never the text or what is read from it in the log: it can hold the senior's location or calls.
        Log.d("SeniorenViewModel", "Handling a reply (${body.length} chars)")
        var newState = state.copy(isSyncing = false)
        
        // Verwijder de "Sionro Remote:" prefix als die er is
        val cleanBody = if (body.startsWith("Sionro Remote:")) {
            body.substringAfter("Sionro Remote:").trim()
        } else {
            body.trim()
        }

        // The launcher replies in the senior's phone language; lines are recognised by the emoji they start with
        // (🔑 PIN changed, 🔒 PIN problem, ⬆️ upgrade, 📅 agenda, ⏰ alarms, 📶 network, ☎️ last call, 🛡️ privacy,
        // ℹ️/💾 info). The Dutch words are for launchers older than 1.3.2.
        val lines = cleanBody.lines().map { it.trim() }
        fun section(marker: String) = lines.indexOfFirst { it.startsWith(marker) }.takeIf { it >= 0 }
        val timeItem = Regex("^\\d{1,2}:\\d{2}")

        // The PIN was changed on the senior's phone itself: the stored one is out of date (the new PIN is not sent).
        if (com.example.seniorenbeheerder.sms.PinChangedNotice.isNotice(cleanBody)) {
            pendingNewPin = null
            com.example.seniorenbeheerder.sms.PinChangedNotice.handle(appContext)
            newState = newState.copy(pinOutdated = true)
        } else
        // PIN and upgrade replies from the launcher
        if (cleanBody.contains("PIN gewijzigd") || section("🔑") != null) {
            pendingNewPin?.let { updatePin(it); newState = newState.copy(pin = it) }
            pendingNewPin = null
        }
        val statusLines = cleanBody.lines().map { it.trim() }.filter { line ->
            line.startsWith("🔒") || line.startsWith("🔑") || line.startsWith("⬆️") || line.startsWith("⏳") ||
                line.contains("PIN") || line.contains("Upgrade") || line.contains("Bijgewerkt") ||
                line.contains("nieuwste versie")
        }
        if (statusLines.isNotEmpty()) newState = newState.copy(remoteStatus = statusLines.joinToString("\n"))

        // Reset check
        if (cleanBody == "Locatie:") {
            newState = newState.copy(latitude = null, longitude = null, locationSentAt = null)
        }

        // 1. Batterij, Volume en Stilte (kunnen in elk bericht zitten)
        if (cleanBody.contains("🔋")) {
            val battery = cleanBody.substringAfter("🔋").trim().substringBefore("%").trim().toIntOrNull()
            if (battery != null) newState = newState.copy(batteryLevel = battery)
        }
        // "🔊 Volume: 5/15" (🔕 when the ringer is silent), the word in any language. The phone reports its own
        // scale (often 7 or 15 steps); #VOLUME takes 0-10, so the app shows and sets 0-10.
        Regex("(?:🔊|🔕)\\D*(\\d+)\\s*/\\s*(\\d+)").find(cleanBody)?.let { m ->
            val level = m.groupValues[1].toIntOrNull() ?: return@let
            val max = m.groupValues[2].toIntOrNull()?.takeIf { it > 0 } ?: return@let
            val volume = Math.round(level * 10f / max).coerceIn(0, 10)
            newState = newState.copy(volumeLevel = volume, isSilentMode = cleanBody.contains("🔕"))
        }
        if (cleanBody.contains("🔕 Stil:")) {
            val silent = cleanBody.contains("🔕 Stil: JA")
            newState = newState.copy(isSilentMode = silent)
        }

        newState = withReportedSettings(newState, lines)

        // 2. Locatie en Coördinaten
        if (withLocation) if (cleanBody.contains("maps.google.com") || cleanBody.contains("google.com/maps") || cleanBody.contains("query=") || cleanBody.contains("📍 Locatie:")) {
            Log.d("SeniorenViewModel", "Processing Location SMS")
            
            // Probeer coördinaten te extraheren (bijv. 51.0441737,3.7436598 of query=51.044,3.743)
            val coordsPattern = Regex("([-+]?\\d+\\.\\d+),([-+]?\\d+\\.\\d+)")
            val match = coordsPattern.find(cleanBody)
            if (match != null) {
                val lat = match.groupValues[1].toDoubleOrNull()
                val lon = match.groupValues[2].toDoubleOrNull()
                if (lat != null && lon != null) {
                    newState = newState.copy(latitude = lat, longitude = lon, locationSentAt = sentAt.coerceAtMost(System.currentTimeMillis()), locationConfirmed = confirmed)
                }
            }

            if (cleanBody.startsWith("1&query=")) {
                val currentUrl = state.lastLocationUrl ?: ""
                newState = newState.copy(lastLocationUrl = currentUrl + cleanBody)
            } else {
                val url = cleanBody.split(" ").find { it.contains("http") } ?: cleanBody
                newState = newState.copy(lastLocationUrl = url)
            }
        }

        // 3. Privacy Status
        val privacyAt = section("🛡️")
        if (privacyAt != null) {
            newState = newState.copy(privacyReport = lines.drop(privacyAt + 1).takeWhile { it.startsWith("📍") || it.startsWith("📩") || it.startsWith("📞") }.joinToString("\n"))
        } else if (cleanBody.startsWith("Privacy Status:") || cleanBody.contains("GPS:") || cleanBody.contains("Permissions:")) {
            Log.d("SeniorenViewModel", "Processing Privacy SMS")
            newState = newState.copy(privacyReport = cleanBody.removePrefix("Privacy Status:").trim())
        }

        // 4. Systeem Info
        val infoAt = section("ℹ️")
        if (infoAt != null) {
            newState = newState.copy(systemInfo = lines.drop(infoAt + 1).takeWhile { it.startsWith("🔋") || it.startsWith("💾") || it.startsWith("📱") }.joinToString("\n"))
        } else if (cleanBody.startsWith("Info:") || cleanBody.contains("Android:") || cleanBody.contains("Storage:")) {
            Log.d("SeniorenViewModel", "Processing System Info SMS")
            newState = newState.copy(systemInfo = cleanBody.removePrefix("Info:").trim())
        }

        // 5. Agenda en Wekkers
        val listAt = section("📅") ?: section("⏰")
        if (listAt != null) {
            // "📅 Today's appointments:" then "14:00: Doctor" lines; one line only = nothing planned
            newState = newState.copy(agendaToday = lines.drop(listAt + 1).takeWhile { timeItem.containsMatchIn(it) })
        } else if (cleanBody.startsWith("Agenda:") || cleanBody.contains("Afspraken:") || cleanBody.contains("Wekkers:")) {
            Log.d("SeniorenViewModel", "Processing Agenda/Wekkers SMS")
            val items = cleanBody.substringAfter(":").trim()
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            newState = newState.copy(agendaToday = items)
        }

        // 6. Netwerk Status
        section("📶")?.let { newState = newState.copy(systemInfo = "${res.getString(R.string.network_status_header)}\n${lines[it].removePrefix("📶").trim()}") }
        if (cleanBody.startsWith("Netwerk:") || cleanBody.contains("Provider:")) {
            Log.d("SeniorenViewModel", "Processing Network Status SMS")
            newState = newState.copy(systemInfo = "${res.getString(R.string.network_status_header)}\n$cleanBody")
        }

        // 7. Oproep Details
        section("☎️")?.let { newState = newState.copy(systemInfo = "${res.getString(R.string.call_details_header)}\n${lines[it].removePrefix("☎️").trim()}") }
        if (cleanBody.startsWith("Oproep:") || cleanBody.contains("Laatste oproep:")) {
            Log.d("SeniorenViewModel", "Processing Call Details SMS")
            newState = newState.copy(systemInfo = "${res.getString(R.string.call_details_header)}\n$cleanBody")
        }

        // 8. Lege Agenda meldingen
        if (cleanBody.contains("Geen afspraken vandaag") || cleanBody.contains("Geen wekkers")) {
            Log.d("SeniorenViewModel", "Processing Empty Agenda SMS")
            newState = newState.copy(agendaToday = emptyList())
        }

        state = newState
    }
}
