package com.wander.mono.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.GrowingSurface
import com.wander.mono.ui.OverlayLevel
import com.wander.mono.ui.overlayDim
import com.wander.mono.ui.overlayScrim
import com.wander.mono.ui.recede
import com.wander.mono.ui.rememberOverlayPresence

/**
 * Mono's own settings: a hub of [SettingsCategory] rows, each opening its page of sections. The page is
 * state inside this overlay, not a route: it grows out of the row that was touched, over the hub, which
 * stays composed under it (its scroll kept, nothing in it re-animated on return) and steps back and dims
 * by as much; back sends it into its row again. Back on the hub closes settings via [onBack]. Opened
 * straight on a page ([start]), there is no hub to return to: back closes settings from there.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    links: SettingsLinks,
    start: SettingsCategory? = null,
    settings: SettingsViewModel = viewModel(),
) {
    var page by rememberSaveable { mutableStateOf(start) }
    // The page on screen: the open one, or the one still leaving after back.
    var shown by remember { mutableStateOf(page) }
    var row by remember { mutableStateOf<Rect?>(null) }
    val open = page != null
    val presence = rememberOverlayPresence(open)
    // Opened from the drawer's search field, the keyboard would otherwise stay up over the list.
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(keyboard) { keyboard?.hide() }
    LaunchedEffect(open) { presence.follow(open, animated = true, from = row) }
    val scrim = overlayScrim()
    Box(Modifier.fillMaxSize()) {
        SettingsPage(
            R.string.settings_title,
            onBack,
            Modifier
                // Under a whole page the hub is hidden: nothing drawn for nothing.
                .drawWithContent { if (presence.cover < 1f) drawContent() }
                .recede(presence::cover, OverlayLevel.Page)
                .then(if (open) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
            settingsHub(onOpen = { category, bounds ->
                row = bounds
                shown = category
                page = category
            })
        }
        Spacer(Modifier.fillMaxSize().overlayDim(presence::cover, scrim))
        val showing = shown
        if (showing != null && (open || presence.isSeen)) {
            // Each category is its own page: a new one never inherits the last one's scroll.
            key(showing) {
                GrowingSurface(presence, open, RowCorner, onBack = { page = null }, backEnabled = page != start) {
                    CategoryPage(showing, { if (showing == start) onBack() else page = null }, settings, links)
                }
            }
        }
    }
}

/** About how round a row of the hub is. */
private val RowCorner = 20.dp
