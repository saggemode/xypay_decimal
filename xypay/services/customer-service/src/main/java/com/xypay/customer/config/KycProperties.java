package com.xypay.customer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "kyc")
public class KycProperties {
    private String documentStoragePath;
    private int maxDocumentsPerCustomer;
    private boolean autoVerificationEnabled;
    private double manualReviewThreshold;
}