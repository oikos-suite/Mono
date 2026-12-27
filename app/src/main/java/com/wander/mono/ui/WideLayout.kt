package com.wander.mono.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.components.FollowDrag
import com.wander.mono.ui.components.ReadableLayout

/**
 * Whether the window has room for home and the drawer side by side ([ReadableLayout.isWide]),
 * from the window's own size, so split screen and freeform windows count as what they are.
 */
@Composable
fun rememberWideWindow(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { ReadableLayout.isWide(size.width.toDp(), size.height.toDp()) }
}

/** The drawer as a panel beside home on a wide window: a card of its own, its apps in [columns]. */
data class SidePanel(val columns: Int)

/** As many columns of apps as the panel has room for. */
@Composable
fun rememberSidePanel(): SidePanel {
    val window = LocalWindowInfo.current.containerSize.width
    val width = with(LocalDensity.current) { (window * PANEL_SHARE).toDp() }
    return SidePanel(panelColumns(width))
}

internal fun panelColumns(width: Dp): Int = (width / ColumnWidth).toInt().coerceAtLeast(1)

/** [home] with the bar under it, and the [drawer] beside them as a card on the wallpaper. */
@Composable
fun WidePanes(home: @Composable BoxScope.() -> Unit, drawer: @Composable () -> Unit) {
    val edges = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
    Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(HOME_PANE_SHARE), content = home)
        Box(
            Modifier
                .weight(PANEL_SHARE)
                .windowInsetsPadding(edges)
                .padding(top = 16.dp, end = 24.dp, bottom = 16.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            drawer()
        }
    }
}

/**
 * Home's swipe up in the wide layout, where the drawer already stands beside home and has nowhere
 * to rise: a swipe past [threshold] px, or a flick faster than [fling] px/s, calls [onPull] (bring
 * up the side panel) once the finger lifts.
 */
@Stable
class PanelSearchPull internal constructor(
    private val threshold: Float,
    private val fling: Float,
    private val onPull: State<() -> Unit>,
) : FollowDrag {
    private var pulled = 0f
    private var dragging = false

    override val isDragging: Boolean get() = dragging

    override fun dragBy(deltaY: Float) {
        dragging = true
        pulled -= deltaY
    }

    override fun release(velocityY: Float) {
        if (!dragging) return
        dragging = false
        if (pulled >= threshold || -velocityY > fling) onPull.value()
        pulled = 0f
    }
}

@Composable
fun rememberPanelSearchPull(onPull: () -> Unit): PanelSearchPull {
    val current = rememberUpdatedState(onPull)
    val (threshold, fling) = with(LocalDensity.current) { PULL_DISTANCE.toPx() to FLING_VELOCITY.toPx() }
    return remember(threshold, fling) { PanelSearchPull(threshold, fling, current) }
}

/** The panel's part of the window's width. */
private const val PANEL_SHARE = 0.59f

/** What is left of it for home, at its start. */
const val HOME_PANE_SHARE = 1f - PANEL_SHARE

/** The least a column of apps takes: an icon and a name of average length. */
private val ColumnWidth = 280.dp

private val PULL_DISTANCE = 72.dp

/** Per second, as the drawer's own flick. */
private val FLING_VELOCITY = 400.dp
