package com.wander.mono.ui.settings

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.R
import com.wander.mono.data.settings.ClockFont
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetMargin
import com.wander.mono.ui.components.sheet.SheetPager
import com.wander.mono.ui.components.sheet.SheetTitle
import com.wander.mono.ui.components.sheet.rememberSheetPages
import com.wander.mono.ui.theme.clockStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A font Mono ships: its name, its licence in full, and how its own name is set in it. */
private enum class ShippedFont(@param:StringRes val label: Int, @param:RawRes val licence: Int, val face: ClockFont) {
    GoogleSansFlex(R.string.about_font_google_sans_flex, R.raw.ofl_google_sans_flex, ClockFont.Flex),
    Nunito(R.string.about_font_nunito, R.raw.ofl_nunito, ClockFont.Rounded),
    DmSerifDisplay(R.string.about_font_dm_serif_display, R.raw.ofl_dm_serif_display, ClockFont.Serif),
    JetBrainsMono(R.string.about_font_jetbrains_mono, R.raw.ofl_jetbrains_mono, ClockFont.Mono),
    Oswald(R.string.about_font_oswald, R.raw.ofl_oswald, ClockFont.Condensed),
}

/** The fonts Mono ships, each in its own face; a tap opens its licence, on a page of the sheet. */
@Composable
internal fun LicencesSheet(onDismiss: () -> Unit) {
    MonoSheet(onDismissRequest = onDismiss) {
        // A font's place in the list, or the list itself.
        val pages = rememberSheetPages(FONTS_PAGE)
        SheetPager(pages) { page ->
            val font = ShippedFont.entries.getOrNull(page)
            if (font != null) {
                Licence(font, onBack = pages::back)
                return@SheetPager
            }
            SheetColumn {
                SheetTitle(
                    stringResource(R.string.settings_about_licences),
                    stringResource(R.string.settings_about_ofl),
                )
                ShippedFont.entries.forEach { shipped ->
                    FontRow(shipped) { pages.open(shipped.ordinal) }
                }
            }
        }
    }
}

@Composable
private fun FontRow(font: ShippedFont, onOpen: () -> Unit) {
    Text(
        stringResource(font.label),
        style = clockStyle(font.face, FACE_WEIGHT, FaceSize),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(horizontal = SheetMargin, vertical = 14.dp),
    )
}

/**
 * One licence in full, scrolling within the sheet. It is read off the main thread; until it is in, the
 * page already has the height a licence fills, so the sheet does not grow twice.
 */
@Composable
private fun Licence(font: ShippedFont, onBack: () -> Unit) {
    val resources = LocalResources.current
    val window = LocalWindowInfo.current.containerSize.height
    val height = with(LocalDensity.current) { (window * LICENCE_SHARE).toDp() }
    val text by produceState<String?>(null, font) {
        value = withContext(Dispatchers.IO) {
            resources.openRawResource(font.licence).bufferedReader().use { it.readText() }
        }
    }
    Column(Modifier.height(height)) {
        SheetTitle(stringResource(font.label), onBack = onBack)
        Text(
            text.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = SheetMargin, end = SheetMargin, bottom = 24.dp),
        )
    }
}

private const val FONTS_PAGE = -1
private const val FACE_WEIGHT = 500
private val FaceSize = 22.sp

/** The share of the window's height a licence takes. */
private const val LICENCE_SHARE = 0.7f
