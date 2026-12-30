package com.example.seniorenbeheerder.data

data class SeniorState(
    val phoneNumber: String = "",
    /** null until the senior's phone has reported it (also [volumeLevel]). */
    val batteryLevel: Int? = null,
    val volumeLevel: Int? = null,
    val mediaVolumeLevel: Int = 0,
    val brightnessLevel: Int = 5,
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
    val isPrivacyAccepted: Boolean = false,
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

/** The way commands reach the senior's phone. */
enum class Channel { SMS, TELEGRAM }
