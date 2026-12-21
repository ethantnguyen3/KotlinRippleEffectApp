package com.example.rippleeffect

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Checks the Sale / Expense button states from
 * docs/user-stories/05-highlight-selected-sale-or-expense.md (T5).
 */
class TransactionTypeToggleTest {

    private val SALE = false
    private val EXPENSE = true

    @Test
    fun nothingPicked_bothReady() {
        assertEquals(TypeButtonState.READY, typeButtonState(SALE, null))
        assertEquals(TypeButtonState.READY, typeButtonState(EXPENSE, null))
    }

    @Test
    fun exactlyOneSelected_forEveryPick() {
        for (pick in listOf(SALE, EXPENSE)) {
            val states = listOf(typeButtonState(SALE, pick), typeButtonState(EXPENSE, pick))
            assertEquals("pick=$pick", 1, states.count { it == TypeButtonState.SELECTED })
            assertEquals("pick=$pick", 1, states.count { it == TypeButtonState.MUTED })
        }
    }

    @Test
    fun switchingSwapsStates() {
        assertEquals(TypeButtonState.SELECTED, typeButtonState(SALE, SALE))
        assertEquals(TypeButtonState.MUTED, typeButtonState(EXPENSE, SALE))
        assertEquals(TypeButtonState.MUTED, typeButtonState(SALE, EXPENSE))
        assertEquals(TypeButtonState.SELECTED, typeButtonState(EXPENSE, EXPENSE))
    }

    @Test
    fun textIsReadableInEveryState() {
        for (button in listOf(SALE, EXPENSE)) for (state in TypeButtonState.values()) {
            val c = typeButtonColors(button, state)
            val ratio = contrast(c.content, c.container)
            assertTrue("button expense=$button $state text contrast $ratio", ratio >= 4.5)
            c.border?.let {
                val outline = contrast(it, Color.White)
                assertTrue("button expense=$button $state outline contrast $outline", outline >= 3.0)
            }
        }
    }

    @Test
    fun colorsAreDistinctAndMatchTheType() {
        assertEquals(AppColors.SaleSelected, typeButtonColors(SALE, TypeButtonState.SELECTED).container)
        assertEquals(AppColors.ExpenseSelected, typeButtonColors(EXPENSE, TypeButtonState.SELECTED).container)
        assertNotEquals(AppColors.SaleSelected, AppColors.ExpenseSelected)

        val mutedSale = typeButtonColors(SALE, TypeButtonState.MUTED)
        val mutedExpense = typeButtonColors(EXPENSE, TypeButtonState.MUTED)
        assertEquals(mutedSale, mutedExpense)
        assertNull(mutedSale.border)

        for (button in listOf(SALE, EXPENSE)) {
            val selected = typeButtonColors(button, TypeButtonState.SELECTED)
            val muted = typeButtonColors(button, TypeButtonState.MUTED)
            val ready = typeButtonColors(button, TypeButtonState.READY)
            assertNotEquals(selected.container, muted.container)
            assertNotEquals(selected.container, ready.container)
            assertNotEquals(muted.container, ready.container)
        }
    }

    /** WCAG contrast ratio between two opaque sRGB colors. */
    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun luminance(c: Color): Double {
        fun ch(v: Float): Double = if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
    }
}
