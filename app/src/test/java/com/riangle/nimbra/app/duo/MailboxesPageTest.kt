package com.riangle.nimbra.app.duo

import com.riangle.nimbra.model.ListingKey
import com.riangle.nimbra.model.ThreadKey
import org.junit.Assert.assertEquals
import org.junit.Test

/** What Back shows on the foldable's Mailboxes, page by page. */
class MailboxesPageTest {
    private val inbox = MailboxesPage(null, null)
    private val mailbox = MailboxesPage(ListingKey.allInboxes, null)
    private val thread = ThreadKey("ana@example.com", "thread")

    @Test fun backGoesFromTheThreadToItsMailboxToTheInbox() {
        val opened = mailbox.copy(pushed = thread)
        assertEquals(mailbox, opened.under)
        assertEquals(inbox, opened.under.under)
        assertEquals(listOf(2, 1, 0), listOf(opened, mailbox, inbox).map { it.depth })
    }

    @Test fun aThreadOpenedFromTheInboxGoesBackToIt() {
        val opened = MailboxesPage(null, thread)
        assertEquals(inbox, opened.under)
        assertEquals(1, opened.depth)
    }
}
