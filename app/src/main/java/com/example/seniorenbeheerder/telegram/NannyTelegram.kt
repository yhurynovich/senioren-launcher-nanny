package com.example.seniorenbeheerder.telegram

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.seniorenbeheerder.BuildConfig
import com.example.seniorenbeheerder.data.PhoneMatch
import com.example.seniorenbeheerder.secure.PairCrypto
import io.github.up9cloud.td.JsonClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/** Where the caregiver is in the Telegram sign-in. */
sealed interface TgAuth {
    data object NotConfigured : TgAuth
    data object Loading : TgAuth
    data object WaitPhone : TgAuth
    data object WaitCode : TgAuth
    data object WaitPassword : TgAuth
    /** The number has no Telegram account: the caregiver must first sign up in the Telegram app. */
    data object NeedsRegistration : TgAuth
    data object Ready : TgAuth
    data class Failed(val message: String) : TgAuth
}

/** Whether the senior's phone number was found on Telegram. */
sealed interface TgSenior {
    data object Unknown : TgSenior
    data object Searching : TgSenior
    data class Found(val userId: Long, val name: String) : TgSenior
    data object NotFound : TgSenior
}

/** Outcome of sending a command over Telegram. */
enum class TgSend {
    /** On Telegram's server: the senior's launcher gets it. */
    SENT,
    /** Not signed in to Telegram, or Telegram refused the message: nothing was sent (the caller may use SMS). */
    NOT_READY,
    /** The senior's number has no Telegram account we can see: nothing was sent (the caller may use SMS). */
    SENIOR_NOT_FOUND,
    /** Handed to Telegram but not confirmed in time; it may still arrive, so don't send it again another way. */
    PENDING
}

/**
 * The caregiver's own Telegram account, through TDLib's JSON interface (libtdjson.so, as in the launcher).
 *
 * The Senioren Launcher runs remote commands that arrive as a private Telegram message from an SOS contact
 * (it checks the sender's Telegram account against the SOS numbers), with the same "#PIN #COMMAND" text and PIN
 * rules as by SMS, and replies in the same chat with "Sionro Remote: ...". So commands must come from the
 * caregiver's own account (a bot would not be an SOS contact); this object signs in to it, sends the command to
 * the senior's account (found by the senior's phone number) and hands the launcher's replies to [onSeniorReply].
 */
object NannyTelegram {
    private const val TAG = "NannyTelegram"
    /** Every reply of the launcher's remote commands starts with this. */
    const val REPLY_PREFIX = "Sionro Remote:"

    val isConfigured: Boolean get() = BuildConfig.TELEGRAM_API_ID != 0 && BuildConfig.TELEGRAM_API_HASH.isNotEmpty()

    private val _auth = MutableStateFlow<TgAuth>(if (isConfigured) TgAuth.Loading else TgAuth.NotConfigured)
    val auth: StateFlow<TgAuth> = _auth.asStateFlow()

    /** Last error of a sign-in step (e.g. a wrong code), cleared by the next step. */
    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    /** Every senior this phone looks after, by their number in international digits ("31612345678"). */
    private val _seniors = MutableStateFlow<Map<String, TgSenior>>(emptyMap())
    val seniors: StateFlow<Map<String, TgSenior>> = _seniors.asStateFlow()

    /** The digits of the number it came from, a launcher reply, and when it was sent (milliseconds). Called on the main thread. */
    @Volatile var onSeniorReply: ((String, String, Long) -> Unit)? = null
    /** Launcher replies that came before Telegram told whose they are: right after the start. */
    private val early = java.util.Collections.synchronizedList(mutableListOf<JSONObject>())

    private val callbacks = ConcurrentHashMap<Long, (JSONObject) -> Unit>()
    /** Temporary message id -> callback with the final id (null: failed), for sends we wait on. */
    private val pendingSends = ConcurrentHashMap<Long, (Long?) -> Unit>()
    private val extraCounter = AtomicLong(1)
    private val main = Handler(Looper.getMainLooper())

    @Volatile private var clientId = 0
    @Volatile private var started = false
    @Volatile private var receiver: Thread? = null
    @Volatile private var appContext: Context? = null

    private fun dbDir(ctx: Context) = File(ctx.noBackupFilesDir, "tdlib")

