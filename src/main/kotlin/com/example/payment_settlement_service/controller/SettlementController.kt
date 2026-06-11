package com.example.payment_settlement_service.controller

import com.example.payment_settlement_service.dto.BaseResponse
import com.example.payment_settlement_service.dto.request.SettleTransactionRequest
import com.example.payment_settlement_service.dto.response.SettlementBatchDetailResponse
import com.example.payment_settlement_service.dto.response.SettlementBatchResponse
import com.example.payment_settlement_service.service.SettlementService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Settlements")
@RestController
@RequestMapping("/api/v1/settlements")
class SettlementController(private val settlementService: SettlementService) {

    @Operation(summary = "Settle all unsettled SUCCESS transactions for a merchant")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Settlement batch created"),
            ApiResponse(responseCode = "404", description = "Merchant not found"),
            ApiResponse(responseCode = "422", description = "No unsettled transactions available"),
        ],
    )
    @PostMapping
    fun settle(@Valid @RequestBody request: SettleTransactionRequest): BaseResponse<SettlementBatchResponse> {
        val batch = settlementService.settle(request.merchantId!!)
        return BaseResponse(true, HttpStatus.CREATED, "Settlement processed", batch)
    }

    @Operation(summary = "List settlement batches for a merchant")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Batches returned"),
            ApiResponse(responseCode = "404", description = "Merchant not found"),
        ],
    )
    @GetMapping
    fun list(@RequestParam merchantId: UUID): BaseResponse<List<SettlementBatchResponse>> {
        val batches = settlementService.listBatches(merchantId)
        return BaseResponse(true, HttpStatus.OK, "Settlement batches retrieved", batches)
    }

    @Operation(summary = "Get a settlement batch with its transactions")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Batch found"),
            ApiResponse(responseCode = "404", description = "Batch not found"),
        ],
    )
    @GetMapping("/{batchId}")
    fun getById(@PathVariable batchId: UUID): BaseResponse<SettlementBatchDetailResponse> {
        val detail = settlementService.getBatch(batchId)
        return BaseResponse(true, HttpStatus.OK, "Settlement batch retrieved", detail)
    }
}
