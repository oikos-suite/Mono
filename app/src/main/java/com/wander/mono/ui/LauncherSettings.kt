package com.wander.mono.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.settings.SettingsCategory
import com.wander.mono.ui.settings.SettingsLinks
import com.wander.mono.ui.settings.SettingsScreen
import com.wander.mono.ui.settings.SettingsTwoPane

/**
 * Mono's settings as the launcher opens them, straight on [page] when what was asked for is there: the hub
 * and its pages, side by side on a [wide] window. What their rows open outside settings is wired here.
 */
@Composable
fun LauncherSettings(
    launcher: LauncherViewModel,
    opener: DrawerOpener,
    icons: AppIcons,
    wide: Boolean,
    page: SettingsCategory?,
) {
    val links = remember(launcher, opener, icons) {
        SettingsLinks(
            icons,
            onBarButton = { launcher.showSheet(LauncherSheet.BarButton) },
            onQuiet = { launcher.showSheet(LauncherSheet.Quiet) },
            onPrivateSpace = {
                launcher.closeSettings()
                opener.openPrivateSpace()
            },
        )
    }
    if (wide) {
        SettingsTwoPane(launcher::closeSettings, links, page ?: SettingsCategory.Home)
    } else {
        SettingsScreen(launcher::closeSettings, links, start = page)
    }
}