    @Synchronized
    fun start(ctx: Context) {
        if (!isConfigured) { _auth.value = TgAuth.NotConfigured; return }
        if (started) return
        appContext = ctx.applicationContext
        try {
            JsonClient.td_execute("""{"@type":"setLogVerbosityLevel","new_verbosity_level":1}""")
            clientId = JsonClient.td_create_client_id()
            started = true
            _auth.value = TgAuth.Loading
            if (receiver == null) {
                receiver = Thread({
                    while (true) {
                        try {
                            val raw = JsonClient.td_receive(30.0) ?: continue
                            handle(JSONObject(raw))
                        } catch (e: Exception) {
                            // Not the exception itself: a JSON error quotes the message it could not read.
                            Log.e(TAG, "receive failed: ${e.javaClass.simpleName}")
                        }
                    }
                }, "tdlib-receiver").apply { isDaemon = true; start() }
            }
            // Any request makes TDLib start and report its authorization state.
            send(obj("getOption").put("name", "version"))
        } catch (e: Throwable) {
            Log.e(TAG, "TDLib failed to start", e)
            started = false
            _auth.value = TgAuth.Failed(e.message ?: "TDLib")
        }
    }

    // ---- sign-in -------------------------------------------------------------------------

    fun submitPhone(phone: String) {
        _lastError.value = null
        send(obj("setAuthenticationPhoneNumber").put("phone_number", phone.filter { it.isDigit() }).put(
            "settings", obj("phoneNumberAuthenticationSettings")
                .put("allow_flash_call", false).put("allow_missed_call", false)
                .put("is_current_phone_number", true).put("allow_sms_retriever_api", false)
        ), errorHandler())
    }

    fun submitCode(code: String) {
        _lastError.value = null
        send(obj("checkAuthenticationCode").put("code", code.filter { it.isDigit() }), errorHandler())
    }

    fun submitPassword(password: String) {
        _lastError.value = null
        send(obj("checkAuthenticationPassword").put("password", password), errorHandler())
    }

    /** Signs out (and wipes TDLib's local data); also the way back from a sign-in step to the phone number. */
    fun logout() {
        _lastError.value = null
        send(obj("logOut"), errorHandler())
    }

    // ---- the senior ----------------------------------------------------------------------

    fun digitsOf(ctx: Context, number: String) = PhoneMatch.internationalDigits(ctx, number)

    /** The seniors' phone numbers as the caregiver typed them (local or international). New ones are looked up on Telegram. */
    fun setSeniorPhones(ctx: Context, numbers: List<String>) {
        val digits = numbers.map { digitsOf(ctx, it) }.filter { it.isNotEmpty() }
        _seniors.update { old -> digits.associateWith { old[it] ?: TgSenior.Unknown } }
        if (_auth.value is TgAuth.Ready) resolveUnknown()
    }

    /** Looks a senior up again (e.g. after they joined Telegram). */
    fun refreshSenior(ctx: Context, number: String) {
        if (_auth.value is TgAuth.Ready) resolveSenior(digitsOf(ctx, number))
    }

    private fun resolveUnknown() = _seniors.value.filterValues { it is TgSenior.Unknown }.keys.forEach { resolveSenior(it) }

    /** Not for somebody who was taken off the list meanwhile. */
    private fun setSenior(digits: String, senior: TgSenior) = _seniors.update { if (digits in it) it + (digits to senior) else it }

    private fun resolveSenior(digits: String, done: ((TgSenior) -> Unit)? = null) {
        if (digits.length < 6) { setSenior(digits, TgSenior.NotFound); done?.invoke(TgSenior.NotFound); return }
        setSenior(digits, TgSenior.Searching)
        send(obj("searchUserByPhoneNumber").put("phone_number", digits).put("only_local", false)) { u ->
            if (u.optString("@type") != "user") {
                Log.i(TAG, "senior not found on Telegram: ${u.optString("message")}")
                setSenior(digits, TgSenior.NotFound)
                done?.invoke(TgSenior.NotFound)
                return@send
            }
            val found = TgSenior.Found(u.getLong("id"), nameOf(u))
            // The private chat must exist before we can send to it (its id is the user id).
            send(obj("createPrivateChat").put("user_id", found.userId).put("force", false)) {
                setSenior(digits, found)
                done?.invoke(found)
                val waiting = synchronized(early) { early.filter { it.optLong("chat_id") == found.userId }.also { early.removeAll(it) } }
                waiting.forEach { onNewMessage(it) }
            }
        }
    }

