package com.mamopay.mamo_pay_core.model;

public enum AccountStatus {
    ACTIVE("ACTIVE"),
    FROZEN("FROZEN"),
    CLOSED("CLOSED");

    private final String status;
    AccountStatus(String status){
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
