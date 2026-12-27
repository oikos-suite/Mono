package com.wander.mono.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.core.apps.PrivateSpaceState
import com.wander.mono.ui.bar.BarButton
import com.wander.mono.ui.bar.BarButtonViewModel
import com.wander.mono.ui.bar.BarEditing
import com.wander.mono.ui.bar.BarField
import com.wander.mono.ui.bar.BarPage
import com.wander.mono.ui.bar.BarPlace
import com.wander.mono.ui.bar.BarSearch
import com.wander.mono.ui.bar.BarState
import com.wander.mono.ui.bar.BarViewModel
import com.wander.mono.ui.bar.LauncherBar
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.drawer.DrawerSearch
import com.wander.mono.ui.drawer.DrawerViewModel
import com.wander.mono.ui.drawer.ListOptions
import com.wander.mono.ui.drawer.PrivateJump
import com.wander.mono.ui.home.HomeRow
import com.wander.mono.ui.home.NotificationPreviewViewModel
import com.wander.mono.ui.home.replyingTo
import com.wander.mono.ui.sheet.AppSheetViewModel
import com.wander.mono.ui.widgets.WidgetsViewModel

/** Which bar this is: the only one, over home and the drawer alike, or one of the wide layout's two. */
enum class BarSide {
    Whole,

    /** Under home's pane: what is going on, a reply, edit mode's tools. The search is the panel's. */
    Home,

    /** Under the drawer's pane: the search field. */
    Panel,
}

/**
 * The bar wired to the launcher: its search is the drawer's, a reply goes to the [rows]' notification
 * being answered, edit mode ([editing]) brings its tools. [place] is where it stands; [side] what of
 * all this is its own in the wide layout. Back ends a reply before anything else on home.
 */
@Composable
fun LauncherBarLayer(
    side: BarSide,
    state: BarState,
    place: BarPlace,
    rows: List<HomeRow>?,
    editing: Boolean,
    search: DrawerSearch,
    toPrivate: PrivateJump,
    icons: AppIcons,
    launcher: LauncherViewModel,
    drawer: DrawerViewModel,
    opener: DrawerOpener,
    sheet: AppSheetViewModel,
    modifier: Modifier = Modifier,
    widgets: WidgetsViewModel = viewModel(),
    bar: BarViewModel = viewModel(),
    button: BarButtonViewModel = viewModel(),
    previews: NotificationPreviewViewModel = viewModel(),
) {
    val query by drawer.query.collectAsStateWithLifecycle()
    val pages by bar.pages.collectAsStateWithLifecycle()
    val music by bar.music.collectAsStateWithLifecycle()
    val app by button.app.collectAsStateWithLifecycle()
    val replying by previews.replying.collectAsStateWithLifecycle()
    val reply = replyingTo(rows, replying).takeUnless { place.inDrawer || side == BarSide.Panel }
    val field = when {
        reply != null -> BarField.Reply(reply)
        editing && !place.inDrawer && side != BarSide.Panel -> BarField.Edit
        else -> BarField.Search
    }
    // What is going on comes in a moment after the rest: the bar waits for it rather than reshaping.
    val shown = if (side == BarSide.Panel) emptyList() else pages ?: return
    LaunchedEffect(place.inDrawer, place.covered) {
        if (side != BarSide.Panel && (place.inDrawer || place.covered)) {
            state.close()
            previews.stopReplying()
        }
    }
    BackHandler(enabled = reply != null) { previews.stopReplying() }
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        // Beside the panel's search, home's own bar is there only for something of its own.
        visible = side != BarSide.Home || shown.isNotEmpty() || app != null || field != BarField.Search,
        modifier = modifier,
        enter = fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = AWAY_SCALE),
        exit = fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = AWAY_SCALE),
        label = "bar",
    ) {
        LauncherBar(
            pages = shown,
            state = state,
            field = field,
            place = place,
            bar = bar,
            search = BarSearch(
                state = search,
                query = query,
                onQueryChange = drawer::setQuery,
                onSubmit = opener::launchTop,
                // Already up, the drawer keeps what it is open for (picking an app for home).
                onStart = {
                    if (launcher.drawerOpen.value) search.start() else launcher.openDrawer(focusSearch = true)
                },
            ),
            button = BarButton(
                app = app.takeUnless { side == BarSide.Panel },
                icons = icons,
                onLaunch = opener::launch,
                onChoose = { launcher.pickApp(PickTarget.HomeButton) },
            ),
            editing = BarEditing(
                onAddApp = { launcher.pickApp(PickTarget.Favorite) },
                onAddWidget = widgets::openPicker,
                onDone = { launcher.setEditing(false) },
            ),
            onReply = previews::reply,
            onOptions = { page -> options(page, launcher, sheet) },
            music = music,
            listOptions = { DrawerListOptions(launcher, drawer, toPrivate) },
        )
    }
}

/** What a long press on the bar's live part opens: the player's sheet, or the app's behind anything else. */
private fun options(page: BarPage, launcher: LauncherViewModel, sheet: AppSheetViewModel) {
    when (page) {
        is BarPage.Music -> launcher.showMediaSheet(true)
        is BarPage.Live -> page.app?.let { sheet.show(it.key) }
        is BarPage.Focused -> sheet.show(page.app.key)
        is BarPage.Quiet -> launcher.showHomeOptions(true)
    }
}

/** The drawer's list options on the bar; picking an app for home leaves the private space out. */
@Composable
private fun DrawerListOptions(launcher: LauncherViewModel, drawer: DrawerViewModel, toPrivate: PrivateJump) {
    val state by drawer.state.collectAsStateWithLifecycle()
    val picking by launcher.picking.collectAsStateWithLifecycle()
    val space = (state.privateSpace as? PrivateSpaceState.Present)?.takeIf { picking == null }
    ListOptions(
        controls = state.controls,
        actions = drawer.listActions,
        onPrivate = space?.let {
            {
                if (it.locked) drawer.setPrivateLocked(false)
                toPrivate.go()
            }
        },
        onSettings = launcher::openSettings,
    )
}

/** How small home's bar gets as it leaves the wide layout, and starts as it comes back. */
private const val AWAY_SCALE = 0.9f
