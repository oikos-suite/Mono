package com.wander.mono.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress

/**
 * The day ahead, unfolded under the clock: the coming events (the next one leading, on the accent), the
 * alarm and the battery when it has something to say. A row opens what it names; its button does the
 * one thing worth doing from home: join, find the way, turn off.
 */
@Composable
internal fun DayCard(glance: Glance, actions: DayActionsViewModel, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val entries = remember(glance) { dayEntries(glance) }
    CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
        Column(
            modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainer, RoundedCornerShape(CARD_CORNER))
                // A phone on its side has less height than a full day needs.
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
        ) {
            entries.forEach { entry ->
                when (entry) {
                    is DayEntry.Event -> key(entry.event.eventId, entry.event.begin) {
                        EventRow(entry, glance.now, actions)
                    }
                    is DayEntry.Alarm -> AlarmRow(entry, glance.now, actions)
                    is DayEntry.Nothing -> DayRow(
                        lead = null,
                        title = stringResource(
                            if (entry.known) R.string.day_nothing else R.string.glance_open_calendar,
                        ),
                        detail = stringResource(R.string.glance_open_calendar).takeIf { entry.known },
                        openLabel = R.string.glance_open_calendar,
                        onOpen = actions::openCalendar,
                    )
                }
            }
            glance.battery?.let { battery ->
                val words = batteryWords(battery)
                DayRow(words.level, stringResource(R.string.day_battery), stringResource(words.state))
            }
        }
    }
}

@Composable
private fun EventRow(entry: DayEntry.Event, now: Long, actions: DayActionsViewModel) {
    val event = entry.event
    DayRow(
        lead = when {
            event.allDay -> stringResource(R.string.calendar_all_day)
            event.begin <= now -> stringResource(R.string.calendar_now)
            else -> glanceTime(event.begin)
        },
        title = event.title.ifBlank { stringResource(R.string.calendar_untitled) },
        detail = eventDetail(event, now),
        next = entry.next,
        openLabel = R.string.action_open_event,
        onOpen = { actions.openEvent(event) },
    ) {
        when (entry.action) {
            EventAction.Join -> DayButton(R.string.calendar_action_join, entry.next) { actions.join(event) }
            EventAction.Directions -> DayButton(R.string.day_directions, entry.next) { actions.findPlace(event) }
            null -> Unit
        }
    }
}

/** Where it is, or that it is a call, or until when; first that it is tomorrow when it is. */
@Composable
private fun eventDetail(event: CalendarEvent, now: Long): String? {
    val where = when {
        event.location != null -> event.location
        event.meetingUrl != null -> stringResource(R.string.day_video_call)
        event.allDay -> null
        else -> stringResource(R.string.day_until, glanceTime(event.end))
    }
    val day = stringResource(R.string.day_tomorrow).takeIf { isTomorrow(event.begin, now) }
    return when {
        day == null -> where
        where == null -> day
        else -> stringResource(R.string.day_detail, day, where)
    }
}

@Composable
private fun AlarmRow(entry: DayEntry.Alarm, now: Long, actions: DayActionsViewModel) {
    val left = alarmCountdownMinutes(entry.at, now)
    DayRow(
        lead = glanceTime(entry.at),
        title = stringResource(R.string.day_alarm),
        detail = when {
            left != null -> stringResource(R.string.day_in, glanceDuration(left))
            isTomorrow(entry.at, now) -> stringResource(R.string.day_tomorrow)
            else -> null
        },
        openLabel = R.string.glance_open_alarms,
        onOpen = actions::openAlarms,
    ) {
        if (entry.canDismiss) DayButton(R.string.day_turn_off, main = false, actions::dismissNextAlarm)
    }
}

/** [lead] (when, or how much) in its own column, what it is over a quieter [detail], and its [button]. */
@Composable
private fun DayRow(
    lead: String?,
    title: String,
    detail: String?,
    next: Boolean = false,
    @StringRes openLabel: Int? = null,
    onOpen: (() -> Unit)? = null,
    button: @Composable () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val container = if (next) scheme.primaryContainer else scheme.surfaceContainer
    val interaction = remember { MutableInteractionSource() }
    val opens = if (onOpen == null) {
        Modifier
    } else {
        Modifier
            .instantPress(interaction)
            .clickable(interaction, ripple(), onClickLabel = openLabel?.let { stringResource(it) }, onClick = onOpen)
    }
    CompositionLocalProvider(LocalContentColor provides contentColorFor(container)) {
        Row(
            Modifier
                .fillMaxWidth()
                .expressivePress(interaction, PressMorph.squarer(ROW_CORNER))
                .background(container)
                .then(opens)
                .heightIn(min = ROW_HEIGHT)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            lead?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyLarge
                        .copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                    modifier = Modifier.widthIn(min = LEAD_WIDTH),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                detail?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (next) LocalContentColor.current else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            button()
        }
    }
}

/** The [main] one belongs to the event that leads; the others sit back on the secondary colours. */
@Composable
private fun DayButton(@StringRes label: Int, main: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        colors = if (main) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) { Text(stringResource(label)) }
}

private val CARD_CORNER = 28.dp
private val ROW_CORNER = 20.dp
private val ROW_HEIGHT = 64.dp

/** "14:30" and "100%" both fit, so what they are about lines up. */
private val LEAD_WIDTH = 46.dp
