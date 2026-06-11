package com.example.payment_settlement_service.dto.request

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class SettleTransactionRequest(
    @field:NotNull(message = "merchantId is required")
    val merchantId: UUID?,
)
