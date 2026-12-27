package com.wander.mono.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.AppBadge
import com.wander.mono.ui.components.CountBadge
import com.wander.mono.ui.components.NotificationDot
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.theme.secondaryTextColor

/**
 * The end of a favourite's row: its count or dot. With messages to show it is the button that opens them
 * under the row, and a chevron takes the count's place where there is none, so the way in is always
 * there; without, it is only the mark.
 */
@Composable
internal fun MessagesButton(badge: AppBadge, hasMessages: Boolean, open: Boolean, onToggle: () -> Unit) {
    if (badge == AppBadge.None && !hasMessages) {
        // Empty, it still takes the row's gap: the name ends clear of the edge.
        Spacer(Modifier)
        return
    }
    val interaction = remember { MutableInteractionSource() }
    val label = stringResource(if (open) R.string.favorite_hide_notifications else R.string.favorite_show_notifications)
    val press = if (hasMessages) {
        Modifier
            .expressivePress(interaction)
            .clip(CircleShape)
            .instantPress(interaction)
            .clickable(interaction, ripple(), onClickLabel = label, role = Role.Button, onClick = onToggle)
    } else {
        Modifier
    }
    Box(Modifier.size(BUTTON_SIZE).then(press), contentAlignment = Alignment.Center) {
        when (badge) {
            AppBadge.None -> Chevron(open, label)
            AppBadge.Dot -> NotificationDot()
            is AppBadge.Count -> CountBadge(badge)
        }
    }
}

@Composable
private fun Chevron(open: Boolean, label: String) {
    val turn by animateFloatAsState(if (open) HALF_TURN else 0f, MaterialTheme.motionScheme.defaultSpatialSpec())
    Icon(
        painterResource(R.drawable.sym_keyboard_arrow_down),
        contentDescription = label,
        tint = secondaryTextColor(),
        modifier = Modifier.graphicsLayer { rotationZ = turn },
    )
}

private val BUTTON_SIZE = 48.dp
private const val HALF_TURN = 180f
