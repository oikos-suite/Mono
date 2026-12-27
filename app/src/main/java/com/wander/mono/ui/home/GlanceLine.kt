package com.wander.mono.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.calendar.CalendarEvent
import com.wander.mono.ui.theme.secondaryTextColor

/**
 * The one line under the clock: a symbol, what matters most right now ([fact]) and, quieter, how long
 * until it. When something else comes to matter more, it rises in as the last one leaves; a countdown
 * going by only changes its words.
 */
@Composable
internal fun GlanceLine(fact: GlanceFact, glance: Glance, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = fact,
        modifier = modifier,
        transitionSpec = {
            val enter = slideInVertically(motion.defaultSpatialSpec()) { it / 2 } + fadeIn(motion.defaultEffectsSpec())
            val exit = slideOutVertically(motion.defaultSpatialSpec()) { -it / 2 } + fadeOut(motion.fastEffectsSpec())
            enter togetherWith exit
        },
        contentKey = { it::class },
        contentAlignment = Alignment.CenterStart,
        label = "glance",
    ) { shown -> LineContent(lineWords(shown, glance)) }
}

@Composable
private fun LineContent(words: LineWords) {
    val scheme = MaterialTheme.colorScheme
    val quieter = secondaryTextColor()
    Row(
        Modifier.heightIn(min = LINE_HEIGHT),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(words.icon),
            contentDescription = null,
            tint = if (words.alert) scheme.error else scheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            buildAnnotatedString {
                append(words.main)
                words.detail?.let { detail ->
                    append(' ')
                    withStyle(SpanStyle(quieter, fontWeight = FontWeight.Normal)) { append(detail) }
                }
            },
            style = MaterialTheme.typography.titleMedium
                .copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")
                .onWallpaper(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** What the line writes: [main], then [detail] in the quieter colour; [alert] puts its symbol on the error colour. */
private class LineWords(
    @param:DrawableRes val icon: Int,
    val main: String,
    val detail: String? = null,
    val alert: Boolean = false,
)

@Composable
private fun lineWords(fact: GlanceFact, glance: Glance): LineWords = when (fact) {
    GlanceFact.Quiet -> LineWords(R.drawable.sym_quiet, stringResource(R.string.glance_quiet))
    GlanceFact.Focused -> LineWords(R.drawable.sym_center_focus_strong, stringResource(R.string.glance_focused))
    GlanceFact.Date -> LineWords(R.drawable.sym_calendar_today, glanceDate(glance))
    is GlanceFact.Event -> eventWords(fact.event, glance.now)
    is GlanceFact.Alarm -> LineWords(
        R.drawable.sym_alarm,
        stringResource(R.string.glance_alarm_at, glanceTime(fact.at)),
        alarmCountdownMinutes(fact.at, glance.now)?.let { stringResource(R.string.glance_in, glanceDuration(it)) },
    )
    is GlanceFact.Battery -> batteryWords(fact.state).let { battery ->
        LineWords(battery.icon, battery.level, stringResource(battery.state), fact.state.isLow())
    }
}

/** "Dentist at 14:30, in 22 min" or, under way, "Standup, until 15:00". */
@Composable
private fun eventWords(event: CalendarEvent, now: Long): LineWords {
    val title = event.title.ifBlank { stringResource(R.string.calendar_untitled) }
    if (event.begin <= now) {
        return LineWords(R.drawable.sym_event, title, stringResource(R.string.home_event_until, glanceTime(event.end)))
    }
    val minutes = minutesUntil(event.begin, now)
    return LineWords(
        R.drawable.sym_event,
        stringResource(R.string.glance_event_at, title, glanceTime(event.begin)),
        if (minutes < MINUTES_PER_HOUR) {
            pluralStringResource(R.plurals.home_event_in_minutes, minutes, minutes)
        } else {
            stringResource(R.string.glance_in, glanceDuration(minutes.toLong()))
        },
    )
}

/** The date in the user's date style. */
@Composable
private fun glanceDate(glance: Glance): String {
    val locale = LocalConfiguration.current.locales[0]
    val skeleton = glance.look.date.skeleton
    return remember(glance.now, skeleton, locale) { format(glance.now, skeleton, locale) }
}

/** A touch target tall, words or not. */
private val LINE_HEIGHT = 48.dp
