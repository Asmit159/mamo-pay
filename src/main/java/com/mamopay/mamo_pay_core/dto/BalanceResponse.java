package com.mamopay.mamo_pay_core.dto;

import java.math.BigDecimal;

public record BalanceResponse(
        String accountId,
        String vpa,
        String holderName,
        BigDecimal balance,
        String currency
) {
}
