package com.riangle.nimbra.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text reads on the backdrop, on cards and sheets, and on glass over anything. */
class GlassColorsTest {
    private fun everyTheme(check: (NimbraColors, String) -> Unit) {
        for (theme in ThemeColors.entries) for (dark in listOf(false, true)) check(NimbraColors.of(theme, dark), "$theme dark=$dark")
    }

    @Test fun textReadsOnEveryGround() = everyTheme { colors, name ->
        for (text in listOf(colors.textPrimary, colors.textSecondary, colors.textTertiary)) {
            val worst = colors.textGrounds().minOf { contrast(text, it) }
            assertTrue("$name $text: $worst", worst >= 4.5f)
        }
    }

    @Test fun glassReadsOverBlackAndWhite() = everyTheme { colors, name ->
        for (under in listOf(Color.Black, Color.White)) {
            val glass = colors.surfaceRaised.copy(alpha = colors.glassTint).compositeOver(under)
            val contrast = contrast(colors.textPrimary, glass)
            assertTrue("$name over $under: $contrast", contrast >= 4.5f)
        }
    }
}
