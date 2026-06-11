package com.example.payment_settlement_service.model

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class SettlementBatch(
    val id: UUID? = null,
    val merchantId: UUID,
    val batchRef: String,
    val totalAmount: BigDecimal,         // after fee
    val totalFee: BigDecimal,
    val grossAmount: BigDecimal,         // before fee
    val transactionCount: Int,
    val status: String,
    val createdAt: LocalDateTime? = null,
)
