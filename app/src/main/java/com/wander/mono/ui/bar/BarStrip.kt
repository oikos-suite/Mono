package com.wander.mono.ui.bar

import android.text.format.DateFormat
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.LiveProgress
import com.wander.mono.ui.bar.live.ChronometerText
import com.wander.mono.ui.bar.live.percentOf
import com.wander.mono.ui.bar.media.PlayPauseButton
import com.wander.mono.ui.bar.media.mediaActions
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.theme.secondaryTextColor
import java.util.Date

/**
 * A page at rest: its picture, two lines saying what it is, and the one button that matters. A tap
 * anywhere else runs [onTap], a long press opens what the user can set about it ([onOptions]).
 * [words] is how much of the lines and button still shows as the drawer takes their room.
 */
@Composable
internal fun BarStrip(
    page: BarPage,
    bar: BarViewModel,
    words: () -> Float,
    enabled: Boolean,
    onTap: () -> Unit,
    onOptions: () -> Unit,
) {
    val haptics = rememberMonoHaptics()
    val player = (page as? BarPage.Music)?.player?.media?.let { mediaActions(it, bar) }.orEmpty()
    Row(
        Modifier
            .fillMaxSize()
            .combinedClickable(
                enabled = enabled,
                onClickLabel = stringResource(if (page.expands) R.string.bar_expand else R.string.live_open),
                onLongClickLabel = stringResource(R.string.bar_options),
                onLongClick = {
                    haptics.longPress()
                    onOptions()
                },
                onClick = onTap,
            )
            .semantics { customActions = player }
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarPicture(page)
        Column(Modifier.weight(1f).wrapContentHeight(unbounded = true).graphicsLayer { alpha = words() }) {
            StripWords(page)
        }
        Row(
            Modifier.graphicsLayer { alpha = words() },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { StripButtons(page, bar) }
    }
}

@Composable
private fun StripWords(page: BarPage) {
    when (page) {
        is BarPage.Music -> TwoLines(page.player.media.title, page.player.media.artist)
        is BarPage.Live -> LiveWords(page.activity, page.app?.label)
        is BarPage.Quiet -> TwoLines(
            stringResource(R.string.bar_quiet),
            if (page.until > 0) {
                stringResource(R.string.bar_until, clockTime(page.until))
            } else {
                stringResource(R.string.bar_quiet_open_end)
            },
        )
        is BarPage.Focused -> TwoLines(
            stringResource(R.string.bar_only, page.app.label),
            stringResource(R.string.bar_until, clockTime(page.until)),
        )
    }
}

/** A running timer leads with its digits, counting; anything else with the notification's own title. */
@Composable
private fun LiveWords(activity: LiveActivity, app: String?) {
    val chronometer = activity.chronometer
    if (activity.kind == LiveActivityKind.Timer && chronometer != null) {
        ChronometerText(chronometer, MaterialTheme.typography.titleMedium, LocalContentColor.current)
        SecondLine(activity.title ?: app)
    } else {
        TwoLines(activity.title ?: app.orEmpty(), activity.text)
    }
}

@Composable
private fun TwoLines(first: String, second: String?) {
    Text(first, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    SecondLine(second)
}

/** Left out when the user's text size leaves the bar no room for it: the open page still says it. */
@Composable
private fun SecondLine(text: String?) {
    if (text.isNullOrBlank() || !fitsTwoLines()) return
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = secondaryTextColor(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun fitsTwoLines(): Boolean {
    val type = MaterialTheme.typography
    return with(LocalDensity.current) {
        type.titleMedium.lineHeight.toDp() + type.bodyMedium.lineHeight.toDp() <= BarHeight - 4.dp
    }
}

@Composable
private fun StripButtons(page: BarPage, bar: BarViewModel) {
    when (page) {
        is BarPage.Music -> PlayPauseButton(page.player.media.isPlaying, bar::togglePlayPause)
        is BarPage.Live -> LiveButton(page, bar)
        is BarPage.Quiet -> {
            if (page.until > 0) {
                FilledTonalButton(bar::extendQuiet, contentPadding = StripButtonPadding) {
                    Text(stringResource(R.string.bar_one_more_hour))
                }
            }
            EndButton(bar::endQuiet)
        }
        is BarPage.Focused -> EndButton(bar::endFocus)
    }
}

/** A timer's own first button ("Pause"), the way to the map, or how far a progress has come. */
@Composable
private fun LiveButton(page: BarPage.Live, bar: BarViewModel) {
    val progress = page.activity.progress
    when (page.activity.kind) {
        LiveActivityKind.Timer -> page.activity.actions.firstOrNull()?.let { action ->
            Button({ bar.fire(action) }, contentPadding = StripButtonPadding, shapes = ButtonDefaults.shapes()) {
                Text(
                    action.label,
                    Modifier.widthIn(max = 96.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        LiveActivityKind.Navigation -> FilledIconButton({ bar.open(page) }, Modifier.heightIn(min = 48.dp)) {
            Icon(painterResource(R.drawable.sym_navigation), stringResource(R.string.live_open))
        }
        LiveActivityKind.Progress -> if (progress is LiveProgress.Determinate) {
            Text(
                stringResource(R.string.live_progress_percent, percentOf(progress.fraction)),
                Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun EndButton(onEnd: () -> Unit) {
    Button(onEnd, contentPadding = StripButtonPadding, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.bar_end))
    }
}

/** [at] (epoch millis) in the user's own 12 or 24-hour time. */
@Composable
internal fun clockTime(at: Long): String {
    val format = DateFormat.getTimeFormat(LocalContext.current)
    return remember(at, format) { format.format(Date(at)) }
}

/** The strip's buttons are short words beside two lines: less side padding than a button of its own. */
private val StripButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
