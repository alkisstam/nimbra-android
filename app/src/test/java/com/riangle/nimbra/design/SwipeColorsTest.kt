package com.riangle.nimbra.design

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** The words on a swipe button read on its colour. */
class SwipeColorsTest {
    @Test fun labelsReadOnEveryColorInEveryTheme() {
        for (theme in ThemeColors.entries) for (dark in listOf(false, true)) for (role in SwipeRole.entries) {
            val tint = role.tint(NimbraColors.of(theme, dark))
            val (low, high) = listOf(tint.luminance(), onSwipeTint(tint).luminance()).sorted()
            val contrast = (high + 0.05f) / (low + 0.05f)
            assertTrue("$theme dark=$dark $role: $contrast", contrast >= 4.5f)
        }
    }
}
