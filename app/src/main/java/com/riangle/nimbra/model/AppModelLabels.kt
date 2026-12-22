package com.riangle.nimbra.model

import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.MailboxSection
import com.riangle.nimbra.core.NimbraException
import com.riangle.nimbra.core.ThreadRow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Labels (IMAP: folders) (iOS: AppModel+Labels.swift): an account's list, made, renamed and
// deleted, put on a thread and taken off (15 · Labels), and Move to. Each change shows at
// once and is put back when the engine refuses it, as the Mac's `labels.rs` does. A row
// carries its labels by id; the account's list names them.

/** The account's labels, in the engine's order (Gmail's sorted by name). */
fun AppState.labels(accountId: String?): List<MailLabel> {
    if (accountId == null) return emptyList()
    return mailboxes[accountId].orEmpty()
        .filter { it.section == MailboxSection.LABELS && it.mailbox is Mailbox.Label }
        .mapIndexed { index, entry ->
            val id = (entry.mailbox as Mailbox.Label).id
            MailLabel(id, entry.name ?: id, index, entry.color)
        }
}

/** The labels a thread has, by id. */
fun AppState.labelIds(key: ThreadKey): Set<String> {
    val on = row(key)?.labels.orEmpty().toSet()
    return labels(key.accountId).map { it.id }.filter { it in on }.toSet()
}

/** The account's labels fetched again, then its list of mailboxes. Network. */
suspend fun AppModel.refreshLabels(accountId: String) {
    val boxes = engine(accountId) { engine ->
        engine.labels(accountId)
        engine.mailboxes(accountId)
    } ?: return
    reached(accountId)
    _state.update { it.copy(mailboxes = it.mailboxes + (accountId to boxes)) }
}

/**
 * A new label, unless one is called that already (in any case): then that one. A blank name
 * makes none. Network.
 */
suspend fun AppModel.createLabel(name: String, accountId: String): MailLabel? {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return null
    _state.value.labels(accountId).firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.let { return it }
    val made = engine(accountId, report = true) { it.createLabel(accountId, trimmed) } ?: return null
    reached(accountId)
    loadMailboxes(accountId)
    show(Toast(Toast.What.LabelCreated(made.name)))
    return _state.value.labels(accountId).firstOrNull { it.id == made.id } ?: MailLabel(made.id, made.name, 0, made.color)
}

/**
 * Renames a label by its path, here and on the server: "Parent/Name" moves it inside Parent,
 * a name without "/" to the top. The labels inside it move along, on every kind of account
 * (the engine renames them, and lists the labels again). Whether it was renamed. Network.
 */
suspend fun AppModel.renameLabel(label: MailLabel, name: String, accountId: String): Boolean {
    val trimmed = name.trim()
    if (trimmed.isEmpty() || trimmed == label.name) return false
    val before = _state.value.labels(accountId)
    engine(accountId, report = true) { it.renameLabel(accountId, label.id, trimmed) } ?: return false
    reached(accountId)
    loadMailboxes(accountId)
    // A server's folder may change its id with its name: each row's moves to the new one.
    val ids = _state.value.labels(accountId).associate { it.name to it.id }
    val moved = before.mapNotNull { old ->
        LabelTree.renamed(old.name, label.name, trimmed)?.let { new -> ids[new]?.let { old.id to it } }
    }.toMap()
    changeRows(accountId) { row -> row.copy(labels = row.labels.map { moved[it] ?: it }) }
    return true
}

/** Deletes a label; the mail it was on stays. One already gone counts as deleted. Network. */
suspend fun AppModel.deleteLabel(label: MailLabel, accountId: String) {
    engine(accountId, report = true) { engine ->
        try {
            engine.deleteLabel(accountId, label.id)
        } catch (_: NimbraException.NotFound) {
            // Already gone: what was asked is done.
        }
    } ?: return
    reached(accountId)
    loadMailboxes(accountId)
    _state.update { it.copy(listings = it.listings - ListingKey(accountId, Mailbox.Label(label.id))) }
    changeRows(accountId) { row -> row.copy(labels = row.labels - label.id) }
    val folder = _state.value.account(accountId)?.kind?.hasLabels == false
    show(Toast(Toast.What.LabelDeleted(folder)))
}

