package com.wander.mono.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.wander.mono.core.apps.AppKey
import com.wander.mono.data.Focus
import com.wander.mono.ui.home.folders.flattenFolders
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest

/**
 * The [stored] focus while it lasts, null once it ends: one delay to its end (never a timer), then
 * [end] clears it. Home stops collecting while away, so an end passed during sleep is caught, and
 * cleared, as soon as it comes back.
 */
internal fun activeFocus(stored: Flow<Focus?>, end: suspend () -> Unit): Flow<Focus?> =
    stored.transformLatest { focus ->
        val left = focus?.let { it.until - System.currentTimeMillis() } ?: 0L
        if (focus != null && left > 0) {
            emit(focus)
            delay(left)
        }
        emit(null)
        if (focus != null) end()
    }.distinctUntilChanged()

/**
 * Home focused on one favourite: it alone, out of its folder, saying until when. Without [focus], or with
 * the favourite not on home, the rows are left as they are.
 */
internal fun withFocus(rows: List<HomeRow>, focus: Focus?): List<HomeRow> {
    if (focus == null) return rows
    val focused = flattenFolders(rows).firstOrNull { it is HomeRow.App && it.app.key == focus.app } as HomeRow.App?
    return if (focused == null) rows else listOf(focused.copy(focusedUntil = focus.until))
}

/** The favourite home is focused on now; null when it is not. */
internal fun focusedRow(rows: List<HomeRow>?): HomeRow.App? =
    rows.orEmpty().firstOrNull { it is HomeRow.App && it.focusedUntil != null } as HomeRow.App?

/** Whether a reply being typed to [app] sets [row] back: anything but the favourite it answers. */
internal fun dimmedByReply(row: HomeRow, app: AppKey?): Boolean =
    app != null && !(row is HomeRow.App && row.app.key == app)

/** Rows a reply sets back fade to [DIM_ALPHA], still there to tap, on the effects spec. */
@Composable
internal fun Modifier.replyDim(dimmed: Boolean): Modifier {
    val alpha by animateFloatAsState(
        if (dimmed) DIM_ALPHA else 1f,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "reply-dim",
    )
    return graphicsLayer { this.alpha = alpha }
}

private const val DIM_ALPHA = 0.25f
