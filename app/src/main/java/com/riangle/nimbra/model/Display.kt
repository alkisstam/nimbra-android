package com.riangle.nimbra.model

import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.SplitCategory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/** A person's initials: the first letters of their first and last names, else of the address. */
fun initials(name: String, address: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val letters = listOfNotNull(words.firstOrNull(), words.drop(1).lastOrNull())
        .map { it.substring(0, it.offsetByCodePoints(0, 1)) }
    if (letters.isNotEmpty()) return letters.joinToString("").uppercase()
    return address.take(1).uppercase()
}

/** Gmail's label for the category, whose unread count the chip shows. */
val SplitCategory.labelId: String
    get() = when (this) {
        SplitCategory.PRIMARY -> "CATEGORY_PERSONAL"
        SplitCategory.UPDATES -> "CATEGORY_UPDATES"
        SplitCategory.PROMOTIONS -> "CATEGORY_PROMOTIONS"
        SplitCategory.SOCIAL -> "CATEGORY_SOCIAL"
    }

/** The inbox, or one of its categories. */
fun inboxMailbox(split: SplitCategory?): Mailbox = split?.let { Mailbox.Split(it) } ?: Mailbox.Inbox

/** How a date reads in the app's lists and threads, as the iOS app's `MailDate`. */
object MailDate {
    /**
     * A thread's date in a row: the time today, [yesterday], the weekday this week, else the
     * day and month, with the year for mail from an earlier year.
     */
    fun short(
        timestampMs: Long,
        yesterday: String,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault(),
    ): String {
        val date = Instant.ofEpochMilli(timestampMs).atZone(zone)
        val today = now.atZone(zone).toLocalDate()
        val day = date.toLocalDate()
        return when {
            day == today -> DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(date)
            day == today.minusDays(1) -> yesterday
            ChronoUnit.DAYS.between(day, today) in 0..6 -> DateTimeFormatter.ofPattern("EEE", locale).format(date)
            day.year == today.year -> DateTimeFormatter.ofPattern(skeleton("dMMM", locale), locale).format(date)
            else -> DateTimeFormatter.ofPattern(skeleton("dMMMy", locale), locale).format(date)
        }
    }

    /** Whether the message came today, for the TODAY and EARLIER sections. */
    fun isToday(timestampMs: Long, now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): Boolean =
        Instant.ofEpochMilli(timestampMs).atZone(zone).toLocalDate() == LocalDate.ofInstant(now, zone)

    private fun skeleton(skeleton: String, locale: Locale): String =
        android.text.format.DateFormat.getBestDateTimePattern(locale, skeleton)
            ?: if (skeleton.endsWith("y")) "d MMM y" else "d MMM"
}
