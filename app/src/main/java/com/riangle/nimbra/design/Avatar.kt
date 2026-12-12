package com.riangle.nimbra.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.riangle.nimbra.model.initials

/**
 * A person's initials on their tone's gradient, as the desktop and iOS draw them, with the
 * kit's hairline ring (white at 18%). Decorative: the name beside it is what is read.
 */
@Composable
fun Avatar(name: String, address: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val colors = NimbraTheme.colors
    val key = address.ifEmpty { name }
    Box(
        modifier = modifier
            .size(size)
            .background(Tone.of(key).gradient, CircleShape)
            .border(size / 28, colors.onAccent.copy(alpha = 0.18f), CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials(name, address),
            style = NimbraTextStyle.Sender.style.merge(
                TextStyle(fontSize = (size.value * 0.36f).sp, letterSpacing = 0.sp, lineHeight = (size.value * 0.36f).sp),
            ),
            color = colors.onAccent,
        )
    }
}
