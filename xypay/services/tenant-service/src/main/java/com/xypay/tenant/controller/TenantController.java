package com.xypay.tenant.controller;

import com.xypay.tenant.dto.TenantCreateRequest;
import com.xypay.tenant.dto.TenantUpdateRequest;
import com.xypay.tenant.service.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@CrossOrigin(origins = "*")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @PostMapping
    public ResponseEntity<?> createTenant(@RequestBody TenantCreateRequest request) {
        try {
            var result = tenantService.createTenant(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "tenantId", result.get("tenantId"),
                "message", "Tenant created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<?> getTenant(@PathVariable UUID tenantId) {
        try {
            var tenant = tenantService.getTenant(tenantId);
            return ResponseEntity.ok(tenant);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllTenants() {
        try {
            var tenants = tenantService.getAllTenants();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "tenants", tenants
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PutMapping("/{tenantId}")
    public ResponseEntity<?> updateTenant(@PathVariable UUID tenantId, @RequestBody TenantUpdateRequest request) {
        try {
            var tenant = tenantService.updateTenant(tenantId, request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "tenant", tenant,
                "message", "Tenant updated successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PutMapping("/{tenantId}/status")
    public ResponseEntity<?> updateTenantStatus(@PathVariable UUID tenantId, @RequestParam String status) {
        try {
            var tenant = tenantService.updateTenantStatus(tenantId, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "tenant", tenant,
                "message", "Tenant status updated successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{tenantId}/config")
    public ResponseEntity<?> getTenantConfig(@PathVariable UUID tenantId) {
        try {
            var config = tenantService.getTenantConfig(tenantId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "config", config
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{tenantId}/config")
    public ResponseEntity<?> updateTenantConfig(@PathVariable UUID tenantId, @RequestBody Map<String, Object> config) {
        try {
            var updatedConfig = tenantService.updateTenantConfig(tenantId, config);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "config", updatedConfig,
                "message", "Tenant configuration updated successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "Tenant Service is healthy"));
    }
}
