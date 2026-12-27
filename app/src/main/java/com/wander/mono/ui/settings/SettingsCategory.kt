package com.wander.mono.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.wander.mono.R

/**
 * The settings hub's places to go, each a page of its sections ([sectionsOf]): what is on home and how
 * Mono looks, then the drawer; apart from them, the quieter pages (focus, privacy). Each has one of the
 * theme's tones, for its badge on the hub and the light at the top of its page.
 */
enum class SettingsCategory(
    @param:StringRes val title: Int,
    @param:StringRes val subtitle: Int,
    @param:DrawableRes val icon: Int,
) {
    Home(R.string.settings_category_home, R.string.settings_category_home_sub, R.drawable.sym_schedule),
    Appearance(
        R.string.settings_category_appearance,
        R.string.settings_category_appearance_sub,
        R.drawable.sym_palette,
    ),
    DrawerSearch(R.string.settings_category_drawer, R.string.settings_category_drawer_sub, R.drawable.sym_apps),
    Focus(R.string.settings_category_focus, R.string.settings_category_focus_sub, R.drawable.sym_quiet),
    Privacy(R.string.settings_category_privacy, R.string.settings_category_privacy_sub, R.drawable.sym_shield),
    ;

    /** Its container and what stands on it: primary, secondary, tertiary, in turn, so neighbours never match. */
    fun colors(scheme: ColorScheme): Pair<Color, Color> = when (this) {
        Home, Focus -> scheme.primaryContainer to scheme.onPrimaryContainer
        Appearance, Privacy -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        DrawerSearch -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }

    companion object {
        /** The hub's cards: the everyday pages, then the quieter ones. */
        val groups: List<List<SettingsCategory>> =
            listOf(listOf(Home, Appearance, DrawerSearch), listOf(Focus, Privacy))
    }
}
