package com.example.seniorenbeheerder

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seniorenbeheerder.data.Channel
import com.example.seniorenbeheerder.data.PhoneMatch
import com.example.seniorenbeheerder.data.Senior
import com.example.seniorenbeheerder.data.SeniorState
import com.example.seniorenbeheerder.data.Seniors
import com.example.seniorenbeheerder.sms.PinChangedNotice
import com.example.seniorenbeheerder.telegram.NannyTelegram
import com.example.seniorenbeheerder.update.UpdateCheckWorker
import com.example.seniorenbeheerder.update.UpdateChecker
import com.example.seniorenbeheerder.update.UpdateStatus
import kotlinx.coroutines.launch
import java.io.File

/** All seniors, each with their own [SeniorSession]; the screens show and command [current]. */
class SeniorenViewModel(context: Context) : ViewModel() {
    private val appContext = context.applicationContext
    private val prefs = Seniors.prefs(appContext)

    private val sessions = mutableStateListOf<SeniorSession>().apply { addAll(Seniors.ids(appContext).map { SeniorSession(appContext, it, viewModelScope) }) }
    private var currentId by mutableIntStateOf(Seniors.current(appContext))
    private val current: SeniorSession get() = sessions.firstOrNull { it.id == currentId } ?: sessions.first()

    /** The senior on the screen. */
    val state: SeniorState get() = current.state
    val shownId get() = current.id
    val seniors: List<Senior> get() = sessions.map { it.senior }

    var isPrivacyAccepted by mutableStateOf(prefs.getBoolean("privacy_accepted", false))
        private set

    /** Whether a newer Nanny is on GitHub (Settings shows it). */
    var updateStatus by mutableStateOf<UpdateStatus>(UpdateStatus.Idle)
        private set

    init {
        // Launcher replies over Telegram are the same texts as by SMS.
        NannyTelegram.onSeniorReply = { digits, body, sentAt ->
            sessions.firstOrNull { NannyTelegram.digitsOf(appContext, it.state.phoneNumber) == digits }?.onReply(body, sentAt, overTelegram = true)
        }
        if (NannyTelegram.isConfigured) {
            NannyTelegram.start(appContext)
            tellTelegram()
        }
        if (isPrivacyAccepted) startUpdateChecks()
    }

    private fun tellTelegram() {
        if (NannyTelegram.isConfigured) NannyTelegram.setSeniorPhones(appContext, sessions.map { it.state.phoneNumber })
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
        isPrivacyAccepted = true
        prefs.edit().putBoolean("privacy_accepted", true).apply()
        startUpdateChecks()
    }

    // ---- the list of seniors

    fun show(id: Int) {
        if (sessions.none { it.id == id }) return
        currentId = id
        Seniors.setCurrent(appContext, id)
    }

    /** Whether another senior than [except] has this number: a reply could then belong to either. */
    fun isTaken(number: String, except: Int?) = sessions.any { it.id != except && PhoneMatch.same(appContext, it.state.phoneNumber, number) }

    /** Adds a senior ([id] null) or changes one; a new one is shown right away. */
    fun saveSenior(id: Int?, name: String, number: String, photo: String?) {
        if (number.isBlank() || isTaken(number, id)) return
        val session = sessions.firstOrNull { it.id == id } ?: SeniorSession(appContext, Seniors.add(appContext), viewModelScope).also { sessions += it }
        session.updateName(name)
        session.updatePhoto(photo)
        if (number.trim() != session.state.phoneNumber) session.updatePhoneNumber(number.trim())
        if (id == null) show(session.id)
        tellTelegram()
    }

    fun removeSenior(id: Int) {
        val session = sessions.firstOrNull { it.id == id } ?: return
        if (sessions.size < 2) return
        session.stopEncrypting()
        PinChangedNotice.clear(appContext, id)
        Seniors.remove(appContext, id)
        sessions.remove(session)
        show(current.id)
        tellTelegram()
    }

    /** One #STATUS to every phone, for the overview. */
    fun askAll() = sessions.filter { it.state.phoneNumber.isNotBlank() }.forEach { it.sendCommand("#STATUS") }

    // ---- the senior on the screen

    fun updatePhoneNumber(number: String) { current.updatePhoneNumber(number); tellTelegram() }
    fun updateChannel(channel: Channel) = current.updateChannel(channel)
    fun updatePin(pin: String) = current.updatePin(pin)
    fun sendCommand(command: String) = current.sendCommand(command)
    fun sendContactPhoto(contact: Long, file: File, width: Int, height: Int) = current.sendContactPhoto(contact, file, width, height)
    fun connect() = current.connect()
    fun stopEncrypting() = current.stopEncrypting()
    fun handleIncomingSms(body: String, sentAt: Long = System.currentTimeMillis()) = current.handleIncomingSms(body, sentAt)

    // ---- answers

    /** An SMS: for the senior whose number it came from, also when another one is on the screen; ignored from anybody else. */
    fun onSms(sender: String?, body: String, sentAt: Long) {
        sessions.firstOrNull { PhoneMatch.same(appContext, sender, it.state.phoneNumber) }?.onReply(body, sentAt, overTelegram = false)
    }
}
