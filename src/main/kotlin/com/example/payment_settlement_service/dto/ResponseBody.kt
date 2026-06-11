package com.example.payment_settlement_service.dto

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ResponseBody<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val time: LocalDateTime,
)
