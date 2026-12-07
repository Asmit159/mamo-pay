package com.mamopay.mamo_pay_core.dto;

import com.mamopay.mamo_pay_core.model.AccountStatus;

public record VpaResolveResponse(
        String vpa,
        String holderName,
        boolean verified,
        AccountStatus accountStatus
) {
}
