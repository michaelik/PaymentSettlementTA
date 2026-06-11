package com.example.payment_settlement_service.dto.response

import com.example.payment_settlement_service.model.Transaction
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class TransactionResponse(
    val id: UUID,
    val merchantId: UUID,
    val internalRef: String,
    val merchantRef: String,
    val amount: BigDecimal,
    val fee: BigDecimal,
    val settlementAmount: BigDecimal,
    val currency: String,
    val status: String,
    val settlementBatchId: UUID?,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(t: Transaction) = TransactionResponse(
            id = t.id!!,
            merchantId = t.merchantId,
            internalRef = t.internalRef,
            merchantRef = t.merchantRef,
            amount = t.amount,
            fee = t.fee,
            settlementAmount = t.settlementAmount,
            currency = t.currency,
            status = t.status,
            settlementBatchId = t.settlementBatchId,
            createdAt = t.createdAt!!,
        )
    }
}
