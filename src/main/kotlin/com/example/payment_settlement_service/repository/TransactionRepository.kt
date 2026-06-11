package com.example.payment_settlement_service.repository

import com.example.payment_settlement_service.model.Transaction
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.LocalDate
import java.util.UUID

@Repository
class TransactionRepository(private val jdbc: JdbcTemplate) {

    private val mapper = RowMapper { rs, _ ->
        Transaction(
            id = rs.getObject("id", UUID::class.java),
            merchantId = rs.getObject("merchant_id", UUID::class.java),
            merchantRef = rs.getString("merchant_ref"),
            internalRef = rs.getString("internal_ref"),
            amount = rs.getBigDecimal("amount"),
            fee = rs.getBigDecimal("fee"),
            settlementAmount = rs.getBigDecimal("settlement_amount"),
            currency = rs.getString("currency"),
            status = rs.getString("status"),
            settlementBatchId = rs.getObject("settlement_batch_id", UUID::class.java),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime(),
        )
    }

    fun save(t: Transaction): Transaction {
        val sql = """
            INSERT INTO transactions
                (id, merchant_id, merchant_ref, internal_ref, amount, fee,
                 settlement_amount, currency, status)
            VALUES (?::uuid, ?::uuid, ?, ?, ?, ?, ?, ?, ?)
            RETURNING *
        """.trimIndent()
        return jdbc.queryForObject(
            sql, mapper,
            t.id.toString(), t.merchantId.toString(), t.merchantRef, t.internalRef,
            t.amount, t.fee, t.settlementAmount, t.currency, t.status,
        )!!
    }

    fun findById(id: UUID): Transaction? =
        jdbc.query("SELECT * FROM transactions WHERE id = ?::uuid", mapper, id.toString())
            .firstOrNull()

    fun existsByMerchantIdAndMerchantRef(merchantId: UUID, merchantRef: String): Boolean =
        jdbc.queryForObject(
            "SELECT EXISTS(SELECT 1 FROM transactions WHERE merchant_id = ?::uuid AND merchant_ref = ?)",
            Boolean::class.java, merchantId.toString(), merchantRef,
        ) == true

    fun findByFilters(
        merchantId: UUID,
        status: String?,
        from: LocalDate?,
        to: LocalDate?,
        page: Int,
        size: Int,
    ): List<Transaction> {
        val params = mutableListOf<Any>()
        val sql = StringBuilder("SELECT * FROM transactions ")
        appendFilters(sql, params, merchantId, status, from, to)
        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?")
        params.add(size)
        params.add(page * size)
        return jdbc.query(sql.toString(), mapper, *params.toTypedArray())
    }

    fun countByFilters(merchantId: UUID, status: String?, from: LocalDate?, to: LocalDate?): Long {
        val params = mutableListOf<Any>()
        val sql = StringBuilder("SELECT COUNT(*) FROM transactions ")
        appendFilters(sql, params, merchantId, status, from, to)
        return jdbc.queryForObject(sql.toString(), Long::class.java, *params.toTypedArray()) ?: 0L
    }

    private fun appendFilters(
        sql: StringBuilder,
        params: MutableList<Any>,
        merchantId: UUID,
        status: String?,
        from: LocalDate?,
        to: LocalDate?,
    ) {
        sql.append("WHERE merchant_id = ?::uuid")
        params.add(merchantId.toString())
        if (status != null) {
            sql.append(" AND status = ?")
            params.add(status)
        }
        if (from != null) {
            sql.append(" AND created_at >= ?")
            params.add(Timestamp.valueOf(from.atStartOfDay()))
        }
        if (to != null) {
            sql.append(" AND created_at <= ?")
            params.add(Timestamp.valueOf(to.atTime(23, 59, 59)))
        }
    }

    fun findUnsettledSuccess(merchantId: UUID): List<Transaction> {
        val sql = """
            SELECT * FROM transactions
            WHERE merchant_id = ?::uuid
              AND status = 'SUCCESS'
              AND settlement_batch_id IS NULL
            ORDER BY created_at ASC
        """.trimIndent()
        return jdbc.query(sql, mapper, merchantId.toString())
    }

    fun findByBatchId(batchId: UUID): List<Transaction> =
        jdbc.query(
            "SELECT * FROM transactions WHERE settlement_batch_id = ?::uuid ORDER BY created_at ASC",
            mapper, batchId.toString(),
        )

    /**
     * Links the specified transactions to a settlement batch.
     * Returns the number of transactions updated so the caller can verify
     * that all transactions were successfully included in the batch.
     */
    fun attachToBatch(transactionIds: List<UUID>, batchId: UUID): Int {
        if (transactionIds.isEmpty()) return 0
        val array = transactionIds.joinToString(separator = ",", prefix = "{", postfix = "}")
        val sql = """
            UPDATE transactions
            SET settlement_batch_id = ?::uuid, updated_at = NOW()
            WHERE id = ANY(?::uuid[])
        """.trimIndent()
        return jdbc.update(sql, batchId.toString(), array)
    }
}
