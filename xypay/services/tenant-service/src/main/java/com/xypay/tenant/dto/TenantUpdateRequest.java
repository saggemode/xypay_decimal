package com.xypay.tenant.dto;

import lombok.Data;

import java.util.Map;

@Data
public class TenantUpdateRequest {
    private String name;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String country;
    private String timezone;
    private String currency;
    private Map<String, Object> configuration;
}
