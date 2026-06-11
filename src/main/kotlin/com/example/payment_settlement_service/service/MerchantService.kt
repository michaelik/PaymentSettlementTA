package com.example.payment_settlement_service.service

import com.example.payment_settlement_service.dto.request.CreateMerchantRequest
import com.example.payment_settlement_service.exception.DuplicateResourceException
import com.example.payment_settlement_service.exception.ResourceNotFoundException
import com.example.payment_settlement_service.model.Merchant
import com.example.payment_settlement_service.repository.MerchantRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class MerchantService(private val merchantRepository: MerchantRepository) {

    fun create(request: CreateMerchantRequest): Merchant {
        if (merchantRepository.existsByEmail(request.email!!)) {
            throw DuplicateResourceException("Email already registered: ${request.email}")
        }
        val merchant = Merchant(
            id = UUID.randomUUID(),
            businessName = request.businessName!!,
            email = request.email,
            settlementAccount = request.settlementAccount!!,
            status = "ACTIVE",
        )
        return merchantRepository.save(merchant)
    }

    fun getById(id: UUID): Merchant =
        merchantRepository.findById(id)
            ?: throw ResourceNotFoundException("Merchant with ID $id not found")
}
