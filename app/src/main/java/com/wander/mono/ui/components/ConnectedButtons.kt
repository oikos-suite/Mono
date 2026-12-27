package com.wander.mono.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * One button of a connected group: its [label], or its [icon] with the label read out. [main] is the
 * one the group is for, on the primary colour; [weight] its share of the width at rest, [corner] its
 * corners at rest as a share of its height when they say something of their own (playing or paused).
 */
class ConnectedAction(
    val label: String,
    @param:DrawableRes val icon: Int? = null,
    val main: Boolean = false,
    val weight: Float = 1f,
    val corner: Float? = null,
    val onClick: () -> Unit,
)

/**
 * [actions] side by side as one M3 Expressive connected group, [height] tall and as wide as it is
 * given: round at its two ends and tight between buttons. The one under the finger rounds out and
 * widens while its neighbours give way. The rest of the buttons sit on [joint] corners.
 */
@Composable
internal fun ConnectedButtons(
    actions: List<ConnectedAction>,
    modifier: Modifier = Modifier,
    height: Dp = ConnectedHeight,
    joint: Float = JOINT,
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        actions.forEachIndexed { index, action ->
            ConnectedButton(
                action,
                start = if (index == 0) ROUND_SIDE else action.corner ?: joint,
                end = if (index == actions.lastIndex) ROUND_SIDE else action.corner ?: joint,
                height = height,
            )
        }
    }
}

@Composable
private fun RowScope.ConnectedButton(action: ConnectedAction, start: Float, end: Float, height: Dp) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val weight by animateFloatAsState(if (pressed) action.weight * PRESSED_GROWTH else action.weight, spec)
    val startCorner by animateFloatAsState(if (pressed) ROUND_SIDE else start, spec)
    val endCorner by animateFloatAsState(if (pressed) ROUND_SIDE else end, spec)
    val haptics = rememberMonoHaptics()
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = {
            haptics.confirm()
            action.onClick()
        },
        modifier = Modifier.weight(weight.coerceAtLeast(SMALLEST_WEIGHT)).height(height).instantPress(interaction),
        shape = SidedCornerShape(startCorner, endCorner),
        color = if (action.main) scheme.primary else scheme.surfaceContainerHighest,
        contentColor = if (action.main) scheme.onPrimary else scheme.onSurface,
        interactionSource = interaction,
    ) {
        Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            if (action.icon != null) {
                Icon(painterResource(action.icon), action.label)
            } else {
                Text(
                    action.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** A touch target tall. */
private val ConnectedHeight = 48.dp

/** The corners between two buttons, as a share of their height. */
private const val JOINT = 0.125f

/** How much wider the button under the finger gets. */
private const val PRESSED_GROWTH = 1.3f

/** A spring's undershoot never takes a button's width away altogether. */
private const val SMALLEST_WEIGHT = 0.1f
