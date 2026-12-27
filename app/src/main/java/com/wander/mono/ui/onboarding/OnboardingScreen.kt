package com.wander.mono.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.components.ConnectedAction
import com.wander.mono.ui.components.ConnectedButtons
import com.wander.mono.ui.HOME_PANE_SHARE
import com.wander.mono.ui.components.ReadableLayout
import com.wander.mono.ui.components.untouchable

/**
 * First-run setup: a card at the foot of home, which is there above it, filling up as things are chosen.
 * It comes up while setup is [open] and slides away when it ends, or for the drawer opened over it to pick
 * [an app it does not list][onOtherApp]; touches meant for home stop at it until then. On a [wide] window
 * it stands in home's pane, beside the drawer.
 */
@Composable
fun Onboarding(
    open: Boolean,
    wide: Boolean,
    card: SetupCard,
    onOtherApp: () -> Unit,
    onboarding: OnboardingViewModel = viewModel(),
) {
    val motion = MaterialTheme.motionScheme
    val spec = if (open) motion.defaultSpatialSpec<Float>() else motion.fastSpatialSpec()
    LaunchedEffect(open) {
        animate(card.shown, if (open) 1f else 0f, animationSpec = spec) { value, _ -> card.shown = value }
    }
    if (!open && !card.isSeen) return
    val window = LocalWindowInfo.current.containerSize.height
    val tallest = with(LocalDensity.current) { (window * TALLEST).toDp() }
    val sides = if (wide) WindowInsetsSides.Start else WindowInsetsSides.Horizontal
    if (open) Spacer(Modifier.fillMaxSize().stopsTouches())
    Box(
        Modifier
            .fillMaxHeight()
            .fillMaxWidth(if (wide) HOME_PANE_SHARE else 1f)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(sides)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            Modifier
                // On its way out it takes no touches: home, or the drawer rising over it, has them already.
                .then(if (open) Modifier else Modifier.untouchable())
                .widthIn(max = ReadableLayout.MaxColumnWidth)
                .fillMaxWidth()
                .heightIn(max = tallest)
                .onSizeChanged { card.height = it.height }
                .graphicsLayer { translationY = (1f - card.shown).coerceAtLeast(0f) * size.height },
            shape = RoundedCornerShape(topStart = CardCorner, topEnd = CardCorner),
            color = MaterialTheme.colorScheme.surface,
        ) {
            SetupSteps(open, onOtherApp, onboarding)
        }
    }
}

/** The step setup is at, its place among the others over it and its answers under it. */
@Composable
private fun SetupSteps(open: Boolean, onOtherApp: () -> Unit, onboarding: OnboardingViewModel) {
    val ui by onboarding.ui.collectAsStateWithLifecycle()
    val ask = rememberStepRequest(onboarding)
    LifecycleStartEffect(onboarding) {
        onboarding.recheck()
        onStopOrDispose {}
    }
    BackHandler(enabled = open && ui.canGoBack, onBack = onboarding::back)
    Column(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(top = 32.dp, bottom = 20.dp),
    ) {
        StepBars(ui.step, Modifier.padding(horizontal = CardMargin))
        SlidingStep(ui.step, Modifier.weight(1f, fill = false)) { step ->
            StepBody(step, ui.offersAccessHelp, onOtherApp, onboarding::openAppInfo)
        }
        StepError(ui.error)
        ConnectedButtons(
            buildList {
                if (ui.step.canWait) {
                    val later = stringResource(R.string.onboarding_later)
                    add(ConnectedAction(later, weight = 0.5f, onClick = onboarding::next))
                }
                val label = stringResource(primaryLabel(ui.step, retry = ui.accessRefused))
                add(ConnectedAction(label, main = true) { ask(ui.step) })
            },
            Modifier.padding(start = CardMargin, end = CardMargin, top = 24.dp),
            height = 64.dp,
            joint = 0.22f,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** One step taking the place of another: in from the side it comes from, the card growing to fit it. */
@Composable
private fun SlidingStep(step: OnboardingStep, modifier: Modifier, content: @Composable (OnboardingStep) -> Unit) {
    val motion = MaterialTheme.motionScheme
    val aside = with(LocalDensity.current) { 46.dp.roundToPx() }
    AnimatedContent(
        targetState = step,
        modifier = modifier,
        transitionSpec = {
            val towards = if (targetState > initialState) SlideDirection.Start else SlideDirection.End
            val enter = slideIntoContainer(towards, motion.defaultSpatialSpec()) { it.coerceIn(-aside, aside) }
            (enter + fadeIn(motion.defaultEffectsSpec()))
                .togetherWith(fadeOut(motion.fastEffectsSpec()))
                .using(SizeTransform(clip = false) { _, _ -> motion.defaultSpatialSpec() })
        },
        label = "setup step",
    ) { content(it) }
}

/** What went wrong, growing in and out rather than pushing the buttons down in one frame. */
@Composable
private fun StepError(@StringRes error: Int?) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = error,
        transitionSpec = {
            (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()))
                .using(SizeTransform { _, _ -> motion.defaultSpatialSpec() })
        },
        label = "setup error",
    ) { shown ->
        if (shown != null) {
            Text(
                stringResource(shown),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = CardMargin, end = CardMargin, top = 16.dp),
            )
        }
    }
}

/** Keeps every touch from what is under it. */
private fun Modifier.stopsTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent().changes.forEach { it.consume() }
    }
}

internal val CardMargin = 24.dp
private val CardCorner = 40.dp

/** The most of the window the card takes, for home to stay in sight; a longer step scrolls. */
private const val TALLEST = 0.75f
