package com.rupaiya.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class PaymentDtos {

    public static class RechargeRequest {
        @NotBlank(message = "Please select a plan")
        public String planId;

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "\\d{10}", message = "Enter a valid 10-digit mobile number")
        public String mobileNumber;

        @NotBlank(message = "Please select a payment method")
        public String method;
    }

    public static class FetchBillRequest {
        @NotBlank(message = "Please select a biller")
        public String billerId;

        @NotBlank(message = "Consumer number is required")
        public String consumerNumber;
    }

    public static class BillAmountResponse {
        public String billerId;
        public String consumerNumber;
        public java.math.BigDecimal amount;

        public BillAmountResponse(String billerId, String consumerNumber, java.math.BigDecimal amount) {
            this.billerId = billerId;
            this.consumerNumber = consumerNumber;
            this.amount = amount;
        }
    }

    public static class PayBillRequest {
        @NotBlank(message = "Please select a biller")
        public String billerId;

        @NotBlank(message = "Consumer number is required")
        public String consumerNumber;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        public java.math.BigDecimal amount;

        @NotBlank(message = "Please select a payment method")
        public String method;
    }
}
