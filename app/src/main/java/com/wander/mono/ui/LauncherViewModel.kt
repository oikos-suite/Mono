package com.wander.mono.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.wander.mono.ui.settings.SettingsCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * What is open over home (drawer, settings, one of its own sheets; kept across rotation and process
 * death) and what a home press does. Settings opens over the drawer, so back
 * from settings returns there.
 */
@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    messages: UserMessages,
) : ViewModel() {
    val drawerOpen: StateFlow<Boolean> = savedState.getStateFlow(DRAWER_OPEN, false)

    /** The drawer was opened from home's search button, so its search field takes focus and the keyboard. */
    val focusSearch: StateFlow<Boolean> = savedState.getStateFlow(FOCUS_SEARCH, false)

    /** The drawer is on its way to the private space's card, until it gets there. */
    val goingPrivate: StateFlow<Boolean> = savedState.getStateFlow(GOING_PRIVATE, false)
    val settingsOpen: StateFlow<Boolean> = savedState.getStateFlow(SETTINGS_OPEN, false)

    /** The page settings opened straight on, from what it is about; null for its hub. */
    val settingsPage: StateFlow<SettingsCategory?> = savedState.getStateFlow(SETTINGS_PAGE, null)

    /** The sheet of the launcher's own that is open; null when none is. */
    val sheet: StateFlow<LauncherSheet?> = savedState.getStateFlow(SHEET, null)

    /** The day unfolded under the clock. */
    val dayOpen: StateFlow<Boolean> = savedState.getStateFlow(DAY_OPEN, false)

    /** Edit mode: favourites can be dragged and removed, and their live rows switched. */
    val editing: StateFlow<Boolean> = savedState.getStateFlow(EDITING, false)

    /** The drawer was opened to pick an app, and what for (a favourite, home's button); null otherwise. */
    val picking: StateFlow<PickTarget?> = savedState.getStateFlow(PICK_TARGET, null)
    val messages: SharedFlow<UserMessage> = messages.messages

    private val mutableOverlaysAnimate = MutableStateFlow(true)

    /** False when drawer and settings were closed while Mono was not on screen: nothing to animate. */
    val overlaysAnimate: StateFlow<Boolean> = mutableOverlaysAnimate.asStateFlow()

    private val mutableScrollToTop = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val scrollToTop: SharedFlow<Unit> = mutableScrollToTop.asSharedFlow()

    fun openDrawer(focusSearch: Boolean = false, picking: PickTarget? = null) {
        savedState[FOCUS_SEARCH] = focusSearch
        savedState[PICK_TARGET] = picking
        setAnimated(DRAWER_OPEN, true)
    }

    /** Opens the drawer, or whatever of it is up, at the private space, which then asks for its lock. */
    fun openPrivateSpace() {
        savedState[GOING_PRIVATE] = true
        openDrawer()
    }

    fun reachedPrivateSpace() {
        savedState[GOING_PRIVATE] = false
    }

    /** Closes the drawer; what it was opened for stays until [drawerClosed], so it fades out unchanged. */
    fun closeDrawer() = setAnimated(DRAWER_OPEN, false)

    /** The drawer has finished closing and is off screen: the next opening starts afresh. */
    fun drawerClosed() {
        savedState[PICK_TARGET] = null
        savedState[FOCUS_SEARCH] = false
        savedState[GOING_PRIVATE] = false
    }

    fun setEditing(editing: Boolean) {
        savedState[SHEET] = null
        savedState[EDITING] = editing
    }

    /** Opens the drawer so the next app tapped goes to [target] instead of being launched. */
    fun pickApp(target: PickTarget) = openDrawer(picking = target)

    /** Opens settings, straight on [page] when what was asked for is there. */
    fun openSettings(page: SettingsCategory? = null) {
        savedState[SHEET] = null
        savedState[SETTINGS_PAGE] = page
        setAnimated(SETTINGS_OPEN, true)
    }

    fun closeSettings() = setAnimated(SETTINGS_OPEN, false)

    /** Opens [sheet] in place of the one that is open; null closes it. */
    fun showSheet(sheet: LauncherSheet?) {
        savedState[SHEET] = sheet
    }

    fun openDay() {
        savedState[DAY_OPEN] = true
    }

    fun toggleDay() {
        savedState[DAY_OPEN] = !dayOpen.value
    }

    /**
     * Mono left the screen: whatever brings it back (home, back from an app, recents) lands on home,
     * not on a drawer or settings left open. Closed without animation: Compose's frame clock is
     * paused while the activity is stopped, so an animated close would only start on return and
     * play the overlay fading out over home, the overlap seen right after launch.
     */
    fun leaveToHome() {
        mutableOverlaysAnimate.value = false
        savedState[DRAWER_OPEN] = false
        savedState[FOCUS_SEARCH] = false
        savedState[GOING_PRIVATE] = false
        savedState[SETTINGS_OPEN] = false
        savedState[PICK_TARGET] = null
        savedState[EDITING] = false
        savedState[DAY_OPEN] = false
    }

    /**
     * Home pressed while Mono is already in front: the first press closes what is open, the next
     * scrolls the home list back to the top. Coming back from another app only closes.
     */
    fun onHomePressed(alreadyOnHome: Boolean) {
        val wasOpen = drawerOpen.value || settingsOpen.value || editing.value || dayOpen.value
        closeDrawer()
        closeSettings()
        showSheet(null)
        setEditing(false)
        savedState[DAY_OPEN] = false
        if (alreadyOnHome && !wasOpen) mutableScrollToTop.tryEmit(Unit)
    }

    private fun setAnimated(key: String, open: Boolean) {
        mutableOverlaysAnimate.value = true
        savedState[key] = open
    }

    private companion object {
        const val DRAWER_OPEN = "drawer_open"
        const val FOCUS_SEARCH = "focus_search"
        const val GOING_PRIVATE = "going_private"
        const val SETTINGS_OPEN = "settings_open"
        const val SETTINGS_PAGE = "settings_page"
        const val SHEET = "sheet"
        const val DAY_OPEN = "day_open"
        const val EDITING = "editing"
        const val PICK_TARGET = "pick_target"
    }
}
