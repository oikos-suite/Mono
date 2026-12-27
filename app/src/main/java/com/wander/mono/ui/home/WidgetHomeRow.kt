package com.wander.mono.ui.home

import com.wander.mono.core.widgets.PlacedWidget
import com.wander.mono.core.widgets.layOutWidgets

/** A hosted third-party widget, under the favourite it was placed after. */
data class WidgetHomeRow(val widget: PlacedWidget) : HomeRow {
    override val key: String get() = "widget:${widget.placement.appWidgetId}"
}

/**
 * Puts the widgets into the assembled home list: each one right under its favourite; widgets placed
 * above the first favourite go first.
 */
internal fun withWidgetRows(rows: List<HomeRow>, widgets: List<PlacedWidget>): List<HomeRow> {
    if (widgets.isEmpty()) return rows
    val favorites = rows.filterIsInstance<HomeRow.App>().map { it.app.key }
    val layout = layOutWidgets(favorites, widgets) { it.placement.anchor }
    return layout.top.map(::WidgetHomeRow) + rows.flatMap { row ->
        val own = (row as? HomeRow.App)?.let { layout.under[it.app.key] }.orEmpty()
        listOf(row) + own.map(::WidgetHomeRow)
    }
}
