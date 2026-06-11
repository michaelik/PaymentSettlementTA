package com.example.payment_settlement_service.repository

import com.example.payment_settlement_service.model.Merchant
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class MerchantRepository(private val jdbc: JdbcTemplate) {

    private val mapper = RowMapper { rs, _ ->
        Merchant(
            id = rs.getObject("id", UUID::class.java),
            businessName = rs.getString("business_name"),
            email = rs.getString("email"),
            settlementAccount = rs.getString("settlement_account"),
            status = rs.getString("status"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime(),
        )
    }

    fun save(m: Merchant): Merchant {
        val sql = """
            INSERT INTO merchants (id, business_name, email, settlement_account, status)
            VALUES (?::uuid, ?, ?, ?, ?)
            RETURNING *
        """.trimIndent()
        return jdbc.queryForObject(
            sql, mapper,
            m.id.toString(), m.businessName, m.email, m.settlementAccount, m.status,
        )!!
    }

    fun findById(id: UUID): Merchant? =
        jdbc.query("SELECT * FROM merchants WHERE id = ?::uuid", mapper, id.toString())
            .firstOrNull()

    fun existsByEmail(email: String): Boolean =
        jdbc.queryForObject(
            "SELECT EXISTS(SELECT 1 FROM merchants WHERE email = ?)", Boolean::class.java, email,
        ) == true
}
