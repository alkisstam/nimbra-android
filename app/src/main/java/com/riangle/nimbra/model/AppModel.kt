package com.riangle.nimbra.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riangle.nimbra.core.Account
import com.riangle.nimbra.core.AccountKind
import com.riangle.nimbra.core.MailThread
import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.SplitCategory
import com.riangle.nimbra.core.ThreadRow
import com.riangle.nimbra.engine.EngineHost
import com.riangle.nimbra.engine.MailError
import com.riangle.nimbra.engine.MailEngine
import com.riangle.nimbra.engine.OAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Where the app is: opening the engine, connecting a first account, or reading mail. */
enum class Phase { Starting, Welcome, SignedIn, Failed }

/** One mailbox of one account. */
data class ListingKey(val accountId: String, val mailbox: Mailbox)

/** A mailbox's threads as far as they are listed. */
data class Listing(
    val threads: List<ThreadRow> = emptyList(),
    /** Where the next page starts; null at the end. */
    val nextPage: String? = null,
    /** Brought up to date from the server since the app opened. */
    val isFresh: Boolean = false,
)

/** A thread of an account. */
data class ThreadKey(val accountId: String, val threadId: String)

/** Something to tell the person, worded by the screen (strings are resources). */
sealed interface Notice {
    data class NotConfigured(val provider: OAuthProvider) : Notice
    data class Failed(val error: MailError) : Notice
    data object OtherAddressComing : Notice
}

/** The app's state, as the iOS app's `AppModel` keeps it. */
data class AppState(
    val phase: Phase = Phase.Starting,
    val accounts: List<Account> = emptyList(),
    /** The account the Inbox shows. */
    val accountId: String? = null,
    /** The split inbox's category shown; null for the whole Inbox. */
    val split: SplitCategory? = null,
    val listings: Map<ListingKey, Listing> = emptyMap(),
    /** Unread threads per account, by label id ("INBOX", "CATEGORY_PERSONAL"). */
    val unread: Map<String, Map<String, Int>> = emptyMap(),
    val threads: Map<ThreadKey, MailThread> = emptyMap(),
    val isOffline: Boolean = false,
    /** Accounts whose sign-in is gone. */
    val signedOut: Set<String> = emptySet(),
    val isSigningIn: Boolean = false,
    val notice: Notice? = null,
) {
    val account: Account? get() = accounts.firstOrNull { it.id == accountId }

    /** A Gmail account has Primary, Updates, Promotions and Social as chips. */
    val inboxHasSplit: Boolean get() = account?.kind == AccountKind.GMAIL

    val inboxKey: ListingKey? get() = accountId?.let { ListingKey(it, inboxMailbox(split)) }

    val inboxListing: Listing? get() = inboxKey?.let { listings[it] }

    fun unreadCount(category: SplitCategory?): Int =
        accountId?.let { unread[it]?.get(category?.labelId ?: "INBOX") } ?: 0

    fun row(key: ThreadKey): ThreadRow? =
        listings.entries.firstNotNullOfOrNull { (listing, value) ->
            if (listing.accountId == key.accountId) value.threads.firstOrNull { it.id == key.threadId } else null
        }
}

/**
 * The app's model: state the screens read, and what they call. Engine calls go through
 * [EngineHost] on its own threads; the state changes on the main thread.
 *
 * Errors: [engine] returns null on failure and hands the error to [handle]: offline sets
 * `isOffline` (never a notice), a gone sign-in adds the account to `signedOut`, and
 * `report = true` (what the person did) shows a notice.
 */
