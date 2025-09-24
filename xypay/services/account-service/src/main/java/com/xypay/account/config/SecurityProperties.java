package com.xypay.account.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {
    
    private Jwt jwt;
    private Map<String, String> roles;
    
    @Data
    public static class Jwt {
        private String secret;
        private Long expiration;
    }
}