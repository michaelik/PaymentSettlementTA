package com.example.payment_settlement_service.controller

import com.example.payment_settlement_service.dto.BaseResponse
import com.example.payment_settlement_service.dto.request.CreateMerchantRequest
import com.example.payment_settlement_service.dto.response.MerchantResponse
import com.example.payment_settlement_service.service.MerchantService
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
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Merchants")
@RestController
@RequestMapping("/api/v1/merchants")
class MerchantController(private val merchantService: MerchantService) {

    @Operation(summary = "Create a merchant")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Merchant created"),
            ApiResponse(responseCode = "400", description = "Missing/invalid fields"),
            ApiResponse(responseCode = "409", description = "Email already registered"),
        ],
    )
    @PostMapping
    fun create(@Valid @RequestBody request: CreateMerchantRequest): BaseResponse<MerchantResponse> {
        val merchant = MerchantResponse.from(merchantService.create(request))
        return BaseResponse(true, HttpStatus.CREATED, "Merchant created", merchant)
    }

    @Operation(summary = "Get a merchant by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Merchant found"),
            ApiResponse(responseCode = "404", description = "Merchant not found"),
        ],
    )
    @GetMapping("/{merchantId}")
    fun getById(@PathVariable merchantId: UUID): BaseResponse<MerchantResponse> {
        val merchant = MerchantResponse.from(merchantService.getById(merchantId))
        return BaseResponse(true, HttpStatus.OK, "Merchant retrieved", merchant)
    }
}
