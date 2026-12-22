package com.riangle.nimbra.features.thread

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.riangle.nimbra.model.AppModel
import com.riangle.nimbra.model.AppState
import com.riangle.nimbra.model.ThreadKey
import com.riangle.nimbra.model.swipeKeys
import kotlin.math.abs
import kotlinx.coroutines.flow.drop

/**
 * The thread [shown] among those of the list it was opened from ([listed]): a swipe left shows
 * the next one, right the previous one ([onShow], once it has settled). A thread another way
 * picked is gone to at once. [page] is told whether its thread is the one in front, or only seen
 * at the side as the finger drags.
 */
@Composable
fun ThreadPager(
    state: AppState,
    shown: ThreadKey,
    listed: List<ThreadKey>,
    onShow: (ThreadKey) -> Unit,
    modifier: Modifier = Modifier,
    page: @Composable (key: ThreadKey, isFront: Boolean) -> Unit,
) {
    var kept by rememberSaveable(stateSaver = KeysSaver) { mutableStateOf(emptyList()) }
    val keys = swipeKeys(kept, listed, shown)
    SideEffect { kept = keys }
    // Without the threads that have left since (Done, trashed).
    val pages = remember(keys, shown, state.listings, state.opened, state.search.results) {
        keys.filter { it == shown || state.thread(it) != null }
    }
    val pager = rememberPagerState(pages.indexOf(shown)) { pages.size }
    val currentPages by rememberUpdatedState(pages)
    val currentOnShow by rememberUpdatedState(onShow)

    LaunchedEffect(shown) {
        val index = currentPages.indexOf(shown)
        if (index != pager.currentPage) pager.scrollToPage(index)
    }
    // Only a swipe that ended changes the thread: a list that changes moves the pages, not what is read.
    LaunchedEffect(pager) {
        snapshotFlow { !pager.isScrollInProgress && abs(pager.currentPageOffsetFraction) < SETTLED }.drop(1).collect { settled ->
            if (!settled) return@collect
            val front = pager.layoutInfo.visiblePagesInfo.firstOrNull { it.index == pager.currentPage }?.key
            currentPages.firstOrNull { it.pageKey == front }?.let(currentOnShow)
        }
    }
    HorizontalPager(
        state = pager,
        modifier = modifier,
        flingBehavior = PagerDefaults.flingBehavior(pager, snapPositionalThreshold = TURNS_AT),
        key = { pages[it].pageKey },
    ) { index ->
        page(pages[index], pages[index] == shown)
    }
}

/** [ThreadPager] for a thread opened over its list, which need not know the one a swipe came to. */
@Composable
fun ThreadPages(model: AppModel, state: AppState, first: ThreadKey, listed: List<ThreadKey>, onBack: () -> Unit) {
    var shown by rememberSaveable(stateSaver = KeysSaver) { mutableStateOf(listOf(first)) }
    ThreadPager(state, shown.single(), listed, onShow = { shown = listOf(it) }) { key, isFront ->
        ThreadScreen(model, state, key, isFront = isFront, onBack = onBack)
    }
}

/** How far (of the width) a slow drag goes before letting go shows the next thread rather than this one. */
private const val TURNS_AT = 0.3f

/** How near its place (of the width) a page has settled. */
private const val SETTLED = 0.01f

/** A page's key, of a kind the pager can save. */
private val ThreadKey.pageKey: String get() = "$accountId/$threadId"

private val KeysSaver = listSaver<List<ThreadKey>, String>(
    save = { keys -> keys.flatMap { listOf(it.accountId, it.threadId) } },
    restore = { saved -> saved.chunked(2) { (account, thread) -> ThreadKey(account, thread) } },
)
