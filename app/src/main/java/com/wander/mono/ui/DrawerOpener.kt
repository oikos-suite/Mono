package com.wander.mono.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.contacts.ContactReach
import com.wander.mono.ui.bar.BarButtonViewModel
import com.wander.mono.ui.drawer.DrawerSearch
import com.wander.mono.ui.drawer.DrawerViewModel
import com.wander.mono.ui.drawer.HitOutcome
import com.wander.mono.ui.drawer.SearchHit
import com.wander.mono.ui.edit.EditHomeViewModel

/**
 * What tapping something in the drawer or its search does: open it and close the drawer or, while the
 * drawer is picking an app for home, give the app to what asked for it. Mono's own settings open over
 * the drawer, which stays.
 */
class DrawerOpener(
    private val launcher: LauncherViewModel,
    private val drawer: DrawerViewModel,
    private val edit: EditHomeViewModel,
    private val button: BarButtonViewModel,
    private val search: DrawerSearch,
) {
    private val picking: Boolean get() = launcher.picking.value != null

    fun launch(app: LaunchableApp) {
        if (picking) pick(app) else if (drawer.launch(app)) launcher.closeDrawer()
    }

    fun launch(hit: SearchHit) {
        if (picking && hit is SearchHit.App) pick(hit.entry.app) else after(drawer.launch(hit))
    }

    fun reach(hit: SearchHit.Person, how: ContactReach) = after(drawer.reach(hit, how))

    /** The keyboard's action key: the top result, once it is the typed query's own. */
    fun launchTop() = drawer.withTopResult(picking, ::launch)

    /** The bar's button goes back to search instead of opening any app. */
    fun useSearch() {
        button.useSearch()
        launcher.closeDrawer()
    }

    /** Straight to the private space's card, on the whole list whatever it showed. */
    fun openPrivateSpace() {
        search.end()
        drawer.setQuery("")
        drawer.clearListFilters()
        launcher.openPrivateSpace()
    }

    private fun pick(app: LaunchableApp) {
        when (launcher.picking.value) {
            PickTarget.HomeButton -> button.choose(app.key)
            PickTarget.Favorite, null -> edit.add(app.key)
        }
        launcher.closeDrawer()
    }

    private fun after(outcome: HitOutcome) {
        when (outcome) {
            HitOutcome.Opened -> launcher.closeDrawer()
            HitOutcome.OpenPrivateSpace -> openPrivateSpace()
            HitOutcome.OpenMonoSettings -> launcher.openSettings()
            HitOutcome.Stayed -> Unit
        }
    }
}

@Composable
fun rememberDrawerOpener(
    launcher: LauncherViewModel,
    drawer: DrawerViewModel,
    edit: EditHomeViewModel,
    button: BarButtonViewModel,
    search: DrawerSearch,
): DrawerOpener = remember(launcher, drawer, edit, button, search) {
    DrawerOpener(launcher, drawer, edit, button, search)
}
