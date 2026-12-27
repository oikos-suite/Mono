package com.wander.mono.ui.bar.media

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.media.PlayingMedia
import com.wander.mono.ui.components.ConnectedAction
import com.wander.mono.ui.components.ConnectedButtons
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.components.rememberMonoHaptics

/**
 * Play/pause on its own, round while paused and squarer while playing, tighter under the finger:
 * the one button the bar keeps at rest.
 */
@Composable
internal fun PlayPauseButton(isPlaying: Boolean, onTogglePlay: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptics = rememberMonoHaptics()
    Surface(
        onClick = {
            haptics.confirm()
            onTogglePlay()
        },
        modifier = modifier.size(PLAY_SIZE).instantPress(interaction),
        shape = rememberPlayPauseShape(isPlaying, pressed),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        interactionSource = interaction,
    ) {
        // Surface hands its size down as minimum constraints; the box keeps the icon at its own size.
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(playPauseIcon(isPlaying)), stringResource(playPauseLabel(isPlaying)))
        }
    }
}

/**
 * Previous, a wide play/pause and next as one connected Expressive button group over the width it is
 * given. A skip the session cannot do is left out.
 */
@Composable
internal fun MediaTransport(media: PlayingMedia, controls: MediaControls, modifier: Modifier = Modifier) {
    val previous = stringResource(R.string.media_previous)
    val next = stringResource(R.string.media_next)
    val toggle = stringResource(playPauseLabel(media.isPlaying))
    val actions = buildList {
        if (media.canSkipPrevious) {
            add(ConnectedAction(previous, R.drawable.sym_skip_previous_filled, onClick = controls::skipPrevious))
        }
        add(
            ConnectedAction(
                toggle,
                playPauseIcon(media.isPlaying),
                main = true,
                weight = PLAY_WEIGHT,
                corner = playPauseCorner(media.isPlaying),
                onClick = controls::togglePlayPause,
            ),
        )
        if (media.canSkipNext) {
            add(ConnectedAction(next, R.drawable.sym_skip_next_filled, onClick = controls::skipNext))
        }
    }
    ConnectedButtons(actions, modifier, height = TRANSPORT_HEIGHT, joint = TRANSPORT_JOINT)
}

private fun playPauseIcon(isPlaying: Boolean): Int =
    if (isPlaying) R.drawable.sym_pause_filled else R.drawable.sym_play_arrow_filled

private fun playPauseLabel(isPlaying: Boolean): Int = if (isPlaying) R.string.media_pause else R.string.media_play

private val PLAY_SIZE = 48.dp

/** Tall enough to find without looking. */
private val TRANSPORT_HEIGHT = 64.dp

/** The corners between the buttons, as a share of their height. */
private const val TRANSPORT_JOINT = 0.25f

/** Play/pause's width, in skip buttons. */
private const val PLAY_WEIGHT = 1.9f
