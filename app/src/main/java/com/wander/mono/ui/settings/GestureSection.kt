package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.data.settings.GestureSettings
import com.wander.mono.data.settings.SwipeDownAction
import com.wander.mono.data.settings.SwipeUpAction
import com.wander.mono.ui.GestureViewModel
import com.wander.mono.ui.bar.BarButtonViewModel

/**
 * What swiping up and down on home do, double tap to lock, and what the bar's round button opens. The
 * shade, quick settings and the lock go through Mono's gesture service; until the user switches it on in
 * Android's settings, a row at the top says so and opens that page, and the lock is not offered.
 */
@Composable
fun GestureSection(
    settings: SettingsViewModel,
    links: SettingsLinks,
    gestures: GestureViewModel = viewModel(),
    button: BarButtonViewModel = viewModel(),
) {
    val available by gestures.available.collectAsStateWithLifecycle()
    val opened by button.app.collectAsStateWithLifecycle()
    SettingsGroup(R.string.gesture_settings_title) {
        // First: the rows below need it to work.
        Fold(!available) {
            ActionRow(
                title = R.string.gesture_service_grant,
                summary = R.string.gesture_service_grant_summary,
                icon = R.drawable.sym_swipe,
                onClick = gestures::openAccessSettings,
            )
        }
        ChoiceSetting(settings, GestureSettings.SwipeUp, R.string.gesture_swipe_up) { action ->
            when (action) {
                SwipeUpAction.Drawer -> R.string.gesture_swipe_up_drawer
                SwipeUpAction.Search -> R.string.gesture_swipe_search
            }
        }
        ChoiceSetting(settings, GestureSettings.SwipeDown, R.string.gesture_swipe_down_action) { action ->
            when (action) {
                SwipeDownAction.Notifications -> R.string.gesture_swipe_down_notifications
                SwipeDownAction.QuickSettings -> R.string.gesture_swipe_down_quick_settings
                SwipeDownAction.Search -> R.string.gesture_swipe_search
                SwipeDownAction.None -> R.string.gesture_swipe_down_nothing
            }
        }
        Fold(available) {
            SwitchSetting(settings, GestureSettings.DoubleTapLock, title = R.string.gesture_double_tap_lock)
        }
        ActionRow(
            title = R.string.bar_button_title,
            value = opened?.label ?: stringResource(R.string.action_search),
            onClick = links.onBarButton,
        )
    }
}
