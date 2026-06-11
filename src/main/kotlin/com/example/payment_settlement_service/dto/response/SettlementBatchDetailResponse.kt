package com.example.payment_settlement_service.dto.response

/**
 * GET /settlements/{batchId} — the batch summary plus the transactions it settled.
 */
data class SettlementBatchDetailResponse(
    val batch: SettlementBatchResponse,
    val transactions: List<TransactionResponse>,
)
