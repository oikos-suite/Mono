package com.wander.mono.ui.bar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.FollowDrag
import kotlin.math.roundToInt

/** What the live part's touches do: [pull] is what a vertical drag moves while the part does not open. */
internal class LiveTouches(
    val pull: FollowDrag,
    val onOptions: (BarPage) -> Unit,
    val swipeToSkip: Boolean,
)

/**
 * What is going on, beside the field: a round picture, two lines and a button at rest, and pulled up,
 * the page in full over the field ([BarPane]). It takes the width [LauncherBar] measures it at as its
 * smallest and lays the page out for the bar's whole width, so growing never re-wraps a word. Swiped
 * along, it turns to the next page. Over the drawer only its picture is left, and a tap on what plays
 * pauses it.
 */
@Composable
internal fun LivePart(
    page: BarPage,
    pages: List<BarPage>,
    state: BarState,
    pose: () -> BarPose,
    bar: BarViewModel,
    inDrawer: Boolean,
    touches: LiveTouches,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val drag by rememberUpdatedState(if (inDrawer || !page.expands) touches.pull else state)
    val turning = !inDrawer && !state.isOpen && pages.size > 1
    val height = with(LocalDensity.current) { BarHeight.roundToPx() }
    val gap = with(LocalDensity.current) { BarGap.roundToPx() }
    val narrowest = with(LocalDensity.current) { NARROWEST_STRIP.roundToPx() }
    CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
        Layout(
            content = {
                Box(Modifier.graphicsLayer { alpha = (1f - STRIP_FADE * state.expansion).coerceIn(0f, 1f) }) {
                    PageTurn(page, state) { shown ->
                        BarStrip(
                            shown,
                            bar,
                            words = { (1f - WORDS_FADE * pose().drawer).coerceIn(0f, 1f) },
                            enabled = !state.isOpen,
                            onTap = { bar.tap(shown, state, inDrawer) },
                            onOptions = { touches.onOptions(shown) },
                        )
                    }
                    if (pages.size > 1) PageDots(pages.indexOf(page), pages.size) { 1f - PAGES_FADE * pose().drawer }
                }
                if (page.expands && (state.isOpen || state.expansion > 0f)) {
                    Box(Modifier.graphicsLayer { alpha = (PANE_FADE * state.expansion - PANE_LATE).coerceIn(0f, 1f) }) {
                        BarPane(page, bar, touches.swipeToSkip)
                    }
                }
            },
            modifier = modifier
                .graphicsLayer {
                    val now = pose()
                    shape = liveShape(now)
                    clip = true
                    alpha = (now.live * (1f - FIELD_FADE * now.field)).coerceIn(0f, 1f)
                    val scale = 1f - FIELD_SINK * now.field
                    scaleX = scale
                    scaleY = scale
                }
                .background(scheme.surfaceContainerHigh)
                .then(
                    if (turning) {
                        Modifier.skipSwipe(canNext = true, canPrevious = true) {
                            state.turnBy(if (it == SkipDirection.Next) 1 else -1, pages)
                        }
                    } else {
                        Modifier
                    },
                )
                .draggable(
                    rememberDraggableState { drag.dragBy(it) },
                    Orientation.Vertical,
                    onDragStopped = { drag.release(it) },
                ),
        ) { measurables, constraints ->
            val own = constraints.minWidth
            val strip = measurables.first().measure(Constraints.fixed(maxOf(own, narrowest), height))
            val pane = measurables.getOrNull(1)?.measure(
                Constraints(constraints.maxWidth, constraints.maxWidth, 0, constraints.maxHeight),
            )
            if (pane != null) state.travel = (pane.height + gap).toFloat()
            val open = pane?.height ?: height
            val tall = (height + (open - height) * state.expansion).roundToInt().coerceAtLeast(height)
            layout(own, tall) {
                strip.placeRelative(0, 0)
                pane?.placeRelative(0, 0)
            }
        }
    }
}

/** A tap on [page]: it opens in full, or over the drawer does the one thing its picture stands for. */
private fun BarViewModel.tap(page: BarPage, state: BarState, inDrawer: Boolean) {
    when {
        inDrawer && page is BarPage.Music -> togglePlayPause()
        inDrawer && page is BarPage.Live -> open(page)
        page.expands -> state.open()
    }
}

/** The page shown, the next sliding in the way the swipe went as the last one leaves. */
@Composable
private fun PageTurn(page: BarPage, state: BarState, content: @Composable (BarPage) -> Unit) {
    val motion = MaterialTheme.motionScheme
    val shift = with(LocalDensity.current) { PAGE_SHIFT.roundToPx() }
    AnimatedContent(
        targetState = page,
        contentKey = { it.key },
        transitionSpec = {
            val way = state.turn * shift
            val come = slideInHorizontally(motion.defaultSpatialSpec()) { way } + fadeIn(motion.defaultEffectsSpec())
            val go = slideOutHorizontally(motion.defaultSpatialSpec()) { -way } + fadeOut(motion.fastEffectsSpec())
            come togetherWith go
        },
        label = "bar-page",
    ) { content(it) }
}

/** Which of the bar's pages this is, out of how many: one longer dot among small ones. */
@Composable
private fun BoxScope.PageDots(current: Int, count: Int, shown: () -> Float) {
    val color = LocalContentColor.current
    Row(
        Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 4.dp)
            .graphicsLayer { alpha = shown().coerceIn(0f, 1f) },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(count) { index ->
            val here = index == current
            Box(
                Modifier
                    .size(width = if (here) 12.dp else 4.dp, height = 4.dp)
                    .background(color.copy(alpha = if (here) HERE_ALPHA else ELSEWHERE_ALPHA), CircleShape),
            )
        }
    }
}

/** The strip never gets narrower than this: over the drawer it is cut, not squeezed. */
private val NARROWEST_STRIP = 250.dp
private val PAGE_SHIFT = 46.dp

/** The strip is gone a third of the way up, and the open page only shows over the last third. */
private const val STRIP_FADE = 3f
private const val PANE_FADE = 3f
private const val PANE_LATE = 2f

/** The words leave before the drawer has taken all of their room. */
private const val WORDS_FADE = 2.5f
private const val PAGES_FADE = 3f

/** The live part steps back as the field takes the whole bar. */
private const val FIELD_FADE = 1.6f
private const val FIELD_SINK = 0.12f

private const val HERE_ALPHA = 0.9f
private const val ELSEWHERE_ALPHA = 0.35f
