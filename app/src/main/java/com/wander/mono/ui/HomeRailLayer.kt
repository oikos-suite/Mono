package com.wander.mono.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.apps.PrivateSpaceState
import com.wander.mono.ui.bar.BarRoom
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.drawer.DrawerUiState
import com.wander.mono.ui.drawer.PrewarmIcons
import com.wander.mono.ui.drawer.RailLock
import com.wander.mono.ui.drawer.RailScrubStrip
import com.wander.mono.ui.home.HeldLetterGroup
import com.wander.mono.ui.home.HomeRail
import com.wander.mono.ui.home.HomeRailState

/**
 * Home's letter rail over home, under the drawer: the invisible strip down home's edge that a finger
 * lands on while [enabled], the rail it brings out, and the held letter's apps in home's place.
 * Letting go on a letter confirms with a light buzz and opens the drawer in place at that letter
 * ([DrawerMotion.openInPlace], then [onOpenDrawer]); the held letter fades with home behind the
 * drawer as it comes in. On the lock that ends the rail it goes to the private space ([onOpenPrivate]).
 * Once the drawer covers home, or closes again ([drawerOpen]), home goes back to showing itself.
 * Every letter's icons are loaded ahead ([PrewarmIcons]), so held letters draw complete from their
 * first frame.
 */
@Composable
fun BoxScope.HomeRailLayer(
    rail: HomeRailState,
    drawer: DrawerUiState,
    icons: AppIcons,
    enabled: Boolean,
    drawerOpen: Boolean,
    drawerMotion: DrawerMotion,
    onOpenDrawer: () -> Unit,
    onOpenPrivate: () -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
) {
    val haptics = rememberMonoHaptics()
    // Every letter's icons in memory before a finger ever holds one: no icon blinks in on home.
    PrewarmIcons(drawer.groups, icons)
    LaunchedEffect(rail, drawerMotion, drawerOpen) {
        // Closed while still coming in (a home press right after letting go), it never covers home.
        if (!drawerOpen) rail.handedOver()
        snapshotFlow { drawerMotion.shown >= 1f }.collect { covered -> if (covered) rail.handedOver() }
    }
    if (rail.scrub.active || rail.shown > 0) {
        HeldLetterGroup(
            entry = rail.shown,
            drawer = drawer,
            icons = icons,
            onLaunchApp = onLaunchApp,
            onLongPress = onLongPress,
            modifier = Modifier.fadeBehindDrawer(drawerMotion),
        )
    }
    val space = drawer.privateSpace as? PrivateSpaceState.Present
    val lock = remember(space?.locked, onOpenPrivate) { space?.let { RailLock(it.locked, onOpenPrivate) } }
    HomeRail(rail, drawer.sections, drawer.railAtStart, bottomClearance = BarRoom, lock) {
        haptics.confirm()
        drawerMotion.openInPlace()
        onOpenDrawer()
    }
    // Last, so it is on top: a finger landing on the edge is the strip's, whatever shows there.
    RailScrubStrip(rail.scrub, enabled, drawer.railAtStart, bottomClearance = BarRoom)
}