/** Puts a label on a thread, or takes it off. Network. */
suspend fun AppModel.toggleLabel(label: MailLabel, key: ThreadKey) {
    val has = label.id in _state.value.labelIds(key)
    val before = _state.value
    changeRow(key) { row -> row.copy(labels = if (has) row.labels - label.id else row.labels + label.id) }
    if (has) {
        updateListing(ListingKey(key.accountId, Mailbox.Label(label.id))) { listing ->
            listing.copy(threads = listing.threads.filter { it.id != key.threadId })
        }
    }
    val after = _state.value
    val add = if (has) emptyList() else listOf(label.id)
    val remove = if (has) listOf(label.id) else emptyList()
    if (engine(key.accountId, report = true) { it.relabel(key.accountId, key.threadId, add, remove) } == null) {
        putBack(key, before, after)
    } else {
        reached(key.accountId)
    }
}

/**
 * Move to a label: the label added and, from an inbox (the account's, a Split Inbox category,
 * All inboxes), out of it. Network.
 */
suspend fun AppModel.move(key: ThreadKey, label: MailLabel) {
    val from = _state.value.source(key)
    val before = _state.value
    changeRow(key) { row -> if (label.id in row.labels) row else row.copy(labels = row.labels + label.id) }
    if (from.isInboxLike) removeFromInboxes(key)
    val after = _state.value
    if (engine(key.accountId, report = true) { it.moveToLabel(key.accountId, key.threadId, label.id, from) } == null) {
        putBack(key, before, after)
        return
    }
    reached(key.accountId)
    // Moved out of the inbox: its notification goes too.
    if (from.isInboxLike) withdrawNotifications(setOf(key))
    show(Toast(Toast.What.MovedToLabel(label.name)))
}

/** [toggleLabel], for a screen: puts a label on a thread, or takes it off. */
fun AppModel.toggleLabelOn(label: MailLabel, key: ThreadKey) {
    work.launch { toggleLabel(label, key) }
}

/** [move], for a screen: Move to a label. */
fun AppModel.moveToLabel(key: ThreadKey, label: MailLabel) {
    work.launch { move(key, label) }
}

/** [deleteLabel], for a screen, once confirmed. */
fun AppModel.deleteLabelConfirmed(label: MailLabel, accountId: String) {
    work.launch { deleteLabel(label, accountId) }
}

/**
 * The mailbox a thread is shown from, as the engine wants it for a move: an inbox when one
 * lists it, else the first listing of its account that has it, else All Mail.
 */
fun AppState.source(key: ThreadKey): Mailbox {
    val holding = listings.filter { (listing, value) ->
        value.threads.any { it.id == key.threadId && (it.accountId ?: listing.accountId) == key.accountId }
    }.keys
    if (holding.any { it.mailbox.isInboxLike }) return Mailbox.Inbox
    return holding.firstOrNull { it.accountId == key.accountId }?.mailbox ?: Mailbox.AllMail
}

/** Takes a thread out of the account's inboxes and All inboxes (a move, Done). */
internal fun AppModel.removeFromInboxes(key: ThreadKey) = _state.update { state ->
    state.copy(listings = state.listings.mapValues { (listing, value) ->
        if ((listing.accountId == key.accountId || listing.isEveryAccount) && listing.mailbox.isInboxLike) {
            value.copy(threads = value.threads.filterNot { it.isThread(key, listing) })
        } else {
            value
        }
    })
}

/** Takes a thread out of every listing, Search's results and the open thread (blocked, its mail elsewhere now). */
internal fun AppModel.removeEverywhere(key: ThreadKey) = remove(key)

