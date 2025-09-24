package com.xypay.account.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "events")
public class EventProperties {
    
    private Kafka kafka;
    
    @Data
    public static class Kafka {
        private Topics topics;
    }
    
    @Data
    public static class Topics {
        private String accountEvents;
        private String balanceEvents;
        private String holdEvents;
        private String limitEvents;
        private String lifecycleEvents;
    }
}