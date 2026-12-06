package com.mamopay.mamo_pay_core.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String transactionId,
        BigDecimal amount,
        String currency,
        String payerVpa,
        String payeeVpa,
        String note,
        String status,
        Instant timestamp
) {
}

// OrderResponse.java