package com.example

import com.example.util.AmountUnit
import com.example.util.IndianFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IndianFormatTest {
    @Test
    fun oneCroreOver500SqFtEqualsTwentyThousand() {
        val rupees = IndianFormat.toRupees("1", AmountUnit.CR)
        assertEquals(10_000_000.0, rupees!!, 0.01)
        val rate = IndianFormat.calculateRatePerSqFt(rupees, 500.0)
        assertEquals(20_000.0, rate!!, 0.01)
        assertEquals("₹20,000 / sq.ft", IndianFormat.formatRate(rate))
        assertEquals("₹1,00,00,000", IndianFormat.formatRupees(rupees))
        assertEquals("₹1 Cr", IndianFormat.formatCompactRupees(rupees))
    }

    @Test
    fun lakhFormattingAndRateCalculation() {
        val rupees = IndianFormat.toRupees("75.5", AmountUnit.LAC)
        assertEquals(7_550_000.0, rupees!!, 0.01)
        assertEquals("₹75,50,000", IndianFormat.formatRupees(rupees))
        assertEquals("₹75.5 Lac", IndianFormat.formatCompactRupees(rupees))
        val rate = IndianFormat.calculateRatePerSqFt(rupees, 1000.0)
        assertEquals("₹7,550 / sq.ft", IndianFormat.formatRate(rate!!))
    }

    @Test
    fun zeroOrInvalidAreaReturnsNullRate() {
        assertNull(IndianFormat.calculateRatePerSqFt(10_000_000.0, 0.0))
        assertNull(IndianFormat.calculateRatePerSqFt(null, 500.0))
        assertNull(IndianFormat.parseNumericInput("abc"))
    }
}
