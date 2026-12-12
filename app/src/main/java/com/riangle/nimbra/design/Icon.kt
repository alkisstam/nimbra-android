package com.riangle.nimbra.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.riangle.nimbra.R

/**
 * The Figma kit's Lucide glyphs (the `Icon` set), vector drawables made by
 * `scripts/import-icons.py` from the iOS app's SVGs. Never a Material icon in their place.
 */
enum class NimbraIcon(@DrawableRes val drawable: Int) {
    Archive(R.drawable.ic_archive),
    Back(R.drawable.ic_back),
    Bell(R.drawable.ic_bell),
    Clip(R.drawable.ic_clip),
    Clock(R.drawable.ic_clock),
    Compose(R.drawable.ic_compose),
    Done(R.drawable.ic_done),
    Forward(R.drawable.ic_forward),
    Inbox(R.drawable.ic_inbox),
    More(R.drawable.ic_more),
    News(R.drawable.ic_news),
    Reply(R.drawable.ic_reply),
    Search(R.drawable.ic_search),
    Settings(R.drawable.ic_settings),
    Star(R.drawable.ic_star),
    Tag(R.drawable.ic_tag),
    Trash(R.drawable.ic_trash),
    Users(R.drawable.ic_users),
}

/** A glyph in [tint] (the text color it stands beside), decorative unless labelled. */
@Composable
fun Icon(
    icon: NimbraIcon,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = NimbraTheme.colors.textPrimary,
    contentDescription: String? = null,
) {
    androidx.compose.material3.Icon(
        painter = painterResource(icon.drawable),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}
