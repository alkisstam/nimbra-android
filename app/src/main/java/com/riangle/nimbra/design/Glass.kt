package com.riangle.nimbra.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** What is under floating glass, kept by [glassSource] and drawn, blurred, by each [glass] over it. */
@Stable
class GlassSource internal constructor(internal val layer: GraphicsLayer) {
    internal var position by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberGlassSource(): GlassSource {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassSource(layer) }
}

/**
 * The source under the glass here. Provide it only around what floats over the source, never
 * inside it: glass that is part of its own source would draw itself without end.
 */
val LocalGlassSource = compositionLocalOf<GlassSource?> { null }

/**
 * Content that glass floats over: lists only. A web view in it, as in a thread, crashes Android's
 * renderer once it is drawn blurred, so glass over a thread has no source.
 */
@Composable
fun Modifier.glassSource(source: GlassSource): Modifier {
    var position by remember { mutableStateOf(Offset.Zero) }
    return onGloballyPositioned { position = it.positionInRoot() }
        .drawWithContent {
            // Not drawn from the layer itself: two pages share it while one gives way to the other,
            // each moving on its own, so the last one drawn says where it is.
            source.position = position
            source.layer.record { this@drawWithContent.drawContent() }
            drawContent()
        }
}

/**
 * Frosted glass: what is under it ([LocalGlassSource]) blurred, a tint of the raised surface, light
 * from above and a thin edge. With no source it can't blur, so its tint hides what is under it instead.
 */
@Composable
fun Modifier.glass(shape: Shape = CircleShape): Modifier {
    val colors = NimbraTheme.colors
    val source = LocalGlassSource.current
    return clip(shape)
        .then(if (source != null) Modifier.blurs(source) else Modifier)
        .background(colors.surfaceRaised.copy(alpha = if (source != null) colors.glassTint else PLAIN_TINT))
        .background(colors.surfaceGlass)
        .glassLight(shape)
}

/** The light on glass: a sheen from above, and an edge that catches it. */
@Composable
fun Modifier.glassLight(shape: Shape): Modifier {
    val dark = NimbraTheme.colors.isDark
    val sheen = Color.White.copy(alpha = if (dark) 0.05f else 0.4f)
    return background(Brush.verticalGradient(listOf(sheen, sheen.copy(alpha = 0f))), shape)
        .border(glassEdge(), shape)
}

@Composable
internal fun glassEdge(): BorderStroke {
    val edge = if (NimbraTheme.colors.isDark) listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.07f)) else listOf(Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.12f))
    return BorderStroke(1.dp, Brush.verticalGradient(edge))
}

/** A pop-up menu: Material's, with glass's edge and the kit's menu corners. */
@Composable
fun GlassMenu(expanded: Boolean, onDismissRequest: () -> Unit, offset: DpOffset = DpOffset.Zero, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = offset,
        shape = MenuShape,
        // Solid: with no blur in its window, the rows and its own shadow would show through.
        containerColor = NimbraTheme.colors.surfaceSheet.copy(alpha = 1f),
        border = glassEdge(),
        content = content,
    )
}

/** The corners of a floating menu. */
internal val MenuShape = RoundedCornerShape(22.dp)

@Composable
private fun Modifier.blurs(source: GlassSource): Modifier {
    val blurred = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    return onGloballyPositioned { position = it.positionInRoot() }
        .drawBehind {
            val radius = BlurRadius.toPx()
            blurred.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            val offset = source.position - position
            blurred.record { translate(offset.x, offset.y) { drawLayer(source.layer) } }
            drawLayer(blurred)
        }
}

/** A page's [ground] with the theme's own light on it: three still, faint glows for glass to pick up. */
@Composable
fun Modifier.backdrop(ground: Color = NimbraTheme.colors.bgList): Modifier {
    val colors = NimbraTheme.colors
    return background(ground).drawWithCache {
        val radius = (size.maxDimension * 0.55f).coerceAtLeast(1f)
        fun glow(color: Color, x: Float, y: Float) = Brush.radialGradient(
            listOf(color.copy(alpha = colors.glow), color.copy(alpha = 0f)),
            center = Offset(size.width * x, size.height * y),
            radius = radius,
        )
        val glows = listOf(glow(colors.brandViolet, 0f, 0f), glow(colors.brandRose, 1f, 0.45f), glow(colors.brandOrchid, 0.1f, 1f))
        onDrawBehind { glows.forEach { drawRect(it) } }
    }
}

private val BlurRadius = 20.dp

/** How much of what is under the glass its tint hides where there is no blur. */
private const val PLAIN_TINT = 0.94f
