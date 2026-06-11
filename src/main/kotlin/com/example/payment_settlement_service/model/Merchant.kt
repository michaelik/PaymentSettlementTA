package com.example.payment_settlement_service.model

import java.time.LocalDateTime
import java.util.UUID

data class Merchant(
    val id: UUID? = null,
    val businessName: String,
    val email: String,
    val settlementAccount: String,
    val status: String,                  // ACTIVE | SUSPENDED
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
)
