package com.mamopay.mamo_pay_core.services;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class TransactionIdGenerator {
    private static final String BANK_PREFIX = "MMP";
    private static final String CHOICES = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom GENERATOR = new SecureRandom();
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    public String generateTransactionId(){
        StringBuilder sb = new StringBuilder(35);
        sb.append(BANK_PREFIX);
        sb.append(TS_FORMAT.format(Instant.now()));

        while(sb.length() < 35){
            sb.append(CHOICES.charAt(GENERATOR.nextInt(CHOICES.length())));
        }

        return sb.toString();
    }
}
