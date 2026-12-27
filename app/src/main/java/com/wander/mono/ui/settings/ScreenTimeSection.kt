package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.data.settings.ScreenTimeSettings
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.sheet.DailyLimitPage
import com.wander.mono.ui.sheet.limitName
import com.wander.mono.ui.sheet.usageText
import com.wander.mono.ui.sheet.usageTime

/**
 * Opt-in screen time, reading usage access: today's time in an app's long-press options, and the
 * nudge that fades a favourite past the daily limit set there, each one listed here too. On only while the
 * access is granted; turning it on without it opens Android's page to grant it, and until then the row says so.
 */
@Composable
fun ScreenTimeSection(settings: SettingsViewModel, links: SettingsLinks, time: ScreenTimeViewModel = viewModel()) {
    val granted by time.granted.collectAsStateWithLifecycle()
    val limits by time.limits.collectAsStateWithLifecycle()
    LifecycleStartEffect(time) {
        time.recheck()
        onStopOrDispose {}
    }
    val on = settings.collect(ScreenTimeSettings.Nudge) ?: return
    // Which app's limit is being changed, if any; kept through rotation.
    var changing by rememberSaveable { mutableStateOf<String?>(null) }
    SettingsGroup(R.string.settings_screen_time) {
        SwitchRow(
            checked = on && granted,
            onCheckedChange = { checked ->
                settings.set(ScreenTimeSettings.Nudge, checked)
                if (checked && !granted) time.openSettings()
            },
            title = R.string.settings_screen_time_nudge,
            summary = if (on && !granted) R.string.settings_usage_grant_short else R.string.settings_screen_time_short,
        )
        limits.forEach { limit ->
            key(limit.app.key) {
                Fold(on && granted) {
                    LinkRow(
                        limit.app.label,
                        summary = limit.usedToday?.let { usageText(usageTime(it)) },
                        value = limitName(limit.minutes),
                        leading = { AppIcon(limit.app.key, links.icons) },
                        onClick = { changing = limit.app.key.encode() },
                    )
                }
            }
        }
    }
    limits.firstOrNull { it.app.key.encode() == changing }?.let { limit ->
        MonoSheet(onDismissRequest = { changing = null }) { dismiss ->
            DailyLimitPage(limit.app, limit.minutes, onSet = { dismiss { time.setLimit(limit.app.key, it) } })
        }
    }
}
