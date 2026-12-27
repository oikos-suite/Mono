package com.wander.mono.ui.drawer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.SegmentOuter
import kotlin.math.abs

/**
 * A profile under the alphabetical list (the private space, a work profile), on a card of its own as its
 * apps are not the list's: a head saying what state it is in, with its buttons, and its apps under that
 * while it is [open]. They fold away when it locks and unfold when it opens. [lit] sets the card on the
 * accent for a moment, for the eye to find when the list was sent to it.
 */
@Composable
internal fun ProfileCard(
    head: ProfileHead,
    open: Boolean,
    apps: List<DrawerEntry>,
    icons: AppIcons,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    actions: @Composable RowScope.() -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val scheme = MaterialTheme.colorScheme
    // The apps from when it was last open, kept while they fold away so locking animates them out.
    val lastOpen = remember { LastOpen(openAtStart = open) }
    if (open) lastOpen.apps = apps
    val container by animateColorAsState(
        if (lit) scheme.secondaryContainer else scheme.surfaceContainer,
        motion.slowEffectsSpec(),
        label = "profile",
    )
    Column(
        modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .background(container, RoundedCornerShape(SegmentOuter))
            .padding(6.dp),
    ) {
        OnCard {
            ProfileHeader(head, open, actions)
            lastOpen.apps.forEach { entry ->
                key(entry.app.key) {
                    // Shown at once when the drawer opens on an open profile; unfolds when it opens here.
                    val visible = remember { MutableTransitionState(lastOpen.openAtStart) }
                    visible.targetState = open
                    AnimatedVisibility(
                        visibleState = visible,
                        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                    ) {
                        DrawerAppRow(
                            entry = entry,
                            icons = icons,
                            onLaunch = { onLaunchApp(entry.app) },
                            onLongPress = { onLongPress(entry.app) },
                        )
                    }
                }
            }
        }
    }
}

/** What a profile's card is headed with: its name, its state, and the symbols for closed and [openSymbol]. */
internal class ProfileHead(
    @param:StringRes val title: Int,
    @param:StringRes val status: Int,
    @param:DrawableRes val symbol: Int,
    @param:DrawableRes val openSymbol: Int = symbol,
)

@Composable
private fun ProfileHeader(head: ProfileHead, open: Boolean, actions: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 10.dp, end = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileSymbol(head, open)
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(
                stringResource(head.title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                stringResource(head.status),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}

/** The profile's symbol on a disc that fills with the accent as it opens, one symbol turning into the other. */
@Composable
private fun ProfileSymbol(head: ProfileHead, open: Boolean) {
    val motion = MaterialTheme.motionScheme
    val scheme = MaterialTheme.colorScheme
    val opened by animateFloatAsState(if (open) 1f else 0f, motion.defaultSpatialSpec(), label = "opened")
    val container by animateColorAsState(
        if (open) scheme.primary else scheme.secondaryContainer,
        motion.defaultEffectsSpec(),
        label = "disc",
    )
    val tint = if (open) scheme.onPrimary else scheme.onSecondaryContainer
    Box(Modifier.size(RowIcon).background(container, CircleShape), contentAlignment = Alignment.Center) {
        if (head.openSymbol == head.symbol) {
            Icon(painterResource(head.symbol), null, tint = tint)
        } else {
            Icon(painterResource(head.symbol), null, Modifier.turned(opened), tint)
            Icon(painterResource(head.openSymbol), null, Modifier.turned(opened - 1f), tint)
        }
    }
}

/** Shrinks and turns away as [away] leaves 0 for 1, and comes in from the other side from -1. */
private fun Modifier.turned(away: Float): Modifier = graphicsLayer {
    val shown = 1f - abs(away)
    alpha = shown.coerceIn(0f, 1f)
    scaleX = SMALLEST + (1f - SMALLEST) * shown
    scaleY = scaleX
    rotationZ = TURN * away
}

/** Not snapshot state: only read while composing the section, which opening or locking recomposes anyway. */
private class LastOpen(val openAtStart: Boolean) {
    var apps: List<DrawerEntry> = emptyList()
}

private const val SMALLEST = 0.4f
private const val TURN = 40f