/** Changes a thread's row wherever it is listed, among Search's results, and in the open thread. */
internal fun AppModel.changeRow(key: ThreadKey, change: (ThreadRow) -> ThreadRow) = _state.update { state ->
    state.copy(
        listings = state.listings.mapValues { (listing, value) ->
            if (value.threads.none { it.isThread(key, listing) }) value
            else value.copy(threads = value.threads.map { if (it.isThread(key, listing)) change(it) else it })
        },
        search = state.search.copy(results = state.search.results.map { if (it.isThread(key, null)) change(it) else it }),
        opened = state.opened[key]?.let { state.opened + (key to it.copy(row = change(it.row))) } ?: state.opened,
    )
}

/** Changes every row of an account, wherever it is listed, and among Search's results. */
internal fun AppModel.changeRows(accountId: String, change: (ThreadRow) -> ThreadRow) = _state.update { state ->
    state.copy(
        listings = state.listings.mapValues { (listing, value) ->
            value.copy(threads = value.threads.map { if ((it.accountId ?: listing.accountId) == accountId) change(it) else it })
        },
        search = state.search.copy(results = state.search.results.map { if (it.accountId == accountId) change(it) else it }),
    )
}

/**
 * Takes back a change to a thread the engine refused: what differs between [before] it and
 * [after] it, in its listings, Search's results and the open threads. What else changed
 * meanwhile (other threads, a refresh, another action on this one) stays.
 */
internal fun AppModel.putBack(key: ThreadKey, before: AppState, after: AppState) {
    val item = bulkItems(listOf(key), before).firstOrNull() ?: return
    val places = item.places - after.listingsOf(key).toSet()
    val set = after.thread(key)
    val now = _state.value.thread(key)
    val row = if (set == null || now == null) item.row else item.row.copy(
        unread = if (item.row.unread != set.unread) item.row.unread else now.unread,
        starred = if (item.row.starred != set.starred) item.row.starred else now.starred,
        labels = if (item.row.labels != set.labels) item.row.labels else now.labels,
    )
    val found = before.search.results.indexOfFirst { it.isThread(key, null) }
        .takeIf { after.search.results.none { it.isThread(key, null) } } ?: -1
    _state.update { state ->
        val opened = before.opened[key]?.takeIf { key !in after.opened && key !in state.opened }
        val results = state.search.results
        val isBack = found >= 0 && state.search.run == before.search.run && results.none { it.isThread(key, null) }
        state.copy(
            opened = if (opened == null) state.opened else state.opened + (key to opened),
            search = if (!isBack) state.search else state.search.copy(
                results = results.toMutableList().apply { add(minOf(found, size), before.search.results[found]) },
            ),
        )
    }
    // Taken out of other lists by another action: still kept out of those.
    val leftElsewhere = left.filter { it.thread == key && it.listing !in places }
    putBack(listOf(BulkItem(key, row, places)))
    left += leftElsewhere
}

/**
 * Saves the label sheet (New label, Edit label) with the label's whole name [path]
 * ("Parent/Name") and its [color] (`#rrggbb`, null for none): a new label made, given its
 * colour, and put on its thread when it has one; or the label's colour kept first (a renamed
 * folder keeps it), then the label renamed, [onRenamed] then told the account's label names
 * before it (for the folds). Network.
 */
fun AppModel.saveLabel(edit: LabelEdit, path: String, color: String?, onRenamed: (names: List<String>) -> Unit = {}) {
    work.launch {
        when (edit) {
            is LabelEdit.New -> {
                val label = createLabel(path, edit.accountId) ?: return@launch
                if (color != null) setLabelColor(label, color, edit.accountId)
                val thread = edit.thread ?: return@launch
                if (label.id !in _state.value.labelIds(thread)) toggleLabel(label, thread)
            }
            is LabelEdit.Rename -> {
                // The colour first: a renamed folder keeps it.
                val current = _state.value.labels(edit.accountId).firstOrNull { it.id == edit.label.id } ?: edit.label
                if (current.color != color) setLabelColor(current, color, edit.accountId)
                if (path == edit.label.name) return@launch
                val names = _state.value.labels(edit.accountId).map { it.name }
                if (renameLabel(edit.label, path, edit.accountId)) onRenamed(names)
            }
            is LabelEdit.Delete -> Unit
        }
    }
}
