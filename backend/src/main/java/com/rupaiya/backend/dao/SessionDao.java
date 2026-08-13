package com.rupaiya.backend.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SessionDao {

    private final JdbcTemplate jdbcTemplate;
    private static final int SESSION_HOURS = 24;

    public SessionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String createSession(String userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        Timestamp expiresAt = Timestamp.from(Instant.now().plus(SESSION_HOURS, ChronoUnit.HOURS));
        jdbcTemplate.update(
                "INSERT INTO sessions (token, user_id, expires_at) VALUES (?, ?, ?)",
                token, userId, expiresAt
        );
        return token;
    }

    public Optional<String> resolveUserId(String token) {
        List<String> results = jdbcTemplate.query(
                "SELECT user_id FROM sessions WHERE token = ? AND expires_at > NOW()",
                (rs, rowNum) -> rs.getString("user_id"), token
        );
        return results.stream().findFirst();
    }

    public void deleteSession(String token) {
        jdbcTemplate.update("DELETE FROM sessions WHERE token = ?", token);
    }
}
