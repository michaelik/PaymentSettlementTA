package com.example.payment_settlement_service.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class FeeCalculatorTest {

    @Test
    fun `charges one point five percent below the cap`() {
        // 5000 * 1.5% = 75.00
        assertEquals(BigDecimal("75.00"), FeeCalculator.computeFee(BigDecimal("5000.00")))
        assertEquals(BigDecimal("4925.00"), FeeCalculator.computeSettlementAmount(BigDecimal("5000.00")))
    }

    @Test
    fun `caps the fee at two hundred`() {
        // 20000 * 1.5% = 300 -> capped at 200.00
        assertEquals(BigDecimal("200.00"), FeeCalculator.computeFee(BigDecimal("20000.00")))
        assertEquals(BigDecimal("19800.00"), FeeCalculator.computeSettlementAmount(BigDecimal("20000.00")))
    }
}
