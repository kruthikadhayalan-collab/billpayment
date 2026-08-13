package com.rupaiya.backend.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CatalogDao {

    private final JdbcTemplate jdbcTemplate;

    public CatalogDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> getOperators() {
        return jdbcTemplate.queryForList("SELECT id, name FROM operators ORDER BY name");
    }

    public List<Map<String, Object>> getPlansForOperator(String operatorId) {
        return jdbcTemplate.queryForList(
                "SELECT id, operator_id, name, price, validity_days FROM plans WHERE operator_id = ? ORDER BY price",
                operatorId);
    }

    public List<Map<String, Object>> getBillersForCategory(String category) {
        return jdbcTemplate.queryForList(
                "SELECT id, name, category FROM billers WHERE category = ? ORDER BY name", category);
    }

    public Optional<Map<String, Object>> getPlanById(String planId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT id, operator_id, name, price, validity_days FROM plans WHERE id = ?", planId);
        return results.stream().findFirst();
    }

    public Optional<Map<String, Object>> getBillerById(String billerId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT id, name, category FROM billers WHERE id = ?", billerId);
        return results.stream().findFirst();
    }

    public Optional<String> getOperatorName(String operatorId) {
        List<String> results = jdbcTemplate.query(
                "SELECT name FROM operators WHERE id = ?", (rs, rowNum) -> rs.getString("name"), operatorId);
        return results.stream().findFirst();
    }

    /* Deterministic per consumer number, same idea as the earlier frontend
       simulation - stands in for actually calling out to a biller. */
    public BigDecimal simulateBillAmount(String consumerNumber) {
        int seed = 0;
        for (char c : consumerNumber.toCharArray()) seed += c;
        int amount = 150 + (seed * 37) % 1850;
        amount = (amount / 10) * 10;
        return BigDecimal.valueOf(amount);
    }
}
