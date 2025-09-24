package com.xypay.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "payment")
public class PaymentProperties {
    
    private Map<String, Provider> providers;
    private Limits limits;
    private Map<String, BigDecimal> fees;
    
    @Data
    public static class Provider {
        private String apiUrl;
        private String apiKey;
    }
    
    @Data
    public static class Limits {
        private BigDecimal dailyLimit;
        private BigDecimal transactionLimit;
        private BigDecimal monthlyLimit;
    }
}
