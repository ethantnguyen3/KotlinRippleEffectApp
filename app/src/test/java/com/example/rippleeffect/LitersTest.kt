package com.example.rippleeffect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Liters of water sold per sale and the total shown on the report list.
 * See docs/user-stories/03-track-liters-of-water-sold.md (T9).
 */
class LitersTest {

    private fun sale(liters: Double?, description: String = "Water") =
        SubmittedEntry(description = description, amount = 1.0, currency = Currency.USD, type = TYPE_SALE, liters = liters)

    private fun expense(liters: Double? = null) =
        SubmittedEntry(description = "Filters", amount = 1.0, currency = Currency.USD, type = TYPE_EXPENSE, liters = liters)

    @Test
    fun blankLitersMeansNotEntered() {
        assertNull(parseLitersInput("").getOrThrow())
        assertNull(parseLitersInput("   ").getOrThrow())
    }

    @Test
    fun acceptsDotOrCommaDecimals() {
        assertEquals(20.0, parseLitersInput("20").getOrThrow()!!, 0.0)
        assertEquals(1.5, parseLitersInput("1.5").getOrThrow()!!, 0.0)
        assertEquals(1.5, parseLitersInput(" 1,5 ").getOrThrow()!!, 0.0)
        assertEquals(0.0, parseLitersInput("0").getOrThrow()!!, 0.0)
    }

    @Test
    fun rejectsNegativeAndNonNumbers() {
        assertTrue(parseLitersInput("-5").isFailure)
        assertTrue(parseLitersInput("abc").isFailure)
        assertTrue(parseLitersInput("NaN").isFailure)
        assertTrue(parseLitersInput("Infinity").isFailure)
    }

    @Test
    fun formatsWithoutTrailingZeros() {
        assertEquals("20", formatLiters(20.0))
        assertEquals("1.5", formatLiters(1.5))
        assertEquals("1,250.25", formatLiters(1250.25))
        assertEquals("0", formatLiters(0.0))
    }

    @Test
    fun totalCountsSalesOnly() {
        val entries = listOf(sale(20.0), sale(5.5), sale(null), expense(), expense(100.0))
        assertEquals(25.5, totalLitersSold(entries), 0.0)
        assertEquals(0.0, totalLitersSold(emptyList()), 0.0)
    }

    @Test
    fun totalFollowsFilters() {
        val entries = listOf(sale(20.0, "Bottles"), sale(10.0, "Jugs"))
        val filtered = applyFilters(entries, listOf(FilterCondition(field = FilterField.DESCRIPTION, operator = FilterOperator.CONTAINS, value = "jug")))
        assertEquals(10.0, totalLitersSold(filtered), 0.0)
    }

    @Test
    fun litersFilterMatchesNumbersOnly() {
        val entries = listOf(sale(20.0), sale(5.0), sale(null))
        val over = applyFilters(entries, listOf(FilterCondition(field = FilterField.LITERS, operator = FilterOperator.GREATER_THAN, value = "10")))
        assertEquals(listOf(20.0), over.map { it.liters })
        val equal = applyFilters(entries, listOf(FilterCondition(field = FilterField.LITERS, operator = FilterOperator.EQUALS, value = "5,0")))
        assertEquals(listOf(5.0), equal.map { it.liters })
    }

    @Test
    fun sortsByLitersWithBlanksFirst() {
        val entries = listOf(sale(20.0), sale(null), sale(5.0))
        val asc = applySorting(entries, SortConfig(FilterField.LITERS, SortDirection.ASCENDING))
        assertEquals(listOf(null, 5.0, 20.0), asc.map { it.liters })
    }
}
