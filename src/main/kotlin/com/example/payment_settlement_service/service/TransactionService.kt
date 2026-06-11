package com.example.payment_settlement_service.service

import com.example.payment_settlement_service.dto.request.InitiateTransactionRequest
import com.example.payment_settlement_service.dto.response.TransactionListResponse
import com.example.payment_settlement_service.dto.response.TransactionResponse
import com.example.payment_settlement_service.exception.DuplicateResourceException
import com.example.payment_settlement_service.exception.MerchantSuspendedException
import com.example.payment_settlement_service.exception.ResourceNotFoundException
import com.example.payment_settlement_service.model.Merchant
import com.example.payment_settlement_service.model.Transaction
import com.example.payment_settlement_service.repository.MerchantRepository
import com.example.payment_settlement_service.repository.TransactionRepository
import com.example.payment_settlement_service.util.FeeCalculator
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Service
class TransactionService(
    private val transactionRepository: TransactionRepository,
    private val merchantRepository: MerchantRepository,
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun initiate(request: InitiateTransactionRequest): TransactionResponse {
        val merchant = requireActiveMerchant(request.merchantId!!)

        if (transactionRepository.existsByMerchantIdAndMerchantRef(merchant.id!!, request.merchantRef!!)) {
            throw DuplicateResourceException("Duplicate merchantRef for this merchant: ${request.merchantRef}")
        }

        val amount = request.amount!!
        val currency = request.currency?.takeIf { it.isNotBlank() } ?: DEFAULT_CURRENCY

        // Simulate the customer debit
        log.info("Debited {} from customer for merchant {}", amount, merchant.businessName)
        val debitCustomer = simulateDebit(amount);

        val txn = Transaction(
            id = UUID.randomUUID(),
            merchantId = merchant.id,
            merchantRef = request.merchantRef,
            internalRef = "TXN-${UUID.randomUUID()}",
            amount = amount,
            fee = FeeCalculator.computeFee(amount),
            settlementAmount = FeeCalculator.computeSettlementAmount(amount),
            currency = currency,
            status = debitCustomer,
        )

        return TransactionResponse.from(transactionRepository.save(txn))
    }

    fun getById(id: UUID): TransactionResponse =
        transactionRepository.findById(id)?.let { TransactionResponse.from(it) }
            ?: throw ResourceNotFoundException("Transaction with ID $id not found")

    fun list(
        merchantId: UUID,
        status: String?,
        from: LocalDate?,
        to: LocalDate?,
        page: Int,
        size: Int,
    ): TransactionListResponse {
        requireMerchant(merchantId)

        val data = transactionRepository.findByFilters(merchantId, status, from, to, page, size)
            .map { TransactionResponse.from(it) }

        val total = transactionRepository.countByFilters(merchantId, status, from, to)

        return TransactionListResponse(data, total, page, size)
    }

    private fun requireMerchant(merchantId: UUID): Merchant =
        merchantRepository.findById(merchantId)
            ?: throw ResourceNotFoundException("Merchant with ID $merchantId not found")

    private fun requireActiveMerchant(merchantId: UUID): Merchant {
        val merchant = requireMerchant(merchantId)
        if (merchant.status != "ACTIVE") {
            throw MerchantSuspendedException("Merchant $merchantId is ${merchant.status}")
        }
        return merchant
    }

    private fun simulateDebit(amount: BigDecimal): String =  "SUCCESS";

    companion object {
        private const val DEFAULT_CURRENCY = "NGN"
    }
}
