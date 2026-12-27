package com.wander.mono.ui.drawer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Whether the bar's field is being typed in ([isOpen]), as opposed to standing there as a hint: then
 * the drawer shows results, or the recent searches while nothing is typed. Every way in goes through
 * [start], which also asks for the keyboard; a plain swipe up never does.
 */
@Stable
class DrawerSearch internal constructor(open: Boolean) {
    var isOpen by mutableStateOf(open)
        private set

    /** The field should take focus and bring the keyboard up as soon as it is laid out. */
    internal var wantsKeyboard by mutableStateOf(false)

    internal val focus = FocusRequester()

    fun start() {
        isOpen = true
        wantsKeyboard = true
    }

    fun end() {
        isOpen = false
    }

    internal companion object {
        /** Saves whether it is open; the keyboard is asked for again only by a new [start]. */
        val Saver = Saver<DrawerSearch, Boolean>(save = { it.isOpen }, restore = { DrawerSearch(it) })
    }
}

/**
 * The drawer's search, started when it opens to be searched ([focusSearch]: home's button, the search
 * tile, a search gesture) and over once the drawer is no longer [drawerOpen]: the keyboard leaves with it.
 */
@Composable
fun rememberDrawerSearch(drawerOpen: Boolean, focusSearch: Boolean): DrawerSearch {
    val search = rememberSaveable(saver = DrawerSearch.Saver) { DrawerSearch(open = false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    LaunchedEffect(drawerOpen, focusSearch) {
        if (drawerOpen && focusSearch) search.start()
        if (!drawerOpen) search.end()
    }
    LaunchedEffect(search.isOpen) {
        if (!search.isOpen) {
            keyboard?.hide()
            focusManager.clearFocus()
        }
    }
    LaunchedEffect(search.wantsKeyboard) {
        if (search.wantsKeyboard) {
            // The field can only take focus once it is laid out, a frame after it first composes.
            withFrameNanos { }
            search.focus.requestFocus()
            keyboard?.show()
            search.wantsKeyboard = false
        }
    }
    // Leaving while Mono is not on screen (an app launched from search) skips the frame above: the
    // keyboard must not come back over home, nor over the next opening, which may be a plain swipe.
    DisposableEffect(keyboard) { onDispose { keyboard?.hide() } }
    return search
}
