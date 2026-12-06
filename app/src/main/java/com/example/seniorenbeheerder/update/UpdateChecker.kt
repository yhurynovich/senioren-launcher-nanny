package com.example.seniorenbeheerder.update

import com.example.seniorenbeheerder.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** A GitHub release newer than the installed app. [pageUrl] is its release page, where the APK is downloaded. */
data class Release(val version: String, val pageUrl: String)

/** What the Settings screen shows about app updates. */
sealed interface UpdateStatus {
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data object UpToDate : UpdateStatus
    data object Failed : UpdateStatus
    data class Available(val release: Release) : UpdateStatus
}

/**
 * Asks GitHub directly for the latest release of [REPO] (no server of our own in between).
 * Nothing is downloaded or installed here: the user gets the release page.
 */
object UpdateChecker {
    const val REPO = "yhurynovich/senioren-launcher-nanny"
    const val RELEASES_URL = "https://github.com/$REPO/releases/latest"

    /** The latest release when it is newer than this app and has an APK attached; null when up to date. Throws on network errors. */
    suspend fun newerRelease(): Release? = withContext(Dispatchers.IO) {
        val conn = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "SeniorenLauncherNanny/${BuildConfig.VERSION_NAME}")
            if (conn.responseCode != HttpURLConnection.HTTP_OK) throw IOException("HTTP ${conn.responseCode}")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val version = json.getString("tag_name").removePrefix("v").trim()
            val assets = json.optJSONArray("assets")
            // A release still being uploaded has no APK yet: not worth announcing.
            val hasApk = assets != null && (0 until assets.length()).any { assets.getJSONObject(it).optString("name").endsWith(".apk") }
            if (!hasApk || !isNewer(version, BuildConfig.VERSION_NAME)) return@withContext null
            Release(version, json.optString("html_url").ifBlank { RELEASES_URL })
        } finally {
            conn.disconnect()
        }
    }

    /** True when [remote] is a higher version than [local] ("1.10" > "1.9"); a different tag alone is not enough. */
    fun isNewer(remote: String, local: String): Boolean {
        fun parts(v: String) = v.trim().removePrefix("v").split('.', '-').map { p -> p.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val r = parts(remote)
        val l = parts(local)
        for (i in 0 until maxOf(r.size, l.size)) {
            val d = r.getOrElse(i) { 0 } - l.getOrElse(i) { 0 }
            if (d != 0) return d > 0
        }
        return false
    }
}
