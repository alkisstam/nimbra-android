package com.riangle.nimbra.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.riangle.nimbra.R

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semi_bold, FontWeight.SemiBold),
)
private val GeistMono = FontFamily(Font(R.font.geist_mono_medium, FontWeight.Medium))
private val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

/**
 * The `iOS/…` text styles from the Figma file, as the iOS app's `NimbraTextStyle`: Geist for
 * the interface, Instrument Serif for titles, Geist Mono for overlines. Sizes are in sp, so
 * they follow the font size the person set. Tracking is Figma's percentage of the size.
 */
enum class NimbraTextStyle(
    private val family: FontFamily,
    private val weight: FontWeight,
    private val italic: Boolean,
    private val size: Int,
    private val lineHeight: Int,
    private val trackingPercent: Float,
) {
    /** iOS/Large Title: a screen's serif title ("Inbox"). */
    LargeTitle(InstrumentSerif, FontWeight.Normal, false, 36, 40, -0.5f),
    LargeTitleItalic(InstrumentSerif, FontWeight.Normal, true, 36, 40, -0.5f),
    /** iOS/Title: a sheet's serif title. */
    Title(InstrumentSerif, FontWeight.Normal, false, 30, 36, -0.5f),
    TitleItalic(InstrumentSerif, FontWeight.Normal, true, 30, 36, -0.5f),
    /** iOS/Subject: an open thread's subject, in Geist as on the Mac. */
    Subject(Geist, FontWeight.SemiBold, false, 22, 28, 0f),
    /** The Inbox zero headline. */
    Display(InstrumentSerif, FontWeight.Normal, false, 64, 66, -1.5f),
    DisplayItalic(InstrumentSerif, FontWeight.Normal, true, 64, 66, -1.5f),
    /** The line under Inbox zero. */
    Quote(InstrumentSerif, FontWeight.Normal, true, 20, 26, 0f),
    Headline(Geist, FontWeight.SemiBold, false, 17, 22, -1f),
    Body(Geist, FontWeight.Normal, false, 17, 24, -0.6f),
    BodyMedium(Geist, FontWeight.Medium, false, 17, 24, -0.6f),
    /** iOS/Reading: a message's text, with room between lines. */
    Reading(Geist, FontWeight.Normal, false, 17, 27, -0.6f),
    /** iOS/Sender: a thread row's sender. */
    Sender(Geist, FontWeight.SemiBold, false, 16, 21, -0.8f),
    Subhead(Geist, FontWeight.Normal, false, 15, 20, -0.4f),
    SubheadMedium(Geist, FontWeight.Medium, false, 15, 20, -0.4f),
    Footnote(Geist, FontWeight.Normal, false, 13, 18, -0.2f),
    Caption(Geist, FontWeight.Medium, false, 12, 16, -0.2f),
    /** iOS/Tab: a tab bar label. */
    Tab(Geist, FontWeight.Medium, false, 10, 12, 0f),
    Mono(GeistMono, FontWeight.Medium, false, 12, 16, 0f),
    /** iOS/Overline: Geist Mono labels ("TODAY", the date). */
    Overline(GeistMono, FontWeight.Medium, false, 11, 14, 8f);

    val style: TextStyle by lazy {
        TextStyle(
            fontFamily = family,
            fontWeight = weight,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            fontSize = size.sp,
            lineHeight = lineHeight.sp,
            letterSpacing = (trackingPercent / 100f).em,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        )
    }
}
