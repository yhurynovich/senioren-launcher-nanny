package com.example.seniorenbeheerder.data

data class SeniorState(
    val phoneNumber: String = "",
    val batteryLevel: Int = 0,
    val isWifiEnabled: Boolean = false,
    val volumeLevel: Int = 0,
    val mediaVolumeLevel: Int = 0,
    val brightnessLevel: Int = 5,
    val isBluetoothEnabled: Boolean = false,
    val isSilentMode: Boolean = false,
    val lastLocationUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSyncing: Boolean = false,
    val antiScamEnabled: Boolean = false,
    val settingsLocked: Boolean = false,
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
    val channel: Channel = Channel.SMS
)

/** The way commands reach the senior's phone. */
enum class Channel { SMS, TELEGRAM }
