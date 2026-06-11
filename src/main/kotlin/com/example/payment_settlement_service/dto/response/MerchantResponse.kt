package com.example.payment_settlement_service.dto.response

import com.example.payment_settlement_service.model.Merchant
import java.time.LocalDateTime
import java.util.UUID

data class MerchantResponse(
    val id: UUID,
    val businessName: String,
    val email: String,
    val settlementAccount: String,
    val status: String,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(m: Merchant) = MerchantResponse(
            id = m.id!!,
            businessName = m.businessName,
            email = m.email,
            settlementAccount = m.settlementAccount,
            status = m.status,
            createdAt = m.createdAt!!,
        )
    }
}
