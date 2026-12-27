package com.wander.mono.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.flow.first

/**
 * Keeps the message being answered in sight: once it is [replying] and the keyboard has settled (home
 * pads the IME while a reply is open), it scrolls into the room left. Once, not on every frame of the
 * keyboard's slide, so the list does not jitter after it.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun Modifier.inViewWhile(replying: Boolean): Modifier {
    val requester = remember { BringIntoViewRequester() }
    val ime = WindowInsets.ime
    val target = WindowInsets.imeAnimationTarget
    val density = LocalDensity.current
    LaunchedEffect(replying) {
        if (replying) {
            snapshotFlow { ime.getBottom(density).let { it > 0 && it == target.getBottom(density) } }.first { it }
            requester.bringIntoView()
        }
    }
    return bringIntoViewRequester(requester)
}
