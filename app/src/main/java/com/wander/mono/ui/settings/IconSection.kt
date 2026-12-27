package com.wander.mono.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.data.settings.IconMode
import com.wander.mono.data.settings.IconSettings
import com.wander.mono.data.settings.SYSTEM_ICON_PACK
import com.wander.mono.data.settings.ThemedIconTint
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetAbout
import com.wander.mono.ui.components.sheet.SheetChoice
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * Full-colour, themed monochrome, or no app icons at all, and the shape they are cut to; in full
 * colour, the icon pack they come from. Apps a pack does not cover keep their own icon. Rows can take
 * their app's colour in any mode.
 */
@Composable
fun IconSection(settings: SettingsViewModel, iconPacks: IconPackViewModel = viewModel()) {
    val mode = settings.collect(IconSettings.Mode) ?: return
    SettingsGroup(R.string.settings_icons) {
        ChoiceSetting(settings, IconSettings.Mode, R.string.settings_icon_mode) { choice ->
            when (choice) {
                IconMode.Colour -> R.string.settings_icon_colour
                IconMode.Themed -> R.string.settings_icon_themed
                IconMode.TextOnly -> R.string.settings_icon_text_only
            }
        }
        Fold(mode != IconMode.TextOnly) { IconShapeSetting(settings) }
        Fold(mode == IconMode.Themed) {
            ChoiceSetting(settings, IconSettings.ThemedTint, R.string.settings_icon_tint) { tint ->
                when (tint) {
                    ThemedIconTint.Neutral -> R.string.settings_icon_tint_neutral
                    ThemedIconTint.App -> R.string.settings_icon_tint_app
                    ThemedIconTint.Primary -> R.string.settings_icon_tint_primary
                    ThemedIconTint.Secondary -> R.string.settings_icon_tint_secondary
                    ThemedIconTint.Tertiary -> R.string.settings_icon_tint_tertiary
                }
            }
        }
        Fold(mode == IconMode.Colour) { IconPackSetting(settings, iconPacks) }
        SwitchSetting(
            settings,
            IconSettings.TintRows,
            title = R.string.settings_tint_rows,
            summary = R.string.settings_tint_rows_short,
        )
    }
}

/** Which pack the icons come from, named at the row's end; a tap lists the ones installed. */
@Composable
private fun IconPackSetting(settings: SettingsViewModel, iconPacks: IconPackViewModel) {
    val selected = settings.collect(IconSettings.Pack) ?: return
    val packs by iconPacks.packs.collectAsStateWithLifecycle()
    var choosing by rememberSaveable { mutableStateOf(false) }
    val name = if (selected == SYSTEM_ICON_PACK) {
        stringResource(R.string.settings_icon_pack_system)
    } else {
        packs?.firstOrNull { it.packageName == selected }?.label
    }
    ActionRow(
        title = R.string.settings_icon_pack,
        summary = R.string.settings_icon_pack_short,
        value = name,
        onClick = { choosing = true },
    )
    if (choosing) {
        IconPackSheet(
            packs = packs,
            selected = selected,
            onPick = { settings.set(IconSettings.Pack, it) },
            onDismiss = { choosing = false },
        )
    }
}

/** The apps' own icons first, then each installed pack. */
@Composable
private fun IconPackSheet(
    packs: List<IconPackChoice>?,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            SheetTitle(stringResource(R.string.settings_icon_pack), stringResource(R.string.settings_icon_pack_about))
            SheetChoice(
                stringResource(R.string.settings_icon_pack_system),
                chosen = selected == SYSTEM_ICON_PACK,
                leading = { SettingIconBadge(R.drawable.sym_interests) },
            ) { dismiss { onPick(SYSTEM_ICON_PACK) } }
            packs?.forEach { pack ->
                SheetChoice(
                    pack.label,
                    chosen = selected == pack.packageName,
                    leading = { pack.icon?.let { Image(it, null, Modifier.size(PackIconSize)) } },
                ) { dismiss { onPick(pack.packageName) } }
            }
            if (packs?.isEmpty() == true) SheetAbout(stringResource(R.string.settings_icon_pack_none))
        }
    }
}

private val PackIconSize = 40.dp
