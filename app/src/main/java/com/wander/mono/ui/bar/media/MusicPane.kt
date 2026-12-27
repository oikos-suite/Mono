package com.wander.mono.ui.bar.media

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.media.AudioOutput
import com.wander.mono.core.media.PlayingMedia
import com.wander.mono.ui.bar.SkipDirection
import com.wander.mono.ui.bar.skipSwipe
import com.wander.mono.ui.components.WavySeekBar

/**
 * The full player: the artwork and what it is, the seek bar, the transport, and what plays next. A tap
 * on the artwork opens the player app; a sideways swipe on the top line skips, when the user has that on.
 */
@Composable
internal fun MusicPane(player: HomePlayer, controls: MediaControls, swipeToSkip: Boolean) {
    val media = player.media
    MusicHead(media, controls, if (swipeToSkip) Modifier.skips(media, controls) else Modifier)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        media.progress?.let { progress ->
            WavySeekBar(
                positionMs = rememberPlaybackPosition(progress),
                durationMs = progress.durationMs,
                isPlaying = progress.isAdvancing,
                onSeek = controls::seekTo.takeIf { media.canSeek },
                color = MaterialTheme.colorScheme.primary,
            )
        }
        MediaTransport(media, controls)
    }
    media.upNext.firstOrNull()?.let { UpNextLine(it, controls::playQueueItem) }
}

@Composable
private fun MusicHead(media: PlayingMedia, controls: MediaControls, modifier: Modifier) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = TrackArt.of(media),
            contentKey = { it.key },
            transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
            modifier = Modifier
                .clip(RoundedCornerShape(COVER_CORNER))
                .clickable(onClickLabel = stringResource(R.string.media_open_player), onClick = controls::openPlayer),
            label = "cover",
        ) { track -> MediaArt(track.art, COVER, corner = COVER_CORNER) }
        MediaTitle(media, Modifier.weight(1f))
        media.output?.let { OutputButton(it, controls::openOutputSwitcher) }
    }
}

/** Where the media is heard; a tap opens the system's output switcher for the playing app. */
@Composable
private fun OutputButton(output: AudioOutput, onSwitch: () -> Unit) {
    val label = stringResource(R.string.media_output_named, outputName(output))
    FilledTonalIconButton(onClick = onSwitch) { Icon(painterResource(R.drawable.sym_headphones), label) }
}

/** What the output is called: the headphones' or speaker's own name, or another device. */
@Composable
internal fun outputName(output: AudioOutput): String = when (output) {
    is AudioOutput.Local -> output.name
    AudioOutput.Remote -> stringResource(R.string.media_output_remote)
}

/** The swipe to skip, for the directions the session can skip. */
@Composable
private fun Modifier.skips(media: PlayingMedia, controls: MediaControls): Modifier =
    skipSwipe(media.canSkipNext, media.canSkipPrevious) {
        when (it) {
            SkipDirection.Next -> controls.skipNext()
            SkipDirection.Previous -> controls.skipPrevious()
        }
    }

private val COVER = 76.dp
private val COVER_CORNER = 24.dp