    // ---- sending -------------------------------------------------------------------------

    /**
     * Sends [text] to the Telegram account of the senior with this [number] and waits until Telegram has it. A command carrying the
     * PIN is then deleted from the caregiver's side of the chat (the launcher deletes it on the senior's side),
     * so the PIN does not stay in the caregiver's Telegram history.
     */
    suspend fun sendToSenior(ctx: Context, number: String, text: String, timeoutMs: Long = 20_000): TgSend =
        send(digitsOf(ctx, number), text, obj("inputMessageText").put("text", obj("formattedText").put("text", text)), timeoutMs)

    /** The same with a picture; [text] is the command written under it. */
    suspend fun sendPhotoToSenior(ctx: Context, number: String, path: String, width: Int, height: Int, text: String): TgSend =
        send(digitsOf(ctx, number), text, photoMessage(path, width, height, text), 60_000)

    /** TDLib wants the file inside an inputPhoto, or it refuses the message. */
    internal fun photoMessage(path: String, width: Int, height: Int, text: String): JSONObject = obj("inputMessagePhoto")
        .put("photo", obj("inputPhoto").put("photo", obj("inputFileLocal").put("path", path)).put("width", width).put("height", height))
        .put("caption", obj("formattedText").put("text", text))

    private suspend fun send(digits: String, text: String, content: JSONObject, timeoutMs: Long): TgSend {
        // Just after the app starts TDLib is still connecting: give it a moment before falling back to SMS.
        if (_auth.value is TgAuth.Loading) withTimeoutOrNull(10_000) { auth.first { it !is TgAuth.Loading } }
        if (_auth.value !is TgAuth.Ready) return TgSend.NOT_READY
        val senior = (_seniors.value[digits] as? TgSenior.Found) ?: run {
            val r = CompletableDeferred<TgSenior>()
            resolveSenior(digits) { r.complete(it) }
            withTimeoutOrNull(10_000) { r.await() }
        } as? TgSenior.Found ?: return TgSend.SENIOR_NOT_FOUND

        val chatId = senior.userId
        // Encrypted ones go too: nobody can read them.
        val carriesPin = PIN_TOKEN.containsMatchIn(text) || PairCrypto.isMine(text)
        val result = CompletableDeferred<Boolean>()
        // Runs when Telegram has the message, also if that is after we stopped waiting.
        val onSent: (Long?) -> Unit = { id ->
            if (id != null && carriesPin) {
                send(obj("deleteMessages").put("chat_id", chatId).put("message_ids", JSONArray().put(id)).put("revoke", false))
            }
            result.complete(id != null)
        }
        send(obj("sendMessage").put("chat_id", chatId).put("input_message_content", content)) { r ->
            if (r.optString("@type") != "message") {
                Log.w(TAG, "send failed: ${r.optString("message")}")
                onSent(null); return@send
            }
            // No sending_state: already on the server (rare).
            if (r.optJSONObject("sending_state") == null) onSent(r.optLong("id"))
            else pendingSends[r.optLong("id")] = onSent
        }
        return when (withTimeoutOrNull(timeoutMs) { result.await() }) {
            true -> TgSend.SENT
            // Refused by Telegram: nothing will arrive, so SMS is safe.
            false -> TgSend.NOT_READY
            null -> TgSend.PENDING
        }
    }

    // ---- TDLib plumbing ------------------------------------------------------------------

    /** "#1234" (the helper PIN) in a command. */
    private val PIN_TOKEN = Regex("#\\d{4,8}(?=\\s|$|#)")

    private fun obj(type: String) = JSONObject().put("@type", type)

    private fun send(req: JSONObject, cb: ((JSONObject) -> Unit)? = null) {
        if (!started) { cb?.invoke(obj("error").put("message", "not started")); return }
        if (cb != null) {
            val id = extraCounter.getAndIncrement()
            callbacks[id] = cb
            req.put("@extra", id)
        }
        JsonClient.td_send(clientId, req.toString())
    }

    private fun errorHandler(): (JSONObject) -> Unit = { r ->
        _lastError.value = if (r.optString("@type") == "error") r.optString("message") else null
    }

    private fun nameOf(user: JSONObject): String =
        listOf(user.optString("first_name"), user.optString("last_name")).filter { it.isNotBlank() }.joinToString(" ")

