package com.example.payment_settlement_service.dto.response

data class TransactionListResponse(
    val data: List<TransactionResponse>,
    val total: Long,
    val page: Int,
    val size: Int,
)
