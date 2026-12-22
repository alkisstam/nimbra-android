package com.riangle.nimbra.model

import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.SnoozedThread
import com.riangle.nimbra.model.FakeEngine.Companion.gmail
import com.riangle.nimbra.model.FakeEngine.Companion.imap
import com.riangle.nimbra.model.FakeEngine.Companion.model
import com.riangle.nimbra.model.FakeEngine.Companion.row
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The tablet's and the foldable's lists: what a list column shows, and the thread beside it (iOS: ListChoice, MailboxesTests). */
class LargeScreensTest {
    private fun started(engine: FakeEngine, scope: TestScope) = model(engine, scope).also { it.start() }

    private fun key(id: String, account: String = "g1") = ThreadKey(account, id)

    @Test fun anEmptyAllInboxesIsInboxZero() = runTest {
        val engine = FakeEngine(listOf(gmail, imap))
        val model = started(engine, this)
        val all = ListChoice.Listing(ListingKey.allInboxes)
        // Not listed yet: not known to be empty.
        assertFalse(model.state.value.isInboxZero(all))

        model.showListing(ListingKey.allInboxes)
        assertTrue(model.state.value.isInboxZero(all))
        // Another mailbox, empty, is only empty.
        model.showListing(ListingKey.every(Mailbox.Sent))
        assertFalse(model.state.value.isInboxZero(ListChoice.Listing(ListingKey.every(Mailbox.Sent))))

        // New mail in any inbox: All inboxes, listed beside the account's inbox, follows.
        engine.allInboxRows = listOf(row("n", account = "g1", unread = true))
        model.refreshAll()
        assertFalse(model.state.value.isInboxZero(all))
    }

    @Test fun theInboxColumnListsAsItsFilterLetsThrough() = runTest {
        val engine = FakeEngine(listOf(gmail))
        val inbox = ListingKey("g1", Mailbox.Inbox)
        engine.cached[inbox] = listOf(row("a", unread = true), row("b"))
        val model = started(engine, this)
        model.setInboxMergesAccounts(false)
        model.refreshInbox()
        var state = model.state.value
        assertEquals(listOf("a", "b"), state.threads(ListChoice.Inbox).map { it.id })
        assertEquals(listOf(key("a"), key("b")), state.threadKeys(ListChoice.Inbox))
        assertFalse(state.isLoading(ListChoice.Inbox))
        assertFalse(state.isInboxZero(ListChoice.Inbox))

        model.setInboxFilter(InboxFilter.Unread)
        state = model.state.value
        assertEquals(listOf("a"), state.threads(ListChoice.Inbox).map { it.id })
    }

    @Test fun aListNotYetListedIsLoading() = runTest {
        val model = started(FakeEngine(listOf(gmail)), this)
        val sent = ListChoice.Listing(ListingKey("g1", Mailbox.Sent))
        assertTrue(model.state.value.isLoading(sent))
        model.showListing(ListingKey("g1", Mailbox.Sent))
        // Listed and empty: no longer loading, and not Inbox zero either.
        assertFalse(model.state.value.isLoading(sent))
        assertFalse(model.state.value.isInboxZero(sent))
    }

    @Test fun markAllReadReadsEveryUnreadThreadListed() = runTest {
        val engine = FakeEngine(listOf(gmail))
        val inbox = ListingKey("g1", Mailbox.Inbox)
        engine.cached[inbox] = listOf(row("a", unread = true), row("b"), row("c", unread = true))
        val model = started(engine, this)
        model.setInboxMergesAccounts(false)
        model.refreshInbox()

        model.markAllRead(ListChoice.Inbox)
        assertTrue(model.state.value.threads(ListChoice.Inbox).none { it.unread })
        assertEquals(2, engine.calls.count { it.startsWith("apply") && "MARK_READ" in it })
    }

    @Test fun theThreadShownStaysWhileItIsListed() {
        val before = listOf(key("a"), key("b"), key("c"))
        assertEquals(key("b"), nextSelection(before, listOf(key("new"), key("a"), key("b"), key("c")), key("b")))
    }

