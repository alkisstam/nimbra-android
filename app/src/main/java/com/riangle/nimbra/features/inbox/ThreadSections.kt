package com.riangle.nimbra.features.inbox

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.dp
import com.riangle.nimbra.R
import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.ThreadRow
import com.riangle.nimbra.design.LocalAccountStripes
import com.riangle.nimbra.design.Motion
import com.riangle.nimbra.design.RowPill
import com.riangle.nimbra.design.SectionHeader
import com.riangle.nimbra.design.SwipeAction
import com.riangle.nimbra.design.SwipeActionsRow
import com.riangle.nimbra.design.ThreadRowView
import com.riangle.nimbra.design.engineColor
import com.riangle.nimbra.features.mailboxes.RowMenuItem
import com.riangle.nimbra.features.mailboxes.ThreadRowMenu
import com.riangle.nimbra.features.selection.RowSelecting
import com.riangle.nimbra.model.MailDate
import com.riangle.nimbra.model.ThreadGroup
import com.riangle.nimbra.model.ThreadKey

/**
 * Threads under their overlines, as [groups] has them, each row opening its thread. With
 * [starred] (the Inbox with Starred first), those under STARRED above the groups, which go
 * under EVERYTHING ELSE. [labels] names a row's own labels ([labelColors] gives a label's
 * colour by its name and account), [pill] and [time] are what a list puts on its rows instead.
 * With [swipes], each row swipes as chosen in Settings, as [mailbox] has it
 * ([Swipes.buttons]); [menu], a mailbox's list's, is each row's long-press menu. Both are
 * TalkBack's actions on the row too. [accountOf] says which account a row's thread is in.
 * [inDrafts] shows only what drafts say, without their quotes. [ownCopies]: Sent or Drafts,
 * whose rows show the user's own picture. [listsEveryAccount]: the rows are of several
 * accounts (All inboxes, an every-account mailbox), so with Account colors on each wears its
 * account's colour.
 *
 * While the list is [selecting], a tap picks or unpicks a row and Shift-click picks every row
 * from the last one picked; nothing opens, and rows neither swipe nor have their menu.
 */
