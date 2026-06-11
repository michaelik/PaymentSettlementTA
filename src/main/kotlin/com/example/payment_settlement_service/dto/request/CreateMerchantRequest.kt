package com.example.payment_settlement_service.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateMerchantRequest(
    @field:NotBlank(message = "businessName is required")
    @field:Size(max = 255, message = "businessName must be at most 255 characters")
    val businessName: String?,

    @field:NotBlank(message = "email is required")
    @field:Email(message = "email must be a valid email address")
    @field:Size(max = 255, message = "email must be at most 255 characters")
    val email: String?,

    @field:NotBlank(message = "settlementAccount is required")
    @field:Size(max = 50, message = "settlementAccount must be at most 50 characters")
    val settlementAccount: String?,
)
