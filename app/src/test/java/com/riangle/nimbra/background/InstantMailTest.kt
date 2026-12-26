package com.riangle.nimbra.background

import com.riangle.nimbra.core.NimbraException
import com.riangle.nimbra.core.WatchOutcome
import com.riangle.nimbra.engine.EngineHost
import com.riangle.nimbra.engine.OAuthConfig
import com.riangle.nimbra.model.FakeEngine
import com.riangle.nimbra.model.FakeNetwork
import com.riangle.nimbra.model.NotifyEngine
import com.riangle.nimbra.model.standardPreferences
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Instant new mail: what it waits on, and when it refreshes. */
@OptIn(ExperimentalCoroutinesApi::class)
class InstantMailTest {
    private val engine = NotifyEngine(FakeEngine(listOf(FakeEngine.gmail, FakeEngine.imap)))
    private val inFront = MutableStateFlow(false)
    private val network = FakeNetwork()
    private var refreshes = 0
    private var refresh: suspend () -> Unit = {}

    private fun TestScope.staying() = launch {
        stayInstant(EngineHost(engine, OAuthConfig.make("", "", "x"), Dispatchers.Unconfined, sleep = {}), inFront, network) {
            refreshes += 1
            refresh()
        }
    }

    private fun hears(vararg outcomes: WatchOutcome) {
        engine.watch = NotifyEngine.FakeWatch(outcomes.toMutableList())
    }

    @Test fun aChangeRefreshesAtOnceAndOnlyAccountsThatCanSayAreWaitedOn() = runTest {
        hears(WatchOutcome.TIMED_OUT, WatchOutcome.CHANGED)
        val staying = staying()
        runCurrent()
        assertEquals(1, refreshes)
        assertTrue("watch i1" in engine.base.calls)
        assertFalse("watch g1" in engine.base.calls)
        staying.cancel()
    }

    @Test fun aChangeDuringARefreshRunsAnother() = runTest {
        val slow = CompletableDeferred<Unit>()
        refresh = { slow.await() }
        hears(WatchOutcome.CHANGED)
        val staying = staying()
        runCurrent()
        assertEquals(1, refreshes)
        // The catch-up asks while the first is still running.
        advanceTimeBy(FRONT_LETS_GO_MS + 1)
        assertEquals(1, refreshes)
        slow.complete(Unit)
        runCurrent()
        assertEquals(2, refreshes)
        staying.cancel()
    }

    @Test fun itWaitsOnlyWhileNimbraIsNotInFront() = runTest {
        inFront.value = true
        hears(WatchOutcome.CHANGED)
        val staying = staying()
        advanceTimeBy(FRONT_LETS_GO_MS * 2)
        assertFalse("watch i1" in engine.base.calls)
        assertEquals(0, refreshes)
        inFront.value = false
        runCurrent()
        assertEquals(1, refreshes)
        // What the app's own last wait may have heard is caught up with.
        advanceTimeBy(FRONT_LETS_GO_MS + 1)
        assertEquals(2, refreshes)
        // In front again before the network comes back: nothing here.
        inFront.value = true
        network.available.value = false
        runCurrent()
        network.available.value = true
        runCurrent()
        assertEquals(2, refreshes)
        staying.cancel()
    }

    @Test fun theNetworkComingBackRefreshes() = runTest {
        network.available.value = false
        val staying = staying()
        advanceTimeBy(FRONT_LETS_GO_MS + 1)
        assertEquals(0, refreshes)
        network.available.value = true
        runCurrent()
        assertEquals(1, refreshes)
        staying.cancel()
    }

    @Test fun aConnectionThatCouldNotStartIsTriedAgainOnceThereIsANetwork() = runTest {
        // After a restart: no network yet, so the account's connection fails to open.
        network.available.value = false
        engine.base.failing["watch"] = NimbraException.Offline()
        val staying = staying()
        advanceTimeBy(FRONT_LETS_GO_MS * 2)
        assertEquals(1, engine.base.calls.count { it == "watch i1" })
        assertEquals(0, refreshes)

        engine.base.failing.remove("watch")
        network.available.value = true
        runCurrent()
        // The network coming back refreshes by itself; what counts here is what comes after.
        val before = refreshes
        hears(WatchOutcome.TIMED_OUT)
        advanceTimeBy(FRONT_LETS_GO_MS)
        assertEquals(2, engine.base.calls.count { it == "watch i1" })
        // What came before it connected is caught up with.
        assertEquals(before + 1, refreshes)
        staying.cancel()
    }

    @Test fun itEndsWithNothingToWaitOn() = runTest {
        engine.settings = standardPreferences.copy(notifications = false)
        val off = staying()
        runCurrent()
        assertTrue(off.isCompleted)

        engine.settings = standardPreferences
        engine.base.accountList = listOf(FakeEngine.gmail)
        val gmailOnly = staying()
        runCurrent()
        assertTrue(gmailOnly.isCompleted)
        assertEquals(0, refreshes)
    }
}
