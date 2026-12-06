package com.mamopay.mamo_pay_core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class HealthController {
    @GetMapping("/v1/health")
    public ResponseEntity<HealthResponse> healthCheck(){
        return ResponseEntity.ok(new HealthResponse("UP", Instant.now()));
    }
}
