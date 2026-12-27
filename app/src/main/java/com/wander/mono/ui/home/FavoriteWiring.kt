package com.wander.mono.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchSource
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.SwipeAction
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.edit.HomeEditing

/** What every favourite of the list shares: how it looks and where its touches go. */
internal class FavoriteWiring(
    val icons: AppIcons,
    val editing: HomeEditing,
    val inline: InlineShortcuts,
    val previews: NotificationPreviewViewModel,
    val expanded: String?,
    val swipes: Map<AppKey, SwipeAction>,
    val overLimit: Set<AppKey>,
    val runSwipe: (AppKey, SwipeAction) -> Unit,
    val onLaunch: (LaunchableApp, LaunchSource?) -> Unit,
    val onLongPress: (LaunchableApp) -> Unit,
    val onAppInfo: (LaunchableApp) -> Unit,
)

@Composable
internal fun rememberFavoriteWiring(
    icons: AppIcons,
    editing: HomeEditing,
    inline: InlineShortcuts,
    previews: NotificationPreviewViewModel,
    extras: FavoriteExtrasViewModel,
    onLaunch: (LaunchableApp, LaunchSource?) -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    onAppInfo: (LaunchableApp) -> Unit,
): FavoriteWiring {
    val expanded by previews.expanded.collectAsStateWithLifecycle()
    val swipes by extras.swipes.collectAsStateWithLifecycle()
    val overLimit by extras.overLimit.collectAsStateWithLifecycle()
    return FavoriteWiring(
        icons,
        editing,
        inline,
        previews,
        expanded,
        swipes,
        overLimit,
        extras::runSwipe,
        onLaunch,
        onLongPress,
        onAppInfo,
    )
}
