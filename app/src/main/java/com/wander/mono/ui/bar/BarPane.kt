package com.wander.mono.ui.bar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.LiveProgress
import com.wander.mono.ui.bar.live.ChronometerText
import com.wander.mono.ui.bar.live.percentOf
import com.wander.mono.ui.bar.media.MusicPane
import com.wander.mono.ui.components.ConnectedAction
import com.wander.mono.ui.components.ConnectedButtons
import com.wander.mono.ui.components.WavyProgressLine
import com.wander.mono.ui.theme.secondaryTextColor

/**
 * A page pulled open: the full player, or an ongoing notification readable at arm's length over its
 * own buttons. It scrolls when a short window cannot hold it.
 */
@Composable
internal fun BarPane(page: BarPage, bar: BarViewModel, swipeToSkip: Boolean) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(PANE_INSET),
        verticalArrangement = Arrangement.spacedBy(PANE_GAP),
    ) {
        when (page) {
            is BarPage.Music -> MusicPane(page.player, bar, swipeToSkip)
            is BarPage.Live -> LivePane(page, bar)
            is BarPage.Quiet, is BarPage.Focused -> Unit
        }
    }
}

@Composable
private fun LivePane(page: BarPage.Live, bar: BarViewModel) {
    val activity = page.activity
    when (activity.kind) {
        LiveActivityKind.Timer -> TimerFace(activity)
        LiveActivityKind.Navigation, LiveActivityKind.Progress -> LiveHead(activity)
    }
    when (val progress = activity.progress) {
        is LiveProgress.Determinate -> Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WavyProgressLine(
                fraction = { progress.fraction },
                isPlaying = true,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.live_progress_percent, percentOf(progress.fraction)),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = secondaryTextColor(),
            )
        }
        LiveProgress.Indeterminate, null -> Unit
    }
    ConnectedButtons(liveButtons(page, bar), height = PANE_BUTTON, joint = PANE_JOINT)
}

/** A timer's name over its digits, large; paused, the app's own words for the time left take their place. */
@Composable
private fun TimerFace(activity: LiveActivity) {
    val chronometer = activity.chronometer
    val digits = MaterialTheme.typography.displayLarge
    Column(Modifier.padding(horizontal = 4.dp)) {
        val name = activity.title.takeIf { chronometer != null || activity.text != null }
        name?.let { PaneLine(it) }
        if (chronometer != null) {
            ChronometerText(chronometer, digits, LocalContentColor.current)
        } else {
            Text(
                activity.text ?: activity.title.orEmpty(),
                style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The turn (or what is under way) on a large disc beside its title and text. */
@Composable
private fun LiveHead(activity: LiveActivity) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LivePicture(activity, LARGE_PICTURE, LARGE_GLYPH)
        Column(Modifier.weight(1f)) {
            activity.title?.let {
                Text(
                    it,
                    style = with(MaterialTheme.typography) {
                        if (activity.kind == LiveActivityKind.Navigation) headlineLarge else titleLarge
                    }.copy(fontFeatureSettings = "tnum"),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            activity.text?.let { PaneLine(it) }
        }
    }
}

@Composable
private fun PaneLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = secondaryTextColor(),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * The notification's own buttons, at most [MAX_ACTIONS], then the way to the app. The timer's first
 * button leads, being what one opens a timer for; elsewhere the app does.
 */
@Composable
private fun liveButtons(page: BarPage.Live, bar: BarViewModel): List<ConnectedAction> {
    val timer = page.activity.kind == LiveActivityKind.Timer
    val own = page.activity.actions.take(MAX_ACTIONS).mapIndexed { index, action ->
        ConnectedAction(action.label, main = timer && index == 0) { bar.fire(action) }
    }
    val open = stringResource(R.string.live_open)
    return if (timer && own.size == MAX_ACTIONS) {
        own
    } else {
        own + ConnectedAction(open, main = own.isEmpty() || !timer) { bar.open(page) }
    }
}

private const val MAX_ACTIONS = 2

private val PANE_INSET = 20.dp
private val PANE_GAP = 16.dp
private val PANE_BUTTON = 60.dp
private const val PANE_JOINT = 0.25f
private val LARGE_PICTURE = 72.dp
private val LARGE_GLYPH = 40.dp
