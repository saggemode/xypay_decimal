package com.xypay.customer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "corporate")
public class CorporateProperties {
    private int maxSignatories;
    private boolean requirePrimarySignatory;
    private double minSigningLimit;
}