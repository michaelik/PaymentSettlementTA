package com.example.payment_settlement_service.repository

import com.example.payment_settlement_service.model.SettlementBatch
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class SettlementBatchRepository(private val jdbc: JdbcTemplate) {

    private val mapper = RowMapper { rs, _ ->
        SettlementBatch(
            id = rs.getObject("id", UUID::class.java),
            merchantId = rs.getObject("merchant_id", UUID::class.java),
            batchRef = rs.getString("batch_ref"),
            totalAmount = rs.getBigDecimal("total_amount"),
            totalFee = rs.getBigDecimal("total_fee"),
            grossAmount = rs.getBigDecimal("gross_amount"),
            transactionCount = rs.getInt("transaction_count"),
            status = rs.getString("status"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
        )
    }

    fun save(b: SettlementBatch): SettlementBatch {
        val sql = """
            INSERT INTO settlement_batches
                (id, merchant_id, batch_ref, total_amount, total_fee,
                 gross_amount, transaction_count, status)
            VALUES (?::uuid, ?::uuid, ?, ?, ?, ?, ?, ?)
            RETURNING *
        """.trimIndent()
        return jdbc.queryForObject(
            sql, mapper,
            b.id.toString(), b.merchantId.toString(), b.batchRef, b.totalAmount,
            b.totalFee, b.grossAmount, b.transactionCount, b.status,
        )!!
    }

    fun findById(id: UUID): SettlementBatch? =
        jdbc.query("SELECT * FROM settlement_batches WHERE id = ?::uuid", mapper, id.toString())
            .firstOrNull()

    fun findByMerchantId(merchantId: UUID): List<SettlementBatch> =
        jdbc.query(
            "SELECT * FROM settlement_batches WHERE merchant_id = ?::uuid ORDER BY created_at DESC",
            mapper, merchantId.toString(),
        )
}
