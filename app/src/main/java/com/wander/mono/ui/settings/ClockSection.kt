package com.wander.mono.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.wander.mono.R
import com.wander.mono.data.settings.CLOCK_SIZE_STEP
import com.wander.mono.data.settings.CLOCK_WEIGHT_STEP
import com.wander.mono.data.settings.ClockAlignment
import com.wander.mono.data.settings.ClockFont
import com.wander.mono.data.settings.ClockSettings
import com.wander.mono.data.settings.ClockStyle
import com.wander.mono.ui.home.format
import com.wander.mono.ui.theme.clockStyle

/** The clock's face: font, weight, size, layout, alignment and how the date reads. */
@Composable
fun ClockSection(settings: SettingsViewModel) = SettingsGroup(R.string.settings_clock) { ClockRows(settings) }

/** The rows of [ClockSection], which the clock's own sheet shows too. */
@Composable
internal fun ClockRows(settings: SettingsViewModel) {
    val font = settings.collect(ClockSettings.Font) ?: return
    // Each face shows its own name in it, so the choice is seen, not read.
    ChoiceTextSetting(
        settings,
        ClockSettings.Font,
        R.string.settings_clock_font,
        labelStyle = { clockStyle(it, FONT_SAMPLE_WEIGHT, FontSampleSize) },
    ) { stringResource(fontName(it)) }
    Fold(font.isVariable) {
        SliderSetting(
            settings,
            ClockSettings.Weight,
            title = R.string.settings_clock_weight,
            step = CLOCK_WEIGHT_STEP,
            range = weightStops(font),
        ) { it.toString() }
    }
    SliderSetting(
        settings,
        ClockSettings.Size,
        title = R.string.settings_clock_size,
        step = CLOCK_SIZE_STEP,
    ) { it.toString() }
    ChoiceSetting(settings, ClockSettings.Style, R.string.settings_clock_style) { style ->
        when (style) {
            ClockStyle.Default -> R.string.settings_clock_style_default
            ClockStyle.Stacked -> R.string.settings_clock_style_stacked
            ClockStyle.Small -> R.string.settings_clock_style_small
        }
    }
    ChoiceSetting(settings, ClockSettings.Alignment, R.string.settings_clock_alignment) { alignment ->
        when (alignment) {
            ClockAlignment.Start -> R.string.settings_clock_align_start
            ClockAlignment.Center -> R.string.settings_clock_align_center
        }
    }
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { System.currentTimeMillis() }
    ChoiceTextSetting(settings, ClockSettings.Date, R.string.settings_clock_date) {
        remember(it, locale) { format(today, it.skeleton, locale) }
    }
}

/**
 * The weight slider's stops: the font's own `wght` range, on whole hundreds. A font of one weight, whose
 * slider is folding away, keeps the full range until it is gone.
 */
private fun weightStops(font: ClockFont): IntRange {
    val weights = if (font.isVariable) font.weights else ClockSettings.Weight.range
    val low = (weights.first + CLOCK_WEIGHT_STEP - 1) / CLOCK_WEIGHT_STEP * CLOCK_WEIGHT_STEP
    val high = weights.last / CLOCK_WEIGHT_STEP * CLOCK_WEIGHT_STEP
    return low..high
}

private fun fontName(font: ClockFont): Int = when (font) {
    ClockFont.Flex -> R.string.settings_clock_font_flex
    ClockFont.Rounded -> R.string.settings_clock_font_rounded
    ClockFont.Serif -> R.string.settings_clock_font_serif
    ClockFont.Mono -> R.string.settings_clock_font_mono
    ClockFont.Condensed -> R.string.settings_clock_font_condensed
}

private const val FONT_SAMPLE_WEIGHT = 600
private val FontSampleSize = 14.sp
