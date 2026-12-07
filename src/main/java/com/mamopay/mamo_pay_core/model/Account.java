package com.mamopay.mamo_pay_core.model;

import java.math.BigDecimal;

public class Account {
    private String accountId;
    private String vpa;
    private String holderName;
    private BigDecimal balance;
    private final String currency;
    private AccountStatus status;

    public Account(String accountId, String vpa, String holderName, BigDecimal balance, AccountStatus status) {
        this.accountId = accountId;
        this.vpa = vpa;
        this.holderName = holderName;
        this.balance = balance;
        this.currency = "INR";
        this.status = status;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getVpa() {
        return vpa;
    }

    public String getHolderName() {
        return holderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public String getCurrency() {
        return currency;
    }
}
