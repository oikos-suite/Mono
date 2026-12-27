package com.wander.mono.ui.home

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.data.settings.ClockAlignment
import com.wander.mono.ui.components.Unfold

/**
 * The head of home: the big clock and, under it, one line with what matters most right now
 * ([glanceFact]). A tap on either unfolds the day ([DayCard]) under them and folds it again; a long
 * press opens the clock's own options. [hero] is how far a pull down has grown the clock.
 * [compact] (a phone in landscape) trades the airy spacing and display size for list room;
 * [reachable] sits it low, over the bar. The clock starts [gutter] in from the edge.
 */
@Composable
fun GlanceHeader(
    glance: Glance,
    touch: GlanceTouch,
    gutter: Dp,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    reachable: Boolean = false,
    simple: Boolean = false,
    hero: () -> Float = { 0f },
    actions: DayActionsViewModel = viewModel(),
) {
    val (top, bottom) = when {
        compact -> 8.dp to 8.dp
        reachable -> 24.dp to 8.dp
        else -> 32.dp to 24.dp
    }
    Column(modifier.padding(top = top, bottom = bottom)) {
        GlanceContent(glance, touch, Modifier.fillMaxWidth().padding(horizontal = gutter), compact, simple, hero)
        // Wider than the clock's column, so its words line up with the clock rather than its edge.
        Unfold(touch.dayOpen, Modifier.padding(horizontal = gutter - DAY_INSET)) {
            DayCard(glance, actions, Modifier.padding(top = 4.dp))
        }
    }
}

/** The clock and its line; without a [touch] (the settings preview) neither does anything. */
@Composable
fun GlanceContent(
    glance: Glance,
    touch: GlanceTouch?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    simple: Boolean = false,
    hero: () -> Float = { 0f },
) {
    val centred = glance.look.alignment == ClockAlignment.Center
    Column(modifier, horizontalAlignment = if (centred) Alignment.CenterHorizontally else Alignment.Start) {
        ClockText(
            glance.now,
            // Re-read on every minute tick; flipping the setting also sends ACTION_TIME_CHANGED.
            AndroidDateFormat.is24HourFormat(LocalContext.current),
            glance.look,
            LocalConfiguration.current.locales[0],
            compact,
            Modifier.heroGrow(hero, centred).glanceTouch(touch),
        )
        glanceFact(glance, dayOpen = touch?.dayOpen == true, simple)?.let { fact ->
            GlanceLine(fact, glance, Modifier.glanceTouch(touch))
        }
    }
}

/**
 * With a [touch] of its own the clock takes the press, so home's options under it never open as well.
 * No ripple: there is no container to draw it in, and the day unfolding is the answer.
 */
@Composable
private fun Modifier.glanceTouch(touch: GlanceTouch?): Modifier {
    if (touch == null) return this
    return combinedClickable(
        interactionSource = null,
        indication = null,
        role = Role.Button,
        onClickLabel = stringResource(if (touch.dayOpen) R.string.day_hide else R.string.day_show),
        onLongClickLabel = stringResource(R.string.glance_clock_options),
        onLongClick = touch.onClockOptions,
        onClick = touch.onToggleDay,
    )
}

/** How far in from the day card's edge the clock starts. */
private val DAY_INSET = 12.dp
