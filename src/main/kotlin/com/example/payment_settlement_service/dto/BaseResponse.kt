package com.example.payment_settlement_service.dto

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import java.time.LocalDateTime

/**
 * A [ResponseEntity] whose body is the standard [ResponseBody] envelope.
 * The HTTP status comes from the ResponseEntity; the JSON body is the envelope.
 */
class BaseResponse<T>(
    success: Boolean,
    status: HttpStatus,
    message: String,
    data: T?,
) : ResponseEntity<ResponseBody<T>>(ResponseBody(success, message, data, LocalDateTime.now()), status)
