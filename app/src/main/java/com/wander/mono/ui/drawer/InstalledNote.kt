package com.wander.mono.ui.drawer

import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.AbsoluteUnit
import android.icu.text.RelativeDateTimeFormatter.Direction
import android.icu.text.RelativeDateTimeFormatter.RelativeUnit
import android.icu.util.ULocale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale

/** How long ago an app came, in the locale's own words ("Installed yesterday"); null when Android does not say. */
@Composable
internal fun installedNote(installedAt: Long?): String? {
    if (installedAt == null) return null
    val locale = LocalConfiguration.current.locales[0]
    val ago = remember(installedAt, locale) {
        agoText(installedAgo(installedAt, System.currentTimeMillis(), ZoneId.systemDefault()), locale)
    }
    return stringResource(R.string.drawer_installed, ago)
}

/** [count] whole [unit]s ago; no days is today. */
internal data class Ago(val count: Int, val unit: ChronoUnit)

/** From [installedAt] to [now] by the calendar in [zone], in the largest unit that fits at least once. */
internal fun installedAgo(installedAt: Long, now: Long, zone: ZoneId): Ago {
    val then = Instant.ofEpochMilli(installedAt).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val unit = listOf(ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.WEEKS).firstOrNull { it.between(then, today) > 0 }
        ?: ChronoUnit.DAYS
    return Ago(unit.between(then, today).toInt().coerceAtLeast(0), unit)
}

private fun agoText(ago: Ago, locale: Locale): String {
    val words = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale))
    return when {
        ago.unit == ChronoUnit.YEARS -> words.format(ago.count.toDouble(), Direction.LAST, RelativeUnit.YEARS)
        ago.unit == ChronoUnit.MONTHS -> words.format(ago.count.toDouble(), Direction.LAST, RelativeUnit.MONTHS)
        ago.unit == ChronoUnit.WEEKS -> words.format(ago.count.toDouble(), Direction.LAST, RelativeUnit.WEEKS)
        ago.count == 0 -> words.format(Direction.THIS, AbsoluteUnit.DAY)
        ago.count == 1 -> words.format(Direction.LAST, AbsoluteUnit.DAY)
        else -> words.format(ago.count.toDouble(), Direction.LAST, RelativeUnit.DAYS)
    }
}