    @Test fun aThreadThatLeftGivesWayToTheNextThenThePrevious() {
        val before = listOf(key("a"), key("b"), key("c"))
        // Done from the middle: the one after it, as the Mac moves on.
        assertEquals(key("c"), nextSelection(before, listOf(key("a"), key("c")), key("b")))
        // The last one: the one before it.
        assertEquals(key("b"), nextSelection(before, listOf(key("a"), key("b")), key("c")))
        // The next one gone too (Done on two at once): the one after that, else before.
        assertEquals(key("a"), nextSelection(before, listOf(key("a")), key("b")))
        // Nothing left.
        assertNull(nextSelection(before, emptyList(), key("b")))
    }

    @Test fun nothingShownOrAnotherListShowsTheFirst() {
        assertEquals(key("a"), nextSelection(emptyList(), listOf(key("a"), key("b")), null))
        // A thread of another list (a notification's, picked before): the list's first.
        assertEquals(key("a"), nextSelection(listOf(key("x")), listOf(key("a")), key("y")))
        assertNull(nextSelection(emptyList(), emptyList(), null))
    }

    @Test fun neighboursAreTheThreadsAboveAndBelow() {
        val keys = listOf(key("a"), key("b"), key("c"))
        assertEquals(null to key("b"), neighbours(keys, key("a")))
        assertEquals(key("a") to key("c"), neighbours(keys, key("b")))
        assertEquals(key("b") to null, neighbours(keys, key("c")))
        assertEquals(null to null, neighbours(keys, key("x")))
    }

    @Test fun aSwipeGoesThroughTheListAsItWasOpened() {
        val opened = listOf(key("a"), key("b"), key("c"))
        assertEquals(opened, swipeKeys(emptyList(), opened, key("b")))
        // Read under Unread: out of the list, still among those swiped through.
        assertEquals(opened, swipeKeys(opened, listOf(key("a"), key("c")), key("b")))
        // One picked that came in since: the list now.
        val now = listOf(key("new")) + opened
        assertEquals(now, swipeKeys(opened, now, key("new")))
        // A notification's, before its list came, and once it has.
        assertEquals(listOf(key("n")), swipeKeys(emptyList(), opened, key("n")))
        assertEquals(opened + key("n"), swipeKeys(listOf(key("n")), opened + key("n"), key("n")))
    }

    @Test fun theColumnsOrderIsTheOneItsListShows() = runTest {
        val inbox = ListingKey("g1", Mailbox.Inbox)
        val snoozed = ListingKey("g1", Mailbox.Snoozed)
        val engine = FakeEngine(listOf(gmail))
        engine.cached[inbox] = listOf(row("a"), row("b").copy(starred = true), row("c"))
        engine.cached[snoozed] = listOf(row("late"), row("soon"))
        val model = started(engine, this)
        model.setInboxMergesAccounts(false)
        model.refreshInbox()
        model.showListing(snoozed)
        val state = model.state.value.copy(
            snoozes = mapOf("g1" to listOf(SnoozedThread("late", "g1", 9, false, "", "", ""), SnoozedThread("soon", "g1", 5, false, "", "", ""))),
        )
        assertEquals(listOf(key("a"), key("b"), key("c")), state.threadKeys(ListChoice.Inbox))
        assertEquals(listOf(key("b"), key("a"), key("c")), state.copy(inboxType = InboxType.StarredFirst).threadKeys(ListChoice.Inbox))
        assertEquals(listOf(key("soon"), key("late")), state.threadKeys(ListChoice.Listing(snoozed)))
    }

    @Test fun theMailIsInFrontUntilSomethingCoversIt() = runTest {
        val model = started(FakeEngine(listOf(gmail)), this)
        val state = model.state.value
        assertTrue(state.mailIsInFront(isSearching = false))
        assertFalse(state.mailIsInFront(isSearching = true))
        assertFalse(state.copy(addingAccount = AddAccountStart.Providers).mailIsInFront(false))
        assertFalse(state.copy(notifications = state.notifications.copy(isAsking = true)).mailIsInFront(false))
        assertFalse(state.copy(phase = Phase.Welcome).mailIsInFront(false))
    }
}