fun LazyListScope.threadSections(
    groups: List<ThreadGroup>,
    onOpen: (ThreadRow) -> Unit,
    labels: (ThreadRow) -> List<String>,
    labelColors: ((name: String, accountId: String) -> String?)? = null,
    pill: ((ThreadRow) -> RowPill?)? = null,
    time: ((ThreadRow) -> String?)? = null,
    swipes: ThreadSwipes? = null,
    mailbox: Mailbox = Mailbox.Inbox,
    menu: ((ThreadRow, ThreadKey) -> List<RowMenuItem>)? = null,
    accountOf: (ThreadRow) -> String = { it.accountId.orEmpty() },
    inDrafts: Boolean = false,
    ownCopies: Boolean = false,
    starred: List<ThreadRow>? = null,
    selecting: RowSelecting? = null,
    listsEveryAccount: Boolean = false,
) {
    // The rows in the groups above.
    var above = 0
    fun rows(threads: List<ThreadRow>) {
        val first = above
        above += threads.size
        itemsIndexed(threads, key = { _, it -> "${it.accountId}/${it.id}" }, contentType = { _, _ -> "row" }) { index, row ->
            // Beside the thread (tablet, foldable): the thread shown there is highlighted.
            val selection = LocalThreadSelection.current
            val inset = LocalListInset.current
            val key = ThreadKey(accountOf(row), row.id)
            // Selecting: a tap picks the row; it neither opens nor swipes, and has no menu.
            val swiped = if (selecting == null) swipes?.row(row, key, mailbox) else null
            val leading = swiped?.leading.orEmpty()
            val trailing = swiped?.trailing.orEmpty()
            val items = if (selecting == null) menu?.invoke(row, key).orEmpty() else emptyList()
            var menuOpen by remember { mutableStateOf(false) }
            val actions = rowActions(items, leading + trailing)
            val shownLabels = labels(row)
            val stripe = if (listsEveryAccount) LocalAccountStripes.current[key.accountId] else null
            val view = @Composable {
                Box {
                    ThreadRowView(
                        row = row,
                        onClick = { if (selecting != null) selecting.toggle(key) else onOpen(row) },
                        labels = shownLabels,
                        labelDot = shownLabels.firstOrNull()?.let { name -> engineColor(labelColors?.invoke(name, key.accountId)) },
                        pill = pill?.invoke(row),
                        time = time?.invoke(row),
                        inDrafts = inDrafts,
                        isSelected = selection?.let { it.selected == key },
                        inset = inset,
                        ownCopies = ownCopies,
                        onLongClick = if (items.isEmpty()) null else ({ menuOpen = true }),
                        actions = actions,
                        check = selecting?.let { key in it.picked },
                        onShiftClick = selecting?.let { { it.extend(key) } },
                        stripe = stripe,
                    )
                    if (items.isNotEmpty()) ThreadRowMenu(menuOpen, { menuOpen = false }, items)
                }
            }
            // The first rows come in one after another, in the loading ones' place.
            val moves = Modifier.animateItem(
                fadeInSpec = Motion.arrive(delay = Motion.STAGGER * minOf(first + index, Motion.STAGGERED_ROWS)),
                placementSpec = Motion.glide(),
                // Mostly gone before the row under it moves up over it.
                fadeOutSpec = Motion.arrive(Motion.SHORT),
            )
            if (swipes == null) {
                Box(moves) { view() }
            } else {
                SwipeActionsRow(
                    id = ThreadSwipes.key(key),
                    openRow = swipes.openRow,
                    leading = leading,
                    trailing = trailing,
                    fullSwipeLeading = swiped?.fullSwipeLeading == true,
                    fullSwipeTrailing = swiped?.fullSwipeTrailing == true,
                    // The row offers them to TalkBack, with its menu's.
                    announcesActions = false,
                    modifier = moves,
                    content = view,
                )
            }
        }
    }

    if (starred != null) {
        item(key = "header-starred", contentType = "header") { SectionHeaderRow(stringResource(R.string.group_starred), Modifier.animateItem()) }
        rows(starred)
        if (groups.isNotEmpty()) {
            item(key = "header-everything-else", contentType = "header") { SectionHeaderRow(stringResource(R.string.group_everything_else), Modifier.animateItem()) }
        }
    }
    for (group in groups) {
        item(key = "header-${group.title}", contentType = "header") {
            SectionHeaderRow(group.title.words(), Modifier.animateItem())
        }
        rows(group.threads)
    }
}

/**
 * What TalkBack offers on a row: its menu's choices, then the swipes the menu has no choice
 * of the same name for (Snooze…).
 */
@Composable
private fun rowActions(items: List<RowMenuItem>, swipes: List<SwipeAction>): List<CustomAccessibilityAction> {
    val menu = items.map { item ->
        CustomAccessibilityAction(item.words()) {
            item.run()
            true
        }
    }
    val named = menu.map { it.label }.toSet()
    return menu + swipes.filter { it.accessibilityName !in named }.map { swipe ->
        CustomAccessibilityAction(swipe.accessibilityName) {
            swipe.run()
            true
        }
    }
}

@Composable
private fun SectionHeaderRow(title: String, modifier: Modifier) {
    SectionHeader(title, modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 6.dp))
}

/** The overline's words. */
@Composable
private fun ThreadGroup.Title.words(): String = when (this) {
    ThreadGroup.Title.Today -> stringResource(R.string.group_today)
    ThreadGroup.Title.Yesterday -> stringResource(R.string.yesterday)
    ThreadGroup.Title.LastWeek -> stringResource(R.string.group_last_week)
    is ThreadGroup.Title.Month -> MailDate.month(month)
    ThreadGroup.Title.Tomorrow -> stringResource(R.string.group_tomorrow)
    ThreadGroup.Title.ThisWeek -> stringResource(R.string.group_this_week)
    ThreadGroup.Title.NextWeek -> stringResource(R.string.group_next_week)
    ThreadGroup.Title.Later -> stringResource(R.string.group_later)
}
