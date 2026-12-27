package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.data.settings.QuietSettings
import com.wander.mono.ui.home.glanceTime

/**
 * Quiet mode: the switch, which asks for how long before turning on and says until when once it is, then
 * (with Do Not Disturb access, which the row asks for with its reason) Android's Do Not Disturb switched
 * together with it, and the favourites that stay on home.
 */
@Composable
fun QuietSection(settings: SettingsViewModel, links: SettingsLinks, quiet: QuietSettingsViewModel = viewModel()) {
    val enabled by quiet.enabled.collectAsStateWithLifecycle()
    val linked by quiet.linksDoNotDisturb.collectAsStateWithLifecycle()
    val granted by quiet.doNotDisturbGranted.collectAsStateWithLifecycle()
    val until = settings.collect(QuietSettings.Until) ?: return
    LifecycleStartEffect(quiet) {
        quiet.recheckAccess()
        onStopOrDispose {}
    }
    SettingsGroup(R.string.settings_quiet) {
        enabled?.let { on ->
            SwitchRow(
                checked = on,
                onCheckedChange = { if (it) links.onQuiet() else quiet.end() },
                title = stringResource(R.string.settings_quiet_mode),
                summary = when {
                    !on -> stringResource(R.string.settings_quiet_short)
                    until > 0 -> stringResource(R.string.settings_quiet_until, glanceTime(until))
                    else -> stringResource(R.string.settings_quiet_on)
                },
            )
        }
        if (quiet.doNotDisturbSupported) {
            val link = linked
            when {
                !granted -> ActionRow(
                    title = R.string.settings_quiet_dnd_grant,
                    summary = R.string.settings_quiet_dnd_grant_short,
                    onClick = quiet::openDoNotDisturbAccess,
                )
                link != null -> SwitchRow(
                    checked = link,
                    onCheckedChange = quiet::setLinksDoNotDisturb,
                    title = R.string.settings_quiet_dnd,
                    summary = R.string.settings_quiet_dnd_short,
                )
            }
        }
        QuietAppsSetting(quiet)
    }
}

/** The favourites that stay in quiet mode, picked as chips, how many at the title's end. */
@Composable
private fun QuietAppsSetting(quiet: QuietSettingsViewModel) {
    val choices = quiet.choices.collectAsStateWithLifecycle().value ?: return
    val kept = choices.filter { it.quiet }.mapTo(mutableSetOf()) { it.app.key }
    SettingBlock(
        stringResource(R.string.settings_quiet_apps),
        value = { SettingValue(kept.size.toString()) },
    ) {
        if (choices.isEmpty()) {
            SettingNote(stringResource(R.string.settings_quiet_apps_empty))
        } else {
            AppChips(choices.map { it.app }, kept, quiet::setQuiet)
        }
    }
}
