package com.riangle.nimbra.model

import com.riangle.nimbra.design.Tone
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

class DisplayTest {
    @Test fun initials() {
        assertEquals("MK", initials("Mira Kovač", "mira@northwind.studio"))
        assertEquals("JR", initials("Jonah van Reyes", ""))
        assertEquals("S", initials("", "stripe@stripe.com"))
    }

    @Test fun toneIsTheSameForTheSameName() {
        assertEquals(Tone.of("mira@northwind.studio"), Tone.of("mira@northwind.studio"))
        // The iOS app's sum of code points, modulo six.
        assertEquals(Tone.entries[("ab".sumOf { it.code }) % 6], Tone.of("ab"))
    }

    @Test fun shortDates() {
        val now = Instant.parse("2026-12-12T15:00:00Z")
        val zone = ZoneOffset.UTC
        fun short(at: String) = MailDate.short(Instant.parse(at).toEpochMilli(), "Yesterday", now, zone, Locale.US)
        assertEquals("Yesterday", short("2026-12-11T09:00:00Z"))
        assertEquals("Tue", short("2026-12-08T09:00:00Z"))
    }
}
