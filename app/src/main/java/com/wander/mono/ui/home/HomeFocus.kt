package com.wander.mono.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.wander.mono.core.apps.AppKey
import com.wander.mono.data.Focus
import com.wander.mono.ui.components.AppBadge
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
 * Home focused on one favourite: every other favourite and folder loses its badge. Without [focus], or
 * with the favourite not on home, the rows are left as they are.
 */
internal fun withFocus(rows: List<HomeRow>, focus: Focus?): List<HomeRow> {
    val focused = focusedOnHome(rows, focus?.app) ?: return rows
    return rows.map { row ->
        if (row is HomeRow.App && row.app.key != focused) row.copy(badge = AppBadge.None) else row
    }
}

/** The [focused] favourite, when home shows it: only then does a focus set the rest back. */
internal fun focusedOnHome(rows: List<HomeRow>?, focused: AppKey?): AppKey? = focused?.takeIf { key ->
    rows.orEmpty().any { row ->
        row is HomeRow.App && row.app.key == key || row is HomeRow.Folder && row.apps.any { it.app.key == key }
    }
}

/** Whether a focus on [focused] sets [row] back: anything not of the focused favourite. */
internal fun dimmedByFocus(row: HomeRow, focused: AppKey?): Boolean = when {
    focused == null -> false
    row is HomeRow.App -> row.app.key != focused
    row is HomeRow.Folder -> row.apps.none { it.app.key == focused }
    row is NotificationRow -> row.app.key != focused
    row is DigestRow -> row.previews.none { it.app.key == focused }
    else -> true
}

/** Rows a focus sets back fade to [FOCUS_DIM_ALPHA], still there to tap, on the effects spec. */
@Composable
internal fun Modifier.focusDim(dimmed: Boolean): Modifier {
    val alpha by animateFloatAsState(
        if (dimmed) FOCUS_DIM_ALPHA else 1f,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "focus-dim",
    )
    return graphicsLayer { this.alpha = alpha }
}

private const val FOCUS_DIM_ALPHA = 0.38f
