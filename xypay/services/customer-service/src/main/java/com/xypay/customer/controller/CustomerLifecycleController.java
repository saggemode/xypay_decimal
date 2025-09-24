package com.xypay.customer.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.CustomerLifecycleEventDTO;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.customer.service.CustomerLifecycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lifecycle")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CustomerLifecycleController {

    private final CustomerLifecycleService lifecycleService;

    @GetMapping("/customers/{customerId}/events")
    public ResponseEntity<List<CustomerLifecycleEvent>> getCustomerLifecycleEvents(@PathVariable UUID customerId) {
        log.info("Retrieving lifecycle events for customer: {}", customerId);
        List<CustomerLifecycleEvent> events = lifecycleService.getCustomerLifecycleEvents(customerId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/corporate-customers/{corporateCustomerId}/events")
    public ResponseEntity<List<CustomerLifecycleEvent>> getCorporateCustomerLifecycleEvents(@PathVariable UUID corporateCustomerId) {
        log.info("Retrieving lifecycle events for corporate customer: {}", corporateCustomerId);
        List<CustomerLifecycleEvent> events = lifecycleService.getCorporateCustomerLifecycleEvents(corporateCustomerId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Customer Lifecycle Service is healthy");
    }
}
