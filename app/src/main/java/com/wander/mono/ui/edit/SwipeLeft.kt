package com.wander.mono.ui.edit

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.home.HomeCardCorner

/** What swiping a favourite left runs: its [label] and [icon], shown behind the row as it moves. */
class SwipeLeft(val label: String, @param:DrawableRes val icon: Int, val run: () -> Unit)

/**
 * What letting go will do, behind the row as the finger pulls it away: it comes in with the pull and is
 * full once letting go would do it. TalkBack has it as an action on the row instead.
 */
@Composable
internal fun SwipeLeftHint(action: SwipeLeft, shown: () -> Float, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxSize()
            .graphicsLayer { alpha = shown() }
            .padding(vertical = 4.dp)
            .background(scheme.primaryContainer, RoundedCornerShape(HomeCardCorner))
            .padding(horizontal = 20.dp)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            action.label,
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(painterResource(action.icon), null, Modifier.size(20.dp), scheme.onPrimaryContainer)
    }
}
