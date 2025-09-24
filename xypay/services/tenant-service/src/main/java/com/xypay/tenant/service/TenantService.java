package com.xypay.tenant.service;

import com.xypay.tenant.dto.TenantCreateRequest;
import com.xypay.tenant.dto.TenantUpdateRequest;
import com.xypay.tenant.domain.Tenant;
import com.xypay.tenant.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class TenantService {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createTenant(TenantCreateRequest request) {
        // Check if tenant with same code already exists
        if (tenantRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Tenant with code " + request.getCode() + " already exists");
        }

        Tenant tenant = new Tenant();
        tenant.setName(request.getName());
        tenant.setCode(request.getCode());
        tenant.setDescription(request.getDescription());
        tenant.setContactEmail(request.getContactEmail());
        tenant.setContactPhone(request.getContactPhone());
        tenant.setAddress(request.getAddress());
        tenant.setCountry(request.getCountry());
        tenant.setTimezone(request.getTimezone());
        tenant.setCurrency(request.getCurrency());
        tenant.setConfiguration(request.getConfiguration());
        tenant.setStatus("ACTIVE");
        tenant.setCreatedAt(LocalDateTime.now());

        tenant = tenantRepository.save(tenant);

        // Publish tenant created event
        publishTenantEvent("TENANT_CREATED", tenant);

        Map<String, Object> result = new HashMap<>();
        result.put("tenantId", tenant.getId());
        return result;
    }

    public Tenant getTenant(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
    }

    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }

    public Tenant updateTenant(UUID tenantId, TenantUpdateRequest request) {
        Tenant tenant = getTenant(tenantId);

        if (request.getName() != null) tenant.setName(request.getName());
        if (request.getDescription() != null) tenant.setDescription(request.getDescription());
        if (request.getContactEmail() != null) tenant.setContactEmail(request.getContactEmail());
        if (request.getContactPhone() != null) tenant.setContactPhone(request.getContactPhone());
        if (request.getAddress() != null) tenant.setAddress(request.getAddress());
        if (request.getCountry() != null) tenant.setCountry(request.getCountry());
        if (request.getTimezone() != null) tenant.setTimezone(request.getTimezone());
        if (request.getCurrency() != null) tenant.setCurrency(request.getCurrency());
        if (request.getConfiguration() != null) tenant.setConfiguration(request.getConfiguration());

        tenant.setUpdatedAt(LocalDateTime.now());
        tenant = tenantRepository.save(tenant);

        // Publish tenant updated event
        publishTenantEvent("TENANT_UPDATED", tenant);

        return tenant;
    }

    public Tenant updateTenantStatus(UUID tenantId, String status) {
        Tenant tenant = getTenant(tenantId);
        tenant.setStatus(status);
        tenant.setUpdatedAt(LocalDateTime.now());
        tenant = tenantRepository.save(tenant);

        // Publish tenant status updated event
        publishTenantEvent("TENANT_STATUS_UPDATED", tenant);

        return tenant;
    }

    public Map<String, Object> getTenantConfig(UUID tenantId) {
        Tenant tenant = getTenant(tenantId);
        return tenant.getConfiguration() != null ? tenant.getConfiguration() : new HashMap<>();
    }

    public Map<String, Object> updateTenantConfig(UUID tenantId, Map<String, Object> config) {
        Tenant tenant = getTenant(tenantId);
        tenant.setConfiguration(config);
        tenant.setUpdatedAt(LocalDateTime.now());
        tenantRepository.save(tenant);

        // Publish tenant config updated event
        publishTenantEvent("TENANT_CONFIG_UPDATED", tenant);

        return config;
    }

    private void publishTenantEvent(String eventType, Tenant tenant) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("tenant", tenant);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "tenant-service");

            kafkaTemplate.send("tenant-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish tenant event: " + e.getMessage());
        }
    }
}
