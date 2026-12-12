package com.riangle.nimbra.background

import android.content.SharedPreferences
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageCountsTest {
    /** SharedPreferences in memory (the JVM has no Android). */
    private class Prefs : SharedPreferences {
        val values = mutableMapOf<String, Any?>()
        override fun getAll() = values
        override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue
        override fun getStringSet(key: String, defValues: MutableSet<String>?) = defValues
        override fun getInt(key: String, defValue: Int) = defValue
        override fun getLong(key: String, defValue: Long) = defValue
        override fun getFloat(key: String, defValue: Float) = defValue
        override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue
        override fun contains(key: String) = key in values
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            override fun putString(key: String, value: String?) = apply { values[key] = value }
            override fun putStringSet(key: String, values: MutableSet<String>?) = this
            override fun putInt(key: String, value: Int) = this
            override fun putLong(key: String, value: Long) = this
            override fun putFloat(key: String, value: Float) = this
            override fun putBoolean(key: String, value: Boolean) = apply { values[key] = value }
            override fun remove(key: String) = apply { values.remove(key) }
            override fun clear() = apply { values.clear() }
            override fun commit() = true
            override fun apply() = Unit
        }
    }

    private val sent = mutableListOf<String>()
    private var day = LocalDate.of(2026, 12, 12)
    private val prefs = Prefs()
    private fun counts(key: String = "phc_test") =
        UsageCounts(key, prefs, appVersion = "0.1.0", osVersion = "16", today = { day }, send = { sent += it })

    @Test fun sendsTheEventAndNothingMore() = runTest {
        counts().opened()
        val event = Json.parseToJsonElement(sent.single()).jsonObject
        assertEquals(setOf("api_key", "event", "distinct_id", "properties"), event.keys)
        assertEquals("app_opened", event["event"]!!.jsonPrimitive.content)
        val properties = event["properties"]!!.jsonObject
        assertEquals(
            setOf("\$process_person_profile", "\$geoip_disable", "first_today", "app_version", "os", "os_version"),
            properties.keys,
        )
        assertEquals("android", properties["os"]!!.jsonPrimitive.content)
        assertEquals("16", properties["os_version"]!!.jsonPrimitive.content)
        assertEquals("false", properties["\$process_person_profile"]!!.jsonPrimitive.content)
        assertEquals("true", properties["\$geoip_disable"]!!.jsonPrimitive.content)
    }

    @Test fun aNewIdEveryTime() = runTest {
        counts().opened(); counts().opened()
        val ids = sent.map { Json.parseToJsonElement(it).jsonObject["distinct_id"]!!.jsonPrimitive.content }
        assertEquals(2, ids.toSet().size)
        assertTrue(ids.all { Regex("^[0-9a-f]{32}$").matches(it) })
    }

    @Test fun firstTodayOncePerDay() {
        val counts = counts()
        assertTrue(counts.firstToday())
        assertFalse(counts.firstToday())
        day = day.plusDays(1)
        assertTrue(counts.firstToday())
    }

    @Test fun nothingWithoutAKeyOrWhenOff() = runTest {
        counts(key = "").opened()
        val off = counts(); off.isOn = false; off.opened()
        assertTrue(sent.isEmpty())
    }
}
