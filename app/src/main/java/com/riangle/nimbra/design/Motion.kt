package com.riangle.nimbra.design

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * The app's one set of speeds, curves and springs. What arrives slows into its place; what
 * leaves speeds up, and takes less time. Compose ends all of it at once when the system turns
 * animations off.
 */
object Motion {
    /** Leaving, and small changes in place (a check, a color). */
    const val SHORT = 200
    /** Arriving: a bar's words, a menu, a message unfolding. */
    const val MEDIUM = 300
    /** A whole page or sheet. */
    const val LONG = 400
    /** From one part of a page, or one row, to the next as they come in. */
    const val STAGGER = 40
    /** The rows that wait for the ones above them; any after come in together. */
    const val STAGGERED_ROWS = 8
    /** One turn of a spinner. */
    const val TURN = 1000

    private val Arrive = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    private val Leave = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> arrive(millis: Int = MEDIUM, delay: Int = 0): TweenSpec<T> = tween(millis, delay, Arrive)

    fun <T> leave(millis: Int = SHORT): TweenSpec<T> = tween(millis, easing = Leave)

    /** To its place without passing it: bars, and cards changing size. */
    fun <T> glide(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 400f)

    /** What a finger moves or presses: quick, with the least give at the end. */
    fun <T> firm(): SpringSpec<T> = spring(dampingRatio = 0.85f, stiffness = 500f)

    fun turning(): InfiniteRepeatableSpec<Float> = infiniteRepeatable(tween(TURN, easing = LinearEasing))
}

/** How far the page under another drifts as that one covers it (of its width), and how much of it still shows. */
private const val UnderDrift = 4
private const val UnderAlpha = 0.4f

/** A page opens over another: in from the end, the one under it drifting ahead of it, dimmer. */
fun AnimatedContentTransitionScope<*>.openEnter(): EnterTransition = slideIntoContainer(SlideDirection.Start, Motion.arrive(Motion.LONG))

fun AnimatedContentTransitionScope<*>.openExit(): ExitTransition =
    slideOutOfContainer(SlideDirection.Start, Motion.arrive(Motion.LONG)) { it / UnderDrift } + fadeOut(Motion.arrive(Motion.LONG), UnderAlpha)

/** The page on top closes, back out to the end, and the one under it comes back. */
fun AnimatedContentTransitionScope<*>.closeEnter(): EnterTransition =
    slideIntoContainer(SlideDirection.End, Motion.arrive()) { it / UnderDrift } + fadeIn(Motion.arrive(), UnderAlpha)

fun AnimatedContentTransitionScope<*>.closeExit(): ExitTransition = slideOutOfContainer(SlideDirection.End, Motion.arrive())

fun AnimatedContentTransitionScope<*>.pageChange(opens: Boolean): ContentTransform =
    if (opens) openEnter() togetherWith openExit() else closeEnter() togetherWith closeExit()

/** From one tab to the one beside it: a short step [towards] it, as neither is over the other. */
fun AnimatedContentTransitionScope<*>.tabEnter(towards: SlideDirection): EnterTransition =
    slideIntoContainer(towards, Motion.arrive()) { it / 12 } + fadeIn(Motion.arrive())

fun AnimatedContentTransitionScope<*>.tabExit(towards: SlideDirection): ExitTransition =
    slideOutOfContainer(towards, Motion.leave()) { it / 12 } + fadeOut(Motion.leave())

/** One thing in another's place, with no direction between them. */
fun fadeThrough(): ContentTransform = fadeIn(Motion.arrive()) togetherWith fadeOut(Motion.leave())

/** A bar or a notice at the foot of the screen: up into view, and back down out of it, gone before another takes its place. */
val barEnter: EnterTransition = slideInVertically(Motion.glide()) { it * 2 } + fadeIn(Motion.arrive())
val barExit: ExitTransition = slideOutVertically(Motion.leave()) { it * 2 } + fadeOut(Motion.arrive(Motion.SHORT))

/** A sheet over the whole screen, from its foot. */
val sheetEnter: EnterTransition = slideInVertically(Motion.arrive(Motion.LONG)) { it }
val sheetExit: ExitTransition = slideOutVertically(Motion.leave(Motion.MEDIUM)) { it }

/** A page over all the columns, or a sheet's centred page: a little up into its place. */
val liftEnter: EnterTransition = slideInVertically(Motion.arrive()) { it / 12 } + fadeIn(Motion.arrive())
val liftExit: ExitTransition = slideOutVertically(Motion.leave()) { it / 12 } + fadeOut(Motion.leave())

/** A thread over Search's results, where nothing takes its place as it closes ([openEnter] needs a page both ways). */
val overlayEnter: EnterTransition = slideInHorizontally(Motion.arrive(Motion.LONG)) { it }
val overlayExit: ExitTransition = slideOutHorizontally(Motion.arrive()) { it }

/** The sidebar and the list, from the start's side. */
val sideEnter: EnterTransition = slideInHorizontally(Motion.arrive()) { -it / 2 } + fadeIn(Motion.arrive())
val sideExit: ExitTransition = slideOutHorizontally(Motion.leave()) { -it / 2 } + fadeOut(Motion.leave())

/** More of a card or a message, opening under the row that shows it. */
val revealEnter: EnterTransition = expandVertically(Motion.arrive()) + fadeIn(Motion.arrive())
val revealExit: ExitTransition = shrinkVertically(Motion.leave()) + fadeOut(Motion.leave())

/** A button gives a little under the finger. Goes before its shape and fill, so all of it does. */
@Composable
fun Modifier.pressScale(presses: InteractionSource): Modifier {
    val pressed by presses.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.95f else 1f, Motion.firm(), label = "press")
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/** A part of a page that fades and rises into place once the page has [arrived], after the parts before it. */
@Composable
fun Modifier.arrival(arrived: Boolean, order: Int): Modifier {
    val progress = animateFloatAsState(
        if (arrived) 1f else 0f,
        Motion.arrive(Motion.LONG, delay = Motion.STAGGER * (order + 2)),
        label = "arrival",
    )
    return graphicsLayer {
        alpha = progress.value
        translationY = 14.dp.toPx() * (1f - progress.value)
    }
}
