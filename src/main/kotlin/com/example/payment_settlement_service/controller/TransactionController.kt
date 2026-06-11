package com.example.payment_settlement_service.controller

import com.example.payment_settlement_service.dto.BaseResponse
import com.example.payment_settlement_service.dto.request.InitiateTransactionRequest
import com.example.payment_settlement_service.dto.response.TransactionListResponse
import com.example.payment_settlement_service.dto.response.TransactionResponse
import com.example.payment_settlement_service.service.TransactionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@Tag(name = "Transactions")
@RestController
@RequestMapping("/api/v1/transactions")
class TransactionController(private val transactionService: TransactionService) {

    @Operation(summary = "Initiate a transaction")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Transaction created"),
            ApiResponse(responseCode = "400", description = "Missing/invalid fields"),
            ApiResponse(responseCode = "404", description = "Merchant not found"),
            ApiResponse(responseCode = "409", description = "Duplicate merchantRef for this merchant"),
            ApiResponse(responseCode = "422", description = "Merchant is SUSPENDED"),
        ],
    )
    @PostMapping
    fun initiate(@Valid @RequestBody request: InitiateTransactionRequest): BaseResponse<TransactionResponse> {
        val txn = transactionService.initiate(request)
        return BaseResponse(true, HttpStatus.CREATED, "Transaction processed", txn)
    }

    @Operation(summary = "List transactions for a merchant (filterable, paginated)")
    @ApiResponse(responseCode = "200", description = "Transactions returned")
    @GetMapping
    fun list(
        @RequestParam merchantId: UUID,
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): BaseResponse<TransactionListResponse> {
        val result = transactionService.list(merchantId, status, from, to, page, size)
        return BaseResponse(true, HttpStatus.OK, "Transactions retrieved", result)
    }

    @Operation(summary = "Get a transaction by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Transaction found"),
            ApiResponse(responseCode = "404", description = "Transaction not found"),
        ],
    )
    @GetMapping("/{transactionId}")
    fun getById(@PathVariable transactionId: UUID): BaseResponse<TransactionResponse> {
        val txn = transactionService.getById(transactionId)
        return BaseResponse(true, HttpStatus.OK, "Transaction retrieved", txn)
    }
}
