package com.wander.mono.ui.quiet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.wander.mono.R
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetOption
import com.wander.mono.ui.components.sheet.SheetOptions
import com.wander.mono.ui.components.sheet.SheetTitle
import com.wander.mono.ui.home.glanceTime
import com.wander.mono.ui.sheet.limitName
import java.time.LocalTime
import java.time.ZonedDateTime

/** How long quiet mode can be asked for from home. */
internal sealed interface QuietLength {
    data class Minutes(val count: Int) : QuietLength

    data object Evening : QuietLength

    data object Morning : QuietLength

    data object Open : QuietLength
}

/** One choice: a [length], and when that ends counting from now (epoch millis; 0 never). */
internal data class QuietChoice(val length: QuietLength, val until: Long)

/**
 * The lengths worth offering at [now]: a while, the evening as long as it is still to come, the next
 * morning, and until it is switched off by hand.
 */
internal fun quietChoices(now: ZonedDateTime): List<QuietChoice> {
    val evening = now.with(EVENING)
    val morning = now.with(MORNING).let { if (it.isAfter(now)) it else it.plusDays(1) }
    return buildList {
        SPANS.forEach { add(QuietChoice(QuietLength.Minutes(it), now.plusMinutes(it.toLong()).toMillis())) }
        if (now.isBefore(evening.minusMinutes(SPANS.first().toLong())) && !now.toLocalTime().isBefore(MORNING)) {
            add(QuietChoice(QuietLength.Evening, evening.toMillis()))
        }
        add(QuietChoice(QuietLength.Morning, morning.toMillis()))
        add(QuietChoice(QuietLength.Open, until = 0L))
    }
}

private fun ZonedDateTime.toMillis(): Long = toInstant().toEpochMilli()

/** Asks how long quiet mode lasts; choosing starts it. [onBack] when it is a page under another. */
@Composable
internal fun QuietLengthPage(onStart: (until: Long) -> Unit, onBack: (() -> Unit)? = null) {
    val choices = remember { quietChoices(ZonedDateTime.now()) }
    SheetColumn {
        SheetTitle(stringResource(R.string.settings_quiet), stringResource(R.string.quiet_length_about), onBack)
        SheetOptions(choices.map { SheetOption(quietLengthName(it)) { onStart(it.until) } }, columns = 2)
    }
}

@Composable
private fun quietLengthName(choice: QuietChoice): String = when (val length = choice.length) {
    is QuietLength.Minutes -> limitName(length.count)
    QuietLength.Evening, QuietLength.Morning ->
        stringResource(R.string.quiet_length_until, glanceTime(choice.until))
    QuietLength.Open -> stringResource(R.string.quiet_length_open)
}

private val EVENING = LocalTime.of(20, 0)
private val MORNING = LocalTime.of(7, 0)

/** In minutes. */
private val SPANS = listOf(30, 60, 120)
