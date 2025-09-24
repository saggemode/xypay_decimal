package com.xypay.transaction.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "transaction")
public class TransactionProperties {
    
    private Validation validation;
    private ExternalServices externalServices;
    private Map<String, String> endpoints;
    
    @Data
    public static class Validation {
        private Long maxSingleTransactionAmount;
        private Long maxDailyTransactionAmount;
        private Integer maxDecimalPlaces;
        private Integer maxExchangeRateDecimalPlaces;
        private Integer duplicateTransactionCheckMinutes;
        private Integer reversalAllowedDays;
        private List<String> allowedCurrencies;
        private List<String> requiredFieldsForExternalTransfers;
        private List<String> requiredFieldsForStandingInstructions;
    }
    
    @Data
    public static class ExternalServices {
        private ServiceConfig swift;
        private ServiceConfig iso20022;
        private ServiceConfig ach;
        private ServiceConfig wire;
        private PaymentGateway paymentGateway;
    }
    
    @Data
    public static class ServiceConfig {
        private String baseUrl;
        private String username;
        private String password;
        private Integer timeoutSeconds;
        private Boolean enabled;
    }
    
    @Data
    public static class PaymentGateway {
        private String baseUrl;
        private String apiKey;
        private String secretKey;
        private Integer timeoutSeconds;
        private Boolean enabled;
    }
}
