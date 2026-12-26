package com.riangle.nimbra.design

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** How far a page goes as Back is dragged: its size, its corners, and its drift from the edge swiped (of its width). */
private const val BackScale = 0.9f
private val BackCorner = 28.dp
private const val BackDrift = 0.03f
private const val BackMillis = 200

/** Android's own curve for Back: the page answers the first of the drag most, and slows from there. */
private val BackEasing = CubicBezierEasing(0f, 0f, 0f, 1f)

/** The corners a page has at rest: the tablet's centred page's; none for one that fills the screen. */
val LocalPageCorner = compositionLocalOf { 0.dp }

private fun drift(edge: Int): Float = when (edge) {
    BackEventCompat.EDGE_LEFT -> BackDrift
    BackEventCompat.EDGE_RIGHT -> -BackDrift
    else -> 0f
}

/** Back as it is dragged over a page: how far, and from which edge. */
@Stable
class BackDrag {
    internal val progress = Animatable(0f)
    internal var edge by mutableIntStateOf(BackEventCompat.EDGE_NONE)

    /** How far the page has moved for it. */
    internal val moved: Float get() = BackEasing.transform(progress.value)

    /** The page eased back to its place. */
    suspend fun settle() {
        progress.animateTo(0f)
    }
}

/**
 * Back (predictive) for a page [Modifier.backDrag] moves: [onBack] once it is let go, or the page
 * eased back when it is not. The page stays as it was let go while it leaves.
 */
@Composable
fun rememberBackDrag(enabled: Boolean = true, onBack: () -> Unit): BackDrag {
    val drag = remember { BackDrag() }
    val scope = rememberCoroutineScope()
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect {
                drag.edge = it.swipeEdge
                drag.progress.snapTo(it.progress)
            }
            onBack()
        } catch (cancelled: CancellationException) {
            scope.launch { drag.settle() }
            throw cancelled
        }
    }
    // Shown again before it was gone.
    LaunchedEffect(enabled) { if (enabled) drag.settle() }
    return drag
}

/** The page smaller, and drifting from the edge, as Back is dragged; [cutsCorners] unless it has a shape of its own. */
@Composable
fun Modifier.backDrag(drag: BackDrag, cutsCorners: Boolean = true): Modifier {
    val page = graphicsLayer {
        val moved = drag.moved
        val scale = 1f - (1f - BackScale) * moved
        scaleX = scale
        scaleY = scale
        translationX = size.width * drift(drag.edge) * moved
    }
    return if (cutsCorners) page.pageCorners { drag.moved } else page
}

/** A page's corners rounded, and its outline drawn, as far as it was dragged. */
@Composable
private fun Modifier.pageCorners(progress: () -> Float): Modifier {
    val outline = NimbraTheme.colors.borderSubtle
    val rest = LocalPageCorner.current
    return graphicsLayer {
        shape = RoundedCornerShape(lerp(rest, BackCorner, progress()))
        clip = progress() > 0f
    }.drawWithContent {
        drawContent()
        if (progress() > 0f) drawRoundRect(outline, cornerRadius = CornerRadius(lerp(rest, BackCorner, progress()).toPx()), style = Stroke(2.dp.toPx()))
    }
}

/** A page over the others that Back (predictive) closes. */
@Composable
fun BackPage(enabled: Boolean = true, onBack: () -> Unit, content: @Composable () -> Unit) {
    val drag = rememberBackDrag(enabled, onBack)
    Box(Modifier.fillMaxSize().backDrag(drag)) { content() }
}

/** [backDrag]'s motion for a page that leaves its [AnimatedContent] or NavHost, faded once it is nearly there. */
fun pageBackExit(edge: Int): ExitTransition =
    scaleOut(tween(BackMillis, easing = BackEasing), targetScale = BackScale) +
        slideOutHorizontally(tween(BackMillis, easing = BackEasing)) { (it * drift(edge)).toInt() } +
        fadeOut(tween(BackMillis / 5, delayMillis = BackMillis * 4 / 5, easing = LinearEasing))

/** A page of [nav]'s, on a [backdrop] of its own [color]: Back dragged shows the one before it behind. [glass] blurs the page, for the bars over it. */
inline fun <reified T : Any> NavGraphBuilder.page(
    nav: NavHostController,
    color: Color,
    glass: GlassSource? = null,
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry ->
        LeavingPage(color, isDragged = { nav.currentBackStackEntry == entry }, glass) { content(entry) }
    }
}

/** [content] on a [backdrop] of [color], its corners rounded as it leaves; only when [isDragged], asked as it starts to. */
@Composable
fun AnimatedContentScope.LeavingPage(color: Color, isDragged: () -> Boolean, glass: GlassSource? = null, content: @Composable () -> Unit) {
    val leaves = transition.targetState == EnterExitState.PostExit
    var dragged by remember { mutableStateOf(false) }
    // A page opened over it, or Back tapped, is off the top of the stack by now: those only slide.
    LaunchedEffect(leaves) { dragged = leaves && isDragged() }
    val progress by transition.animateFloat({ tween(BackMillis, easing = BackEasing) }, label = "back") {
        if (it == EnterExitState.PostExit) 1f else 0f
    }
    Box(Modifier.fillMaxSize().pageCorners { if (dragged) progress else 0f }.then(if (glass != null) Modifier.glassSource(glass) else Modifier).backdrop(color)) { content() }
}

/**
 * Pages over one another, where no NavHost keeps them: [page] shown, and [under] it the one Back
 * (predictive) shows behind as it is dragged. [depth] is how many a page has under it;
 * [transitionSpec] how pages change otherwise.
 */
@Composable
fun <T> PageStack(
    page: T,
    under: T,
    depth: (T) -> Int,
    color: Color,
    onBack: () -> Unit,
    transitionSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (T) -> Unit,
) {
    val seeking = remember { SeekableTransitionState(page) }
    val scope = rememberCoroutineScope()
    var settling by remember { mutableStateOf<Job?>(null) }
    // The edge swiped, until the page dragged is gone or back in its place.
    var edge by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(page) {
        settling?.cancel()
        seeking.animateTo(page)
        edge = null
    }
    PredictiveBackHandler(enabled && depth(page) > 0) { events ->
        settling?.cancel()
        try {
            events.collect {
                edge = it.swipeEdge
                seeking.seekTo(it.progress, under)
            }
            onBack()
        } catch (cancelled: CancellationException) {
            settling = scope.launch {
                animate(seeking.fraction, 0f) { fraction, _ -> launch { seeking.seekTo(fraction) } }
                seeking.snapTo(page)
                edge = null
            }
            throw cancelled
        }
    }
    rememberTransition(seeking, label = "pages").AnimatedContent(
        modifier = modifier,
        transitionSpec = {
            val change = edge?.let { EnterTransition.None togetherWith pageBackExit(it) } ?: transitionSpec()
            change.apply { targetContentZIndex = depth(targetState).toFloat() }
        },
    ) { shown ->
        LeavingPage(color, isDragged = { edge != null }) { content(shown) }
    }
}
