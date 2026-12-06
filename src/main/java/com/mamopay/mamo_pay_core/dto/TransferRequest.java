package com.mamopay.mamo_pay_core.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Amount cannot be empty")
        @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01")
        @DecimalMax(value = "50000", inclusive = true, message = "Amount must be under 50000 INR")
        @Digits(integer = 5, fraction = 2, message = "Amount must have upto 5 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotBlank(message = "Payer VPA can not be empty")
        @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]{1,48}[a-zA-Z0-9]@[a-z]{2,15}$", message = "Payer VPA must be a valid UPI ID (e.g., jeet@mamopay)")
        String payerVpa,

        @NotBlank(message = "Payee VPA can not be empty")
        @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]{1,48}[a-zA-Z0-9]@[a-z]{2,15}$", message = "Payee VPA must be a valid UPI ID (e.g., rahul@mamopay)")
        String payeeVpa,

        @Size(max = 100, message = "Note cannot exceed 100 characters")
        String note
) {
        @AssertTrue(message = "Payer VPA and Payee VPA must be different")
        public boolean isDifferentVpa(){
                if(payerVpa==null || payeeVpa==null){
                        return true;
                }

                return !payerVpa.equalsIgnoreCase(payeeVpa);
        }
}

// CreateOrderRequest.java