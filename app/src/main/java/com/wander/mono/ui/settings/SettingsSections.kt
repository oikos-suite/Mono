package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable

/** A settings section: a group of rows, from its own `*Section.kt` file. */
internal typealias SettingsSection = @Composable (SettingsViewModel, SettingsLinks) -> Unit

/**
 * Each hub page's sections, top to bottom. A feature adds its section with one line in the page
 * it belongs to; the section itself lives in its own `*Section.kt` file.
 */
internal fun sectionsOf(category: SettingsCategory): List<SettingsSection> = when (category) {
    SettingsCategory.Home -> listOf(
        { settings, _ -> ClockSection(settings) },
        { settings, _ -> GlanceLinesSection(settings) },
        { settings, _ -> MediaSection(settings) },
        { settings, _ -> NotificationSection(settings) },
        { settings, links -> GestureSection(settings, links) },
    )
    SettingsCategory.Appearance -> listOf(
        { settings, _ -> LooksSection(settings) },
        { settings, _ -> ThemeSection(settings) },
        { _, _ -> WallpapersSection() },
        { settings, _ -> IconSection(settings) },
        { settings, _ -> HomeLookSection(settings) },
        { settings, _ -> AccessibilitySection(settings) },
    )
    SettingsCategory.DrawerSearch -> listOf(
        { settings, _ -> DrawerSection(settings) },
        { settings, _ -> SearchSection(settings) },
        { settings, _ -> SearchHistorySection(settings) },
    )
    SettingsCategory.Focus -> listOf(
        { settings, links -> QuietSection(settings, links) },
        { _, _ -> RoutinesSection() },
        { settings, links -> ScreenTimeSection(settings, links) },
    )
    SettingsCategory.Privacy -> listOf(
        { _, _ -> PrivacySection() },
        { _, links -> PrivateSpaceSection(links) },
        { _, links -> HiddenAppsSection(links) },
        { _, _ -> BackupSection() },
    )
}

/**
 * A page's live preview of what its sections shape, if it has one: it stays under the title bar
 * while the sections scroll, so every change shows without scrolling back up.
 */
internal fun previewOf(category: SettingsCategory): (@Composable () -> Unit)? = when (category) {
    SettingsCategory.Home -> clockPreview
    else -> null
}

private val clockPreview: @Composable () -> Unit = { ClockPreview() }
