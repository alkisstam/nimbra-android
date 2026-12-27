package com.riangle.nimbra.model

import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.NimbraException
import com.riangle.nimbra.core.SnoozeKind
import com.riangle.nimbra.core.SnoozeTime
import com.riangle.nimbra.core.SnoozedThread
import com.riangle.nimbra.core.ThreadPage
import com.riangle.nimbra.core.TimeOfDay
import com.riangle.nimbra.model.FakeEngine.Companion.gmail
import com.riangle.nimbra.model.FakeEngine.Companion.imap
import com.riangle.nimbra.model.FakeEngine.Companion.model
import com.riangle.nimbra.model.FakeEngine.Companion.row
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 05 · Snooze: its choices, how times read, and snoozing with Undo (iOS: ModelTests, AppModelTests). */
@OptIn(ExperimentalCoroutinesApi::class)
class SnoozeTest {
    private val zone = ZoneOffset.UTC
    private fun at(day: Int, hour: Int, minute: Int = 0) =
        LocalDateTime.of(2026, 12, day, hour, minute).toInstant(zone)

    @Test fun theQuickTimesLeaveTheRemindersToTheSwitch() {
        val times = listOf(
            SnoozeTime(SnoozeKind.LATER_TODAY, 1, false),
            SnoozeTime(SnoozeKind.TOMORROW, 2, false),
            SnoozeTime(SnoozeKind.NO_REPLY_IN_THREE_DAYS, 3, true),
            SnoozeTime(SnoozeKind.NO_REPLY_IN_A_WEEK, 4, false),
            SnoozeTime(SnoozeKind.NEXT_WEEK, 5, false),
        )
        assertEquals(
            listOf(SnoozeKind.LATER_TODAY, SnoozeKind.TOMORROW, SnoozeKind.NEXT_WEEK),
            SnoozeChoice.quickTimes(times).map { it.kind },
        )
    }

    @Test fun aTimeReadsAsTheSheetShowsIt() {
        val now = at(13, 9)
        // Today: the time alone.
        assertEquals("6:00 PM", SnoozeTimeText.hint(at(13, 18).toEpochMilli(), now, zone, Locale.US))
        // Within the week: the weekday and the time.
        assertEquals("Fri 8:00 AM", SnoozeTimeText.hint(at(18, 8).toEpochMilli(), now, zone, Locale.US))
        // After that: the date.
        assertEquals("Mon, Dec 21, 8:00 AM", SnoozeTimeText.hint(at(21, 8).toEpochMilli(), now, zone, Locale.US))
    }

    @Test fun theCalendarStartsTodayWhileTheTimeIsAhead() {
        val nine = TimeOfDay(9u, 0u)
        assertEquals(LocalDate.of(2026, 12, 13), SnoozePick.firstOpenDay(nine, at(13, 8), zone))
        assertEquals(LocalDate.of(2026, 12, 14), SnoozePick.firstOpenDay(nine, at(13, 10), zone))
        assertEquals("9:00 AM", SnoozePick.text(nine, Locale.US))
    }

    @Test fun doneAndSnoozeTakeTheThreadOut() = runTest {
        val engine = FakeEngine(listOf(imap))
        engine.cached[ListingKey("i1", Mailbox.Inbox)] = listOf(row("a"), row("b"))
        val model = model(engine, this)
        model.start()
        model.markDone(ThreadKey("i1", "a"))
        model.snooze(ThreadKey("i1", "b"), System.currentTimeMillis() + 3_600_000, onlyIfNoReply = true)
        assertTrue(model.state.value.inboxListing!!.threads.isEmpty())
        assertTrue(engine.calls.contains("apply a DONE"))
        assertTrue(engine.calls.contains("snooze b true"))
    }

