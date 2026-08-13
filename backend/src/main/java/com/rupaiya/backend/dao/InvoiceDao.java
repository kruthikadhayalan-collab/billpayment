package com.rupaiya.backend.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InvoiceDao {

    private final JdbcTemplate jdbcTemplate;

    private static final String SELECT_BASE =
            "SELECT i.id AS id, i.invoice_number AS invoiceNumber, i.issued_at AS issuedAt, " +
            "       t.id AS transactionId, p.amount AS amount, p.method AS method, p.user_id AS userId, " +
            "       CASE WHEN p.type = 'RECHARGE' THEN o.name ELSE b.name END AS provider, " +
            "       CASE WHEN p.type = 'RECHARGE' THEN 'Recharge' ELSE b.category END AS category " +
            "FROM invoices i " +
            "JOIN transactions t ON i.transaction_id = t.id " +
            "JOIN payments p ON t.payment_id = p.id " +
            "LEFT JOIN recharges r ON r.payment_id = p.id " +
            "LEFT JOIN plans pl ON r.plan_id = pl.id " +
            "LEFT JOIN operators o ON pl.operator_id = o.id " +
            "LEFT JOIN bill_payments bp ON bp.payment_id = p.id " +
            "LEFT JOIN billers b ON bp.biller_id = b.id ";

    public InvoiceDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findForUser(String userId) {
        return jdbcTemplate.queryForList(
                SELECT_BASE + "WHERE p.user_id = ? ORDER BY i.issued_at DESC", userId);
    }

    public Optional<Map<String, Object>> findById(String invoiceId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                SELECT_BASE + "WHERE i.id = ?", invoiceId);
        return results.stream().findFirst();
    }

    public Optional<Map<String, Object>> findByTransactionId(String transactionId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                SELECT_BASE + "WHERE t.id = ?", transactionId);
        return results.stream().findFirst();
    }
}
