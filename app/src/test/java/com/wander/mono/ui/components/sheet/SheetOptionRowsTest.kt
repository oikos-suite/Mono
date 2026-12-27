package com.wander.mono.ui.components.sheet

import org.junit.Assert.assertEquals
import org.junit.Test

class SheetOptionRowsTest {
    private fun option(label: String, wide: Boolean = false) = SheetOption(label, wide = wide) {}

    private fun rows(vararg options: SheetOption, columns: Int) =
        optionRows(options.toList(), columns).map { row -> row.map { it.label } }

    @Test
    fun `fills one row before the next`() {
        assertEquals(
            listOf(listOf("a", "b"), listOf("c", "d"), listOf("e")),
            rows(option("a"), option("b"), option("c"), option("d"), option("e"), columns = 2),
        )
    }

    @Test
    fun `a wide option takes two places`() {
        assertEquals(
            listOf(listOf("a", "wide"), listOf("b")),
            rows(option("a"), option("wide", wide = true), option("b"), columns = 3),
        )
    }

    @Test
    fun `a wide option that no longer fits starts the next row`() {
        assertEquals(
            listOf(listOf("a", "b"), listOf("wide")),
            rows(option("a"), option("b"), option("wide", wide = true), columns = 3),
        )
    }

    @Test
    fun `nothing to choose from is no row`() {
        assertEquals(emptyList<List<String>>(), rows(columns = 2))
    }
}
