package com.xypay.account.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "account")
public class AccountProperties {
    
    private Limits limits;
    private Holds holds;
    private Balance balance;
    private Lifecycle lifecycle;
    
    @Data
    public static class Limits {
        private Double dailyLimit;
        private Double monthlyLimit;
        private Double transactionLimit;
    }
    
    @Data
    public static class Holds {
        private Integer maxHoldDurationDays;
        private Boolean autoReleaseExpired;
    }
    
    @Data
    public static class Balance {
        private Double minimumBalance;
        private Double overdraftLimit;
    }
    
    @Data
    public static class Lifecycle {
        private Integer autoCloseInactiveDays;
        private Integer autoFreezeSuspiciousDays;
    }
}