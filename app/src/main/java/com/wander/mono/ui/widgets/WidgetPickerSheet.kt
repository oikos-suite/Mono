package com.wander.mono.ui.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.widgets.WidgetApp
import com.wander.mono.core.widgets.WidgetChoice
import com.wander.mono.ui.components.MonoLoadingIndicator
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetMargin
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * Every widget installed apps offer, one app after the other (work-profile apps marked), each a card with
 * its real preview. Picking one starts the add flow; the widget lands under its app when that app is a
 * favourite.
 */
@Composable
fun WidgetPickerSheet(
    apps: List<WidgetApp>?,
    createPreview: (Context, AppWidgetProviderInfo) -> View,
    onPick: (AppWidgetProviderInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    MonoSheet(onDismissRequest = onDismiss) {
        when {
            apps == null -> Column {
                SheetTitle(stringResource(R.string.widget_picker_title))
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    MonoLoadingIndicator()
                }
            }
            apps.isEmpty() -> SheetColumn {
                SheetTitle(stringResource(R.string.widget_picker_title), stringResource(R.string.widget_picker_empty))
            }
            else -> WidgetGrid(apps, createPreview, onPick)
        }
    }
}

@Composable
private fun WidgetGrid(
    apps: List<WidgetApp>,
    createPreview: (Context, AppWidgetProviderInfo) -> View,
    onPick: (AppWidgetProviderInfo) -> Unit,
) {
    LazyVerticalGrid(
        GridCells.Fixed(COLUMNS),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(CardGap),
    ) {
        item(key = "title", span = { GridItemSpan(maxLineSpan) }) {
            SheetTitle(stringResource(R.string.widget_picker_title))
        }
        val cards = apps.flatMap { app -> app.widgets.map { app to it } }
        itemsIndexed(
            cards,
            key = { _, (_, choice) -> "${choice.info.provider.flattenToString()}:${choice.info.profile.hashCode()}" },
            contentType = { _, _ -> "widget" },
        ) { index, (app, choice) ->
            // The margins lie in the cells, so the title over them keeps its own.
            val first = index % COLUMNS == 0
            val margin = Modifier.padding(
                start = if (first) SheetMargin else CardGap / 2,
                end = if (first) CardGap / 2 else SheetMargin,
            )
            WidgetCard(app, choice, createPreview, margin) { onPick(choice.info) }
        }
    }
}

@Composable
private fun WidgetCard(
    app: WidgetApp,
    choice: WidgetChoice,
    createPreview: (Context, AppWidgetProviderInfo) -> View,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val work = stringResource(R.string.state_work_profile)
    Column(
        modifier
            .fillMaxWidth()
            .expressivePress(interaction, PressMorph.squarer(CardCorner))
            .instantPress(interaction)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClickLabel = stringResource(R.string.action_add_widget),
                onClick = onClick,
            )
            .padding(14.dp),
    ) {
        WidgetPreview(
            choice.info,
            app.isMainProfile,
            createPreview,
            Modifier.fillMaxWidth().height(PreviewHeight).padding(bottom = 12.dp),
        )
        Text(
            choice.label,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (app.isMainProfile) app.label else stringResource(R.string.widget_picker_work_app, app.label, work),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val COLUMNS = 2
private val CardGap = 8.dp
private val CardCorner = 20.dp
private val PreviewHeight = 116.dp
