package com.wander.mono.ui.bar

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.LiveProgress
import com.wander.mono.ui.bar.media.MediaArt
import com.wander.mono.ui.bar.media.TrackArt

/**
 * What the page is, in one round picture at the bar's start: the artwork, the next turn, a timer, how
 * far a download has come, quiet mode's moon. It is all that is left of the page over the drawer.
 */
@Composable
internal fun BarPicture(page: BarPage, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    when (page) {
        is BarPage.Music -> TrackPicture(page, modifier)
        is BarPage.Live -> LivePicture(page.activity, PICTURE, GLYPH, modifier)
        is BarPage.Quiet ->
            Disc(R.drawable.sym_quiet, scheme.secondaryContainer, scheme.onSecondaryContainer, PICTURE, GLYPH, modifier)
        is BarPage.Focused -> Disc(
            R.drawable.sym_center_focus_strong,
            scheme.secondaryContainer,
            scheme.onSecondaryContainer,
            PICTURE,
            GLYPH,
            modifier,
        )
    }
}

/** The artwork, crossfading when the track changes; a pause that republishes it does not. */
@Composable
private fun TrackPicture(page: BarPage.Music, modifier: Modifier) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = TrackArt.of(page.player.media),
        contentKey = { it.key },
        transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
        modifier = modifier,
        label = "track-art",
    ) { track -> MediaArt(track.art, PICTURE, corner = PICTURE / 2) }
}

/**
 * An ongoing notification's picture on the primary colour: the app's own turn arrow for a route
 * (the plain navigation symbol when it draws none, never a made-up turn), a timer's or a progress's
 * symbol, the progress running round it when its length is known.
 */
@Composable
internal fun LivePicture(activity: LiveActivity, size: Dp, glyph: Dp, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val turn = activity.icon
    val progress = activity.progress as? LiveProgress.Determinate
    when {
        activity.kind == LiveActivityKind.Navigation && turn != null ->
            Box(modifier.size(size).background(scheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                Image(
                    turn.image,
                    contentDescription = stringResource(R.string.live_next_turn),
                    colorFilter = if (turn.tintable) ColorFilter.tint(scheme.onPrimary) else null,
                    modifier = Modifier.size(glyph),
                )
            }
        activity.kind == LiveActivityKind.Progress && progress != null ->
            Box(modifier.size(size), contentAlignment = Alignment.Center) {
                CircularWavyProgressIndicator(progress = { progress.fraction }, modifier = Modifier.size(size))
                Icon(painterResource(liveSymbol(activity.kind)), contentDescription = null, Modifier.size(glyph))
            }
        else -> Disc(liveSymbol(activity.kind), scheme.primary, scheme.onPrimary, size, glyph, modifier)
    }
}

@Composable
private fun Disc(
    @DrawableRes symbol: Int,
    container: Color,
    content: Color,
    size: Dp,
    glyph: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(size).background(container, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(symbol), contentDescription = null, tint = content, modifier = Modifier.size(glyph))
    }
}

@DrawableRes
private fun liveSymbol(kind: LiveActivityKind): Int = when (kind) {
    LiveActivityKind.Navigation -> R.drawable.sym_navigation
    LiveActivityKind.Timer -> R.drawable.sym_timer
    LiveActivityKind.Progress -> R.drawable.sym_hourglass_bottom
}

private val PICTURE = 48.dp
private val GLYPH = 24.dp
