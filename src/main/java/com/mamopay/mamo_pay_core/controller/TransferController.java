package com.mamopay.mamo_pay_core.controller;

import com.mamopay.mamo_pay_core.dto.TransferRequest;
import com.mamopay.mamo_pay_core.dto.TransferResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/v1/transfers")
public class TransferController {
    private static final Logger log = LoggerFactory.getLogger(TransferController.class);

    @PostMapping
    public ResponseEntity<TransferResponse> initiateTransfer(@Valid @RequestBody TransferRequest request){
        String transactionId = "upi_temp_001";  // temporary
        String status = "INITIATED";          // temporary
        String currency = "INR";

        TransferResponse response = new TransferResponse(
                transactionId,
                request.amount(),
                currency,
                request.payerVpa(),
                request.payeeVpa(),
                request.note(),
                status,
                Instant.now()
        );

        log.info("Initiated UPI transfer {} from {} to {} for INR {}",
                transactionId, request.payerVpa(), request.payeeVpa(), request.amount());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

// OrderController.java