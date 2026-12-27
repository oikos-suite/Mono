package com.wander.mono.ui.sheet

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.wander.mono.R

/**
 * Today's use under the app's name: its line is kept, but invisible, while [usage] is
 * [SheetUsage.Reading], so the head does not grow under the opening sheet, then it fades in.
 */
@Composable
internal fun UsageLine(usage: SheetUsage) {
    val millis = (usage as? SheetUsage.Today)?.millis
    val alpha by animateFloatAsState(
        targetValue = if (millis != null) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "usage",
    )
    Text(
        // While reading, a zero time stands in only to give the invisible line its height.
        usageText(usageTime(millis ?: 0L)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = (if (millis == null) Modifier.clearAndSetSemantics {} else Modifier)
            .graphicsLayer { this.alpha = alpha },
    )
}

@Composable
internal fun usageText(time: UsageTime): String = when (time) {
    UsageTime.UnderAMinute -> stringResource(R.string.sheet_usage_under_minute)
    is UsageTime.Minutes -> stringResource(R.string.sheet_usage_minutes, time.minutes)
    is UsageTime.Hours -> stringResource(R.string.sheet_usage_hours, time.hours, time.minutes)
}
