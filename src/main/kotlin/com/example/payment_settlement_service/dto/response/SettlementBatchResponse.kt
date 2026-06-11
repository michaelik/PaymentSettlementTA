package com.example.payment_settlement_service.dto.response

import com.example.payment_settlement_service.model.SettlementBatch
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class SettlementBatchResponse(
    val batchId: UUID,
    val batchRef: String,
    val merchantId: UUID,
    val grossAmount: BigDecimal,
    val totalFee: BigDecimal,
    val totalAmount: BigDecimal,
    val transactionCount: Int,
    val status: String,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(b: SettlementBatch) = SettlementBatchResponse(
            batchId = b.id!!,
            batchRef = b.batchRef,
            merchantId = b.merchantId,
            grossAmount = b.grossAmount,
            totalFee = b.totalFee,
            totalAmount = b.totalAmount,
            transactionCount = b.transactionCount,
            status = b.status,
            createdAt = b.createdAt!!,
        )
    }
}
