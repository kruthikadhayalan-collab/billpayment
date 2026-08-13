package com.rupaiya.backend.dao;

import com.rupaiya.backend.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> new User(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("password_hash"),
            rs.getString("role"),
            rs.getString("city"),
            rs.getString("state"),
            rs.getString("pin_code")
    );

    public Optional<User> findByEmail(String email) {
        List<User> results = jdbcTemplate.query(
                "SELECT * FROM users WHERE email = ?", USER_MAPPER, email);
        return results.stream().findFirst();
    }

    public Optional<User> findById(String id) {
        List<User> results = jdbcTemplate.query(
                "SELECT * FROM users WHERE id = ?", USER_MAPPER, id);
        return results.stream().findFirst();
    }

    public boolean emailExists(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    public void insert(User user) {
        jdbcTemplate.update(
                "INSERT INTO users (id, name, email, phone, password_hash, role, city, state, pin_code) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getPasswordHash(), user.getRole(), user.getCity(), user.getState(), user.getPinCode()
        );
    }
}
