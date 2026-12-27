package com.wander.mono.ui.drawer

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.apps.WorkProfile
import com.wander.mono.core.contacts.ContactReach
import com.wander.mono.data.RecentSearch
import com.wander.mono.ui.bar.BarRoom
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.readableColumn
import com.wander.mono.ui.home.LocalWallpaperTextShadow
import com.wander.mono.ui.theme.LocalHighContrast

/** What the drawer is picking an app for, in words, and the way back to search instead of any app. */
class DrawerPick(@param:StringRes val hint: Int, val onUseSearch: (() -> Unit)?)

/** The remembered searches and what the list of them does: use one again, forget one, or all. */
class DrawerRecents(
    val searches: List<RecentSearch>,
    val onUse: (String) -> Unit,
    val onForget: (RecentSearch) -> Unit,
    val onForgetAll: () -> Unit,
)

/**
 * All apps, alphabetical (or newest first), with the letter rail and category chips, and the work
 * profile and private space at the end; while the bar's field is typed in ([searching]), the
 * [recents], or the ranked results for the [query]: each fades into the next. The field itself is the
 * bar, over the drawer's foot and riding up with the keyboard; the list runs from the top down to it
 * and the best result sits right on it. Contacts in the results offer [onReach]'s actions. Drawn on
 * the background the user chose, an even veil that stays put and fades in with the drawer while only
 * the content rises, its blur following how far the drawer is [revealed].
 * A scrub of home's rail let go on a letter ([landing]) opens it at that letter.
 */
@Composable
fun DrawerScreen(
    searching: Boolean,
    revealed: () -> Float,
    query: String,
    state: DrawerUiState,
    icons: AppIcons,
    loadShortcutIcon: ShortcutIconLoader,
    recents: DrawerRecents,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLaunchHit: (SearchHit) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    onUnlockHidden: () -> Unit,
    privateActions: PrivateSpaceActions,
    listActions: DrawerListActions,
    onSetWorkPaused: (WorkProfile, Boolean) -> Unit,
    onReach: (SearchHit.Person, ContactReach) -> Unit,
    modifier: Modifier = Modifier,
    pick: DrawerPick? = null,
    toPrivate: PrivateJump = remember { PrivateJump() },
    landing: RailLanding? = null,
) {
    // With the keyboard: the bar rides up on it, and results rest on the bar.
    val bottom = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val topAndSides = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    // Taken once, as this opening first composes: a scrub from home lands the list on its letter.
    var landed by remember {
        mutableIntStateOf(landing?.take()?.takeIf { it in 1..state.sections.size } ?: RailLanding.NONE)
    }
    // Hoisted, so the alphabetical list keeps its place through a search.
    val appListState = rememberLazyListState(
        initialFirstVisibleItemIndex = if (landed > 0) RailEntries.listItemFor(landed, state.railLead) else 0,
    )
    val shown = rememberShownResults(query, state)
    val view = when {
        query.isNotBlank() -> DrawerView.Results
        searching && pick == null && recents.searches.isNotEmpty() -> DrawerView.Recents
        else -> DrawerView.Apps
    }
    // Over the wallpaper (bare, veiled or blurred) as over the surface, text takes the surface's
    // content colour; on the bare wallpaper it gets a shadow too, as home's does.
    CompositionLocalProvider(
        LocalContentColor provides MaterialTheme.colorScheme.onSurface,
        LocalShortcutIcons provides loadShortcutIcon,
        LocalWallpaperTextShadow provides drawerTextShadow(state.look.background),
        LocalHighContrast provides state.look.highContrast,
    ) {
        Column(
            modifier
                .fillMaxSize()
                .steadyBackdrop(drawerBackdrop(state.look, revealed), LocalDrawerLift.current)
                .windowInsetsPadding(topAndSides)
                .readableColumn(),
        ) {
            if (pick != null) PickHint(pick.hint, pick.onUseSearch)
            Crossfade(
                targetState = view,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "drawer-view",
            ) { now ->
                // Ends on the bar rather than running under it: nothing scrolls behind what is typed.
                val clear = bottom.asPaddingValues().calculateBottomPadding() + BarRoom
                when (now) {
                    DrawerView.Apps -> DrawerAppList(
                        state,
                        icons,
                        // Picking for home leaves the private space out: its apps never go on home.
                        privateActions.takeIf { pick == null },
                        listActions,
                        onSetWorkPaused,
                        onLaunchApp,
                        onLongPress,
                        appListState,
                        toPrivate,
                        landed = landed,
                        onLanded = { landed = RailLanding.NONE },
                        revealed = revealed,
                    )
                    DrawerView.Recents -> RecentSearchList(recents, Modifier.padding(bottom = clear))
                    DrawerView.Results -> SearchResultList(
                        results = if (pick != null) pickable(shown.results) else shown.results,
                        settled = shown.settled,
                        icons = icons,
                        onLaunchHit = onLaunchHit,
                        onLongPress = onLongPress,
                        contentPadding = PaddingValues(top = 16.dp, bottom = 4.dp),
                        modifier = Modifier.padding(bottom = clear),
                        onUnlockHidden = onUnlockHidden.takeIf { state.hiddenLocked },
                        onReach = onReach,
                    )
                }
            }
        }
    }
}

/** What the drawer shows over its bar. */
private enum class DrawerView { Apps, Recents, Results }
