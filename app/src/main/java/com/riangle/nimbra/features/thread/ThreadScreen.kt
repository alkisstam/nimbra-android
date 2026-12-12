package com.riangle.nimbra.features.thread

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riangle.nimbra.R
import com.riangle.nimbra.core.MailMessage
import com.riangle.nimbra.core.MailThread
import com.riangle.nimbra.core.ThreadRow
import com.riangle.nimbra.design.Avatar
import com.riangle.nimbra.design.Icon
import com.riangle.nimbra.design.NimbraIcon
import com.riangle.nimbra.design.NimbraTextStyle
import com.riangle.nimbra.design.NimbraTheme
import com.riangle.nimbra.model.MailDate

/** 03 · Thread: the subject in the header, then each message with its sender and time, the text as read. */
@Composable
fun ThreadScreen(row: ThreadRow?, thread: MailThread?, onBack: () -> Unit) {
    val colors = NimbraTheme.colors
    Column(Modifier.fillMaxSize().background(colors.bgList).statusBarsPadding()) {
        // The header: Back, then the subject on one line.
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(NimbraIcon.Back, size = 22.dp, contentDescription = stringResource(R.string.back))
            }
            Text(
                row?.subject?.ifEmpty { null } ?: stringResource(R.string.no_subject),
                style = NimbraTextStyle.Headline.style,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 4.dp).semantics { heading() },
            )
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        ) {
            if (thread == null) {
                item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.accent)
                    }
                }
            } else {
                items(thread.messages, key = { it.key + it.timestampMs }) { message ->
                    MessageView(message)
                    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = colors.borderSubtle)
                }
            }
        }
    }
}

@Composable
private fun MessageView(message: MailMessage) {
    val colors = NimbraTheme.colors
    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = message.from.name, address = message.from.address, size = 36.dp)
            Column(Modifier.weight(1f)) {
                Text(message.sender.ifEmpty { message.from.address }, style = NimbraTextStyle.Sender.style, color = colors.textPrimary, maxLines = 1)
                Text(message.from.address, style = NimbraTextStyle.Footnote.style, color = colors.textTertiary, maxLines = 1)
            }
            Text(MailDate.short(message.timestampMs, stringResource(R.string.yesterday)), style = NimbraTextStyle.Footnote.style, color = colors.textTertiary)
        }
        Text(message.text.ifEmpty { message.snippet }, style = NimbraTextStyle.Reading.style, color = colors.textPrimary)
    }
}