class AppModel(
    private val open: suspend () -> EngineHost,
    private val scope: CoroutineScope? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    /** Sign-in pages to open (in a Custom Tab), one at a time. */
    private val _pages = Channel<String>(Channel.BUFFERED)
    val pages = _pages.receiveAsFlow()

    private var host: EngineHost? = null
    /** The sign-in waiting for its page to come back. */
    private var pending: PendingSignIn? = null

    private data class PendingSignIn(val provider: OAuthProvider, val requestId: String, val scheme: String)

    private val work: CoroutineScope get() = scope ?: viewModelScope

    fun start() {
        if (host != null) return
        work.launch {
            host = try {
                open()
            } catch (error: Throwable) {
                _state.update { it.copy(phase = Phase.Failed, notice = Notice.Failed(MailError.from(error))) }
                return@launch
            }
            reloadAccounts()
            if (_state.value.accounts.isEmpty()) {
                _state.update { it.copy(phase = Phase.Welcome) }
            } else {
                _state.update { it.copy(phase = Phase.SignedIn) }
                showInbox()
            }
        }
    }

    fun dismissNotice() = _state.update { it.copy(notice = null) }

    // Accounts

    private suspend fun reloadAccounts() {
        val accounts = engine(null) { it.accounts() } ?: return
        _state.update { state ->
            val shown = state.accountId?.takeIf { id -> accounts.any { it.id == id } }
                ?: accounts.firstOrNull { it.isDefault }?.id
                ?: accounts.firstOrNull()?.id
            state.copy(accounts = accounts, accountId = shown)
        }
    }

    /** "Use another address": IMAP setup comes next on Android. */
    fun useOtherAddress() = _state.update { it.copy(notice = Notice.OtherAddressComing) }

    /**
     * Signs in with Google or Microsoft on the provider's own page: asks the engine for the
     * page, and hands it to the screen to open. [finishSignIn] takes the page's answer.
     */
    fun signIn(provider: OAuthProvider) {
        val host = host ?: return
        val redirect = host.oauth.redirect(provider)
        if (redirect == null) {
            _state.update { it.copy(notice = Notice.NotConfigured(provider)) }
            return
        }
        work.launch {
            _state.update { it.copy(isSigningIn = true) }
            pending?.let { old -> engine(null) { it.cancelSignIn(old.requestId) } }
            pending = null
            val request = engine(null, report = true) { engine ->
                when (provider) {
                    OAuthProvider.Google -> engine.beginGoogleSignIn(redirect.uri, null, false)
                    OAuthProvider.Microsoft -> engine.beginMicrosoftSignIn(redirect.uri, null, null)
                }
            }
            _state.update { it.copy(isSigningIn = false) }
            if (request != null) {
                pending = PendingSignIn(provider, request.id, redirect.scheme)
                _pages.send(request.url)
            }
        }
    }

    /**
     * The provider's page came back to the app ([callback], the redirect with its answer).
     * Taken only while a sign-in started here waits for that scheme, and only once.
     */
    fun finishSignIn(callback: String) {
        val waiting = pending ?: return
        if (!callback.startsWith(waiting.scheme + ":")) return
        pending = null
        work.launch {
            _state.update { it.copy(isSigningIn = true) }
            val added = engine(null, report = true) { engine ->
                when (waiting.provider) {
                    OAuthProvider.Google -> engine.finishGoogleSignIn(waiting.requestId, callback)
                    OAuthProvider.Microsoft -> engine.finishMicrosoftSignIn(waiting.requestId, callback)
                }
            }
            _state.update { it.copy(isSigningIn = false) }
            if (added != null) {
                reloadAccounts()
                _state.update { it.copy(phase = Phase.SignedIn, accountId = added.id, split = null) }
                showInbox()
            }
        }
    }

    // Mailboxes

    /** The Inbox: what the device keeps at once, then brought up to date. */
    fun showInbox() {
        val key = _state.value.inboxKey ?: return
        work.launch {
            engine(key.accountId) { it.cachedThreads(key.accountId, key.mailbox) }?.let { rows ->
                _state.update { state ->
                    val listing = state.listings[key] ?: Listing()
                    state.copy(listings = state.listings + (key to listing.copy(threads = rows)))
                }
            }
            loadCounts(key.accountId)
            refresh(key)
        }
    }

    fun selectSplit(category: SplitCategory?) {
        _state.update { it.copy(split = category) }
        showInbox()
    }

    /** Pull to refresh, or the app back in front. */
    fun refreshInbox() {
        val key = _state.value.inboxKey ?: return
        work.launch { refresh(key) }
    }

    private suspend fun refresh(key: ListingKey) {
        val page = engine(key.accountId) { it.refreshMailbox(key.accountId, key.mailbox) } ?: return
        reached(key.accountId)
        _state.update { state ->
            state.copy(listings = state.listings + (key to Listing(page.threads, page.nextPage, isFresh = true)))
        }
        loadCounts(key.accountId)
    }

    /** The next page of the Inbox, as the list reaches its end. */
    fun loadMoreInbox() {
        val key = _state.value.inboxKey ?: return
        val next = _state.value.listings[key]?.nextPage ?: return
        work.launch {
            val page = engine(key.accountId) { it.loadMore(key.accountId, key.mailbox, next) } ?: return@launch
            _state.update { state ->
                val listing = state.listings[key] ?: Listing()
                if (listing.nextPage != next) return@update state
                val seen = listing.threads.map { it.id }.toSet()
                val more = listing.copy(threads = listing.threads + page.threads.filter { it.id !in seen }, nextPage = page.nextPage)
                state.copy(listings = state.listings + (key to more))
            }
        }
    }

    private suspend fun loadCounts(accountId: String) {
        val counts = engine(accountId) { it.cachedCounts(accountId) } ?: return
        _state.update { state ->
            state.copy(unread = state.unread + (accountId to counts.associate { it.labelId to it.unread.toInt() }))
        }
    }

    // Reading

    /** A thread's messages: as kept at once, then from the server. */
    fun open(key: ThreadKey) {
        work.launch {
            engine(key.accountId) { it.cachedThread(key.accountId, key.threadId) }?.let { kept ->
                _state.update { it.copy(threads = it.threads + (key to kept)) }
            }
            val read = engine(key.accountId) { it.readThread(key.accountId, key.threadId) } ?: return@launch
            reached(key.accountId)
            _state.update { it.copy(threads = it.threads + (key to read)) }
        }
    }

    // Errors

    /** Runs engine calls for [accountId]; null when they failed (see the class). */
    private suspend fun <T> engine(accountId: String?, report: Boolean = false, work: (MailEngine) -> T): T? {
        val host = host ?: return null
        return try {
            host.call(work)
        } catch (error: MailError) {
            handle(error, accountId, report)
            null
        }
    }

    private fun handle(error: MailError, accountId: String?, report: Boolean) {
        _state.update { state ->
            when (error) {
                MailError.Offline -> state.copy(isOffline = true)
                is MailError.SignedOut -> {
                    val gone = error.accountId ?: accountId
                    state.copy(
                        signedOut = if (gone != null) state.signedOut + gone else state.signedOut,
                        notice = if (report) Notice.Failed(error) else state.notice,
                    )
                }
                else -> if (report) state.copy(notice = Notice.Failed(error)) else state
            }
        }
    }

    /** A call got through to the server: the account is online and signed in. */
    private fun reached(accountId: String) =
        _state.update { it.copy(isOffline = false, signedOut = it.signedOut - accountId) }
}
