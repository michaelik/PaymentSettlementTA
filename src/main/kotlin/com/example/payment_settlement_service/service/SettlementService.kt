package com.example.payment_settlement_service.service

import com.example.payment_settlement_service.dto.response.SettlementBatchDetailResponse
import com.example.payment_settlement_service.dto.response.SettlementBatchResponse
import com.example.payment_settlement_service.dto.response.TransactionResponse
import com.example.payment_settlement_service.exception.ResourceNotFoundException
import com.example.payment_settlement_service.exception.UnprocessableEntityException
import com.example.payment_settlement_service.model.Merchant
import com.example.payment_settlement_service.model.SettlementBatch
import com.example.payment_settlement_service.repository.MerchantRepository
import com.example.payment_settlement_service.repository.SettlementBatchRepository
import com.example.payment_settlement_service.repository.TransactionRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class SettlementService(
    private val merchantRepository: MerchantRepository,
    private val transactionRepository: TransactionRepository,
    private val settlementBatchRepository: SettlementBatchRepository,
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun settle(merchantId: UUID): SettlementBatchResponse {
        val merchant = requireMerchant(merchantId)

        val unsettled = transactionRepository.findUnsettledSuccess(merchantId)
        if (unsettled.isEmpty()) {
            throw UnprocessableEntityException("No unsettled transactions found.")
        }

        var grossAmount = BigDecimal.ZERO
        var totalFee = BigDecimal.ZERO
        var totalAmount = BigDecimal.ZERO
        for (t in unsettled) {
            grossAmount = grossAmount.add(t.amount)
            totalFee = totalFee.add(t.fee)
            totalAmount = totalAmount.add(t.settlementAmount)
        }

        val batch = settlementBatchRepository.save(
            SettlementBatch(
                id = UUID.randomUUID(),
                merchantId = merchantId,
                batchRef = "BATCH-${UUID.randomUUID()}",
                grossAmount = grossAmount,
                totalFee = totalFee,
                totalAmount = totalAmount,
                transactionCount = unsettled.size,
                status = "PROCESSED",
            ),
        )

        val ids = unsettled.map { it.id!! }
        val updated = transactionRepository.attachToBatch(ids, batch.id!!)
        check(updated == ids.size) {
            "Settlement race detected: expected to settle ${ids.size} transactions but updated $updated"
        }

        log.info("Settled {} to account {}", totalAmount, merchant.settlementAccount)
        return SettlementBatchResponse.from(batch)
    }

    fun listBatches(merchantId: UUID): List<SettlementBatchResponse> {
        requireMerchant(merchantId)
        return settlementBatchRepository.findByMerchantId(merchantId)
            .map { SettlementBatchResponse.from(it) }
    }

    fun getBatch(batchId: UUID): SettlementBatchDetailResponse {
        val batch = settlementBatchRepository.findById(batchId)
            ?: throw ResourceNotFoundException("Settlement batch with ID $batchId not found")

        val transactions = transactionRepository.findByBatchId(batchId)
            .map { TransactionResponse.from(it) }

        return SettlementBatchDetailResponse(SettlementBatchResponse.from(batch), transactions)
    }

    private fun requireMerchant(merchantId: UUID): Merchant =
        merchantRepository.findById(merchantId)
            ?: throw ResourceNotFoundException("Merchant with ID $merchantId not found")

}
