package com.rupaiya.backend.dto;

import java.math.BigDecimal;

public class PaymentResult {
    public String paymentId;
    public String transactionId;
    public String status;          // SUCCESS or FAILED
    public String invoiceId;       // null if the payment failed
    public String invoiceNumber;   // null if the payment failed
    public BigDecimal amount;

    public PaymentResult(String paymentId, String transactionId, String status,
                          String invoiceId, String invoiceNumber, BigDecimal amount) {
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.status = status;
        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.amount = amount;
    }
}
