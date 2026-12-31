package com.example.seniorenbeheerder.secure

import android.content.Context
import android.util.Log
import com.example.seniorenbeheerder.data.Seniors
import com.example.seniorenbeheerder.data.Seniors.key
import org.json.JSONObject

/** Whether commands to the senior's phone are encrypted. [code] is the same on both phones when nobody is in between. */
data class Link(val status: Status = Status.OFF, val code: String = "") {
    enum class Status {
        OFF, CONNECTING, ON,
        /** The launcher says it doesn't know the connection. Commands stay encrypted: that message could be a fake. */
        LOST,
        FAILED
    }
    val isEncrypted get() = status == Status.ON || status == Status.LOST
}

/**
 * The encrypted connection with the launcher of each senior ([Seniors] gives them their number): [PairCrypto] tells how it works. Kept in private settings that
 * are not backed up. Only makes and reads the messages; the view model sends them.
 */
object SecureLink {
    private const val TAG = "SecureLink"
    internal const val PREFS = "secure_link"

    sealed interface Incoming {
        /** The launcher's key came: [text] is the answer to send. */
        class Send(val text: String) : Incoming
        /** What the launcher really said. */
        class Reply(val text: String) : Incoming
        object Connected : Incoming
        object Lost : Incoming
        /** Not from the launcher, or received before. */
        object Refused : Incoming
    }

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun read(c: Context, name: String) = prefs(c).getString(name, null)?.let { JSONObject(it) }
    private fun write(c: Context, name: String, o: JSONObject?) { prefs(c).edit().apply { if (o == null) remove(name) else putString(name, o.toString()) }.commit() }
    private fun JSONObject.bytes(name: String) = PairCrypto.decode(getString(name))!!

    fun load(c: Context, senior: Int): Link = read(c, key("link", senior))?.let { Link(if (it.optBoolean("lost")) Link.Status.LOST else Link.Status.ON, it.getString("code")) } ?: Link()

    /** Step 1: a new key pair; returns the message to send. [pin] goes along, sealed, in step 3. An older connection stays until the new one works. */
    @Synchronized
    fun begin(c: Context, senior: Int, pin: String): String {
        val own = PairCrypto.newKeyPair()
        write(c, key("pending", senior), JSONObject().put("private", PairCrypto.encode(own.privateKey)).put("public", PairCrypto.encode(own.publicKey)).put("pin", pin))
        return PairCrypto.keyMessage()
    }

    /** Gives up connecting. */
    @Synchronized
    fun cancel(c: Context, senior: Int) = write(c, key("pending", senior), null)

    /** Back to readable commands. */
    @Synchronized
    fun forget(c: Context, senior: Int) { prefs(c).edit().remove(key("link", senior)).remove(key("pending", senior)).commit() }

    /** The command as it is sent; null when commands aren't encrypted. */
    @Synchronized
    fun seal(c: Context, senior: Int, command: String): String? {
        val link = read(c, key("link", senior)) ?: return null
        val number = PairCrypto.nextNumber(link.getLong("last"))
        write(c, key("link", senior), link.put("last", number))
        return PairCrypto.sealedMessage(PairCrypto.seal(link.bytes("out"), link.getString("id"), number, command))
    }

    /** What a message from the senior's phone ([text], without "Sionro Remote:") means here; null when it is an ordinary one. */
    @Synchronized
    fun receive(c: Context, senior: Int, text: String): Incoming? {
        val pending = read(c, key("pending", senior))
        if (text == PairCrypto.UNKNOWN) {
            val link = read(c, key("link", senior)) ?: return Incoming.Refused.takeIf { pending == null } ?: Incoming.Lost
            write(c, key("link", senior), link.put("lost", true))
            return Incoming.Lost
        }
        PairCrypto.sealedPayload(text)?.let { return open(c, senior, it, pending) }
        val launcher = PairCrypto.keyPayload(text) ?: return null
        // One key per attempt: a second one is not from the launcher.
        if (pending == null || pending.has("id")) return Incoming.Refused
        val public = pending.bytes("public")
        val keys = PairCrypto.agree(pending.bytes("private"), launcher, nannyPublic = public, launcherPublic = launcher) ?: return Incoming.Refused
        val number = PairCrypto.nextNumber(0)
        val pin = pending.getString("pin")
        write(c, key("pending", senior), JSONObject().put("id", keys.id).put("code", keys.code).put("last", number).put("seen", "")
            .put("out", PairCrypto.encode(keys.toLauncher)).put("in", PairCrypto.encode(keys.toNanny)))
        return Incoming.Send(PairCrypto.keyMessage(public + PairCrypto.seal(keys.toLauncher, keys.id, number, pin)))
    }

    private fun open(c: Context, senior: Int, sealed: ByteArray, pending: JSONObject?): Incoming {
        val id = PairCrypto.idOf(sealed) ?: return Incoming.Refused
        val name = when (id) {
            pending?.optString("id") -> "pending"
            read(c, key("link", senior))?.optString("id") -> "link"
            else -> return Incoming.Refused
        }
        val link = read(c, key(name, senior))!!
        val opened = PairCrypto.open(link.bytes("in"), sealed) ?: run { Log.w(TAG, "a reply that is not from the launcher, ignored"); return Incoming.Refused }
        val received = PairCrypto.Received(link.getString("seen").split(',').mapNotNull { it.toLongOrNull() })
        if (!received.accept(opened.number)) { Log.w(TAG, "a reply that was received before, ignored"); return Incoming.Refused }
        link.put("seen", received.numbers().joinToString(",")).remove("lost")
        write(c, key("link", senior), link)
        if (name == "pending") write(c, key("pending", senior), null)
        return if (opened.text == PairCrypto.CONFIRMED) Incoming.Connected else Incoming.Reply(opened.text)
    }
}
