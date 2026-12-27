package com.wander.mono.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.R
import com.wander.mono.ui.components.sheet.SheetRow

/** What a step says, and what there is to touch in it; at large font sizes it scrolls. */
@Composable
internal fun StepBody(
    step: OnboardingStep,
    offersAccessHelp: Boolean,
    onOtherApp: () -> Unit,
    onOpenAppInfo: () -> Unit,
) {
    var helping by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text(
            stringResource(step.title),
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 34.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.SemiBold,
                lineBreak = LineBreak.Heading,
            ),
            modifier = Modifier.padding(horizontal = CardMargin).semantics { heading() },
        )
        Text(
            stringResource(step.body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = CardMargin, end = CardMargin, top = 10.dp),
        )
        if (step == OnboardingStep.Favorites) {
            Box(Modifier.padding(start = CardMargin, end = CardMargin, top = 20.dp)) { FavoritePicker(onOtherApp) }
        }
        if (step == OnboardingStep.NotificationAccess && offersAccessHelp) {
            Spacer(Modifier.height(12.dp))
            SheetRow(R.drawable.sym_info, stringResource(R.string.onboarding_restricted_title)) { helping = true }
        }
    }
    if (helping) RestrictedAccessSheet(onDismiss = { helping = false }, onOpenAppInfo)
}

/** How far setup is: a bar for each step, the one it is at longer and on the accent. */
@Composable
internal fun StepBars(step: OnboardingStep, modifier: Modifier = Modifier) {
    val count = OnboardingStep.entries.size
    val progress = stringResource(R.string.onboarding_progress, step.ordinal + 1, count)
    Row(
        modifier.padding(bottom = 22.dp).clearAndSetSemantics { contentDescription = progress },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OnboardingStep.entries.forEach { StepBar(current = it == step) }
    }
}

@Composable
private fun StepBar(current: Boolean) {
    val motion = MaterialTheme.motionScheme
    val scheme = MaterialTheme.colorScheme
    val width by animateDpAsState(if (current) 40.dp else 18.dp, motion.defaultSpatialSpec(), label = "step bar")
    val color by animateColorAsState(
        if (current) scheme.primary else scheme.surfaceContainerHighest,
        motion.defaultEffectsSpec(),
        label = "step bar",
    )
    Box(Modifier.size(width, 4.dp).background(color, CircleShape))
}
