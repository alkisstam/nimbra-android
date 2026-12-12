package com.riangle.nimbra.background

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.riangle.nimbra.BuildConfig
import java.net.HttpURLConnection
import java.net.URI
import java.security.SecureRandom
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * Anonymous usage counts, as on the Mac and iOS (`UsageCounts.swift`): how many Android
 * phones open Nimbra each day, and how often it is opened.
 *
 * Each time Nimbra comes to the front, it sends one event to PostHog (EU) with the app's
 * version, the system (`android`, as the others are `macos`, `windows`, `linux` and `ios`) and
 * its major version, and whether this is the first open on this device today. Nothing else:
 * no ID that lasts beyond the one event, no address, nothing about accounts or mail. The
 * event's `distinct_id` is random every time and PostHog keeps no person profile for it, so
 * two opens cannot be linked. Daily users are the events marked `first_today`; opens are all
 * of them.
 *
 * Only release builds made with `NIMBRA_POSTHOG_KEY` send anything, never debug builds or
 * tests, and never when the switch ([isOn]) is off.
 */
class UsageCounts(
    private val key: String,
    private val preferences: SharedPreferences,
    private val appVersion: String,
    private val osVersion: String = Build.VERSION.RELEASE.substringBefore('.'),
    private val today: () -> LocalDate = { LocalDate.now() },
    /** Best effort: offline or refused, the open is simply not counted. */
    private val send: suspend (String) -> Unit = ::post,
) {
    /** Settings › Privacy & Security › Anonymous usage counts: on unless turned off. */
    var isOn: Boolean
        get() = preferences.getBoolean(ON_KEY, true)
        set(value) = preferences.edit().putBoolean(ON_KEY, value).apply()

    /** Counts this open. Does nothing when counting is off or not built in. */
    suspend fun opened() {
        val key = key.trim()
        if (!key.startsWith("phc_") || !isOn) return
        send(event(key, randomId(), firstToday(), appVersion, osVersion))
    }

    /** Whether this is the first open today on this device, noting today as seen. */
    fun firstToday(): Boolean {
        val day = today().toString()
        if (preferences.getString(LAST_OPENED_KEY, null) == day) return false
        preferences.edit().putString(LAST_OPENED_KEY, day).apply()
        return true
    }

    companion object {
        /** PostHog's capture endpoint for the EU region. */
        const val ENDPOINT = "https://eu.i.posthog.com/i/v0/e/"
        /** The system, as the events name it. */
        const val OS = "android"
        const val ON_KEY = "usageCounts"
        /** The day of the last open (`yyyy-MM-dd`, local), kept on the device and never sent. */
        const val LAST_OPENED_KEY = "usageLastOpened"

        /** This build's: the key it was made with (none in debug builds). */
        fun live(context: Context) = UsageCounts(
            key = BuildConfig.POSTHOG_KEY,
            preferences = context.getSharedPreferences("usage", Context.MODE_PRIVATE),
            appVersion = BuildConfig.VERSION_NAME,
        )

        /** The event sent, and all of it. */
        fun event(key: String, distinctId: String, firstToday: Boolean, appVersion: String, osVersion: String): String =
            Json.encodeToString(
                kotlinx.serialization.json.JsonObject.serializer(),
                buildJsonObject {
                    put("api_key", key)
                    put("event", "app_opened")
                    put("distinct_id", distinctId)
                    putJsonObject("properties") {
                        put("\$process_person_profile", false)
                        put("\$geoip_disable", true)
                        put("first_today", firstToday)
                        put("app_version", appVersion)
                        put("os", OS)
                        put("os_version", osVersion)
                    }
                },
            )

        /** 16 random bytes as hex, new for every event. */
        private fun randomId(): String =
            ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }

        private suspend fun post(body: String) = withContext(Dispatchers.IO) {
            try {
                val connection = URI(ENDPOINT).toURL().openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                connection.doOutput = true
                connection.useCaches = false
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray()) }
                connection.responseCode
                connection.disconnect()
            } catch (_: Exception) {
            }
        }
    }
}
