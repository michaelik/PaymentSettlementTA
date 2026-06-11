package com.example.payment_settlement_service.model

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class Transaction(
    val id: UUID? = null,
    val merchantId: UUID,
    val merchantRef: String,
    val internalRef: String,
    val amount: BigDecimal,
    val fee: BigDecimal,
    val settlementAmount: BigDecimal,
    val currency: String,
    val status: String,                  // INITIATED | SUCCESS | FAILED
    val settlementBatchId: UUID? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)
