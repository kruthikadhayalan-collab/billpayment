package com.rupaiya.backend.service;

import com.rupaiya.backend.dto.PaymentResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.UUID;

/*
 * Mirrors the recordPayment() function that used to live in the frontend's
 * data.js - except this is the real version, writing to MySQL, and it's
 * the ONE place a payment gets recorded, whether it came from Recharge or
 * Bill Payment. Neither controller duplicates this logic.
 */
@Service
public class PaymentService {

    private final JdbcTemplate jdbcTemplate;
    private final SecureRandom random = new SecureRandom();

    public PaymentService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public PaymentResult recordRecharge(String userId, String planId, BigDecimal amount,
                                         String method, String mobileNumber) {
        String paymentId = insertPayment(userId, "RECHARGE", amount, method);

        jdbcTemplate.update(
                "INSERT INTO recharges (id, payment_id, plan_id, mobile_number) VALUES (?, ?, ?, ?)",
                UUID.randomUUID().toString(), paymentId, planId, mobileNumber);

        return finishPayment(paymentId, amount);
    }

    @Transactional
    public PaymentResult recordBillPayment(String userId, String billerId, BigDecimal amount,
                                            String method, String consumerNumber) {
        String paymentId = insertPayment(userId, "BILL", amount, method);

        jdbcTemplate.update(
                "INSERT INTO bill_payments (id, payment_id, biller_id, consumer_number) VALUES (?, ?, ?, ?)",
                UUID.randomUUID().toString(), paymentId, billerId, consumerNumber);

        return finishPayment(paymentId, amount);
    }

    private String insertPayment(String userId, String type, BigDecimal amount, String method) {
        String paymentId = UUID.randomUUID().toString();
        String gatewayRef = "GW" + (100000 + random.nextInt(899999));

        // ~92% success rate, same simulated gateway behaviour as before
        String status = random.nextInt(100) < 92 ? "SUCCESS" : "FAILED";

        jdbcTemplate.update(
                "INSERT INTO payments (id, user_id, type, amount, method, status, gateway_ref) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                paymentId, userId, type, amount, method, status, gatewayRef);

        return paymentId;
    }

    private PaymentResult finishPayment(String paymentId, BigDecimal amount) {
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM payments WHERE id = ?", String.class, paymentId);

        String transactionId = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "INSERT INTO transactions (id, payment_id, status) VALUES (?, ?, ?)",
                transactionId, paymentId, status);

        if (!"SUCCESS".equals(status)) {
            return new PaymentResult(paymentId, transactionId, status, null, null, amount);
        }

        String invoiceId = UUID.randomUUID().toString();
        String invoiceNumber = "INV" + (10000 + random.nextInt(89999));
        jdbcTemplate.update(
                "INSERT INTO invoices (id, transaction_id, invoice_number) VALUES (?, ?, ?)",
                invoiceId, transactionId, invoiceNumber);

        return new PaymentResult(paymentId, transactionId, status, invoiceId, invoiceNumber, amount);
    }
}
