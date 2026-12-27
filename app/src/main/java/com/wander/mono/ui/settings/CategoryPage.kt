package com.wander.mono.ui.settings

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** One category's page, the same on one pane and two: its preview ([previewOf]), then its sections ([sectionsOf]). */
@Composable
internal fun CategoryPage(
    category: SettingsCategory,
    onBack: (() -> Unit)?,
    settings: SettingsViewModel,
    links: SettingsLinks,
    modifier: Modifier = Modifier,
    sides: WindowInsetsSides = WindowInsetsSides.Horizontal,
) {
    val sections = remember(category) { sectionsOf(category) }
    SettingsPage(
        category.title,
        onBack,
        modifier,
        tone = category.colors(MaterialTheme.colorScheme).first,
        sides = sides,
        preview = previewOf(category),
    ) {
        // A section's place on its page is its identity: the list is fixed per category.
        items(sections.size, key = { "${category.name}:$it" }) { sections[it](settings, links) }
    }
}
