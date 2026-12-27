package com.wander.mono.ui.components.sheet

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.wander.mono.ui.components.backResistance
import com.wander.mono.ui.overlayDim
import com.wander.mono.ui.overlayScrim
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/**
 * What the sheets of [host] open over, and those sheets on top. While one is open, screen readers find
 * nothing under it, as its scrim keeps touches from it.
 */
@Composable
fun SheetStage(host: SheetHost, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    CompositionLocalProvider(LocalSheetHost provides host) {
        Box(modifier.fillMaxSize().notesTouches(host)) {
            val unheard = if (host.isOpen) Modifier.clearAndSetSemantics {} else Modifier
            Box(Modifier.fillMaxSize().then(unheard), content = content)
            SheetLayer(host)
        }
    }
}

/**
 * Draws the sheets of [host] over everything else: one scrim, as strong as they cover what is under them,
 * then each Material [BottomSheet] with the icon flying to it. A tap beside an open one closes it.
 * One that is leaving lets touches through to what is under the scrim.
 */
@Composable
private fun SheetLayer(host: SheetHost) {
    val scrim = overlayScrim()
    val edges = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    Box(Modifier.fillMaxSize().overlayDim(host::cover, scrim)) {
        if (host.isOpen) {
            Spacer(
                Modifier.fillMaxSize().pointerInput(host) {
                    detectTapGestures { host.entries.lastOrNull { it.open }?.onDismiss?.invoke() }
                },
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(edges)
                .onSizeChanged { host.height = it.height },
        ) {
            host.entries.forEach { entry -> key(entry.id) { HostedSheet(entry, host) } }
        }
        host.entries.forEach { entry -> entry.flight?.let { key(entry.id) { FlyingIcon(it, entry) } } }
    }
}

/**
 * One sheet: in on the theme's spatial spring once laid out, out on its fast spec, then gone from [host].
 * A back swipe shrinks it toward its foot, what is under it coming forward with it.
 */
@Composable
private fun BoxScope.HostedSheet(entry: SheetEntry, host: SheetHost) {
    val state = rememberBottomSheetState(SheetValue.Hidden, enabledValues = WholeOrHidden)
    val dismiss = remember(entry) { SheetDismiss { entry.onDismiss() } }
    val focus = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    SideEffect { entry.state = state }
    LaunchedEffect(entry.open, state.hasExpandedState) {
        when {
            !entry.open -> {
                if (focused) focus.clearFocus()
                state.hide()
                host.entries -= entry
            }
            state.hasExpandedState -> state.show()
        }
    }
    BackSwipe(entry)
    BottomSheet(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .onSizeChanged { entry.height = it.height }
            .onFocusChanged { focused = it.hasFocus }
            .shrinkToFoot(entry),
        state = state,
        onDismissRequest = { entry.onDismiss() },
        gesturesEnabled = entry.open,
        // Its own would keep the swipe to itself: what is under the sheet follows this one.
        backHandlerEnabled = false,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
        shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        // Without a scrim, its shadow sets it apart.
        shadowElevation = if (entry.clear) 8.dp else 0.dp,
    ) {
        // No stretch overscroll inside a sheet, so the first downward drag moves the sheet itself.
        CompositionLocalProvider(LocalOverscrollFactory provides null, LocalSheetEntry provides entry) {
            entry.content(this, dismiss)
        }
    }
}

@Composable
private fun BackSwipe(entry: SheetEntry) {
    val scope = rememberCoroutineScope()
    val settle = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    PredictiveBackHandler(enabled = entry.open) { progress ->
        try {
            progress.collect { entry.swipe.snapTo(it.progress) }
            entry.onDismiss()
        } catch (_: CancellationException) {
            // This coroutine is already cancelled, so the settle back to full size runs on the sheet's.
            scope.launch { entry.swipe.animateTo(0f, settle) }
        }
    }
}

private fun Modifier.shrinkToFoot(entry: SheetEntry): Modifier = graphicsLayer {
    val scale = lerp(1f, BACK_MIN_SCALE, backResistance(entry.back))
    scaleX = scale
    scaleY = scale
    transformOrigin = SheetFoot
}

/** Mono's sheets rest at their full height, or not at all. */
private val WholeOrHidden = setOf(SheetValue.Hidden, SheetValue.Expanded)

private val SheetCorner = 36.dp

/** How small a sheet gets at the far end of a back swipe, before it commits and slides away. */
private const val BACK_MIN_SCALE = 0.9f

/** The middle of the sheet's bottom edge, which a back swipe shrinks it toward. */
private val SheetFoot = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
