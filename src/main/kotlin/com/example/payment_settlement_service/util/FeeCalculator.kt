package com.example.payment_settlement_service.util

import java.math.BigDecimal
import java.math.RoundingMode

object FeeCalculator {

    private val FEE_RATE = BigDecimal("0.015")
    private val FEE_CAP = BigDecimal("200.00")

    fun computeFee(amount: BigDecimal): BigDecimal {
        val fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP)
        return fee.min(FEE_CAP)
    }

    fun computeSettlementAmount(amount: BigDecimal): BigDecimal =
        amount.subtract(computeFee(amount)).setScale(2, RoundingMode.HALF_UP)
}
