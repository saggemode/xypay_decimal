package com.xypay.transaction.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "transaction.external-services")
public class ExternalServiceConfig {

    private SwiftConfig swift = new SwiftConfig();
    private Iso20022Config iso20022 = new Iso20022Config();
    private AchConfig ach = new AchConfig();
    private WireConfig wire = new WireConfig();
    private PaymentGatewayConfig paymentGateway = new PaymentGatewayConfig();
    private Map<String, String> endpoints;

    // Getters and Setters
    public SwiftConfig getSwift() {
        return swift;
    }

    public void setSwift(SwiftConfig swift) {
        this.swift = swift;
    }

    public Iso20022Config getIso20022() {
        return iso20022;
    }

    public void setIso20022(Iso20022Config iso20022) {
        this.iso20022 = iso20022;
    }

    public AchConfig getAch() {
        return ach;
    }

    public void setAch(AchConfig ach) {
        this.ach = ach;
    }

    public WireConfig getWire() {
        return wire;
    }

    public void setWire(WireConfig wire) {
        this.wire = wire;
    }

    public PaymentGatewayConfig getPaymentGateway() {
        return paymentGateway;
    }

    public void setPaymentGateway(PaymentGatewayConfig paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public Map<String, String> getEndpoints() {
        return endpoints;
    }

    public void setEndpoints(Map<String, String> endpoints) {
        this.endpoints = endpoints;
    }

    public static class SwiftConfig {
        private String baseUrl;
        private String username;
        private String password;
        private int timeoutSeconds = 30;
        private boolean enabled = true;

        // Getters and Setters
        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class Iso20022Config {
        private String baseUrl;
        private String username;
        private String password;
        private int timeoutSeconds = 30;
        private boolean enabled = true;

        // Getters and Setters
        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class AchConfig {
        private String baseUrl;
        private String username;
        private String password;
        private int timeoutSeconds = 30;
        private boolean enabled = true;

        // Getters and Setters
        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class WireConfig {
        private String baseUrl;
        private String username;
        private String password;
        private int timeoutSeconds = 30;
        private boolean enabled = true;

        // Getters and Setters
        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class PaymentGatewayConfig {
        private String baseUrl;
        private String apiKey;
        private String secretKey;
        private int timeoutSeconds = 30;
        private boolean enabled = true;

        // Getters and Setters
        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
