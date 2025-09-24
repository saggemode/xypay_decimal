package com.xypay.customer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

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
        private String customerEvents;
        private String kycEvents;
        private String authenticationEvents;
        private String lifecycleEvents;
    }
}