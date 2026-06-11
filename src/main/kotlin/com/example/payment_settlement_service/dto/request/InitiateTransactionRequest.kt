package com.example.payment_settlement_service.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.util.UUID

data class InitiateTransactionRequest(
    @field:NotNull(message = "merchantId is required")
    val merchantId: UUID?,

    @field:NotBlank(message = "merchantRef is required")
    @field:Size(max = 100, message = "merchantRef must be at most 100 characters")
    val merchantRef: String?,

    @field:NotNull(message = "amount is required")
    @field:DecimalMin(value = "0.01", message = "amount must be greater than 0")
    @field:Digits(integer = 13, fraction = 2, message = "amount must have at most 13 integer and 2 fraction digits")
    val amount: BigDecimal?,

    @field:Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a 3-letter ISO 4217 code")
    val currency: String?,
)
