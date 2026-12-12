package com.riangle.nimbra.features.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riangle.nimbra.R
import com.riangle.nimbra.core.SplitCategory
import com.riangle.nimbra.core.ThreadRow
import com.riangle.nimbra.design.Avatar
import com.riangle.nimbra.design.Icon
import com.riangle.nimbra.design.LabelPill
import com.riangle.nimbra.design.NimbraIcon
import com.riangle.nimbra.design.NimbraTextStyle
import com.riangle.nimbra.design.NimbraTheme
import com.riangle.nimbra.design.SectionHeader
import com.riangle.nimbra.model.AppState
import com.riangle.nimbra.model.MailDate

/** 02 · Inbox: the account's inbox (a Gmail account's split by category), newest first. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    state: AppState,
    onSplit: (SplitCategory?) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpen: (ThreadRow) -> Unit,
) {
    val colors = NimbraTheme.colors
    val listing = state.inboxListing
    val threads = listing?.threads.orEmpty()
    val (today, earlier) = threads.partition { MailDate.isToday(it.timestampMs) }
    Column(Modifier.fillMaxSize().background(colors.bgList).statusBarsPadding()) {
        Text(
            stringResource(R.string.inbox),
            style = NimbraTextStyle.LargeTitle.style,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).semantics { heading() },
        )
        PullToRefreshBox(isRefreshing = false, onRefresh = onRefresh, modifier = Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            ) {
                if (state.inboxHasSplit) {
                    item { SplitChips(state, onSplit) }
                }
                when {
                    threads.isNotEmpty() -> {
                        section(R.string.today, today, onOpen)
                        section(R.string.earlier, earlier, onOpen)
                        if (listing?.nextPage != null) {
                            item {
                                LaunchedEffect(listing.nextPage) { onLoadMore() }
                                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = colors.accent)
                                }
                            }
                        }
                    }
                    listing?.isFresh == true -> item {
                        Text(
                            stringResource(R.string.inbox_zero),
                            style = NimbraTextStyle.Quote.style,
                            color = colors.textSecondary,
                            modifier = Modifier.fillMaxWidth().padding(top = 120.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                    else -> item {
                        Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = colors.accent)
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(title: Int, rows: List<ThreadRow>, onOpen: (ThreadRow) -> Unit) {
    if (rows.isEmpty()) return
    item(key = "header-$title") {
        SectionHeader(stringResource(title), Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 6.dp))
    }
    items(rows, key = { it.id }) { row -> ThreadRowView(row, onClick = { onOpen(row) }) }
}

/** The split inbox's chips: Inbox (all of it) first, then Gmail's categories with their unread counts. */
@Composable
private fun SplitChips(state: AppState, onSplit: (SplitCategory?) -> Unit) {
    val chips = listOf<SplitCategory?>(null) + SplitCategory.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
    ) {
        items(chips) { category ->
            val colors = NimbraTheme.colors
            val isSelected = category == state.split
            val unread = state.unreadCount(category)
            Row(
                Modifier
                    .background(if (isSelected) colors.surfaceSelected else colors.surfaceHover, CircleShape)
                    .border(1.dp, if (isSelected) colors.accent.copy(alpha = 0.45f) else colors.borderSubtle, CircleShape)
                    .clickable(role = Role.Tab) { onSplit(category) }
                    .semantics { selected = isSelected }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(category.title()),
                    style = NimbraTextStyle.SubheadMedium.style,
                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                )
                if (unread > 0) {
                    Text("$unread", style = NimbraTextStyle.Caption.style, color = if (isSelected) colors.accent else colors.textTertiary)
                }
            }
        }
    }
}

private fun SplitCategory?.title(): Int = when (this) {
    null -> R.string.inbox
    SplitCategory.PRIMARY -> R.string.split_primary
    SplitCategory.UPDATES -> R.string.split_updates
    SplitCategory.PROMOTIONS -> R.string.split_promotions
    SplitCategory.SOCIAL -> R.string.split_social
}

/** The kit's Thread Row: avatar, sender, count and label, time, then the subject and two lines. */
@Composable
private fun ThreadRowView(row: ThreadRow, onClick: () -> Unit) {
    val colors = NimbraTheme.colors
    val unreadText = stringResource(R.string.unread)
    val sender = row.sender.ifEmpty { row.senderAddress ?: stringResource(R.string.unknown_sender) }
    Box(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { if (row.unread) stateDescription = unreadText },
    ) {
        if (row.unread) {
            Box(Modifier.offset(x = 7.dp, y = 29.dp).size(7.dp).background(colors.accent, CircleShape))
        }
        Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(name = sender, address = row.senderAddress.orEmpty())
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // The sender, the count and the pill take what the time leaves.
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sender, style = NimbraTextStyle.Sender.style, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        if (row.messageCount > 1u) {
                            Text("${row.messageCount}", style = NimbraTextStyle.Caption.style, color = colors.textTertiary)
                        }
                        row.labels.firstOrNull { it.isUserLabel() }?.let { LabelPill(it) }
                    }
                    Text(
                        MailDate.short(row.timestampMs, stringResource(R.string.yesterday)),
                        style = NimbraTextStyle.Footnote.style,
                        color = colors.textTertiary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        row.subject.ifEmpty { stringResource(R.string.no_subject) },
                        style = NimbraTextStyle.SubheadMedium.style,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (row.hasAttachments == true) {
                        Icon(NimbraIcon.Clip, size = 14.dp, tint = colors.textTertiary)
                    }
                }
                Text(row.snippet, style = NimbraTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * A label the person made, not one of the provider's own (INBOX, CATEGORY_…, Gmail's
 * Label_… ids, whose names come with the labels list later).
 */
private fun String.isUserLabel(): Boolean =
    this != uppercase() && !startsWith("Label_")
