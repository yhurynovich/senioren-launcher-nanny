package com.example.seniorenbeheerder.data

data class SeniorState(
    val name: String = "",
    /** A file of this app. */
    val photo: String? = null,
    val phoneNumber: String = "",
    /** null until the senior's phone has reported it, as all levels and settings below. */
    val batteryLevel: Int? = null,
    val volumeLevel: Int? = null,
    val mediaVolumeLevel: Int? = null,
    val brightnessLevel: Int? = null,
    /** Goes up with every brightness that is reported: also the same one, after a change that was refused. */
    val brightnessReports: Int = 0,
    /** False: the senior's phone doesn't let the launcher change the brightness and the screen timeout. */
    val displayAllowed: Boolean? = null,
    /** 1 (small) to 5 (huge). */
    val textSizeLevel: Int? = null,
    val fallDetection: FallDetection? = null,
    /** How long the senior has to answer after a fall. */
    val fallSeconds: Int? = null,
    val batterySms: Boolean? = null,
    val homeLocked: Boolean? = null,
    val isSilentMode: Boolean = false,
    val lastLocationUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** When the senior's phone sent this position (milliseconds). */
    val locationSentAt: Long? = null,
    /** False: it came as an unencrypted SMS, whose sender can be faked. */
    val locationConfirmed: Boolean = true,
    val isSyncing: Boolean = false,
    val privacyReport: String? = null,
    val systemInfo: String? = null,
    val agendaToday: List<String> = emptyList(),
    val lists: SeniorLists = SeniorLists(),
    /** When the senior's phone last answered (milliseconds). */
    val lastReplyAt: Long? = null,
    /** The last command was refused ("❌ …", "🔒 …"). */
    val problem: String? = null,
    /** What the senior's phone said to "Stop the SOS" ("🛑 …"). */
    val sosReply: String? = null,
    /** The helper PIN set on the senior's phone; put in front of every # command (the launcher requires it for changes). */
    val pin: String = "",
    /** The launcher said the PIN was changed on the senior's phone ("🔐 …"): [pin] is out of date until the helper enters the new one. */
    val pinOutdated: Boolean = false,
    /** Last reply about PIN, upgrade or a refused command ("🔒 …", "⬆️ …", "✅ Bijgewerkt …"). */
    val remoteStatus: String? = null,
    /** How commands are sent to the senior's phone. Replies are accepted on both channels. */
    val channel: Channel = Channel.SMS,
    val link: com.example.seniorenbeheerder.secure.Link = com.example.seniorenbeheerder.secure.Link()
)

/** [NOT_WORKING]: switched on, but the senior's phone doesn't allow it or it isn't running. */
enum class FallDetection { ON, OFF, NOT_WORKING }

/** The way commands reach the senior's phone. */
enum class Channel { SMS, TELEGRAM }