    @Test fun undoOfASnoozePutsTheThreadBackWhereItWas() = runTest {
        val engine = FakeEngine(listOf(imap))
        engine.cached[ListingKey("i1", Mailbox.Inbox)] = listOf(row("a"), row("b"), row("c"))
        val model = model(engine, this)
        model.start()
        val undo = model.snooze(ThreadKey("i1", "b"), 1_900_000_000_000)
        assertNotNull(undo)
        val toast = model.state.value.toast!!
        assertEquals(Toast.What.Snoozed(1_900_000_000_000, false), toast.what)
        assertNotNull(toast.undo)
        model.undoToast()
        assertEquals(listOf("a", "b", "c"), model.state.value.inboxListing!!.threads.map { it.id })
        assertTrue(engine.calls.contains("unsnooze b"))
    }

    @Test fun aRefusedSnoozeLeavesTheThreadListed() = runTest {
        val engine = FakeEngine(listOf(imap))
        engine.cached[ListingKey("i1", Mailbox.Inbox)] = listOf(row("a"))
        engine.failing["snooze"] = NimbraException.Failed("No.")
        val model = model(engine, this)
        model.start()
        assertNull(model.snooze(ThreadKey("i1", "a"), 1_900_000_000_000))
        assertEquals(listOf("a"), model.state.value.inboxListing!!.threads.map { it.id })
        assertNull(model.state.value.toast)
    }

    /** As the engine has them: the snoozes kept here are only in what a refresh returns, not in what it stores. */
    private fun keptSnoozes(engine: FakeEngine) {
        engine.snoozedThreads["i1"] = listOf(SnoozedThread("a", null, 9, false, "", "", ""), SnoozedThread("r", null, 9, true, "", "", ""))
        engine.pages[ListingKey("i1", Mailbox.Snoozed)] = ThreadPage(listOf(row("a")), null)
        engine.pages[ListingKey("i1", Mailbox.Reminders)] = ThreadPage(listOf(row("r")), null)
    }

    @Test fun snoozedAndRemindersListTheOnesKeptHere() = runTest {
        val engine = FakeEngine(listOf(imap)).also(::keptSnoozes)
        val model = model(engine, this)
        model.start()
        for ((mailbox, id) in listOf(Mailbox.Snoozed to "a", Mailbox.Reminders to "r")) {
            val key = ListingKey("i1", mailbox)
            model.showListing(key)
            assertEquals(listOf(id), model.state.value.listings[key]!!.threads.map { it.id })
        }
    }

    @Test fun everyAccountsSnoozedListsTheOnesKeptHereOnce() = runTest {
        val engine = FakeEngine(listOf(gmail, imap)).also(::keptSnoozes)
        engine.every[Mailbox.Snoozed] = listOf(row("g").copy(accountId = "g1"))
        engine.snoozedThreads["g1"] = listOf(SnoozedThread("g", null, 9, false, "", "", ""))
        engine.pages[ListingKey("g1", Mailbox.Snoozed)] = ThreadPage(listOf(row("g")), null)
        val model = model(engine, this)
        model.start()
        val key = ListingKey.every(Mailbox.Snoozed)
        model.showListing(key)
        assertEquals(
            setOf("g1" to "g", "i1" to "a"),
            model.state.value.listings[key]!!.threads.map { it.accountId to it.id }.toSet(),
        )
        assertEquals(2, model.state.value.listings[key]!!.threads.size)
    }

    @Test fun theSampleMailSnoozesAndComesBack() = runTest {
        val model = AppModel(
            open = { com.riangle.nimbra.engine.EngineHost(SampleEngine(), com.riangle.nimbra.engine.OAuthConfig.make("", "", "x"), kotlinx.coroutines.Dispatchers.Unconfined, functions = FakeFunctions()) },
            scope = kotlinx.coroutines.test.TestScope(kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)),
        )
        model.start()
        val payout = ThreadKey(SampleData.work.id, "payout")
        model.snooze(payout, System.currentTimeMillis() + 3_600_000)
        assertTrue(model.state.value.inboxListing!!.threads.none { it.id == "payout" })
        assertTrue(model.state.value.snoozes[SampleData.work.id]!!.any { it.threadId == "payout" })
        model.undoToast()
        assertTrue(model.state.value.inboxListing!!.threads.any { it.id == "payout" })
    }
}
