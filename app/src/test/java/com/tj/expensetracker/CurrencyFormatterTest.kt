package com.tj.expensetracker

import com.tj.expensetracker.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun testRupeesToPaise_validInputs() {
        assertEquals(100L, CurrencyFormatter.rupeesToPaise("1.00"))
        assertEquals(110L, CurrencyFormatter.rupeesToPaise("1.10"))
        assertEquals(125L, CurrencyFormatter.rupeesToPaise("1.25"))
        assertEquals(9999L, CurrencyFormatter.rupeesToPaise("99.99"))
        assertEquals(100050L, CurrencyFormatter.rupeesToPaise("1000.50"))
        assertEquals(500L, CurrencyFormatter.rupeesToPaise("5"))
        assertEquals(500L, CurrencyFormatter.rupeesToPaise("5.0"))
        assertEquals(5L, CurrencyFormatter.rupeesToPaise("0.05"))
        assertEquals(0L, CurrencyFormatter.rupeesToPaise("0"))
        assertEquals(0L, CurrencyFormatter.rupeesToPaise("0.00"))
    }

    @Test
    fun testRupeesToPaise_invalidInputs() {
        assertNull(CurrencyFormatter.rupeesToPaise(""))
        assertNull(CurrencyFormatter.rupeesToPaise("   "))
        assertNull(CurrencyFormatter.rupeesToPaise("abc"))
        assertNull(CurrencyFormatter.rupeesToPaise("1.234")) // >2 decimal places rejected
        assertNull(CurrencyFormatter.rupeesToPaise("-10"))
        assertNull(CurrencyFormatter.rupeesToPaise("1.2.3"))
        assertNull(CurrencyFormatter.rupeesToPaise("999999999999999999999999"))
    }

    @Test
    fun testFormatInr_indianGrouping() {
        assertEquals("₹1,23,456.78", CurrencyFormatter.formatInr(12345678L))
        assertEquals("₹99.99", CurrencyFormatter.formatInr(9999L))
        assertEquals("₹1,000.50", CurrencyFormatter.formatInr(100050L))
        assertEquals("₹1.00", CurrencyFormatter.formatInr(100L))
        assertEquals("-₹50.00", CurrencyFormatter.formatInr(-5000L))
        assertEquals("₹0.00", CurrencyFormatter.formatInr(0L))
        assertEquals("₹10,00,000.00", CurrencyFormatter.formatInr(100000000L))
    }

    @Test
    fun testFormatInr_withoutSymbol() {
        assertEquals("1,23,456.78", CurrencyFormatter.formatInr(12345678L, includeSymbol = false))
        assertEquals("-50.00", CurrencyFormatter.formatInr(-5000L, includeSymbol = false))
    }
}
