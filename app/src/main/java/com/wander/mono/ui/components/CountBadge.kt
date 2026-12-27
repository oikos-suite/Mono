package com.wander.mono.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R

/**
 * The unread-count pill. A rising count pops in from 0.8 scale; a falling one just changes, since
 * reading a message is not news. Its meaning is announced by the row, not by the pill.
 */
@Composable
fun CountBadge(badge: AppBadge.Count, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    var previous by remember { mutableIntStateOf(badge.count) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(badge.count) {
        if (badge.count > previous) {
            scale.snapTo(POP_FROM)
            scale.animateTo(1f, spec)
        }
        previous = badge.count
    }
    val text = if (badge.isCapped) {
        stringResource(R.string.badge_count_capped, badge.shown)
    } else {
        stringResource(R.string.badge_count, badge.shown)
    }
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .defaultMinSize(PILL_SIZE, PILL_SIZE)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLargeEmphasized.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

/** Large enough to read at arm's length; one digit makes it a circle. */
private val PILL_SIZE = 26.dp

private const val POP_FROM = 0.8f
