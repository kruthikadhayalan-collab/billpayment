package com.rupaiya.backend.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class TransactionDao {

    private final JdbcTemplate jdbcTemplate;

    private static final String SELECT_BASE =
            "SELECT t.id AS id, p.type AS type, p.amount AS amount, p.method AS method, " +
            "       t.status AS status, t.completed_at AS date, " +
            "       CASE WHEN p.type = 'RECHARGE' THEN o.name ELSE b.name END AS provider, " +
            "       CASE WHEN p.type = 'RECHARGE' THEN 'Recharge' ELSE b.category END AS category " +
            "FROM transactions t " +
            "JOIN payments p ON t.payment_id = p.id " +
            "LEFT JOIN recharges r ON r.payment_id = p.id " +
            "LEFT JOIN plans pl ON r.plan_id = pl.id " +
            "LEFT JOIN operators o ON pl.operator_id = o.id " +
            "LEFT JOIN bill_payments bp ON bp.payment_id = p.id " +
            "LEFT JOIN billers b ON bp.biller_id = b.id ";

    public TransactionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findForUser(String userId) {
        return jdbcTemplate.queryForList(
                SELECT_BASE + "WHERE p.user_id = ? ORDER BY t.completed_at DESC",
                userId);
    }
}
