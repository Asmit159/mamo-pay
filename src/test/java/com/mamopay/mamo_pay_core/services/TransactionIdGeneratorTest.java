package com.mamopay.mamo_pay_core.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionIdGeneratorTest {
    private static final int SAMPLE_SIZE = 10000;
    private static final Pattern NPCI_TXN_ID_PATTERN = Pattern.compile("^MMP[0-9]{14}[a-zA-Z0-9]{18}$");
    private TransactionIdGenerator generator;

    @BeforeEach
    void setUp(){
        generator = new TransactionIdGenerator();
    }

    @Test
    void matchesNpciFormatLength(){
        String txn = generator.generateTransactionId();

        assertAll("Verify NPCI TXNID constraints",
                () -> assertNotNull(txn),
                () -> assertEquals(35, txn.length(), "TNXID must be of 35 characters"),
                () -> assertTrue(txn.startsWith("MMP"), "TNXID must start with MMP"),
                () -> assertTrue(NPCI_TXN_ID_PATTERN.matcher(txn).matches(), "TXNID must be strictly alphanumeric with UTC timestamp: " + txn)
        );
    }

    @Test
    void producesUniqueAndValidTnxId(){
        Set<String> uniqueIds = new HashSet<>(SAMPLE_SIZE);

        for(int i=0; i<SAMPLE_SIZE; i++){
            String txnId = generator.generateTransactionId();

            assertTrue(NPCI_TXN_ID_PATTERN.matcher(txnId).matches(),
                    "TXNID must be strictly alphanumeric with UTC timestamp: " + i + txnId);

            uniqueIds.add(txnId);
        }

        assertEquals(SAMPLE_SIZE, uniqueIds.size(),
                "All 10,000 generated IDs must be unique");
    }

    @Test
    void txnIdsNotSequential(){
        List<String> txnIds = new ArrayList<>(SAMPLE_SIZE);

        for (int i = 0; i < SAMPLE_SIZE; i++) {
            String txnId = generator.generateTransactionId();
            txnIds.add(txnId.substring(17)); // 18-char SecureRandom portion
        }

        List<String> sortedAscending = new ArrayList<>(txnIds);
        Collections.sort(sortedAscending);

        assertNotEquals(sortedAscending, txnIds,
                "Random suffix portion must not be generated in sequential order");
    }
}
