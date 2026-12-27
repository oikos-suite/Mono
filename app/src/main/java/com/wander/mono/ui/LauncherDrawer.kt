package com.wander.mono.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.bar.BarButtonViewModel
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.drawer.DrawerPick
import com.wander.mono.ui.drawer.DrawerRecents
import com.wander.mono.ui.drawer.DrawerScreen
import com.wander.mono.ui.drawer.DrawerSearch
import com.wander.mono.ui.drawer.DrawerViewModel
import com.wander.mono.ui.drawer.PrivateJump
import com.wander.mono.ui.drawer.PrivateSpaceActions
import com.wander.mono.ui.drawer.RailLanding
import com.wander.mono.ui.quiet.QuietDrawerGate
import com.wander.mono.ui.sheet.AppSheetViewModel
import kotlinx.coroutines.launch

/**
 * The drawer's content wired to the launcher, the same whether it rises over home or stands beside
 * it as the wide layout's side panel; what is tapped goes through [opener]. Its search field is the
 * bar's ([search]). [revealed] is how far the drawer is up. [unlockHidden] is hoisted by the caller,
 * so the screen lock's answer still has somewhere to arrive if the drawer has left.
 * [landing] is the letter a scrub on home's edge let go on, for the drawer to open at.
 */
@Composable
fun LauncherDrawer(
    revealed: () -> Float,
    quiet: Boolean,
    search: DrawerSearch,
    icons: AppIcons,
    launcher: LauncherViewModel,
    drawer: DrawerViewModel,
    opener: DrawerOpener,
    sheet: AppSheetViewModel,
    unlockHidden: () -> Unit,
    modifier: Modifier = Modifier,
    landing: RailLanding? = null,
    button: BarButtonViewModel = viewModel(),
) {
    val query by drawer.query.collectAsStateWithLifecycle()
    val state by drawer.state.collectAsStateWithLifecycle()
    val recent by drawer.recentSearches.collectAsStateWithLifecycle()
    val picking by launcher.picking.collectAsStateWithLifecycle()
    val goingPrivate by launcher.goingPrivate.collectAsStateWithLifecycle()
    val buttonChosen by button.chosen.collectAsStateWithLifecycle()
    val privateActions = remember(drawer) { PrivateSpaceActions(drawer::setPrivateLocked, drawer::openPrivateSettings) }
    // Looking for something by name is no idle scroll through every app: quiet mode lets it through.
    val searching = search.isOpen || query.isNotEmpty()
    QuietDrawerGate(quiet = quiet && !searching, revealed = revealed, onClose = launcher::closeDrawer) {
        DrawerScreen(
            searching = search.isOpen,
            revealed = revealed,
            query = query,
            state = state,
            icons = icons,
            loadShortcutIcon = drawer::shortcutIcon,
            recents = DrawerRecents(recent, drawer::setQuery, drawer::forgetRecent, drawer::forgetAllRecent),
            onLaunchApp = opener::launch,
            onLaunchHit = opener::launch,
            onLongPress = { sheet.show(it.key) },
            onUnlockHidden = unlockHidden,
            privateActions = privateActions,
            listActions = drawer.listActions,
            onSetWorkPaused = drawer::setWorkPaused,
            onReach = opener::reach,
            modifier = modifier,
            pick = picking?.let { target ->
                when (target) {
                    PickTarget.Favorite -> DrawerPick(R.string.edit_pick_hint, onUseSearch = null)
                    // Once the button opens an app, it can go back to search.
                    PickTarget.HomeButton ->
                        DrawerPick(R.string.edit_pick_button_hint, (opener::useSearch).takeIf { buttonChosen })
                }
            },
            toPrivate = remember(goingPrivate) { PrivateJump(goingPrivate, launcher::reachedPrivateSpace) },
            landing = landing,
        )
    }
}
