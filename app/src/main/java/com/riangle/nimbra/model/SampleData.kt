package com.riangle.nimbra.model

import com.riangle.nimbra.core.Account
import com.riangle.nimbra.core.AccountKind
import com.riangle.nimbra.core.Authenticity
import com.riangle.nimbra.core.MailMessage
import com.riangle.nimbra.core.MailThread
import com.riangle.nimbra.core.Person
import com.riangle.nimbra.core.SplitCategory
import com.riangle.nimbra.core.ThreadRow
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * The mail the previews, the tests and the demo launch (`--ez signedIn true`) show: the same
 * threads as the Figma frames and the iOS app's `SampleData`. [SampleEngine] serves it as
 * the engine would. Never shown to someone who signed in.
 */
object SampleData {
    val me = Person("Luan Gjokaj", "luan@riangle.com")
    val mira = Person("Mira Kovač", "mira@northwind.studio")
    val jonah = Person("Jonah Reyes", "jonah@northwind.studio")
    val ana = Person("Ana Petrović", "ana@northwind.studio")
    val stripe = Person("Stripe", "payouts@stripe.com")
    val linear = Person("Linear", "notifications@linear.app")
    val elena = Person("Elena Brooks", "elena@northwind.studio")

    /** A Gmail account (with the split inbox) and one with its own servers. */
    val work = Account(id = "sample-work", email = "luan@riangle.com", kind = AccountKind.GMAIL, isDefault = true, aliases = emptyList())
    val personal = Account(id = "sample-personal", email = "luan@example.com", kind = AccountKind.IMAP, isDefault = false, aliases = emptyList())
    val accounts = listOf(work, personal)

    /** A sample thread: its row, its messages, its account and its Gmail category. */
    data class Item(val account: Account, val row: ThreadRow, val thread: MailThread, val category: SplitCategory?)

    /** Times are today's (9:41 and earlier) or this week's. */
    fun mail(today: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): List<Item> {
        fun at(hour: Int, minute: Int) = today.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()
        fun daysAgo(days: Long, hour: Int = 10) =
            today.minusDays(days).atTime(LocalTime.of(hour, 0)).atZone(zone).toInstant().toEpochMilli()
        return listOf(
            item(
                work, "launch", "Q4 launch plan, final review", SplitCategory.PRIMARY,
                labels = listOf("Needs reply", "Product", "Due Fri"), unread = true, attachments = true,
                messages = listOf(
                    message(mira, listOf(me, jonah), daysAgo(2), "First pass of the deck. Timeline still says Nov 28, fixing now."),
                    message(jonah, listOf(mira, me), daysAgo(1), "Numbers look right to me. Looping Luan in for final sign-off."),
                    message(
                        mira, listOf(me, jonah), at(9, 41),
                        "Hi Luan,\n\nFinal deck is attached with the updated timeline. We pushed the public launch to " +
                            "December 9, so the new onboarding flow gets one more round of testing.\n\nTwo things before " +
                            "Friday: the pricing tiers on slide 14, and a date for the press embargo.",
                    ),
                ),
            ),
            item(
                work, "payout", "November payout", SplitCategory.UPDATES, unread = true,
                messages = listOf(message(stripe, listOf(me), at(9, 12), "€24,180.00 arrives Nov 22 in your account ending 4421.")),
            ),
            item(
                work, "audit", "Component audit", SplitCategory.PRIMARY, unread = true,
                messages = listOf(
                    message(elena, listOf(jonah), daysAgo(1), "Can you look at the menus before the review?"),
                    message(jonah, listOf(me), at(8, 47), "Two edge cases with focus rings in dark mode, and the menu spacing."),
                ),
            ),
            item(
                work, "offsite", "Lisbon offsite", SplitCategory.PRIMARY, labels = listOf("Travel"), attachments = true,
                messages = listOf(message(ana, listOf(me), at(7, 38), "Flights booked. Everyone lands Thursday afternoon, dinner at eight.")),
            ),
            item(
                work, "issues", "3 issues assigned", SplitCategory.UPDATES,
                messages = listOf(message(linear, listOf(me), at(7, 2), "NIM-214 Command palette fuzzy matching, and two more for this cycle.")),
            ),
            item(
                personal, "moodboard", "Nimbra moodboard", null,
                messages = listOf(message(elena, listOf(me), daysAgo(3), "Pulled a few more references for the aurora, see the board.")),
            ),
        )
    }

    private fun item(
        account: Account,
        id: String,
        subject: String,
        category: SplitCategory?,
        messages: List<MailMessage>,
        labels: List<String> = emptyList(),
        unread: Boolean = false,
        attachments: Boolean = false,
    ): Item {
        val latest = messages.last()
        val row = ThreadRow(
            id = id,
            accountId = account.id,
            sender = latest.from.name,
            senderAddress = latest.from.address,
            subject = subject,
            snippet = latest.snippet,
            timestampMs = latest.timestampMs,
            messageCount = messages.size.toUInt(),
            unread = unread,
            starred = false,
            labels = labels,
            participants = messages.map { it.from.name.substringBefore(' ') }.distinct().joinToString(", "),
            loaded = true,
            brandDomain = null,
            authenticity = Authenticity.PASS,
            hasAttachments = attachments,
        )
        return Item(account, row, MailThread(id, messages), category)
    }

    private fun message(from: Person, to: List<Person>, timestampMs: Long, body: String) = MailMessage(
        key = "$timestampMs",
        from = from,
        to = to,
        cc = emptyList(),
        bcc = emptyList(),
        replyTo = null,
        sender = from.name,
        address = from.address,
        others = emptyList(),
        messageId = "<$timestampMs@sample.nimbra>",
        timestampMs = timestampMs,
        snippet = body.replace('\n', ' ').replace(Regex(" +"), " ").take(140),
        blocks = emptyList(),
        text = body,
        html = null,
        attachments = emptyList(),
        unsubscribe = null,
        authenticity = Authenticity.PASS,
        ownCopy = false,
    )
}