    private fun handle(o: JSONObject) {
        val extra = o.optLong("@extra", 0L)
        if (extra != 0L) callbacks.remove(extra)?.invoke(o)
        when (o.optString("@type")) {
            "updateAuthorizationState" -> onAuth(o.getJSONObject("authorization_state"))
            "updateNewMessage" -> onNewMessage(o.getJSONObject("message"))
            "updateMessageSendSucceeded" ->
                pendingSends.remove(o.optLong("old_message_id"))?.invoke(o.getJSONObject("message").optLong("id"))
            "updateMessageSendFailed" -> pendingSends.remove(o.optLong("old_message_id"))?.invoke(null)
        }
    }

    private fun onAuth(s: JSONObject) {
        when (s.optString("@type")) {
            "authorizationStateWaitTdlibParameters" -> {
                val ctx = appContext ?: return
                val dir = dbDir(ctx)
                send(obj("setTdlibParameters")
                    .put("use_test_dc", false)
                    .put("database_directory", dir.absolutePath)
                    .put("files_directory", File(dir, "files").absolutePath)
                    .put("database_encryption_key", "")
                    .put("use_file_database", false)
                    .put("use_chat_info_database", true)
                    .put("use_message_database", false)
                    .put("use_secret_chats", false)
                    .put("api_id", BuildConfig.TELEGRAM_API_ID)
                    .put("api_hash", BuildConfig.TELEGRAM_API_HASH)
                    .put("system_language_code", Locale.getDefault().language)
                    .put("device_model", Build.MODEL)
                    .put("system_version", Build.VERSION.RELEASE)
                    .put("application_version", BuildConfig.VERSION_NAME)
                ) { r -> if (r.optString("@type") == "error") _auth.value = TgAuth.Failed(r.optString("message")) }
            }
            "authorizationStateWaitPhoneNumber" -> _auth.value = TgAuth.WaitPhone
            "authorizationStateWaitCode" -> _auth.value = TgAuth.WaitCode
            "authorizationStateWaitPassword" -> _auth.value = TgAuth.WaitPassword
            "authorizationStateWaitRegistration" -> _auth.value = TgAuth.NeedsRegistration
            "authorizationStateReady" -> {
                _lastError.value = null
                _auth.value = TgAuth.Ready
                resolveUnknown()
            }
            "authorizationStateClosed" -> {
                // Signed out: this client is gone. Start a fresh one so the caregiver can sign in again.
                started = false
                _seniors.update { all -> all.mapValues { TgSenior.Unknown } }
                early.clear()
                appContext?.let { main.post { start(it) } }
            }
        }
    }

    /** A launcher reply in the senior's private chat: handed to [onSeniorReply] and marked as read. */
    private fun onNewMessage(m: JSONObject) {
        if (m.optBoolean("is_outgoing")) return
        // A private chat has the number of the user.
        val chatId = m.optLong("chat_id")
        val sender = m.optJSONObject("sender_id")
        if (sender?.optString("@type") != "messageSenderUser" || sender.optLong("user_id") != chatId) return
        val content = m.optJSONObject("content") ?: return
        if (content.optString("@type") != "messageText") return
        val text = content.optJSONObject("text")?.optString("text").orEmpty()
        // Only the launcher's replies; ordinary messages from the senior are left for the Telegram app.
        if (!text.trimStart().startsWith(REPLY_PREFIX)) return
        val digits = _seniors.value.entries.firstOrNull { (it.value as? TgSenior.Found)?.userId == chatId }?.key
        if (digits == null) {
            if (_seniors.value.values.any { it is TgSenior.Unknown || it is TgSenior.Searching } && early.size < 100) early.add(m)
            return
        }
        // Read, so the caregiver's Telegram app doesn't notify about every reply.
        send(obj("viewMessages").put("chat_id", chatId).put("message_ids", JSONArray().put(m.optLong("id"))).put("force_read", true))
        // Replies that came while the app was closed are delivered at the next start, with their own date.
        val sentAt = m.optLong("date").takeIf { it > 0 }?.times(1000) ?: System.currentTimeMillis()
        main.post { onSeniorReply?.invoke(digits, text, sentAt) }
        if (PairCrypto.isMine(text.trimStart().removePrefix(REPLY_PREFIX)))
            send(obj("deleteMessages").put("chat_id", chatId).put("message_ids", JSONArray().put(m.optLong("id"))).put("revoke", false))
    }
}
