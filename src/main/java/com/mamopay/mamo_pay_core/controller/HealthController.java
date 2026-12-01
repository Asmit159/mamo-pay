package com.mamopay.mamo_pay_core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.time.Instant;

@RestController
public class HealthController {

    @GetMapping("/v1/health")
    public ResponseEntity<Map<String, Object>> healthCheck(){
        Map<String, Object> res = Map.of(
                "status" , "UP",
                "timestamp" , Instant.now()
        );

        return ResponseEntity.ok(res);
    }
}
