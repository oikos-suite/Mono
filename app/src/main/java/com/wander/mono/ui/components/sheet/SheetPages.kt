package com.wander.mono.ui.components.sheet

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.wander.mono.ui.components.backResistance
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/** The pages gone through in one sheet, the first at the bottom; kept across rotation. */
@Stable
class SheetPages<P : Any> internal constructor(pages: List<P>) {
    internal val stack = mutableStateListOf<P>().apply { addAll(pages) }

    val current: P get() = stack.last()

    /** The page back leads to; null on the first. */
    internal val previous: P? get() = stack.getOrNull(stack.lastIndex - 1)

    /** Opened from another page, so with a way back to it. */
    val canGoBack: Boolean get() = stack.size > 1

    fun open(page: P) {
        stack += page
    }

    fun back() {
        if (canGoBack) stack.removeAt(stack.lastIndex)
    }
}

@Composable
fun <P : Any> rememberSheetPages(first: P): SheetPages<P> =
    rememberSaveable(saver = listSaver(save = { it.stack.toList() }, restore = { SheetPages(it) })) {
        SheetPages(listOf(first))
    }

/**
 * Shows the current page of [pages] in one sheet: a page opened slides in from the end as the last one
 * gives way to the start, back undoes it, and the sheet's height follows. A back swipe seeks the way back.
 */
@Composable
fun <P : Any> SheetPager(pages: SheetPages<P>, content: @Composable (P) -> Unit) {
    val seek = remember { SeekableTransitionState(Placed(pages.current, pages.stack.size)) }
    val shown = Placed(pages.current, pages.stack.size)
    LaunchedEffect(shown) { seek.animateTo(shown) }
    val scope = rememberCoroutineScope()
    PredictiveBackHandler(enabled = pages.canGoBack) { events ->
        val under = pages.previous?.let { Placed(it, pages.stack.size - 1) }
        try {
            events.collect { if (under != null) seek.seekTo(backResistance(it.progress) * SWIPE_SHARE, under) }
            pages.back()
        } catch (_: CancellationException) {
            // This coroutine is already cancelled, so the page returns on the sheet's.
            scope.launch { seek.animateTo(shown) }
        }
    }
    val motion = MaterialTheme.motionScheme
    rememberTransition(seek, label = "sheet page").AnimatedContent(
        transitionSpec = {
            val way = if (targetState.depth >= initialState.depth) 1 else -1
            val enter = slideInHorizontally(motion.defaultSpatialSpec()) { way * it / SLIDE } +
                fadeIn(motion.defaultEffectsSpec())
            val exit = slideOutHorizontally(motion.defaultSpatialSpec()) { -way * it / SLIDE } +
                fadeOut(motion.fastEffectsSpec())
            (enter togetherWith exit).using(SizeTransform { _, _ -> motion.defaultSpatialSpec() })
        },
    ) { content(it.page) }
}

/** A page and how many it lies on, which tells the way to it. */
private data class Placed<P : Any>(val page: P, val depth: Int)

/** How far across a page comes from, as a part of the sheet's width. */
private const val SLIDE = 5

/** How much of the way back a whole swipe goes before it is let go. */
private const val SWIPE_SHARE = 0.5f
