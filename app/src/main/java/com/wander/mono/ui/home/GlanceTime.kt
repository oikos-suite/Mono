package com.wander.mono.ui.home

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/** [at] (epoch millis) as home writes a time: the user's 12 or 24 hours, in the locale's order. */
@Composable
internal fun glanceTime(at: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    // Re-read on every minute tick; flipping the setting also sends ACTION_TIME_CHANGED.
    val skeleton = if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm"
    return remember(at, skeleton, locale) { format(at, skeleton, locale) }
}

/** [minutes] as hours and minutes in the locale's own words ("7h 20m"). */
@Composable
internal fun glanceDuration(minutes: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(minutes, locale) { duration(minutes, locale) }
}

/** [minutes] as hours and minutes, dropping a part that is zero. */
private fun duration(minutes: Long, locale: Locale): String {
    val hours = minutes / MINUTES_PER_HOUR
    val rest = minutes % MINUTES_PER_HOUR
    val parts = buildList {
        if (hours > 0) add(Measure(hours, MeasureUnit.HOUR))
        if (rest > 0 || hours == 0L) add(Measure(rest, MeasureUnit.MINUTE))
    }
    return MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.SHORT).formatMeasures(*parts.toTypedArray())
}

/** Whether [at] falls on a later date than [now], in the device's own time zone. */
internal fun isTomorrow(at: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): Boolean =
    dateOf(at, zone).isAfter(dateOf(now, zone))

private fun dateOf(millis: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

internal const val MINUTES_PER_HOUR = 60
