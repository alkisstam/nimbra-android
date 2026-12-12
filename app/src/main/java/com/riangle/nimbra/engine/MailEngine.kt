package com.riangle.nimbra.engine

import com.riangle.nimbra.core.Account
import com.riangle.nimbra.core.Engine
import com.riangle.nimbra.core.LabelCount
import com.riangle.nimbra.core.MailThread
import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.core.MailboxEntry
import com.riangle.nimbra.core.SignInRequest
import com.riangle.nimbra.core.ThreadPage
import com.riangle.nimbra.core.ThreadRow

/**
 * The engine calls the app makes, with [Engine]'s exact signatures, as the iOS app's
 * `MailEngine` protocol. The app never names [Engine] elsewhere, so previews, the demo and
 * tests run on [com.riangle.nimbra.model.SampleEngine] or a fake.
 *
 * Every call blocks, some for as long as a server takes: call them through [EngineHost],
 * never on the main thread. Those marked "network" go to the mail service.
 */
interface MailEngine {
    fun accounts(): List<Account>

    /** Network: the account's mailboxes and labels. */
    fun mailboxes(accountId: String): List<MailboxEntry>

    /** What the device keeps of a mailbox. */
    fun cachedThreads(accountId: String, mailbox: Mailbox): List<ThreadRow>

    /** Network: brings a mailbox up to date; the whole list as kept. */
    fun refreshMailbox(accountId: String, mailbox: Mailbox): ThreadPage

    /** Network: the page after [page]. */
    fun loadMore(accountId: String, mailbox: Mailbox, page: String): ThreadPage

    /** Unread and total counts as last seen. */
    fun cachedCounts(accountId: String): List<LabelCount>

    /** A thread's messages as kept, or null when they aren't on the device. */
    fun cachedThread(accountId: String, threadId: String): MailThread?

    /** Network: a thread's messages, downloaded and kept. */
    fun readThread(accountId: String, threadId: String): MailThread

    fun beginGoogleSignIn(redirectUri: String, accountId: String?, fullAccess: Boolean): SignInRequest

    /** Network: trades the page's answer for the account's sign-in. */
    fun finishGoogleSignIn(requestId: String, callbackUrl: String): Account

    fun beginMicrosoftSignIn(redirectUri: String, accountId: String?, hint: String?): SignInRequest

    /** Network: trades the page's answer for the account's sign-in. */
    fun finishMicrosoftSignIn(requestId: String, callbackUrl: String): Account

    fun cancelSignIn(requestId: String)
}

/** The real engine (Rust, through UniFFI). */
class LiveEngine(private val engine: Engine) : MailEngine {
    override fun accounts() = engine.accounts()
    override fun mailboxes(accountId: String) = engine.mailboxes(accountId)
    override fun cachedThreads(accountId: String, mailbox: Mailbox) = engine.cachedThreads(accountId, mailbox)
    override fun refreshMailbox(accountId: String, mailbox: Mailbox) = engine.refreshMailbox(accountId, mailbox)
    override fun loadMore(accountId: String, mailbox: Mailbox, page: String) = engine.loadMore(accountId, mailbox, page)
    override fun cachedCounts(accountId: String) = engine.cachedCounts(accountId)
    override fun cachedThread(accountId: String, threadId: String) = engine.cachedThread(accountId, threadId)
    override fun readThread(accountId: String, threadId: String) = engine.readThread(accountId, threadId)
    override fun beginGoogleSignIn(redirectUri: String, accountId: String?, fullAccess: Boolean) =
        engine.beginGoogleSignIn(redirectUri, accountId, fullAccess)
    override fun finishGoogleSignIn(requestId: String, callbackUrl: String) =
        engine.finishGoogleSignIn(requestId, callbackUrl)
    override fun beginMicrosoftSignIn(redirectUri: String, accountId: String?, hint: String?) =
        engine.beginMicrosoftSignIn(redirectUri, accountId, hint)
    override fun finishMicrosoftSignIn(requestId: String, callbackUrl: String) =
        engine.finishMicrosoftSignIn(requestId, callbackUrl)
    override fun cancelSignIn(requestId: String) = engine.cancelSignIn(requestId)
}
