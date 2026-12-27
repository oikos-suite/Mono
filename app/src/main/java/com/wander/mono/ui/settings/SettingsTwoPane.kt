package com.wander.mono.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R

/**
 * Settings on a wide window: the hub's categories down the left, the chosen one's page beside
 * them, so moving between pages is one tap and never a back. Back closes settings ([onBack]); the
 * first category is open to start with, or the one asked for ([start]).
 */
@Composable
fun SettingsTwoPane(
    onBack: () -> Unit,
    links: SettingsLinks,
    start: SettingsCategory = SettingsCategory.entries.first(),
    settings: SettingsViewModel = viewModel(),
) {
    var page by rememberSaveable { mutableStateOf(start) }
    // Opened from the drawer's search field, the keyboard would otherwise stay up over the list.
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(keyboard) { keyboard?.hide() }
    val motion = MaterialTheme.motionScheme
    Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        SettingsPage(R.string.settings_title, onBack, Modifier.width(HubWidth).fillMaxHeight()) {
            settingsHub(onOpen = { page = it }, selected = page)
        }
        AnimatedContent(
            targetState = page,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            transitionSpec = {
                (slideInVertically(motion.defaultSpatialSpec()) { it / SLIDE } + fadeIn(motion.defaultEffectsSpec()))
                    .togetherWith(fadeOut(motion.fastEffectsSpec()))
            },
            label = "settingsPane",
        ) { shown ->
            // Beside the hub there is nothing to go back to; the pane meets the window's end, never its start.
            CategoryPage(shown, onBack = null, settings, links, sides = WindowInsetsSides.End)
        }
    }
}

/** The categories' column: wide enough for a title and its one-line summary. */
private val HubWidth = 360.dp

/** The page slides up from this fraction of its height. */
private const val SLIDE = 8
