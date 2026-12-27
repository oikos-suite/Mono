package com.wander.mono.ui.components.sheet

/** One of the choices in a [SheetOptions]; [chosen] is the one that holds now, a [wide] one takes two places. */
class SheetOption(
    val label: String,
    val chosen: Boolean = false,
    val wide: Boolean = false,
    val onChoose: () -> Unit,
) {
    internal val places: Int get() = if (wide) 2 else 1
}
