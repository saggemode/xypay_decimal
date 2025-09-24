package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.domain.enums.*;
import com.xypay.payment.dto.*;
import com.xypay.payment.config.PaymentProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentGatewayService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PaymentProperties paymentProperties;

    /**
     * Process payment through appropriate gateway
     */
    public GatewayResponse processPayment(Payment payment, Object paymentRequest) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            PaymentMethod paymentMethod = payment.getPaymentMethod();

            if (paymentType.isCardPayment()) {
                return processCardPayment(payment, (CardPaymentRequest) paymentRequest);
            } else if (paymentType.isMobileMoneyPayment()) {
                return processMobileMoneyPayment(payment, (MobileMoneyRequest) paymentRequest);
            } else if (paymentType.isBankTransfer()) {
                return processBankTransfer(payment, paymentRequest);
            } else if (paymentType.isDigitalWallet()) {
                return processDigitalWalletPayment(payment, paymentRequest);
            } else if (paymentType.isQRPayment()) {
                return processQRPayment(payment, (QRPaymentRequest) paymentRequest);
            } else if (paymentType.isBillPayment()) {
                return processBillPayment(payment, (BillPaymentRequest) paymentRequest);
            } else if (paymentType.isCryptocurrency()) {
                return processCryptocurrencyPayment(payment, paymentRequest);
            } else {
                return new GatewayResponse(false, "Unsupported payment type", null, null, null, null);
            }
        } catch (Exception e) {
            return new GatewayResponse(false, "Gateway processing error: " + e.getMessage(), 
                null, null, null, null);
        }
    }

    /**
     * Process card payment through card networks
     */
    private GatewayResponse processCardPayment(Payment payment, CardPaymentRequest request) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (paymentType) {
                case VISA:
                    gatewayUrl = paymentProperties.getProviders().get("visa").getApiUrl();
                    apiKey = paymentProperties.getProviders().get("visa").getApiKey();
                    gatewayName = "Visa";
                    break;
                case MASTERCARD:
                    gatewayUrl = paymentProperties.getProviders().get("mastercard").getApiUrl();
                    apiKey = paymentProperties.getProviders().get("mastercard").getApiKey();
                    gatewayName = "Mastercard";
                    break;
                default:
                    return new GatewayResponse(false, "Unsupported card type", null, null, null, null);
            }

            // Prepare request payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("cardNumber", request.getCardNumber());
            payload.put("cardHolderName", request.getCardHolderName());
            payload.put("expiryDate", request.getExpiryDate());
            payload.put("cvv", request.getCvv());
            payload.put("amount", payment.getAmount());
            payload.put("currency", payment.getCurrency().name());
            payload.put("merchantId", payment.getMerchantId());
            payload.put("paymentReference", payment.getPaymentReference());

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/payments", HttpMethod.POST, entity, Map.class);

            return processGatewayResponse(response, gatewayName, payment);

        } catch (HttpClientErrorException e) {
            return new GatewayResponse(false, "Client error: " + e.getMessage(), 
                null, null, "CLIENT_ERROR", null);
        } catch (HttpServerErrorException e) {
            return new GatewayResponse(false, "Server error: " + e.getMessage(), 
                null, null, "SERVER_ERROR", null);
        } catch (ResourceAccessException e) {
            return new GatewayResponse(false, "Network error: " + e.getMessage(), 
                null, null, "NETWORK_ERROR", null);
        } catch (Exception e) {
            return new GatewayResponse(false, "Unexpected error: " + e.getMessage(), 
                null, null, "UNKNOWN_ERROR", null);
        }
    }

    /**
     * Process mobile money payment
     */
    private GatewayResponse processMobileMoneyPayment(Payment payment, MobileMoneyRequest request) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (paymentType) {
                case MTN_MOBILE_MONEY:
                    gatewayUrl = paymentProperties.getProviders().get("mobile-money").get("mtn").getApiUrl();
                    apiKey = paymentProperties.getProviders().get("mobile-money").get("mtn").getApiKey();
                    gatewayName = "MTN Mobile Money";
                    break;
                case AIRTEL_MONEY:
                    gatewayUrl = paymentProperties.getProviders().get("mobile-money").get("airtel").getApiUrl();
                    apiKey = paymentProperties.getProviders().get("mobile-money").get("airtel").getApiKey();
                    gatewayName = "Airtel Money";
                    break;
                default:
                    return new GatewayResponse(false, "Unsupported mobile money provider", null, null, null, null);
            }

            // Prepare request payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("phoneNumber", request.getPhoneNumber());
            payload.put("amount", payment.getAmount());
            payload.put("currency", payment.getCurrency().name());
            payload.put("paymentReference", payment.getPaymentReference());
            payload.put("description", payment.getDescription());

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/mobile-money/payments", HttpMethod.POST, entity, Map.class);

            return processGatewayResponse(response, gatewayName, payment);

        } catch (Exception e) {
            return new GatewayResponse(false, "Mobile money processing error: " + e.getMessage(), 
                null, null, "MOBILE_MONEY_ERROR", null);
        }
    }

    /**
     * Process bank transfer payment
     */
    private GatewayResponse processBankTransfer(Payment payment, Object paymentRequest) {
        try {
            // Simulate bank transfer processing
            String transactionId = "BT_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // In real implementation, this would integrate with banking APIs
            return new GatewayResponse(true, "Bank transfer initiated successfully", 
                transactionId, "Bank Transfer Gateway", "SUCCESS", 
                "{\"status\":\"initiated\",\"transactionId\":\"" + transactionId + "\"}");

        } catch (Exception e) {
            return new GatewayResponse(false, "Bank transfer processing error: " + e.getMessage(), 
                null, null, "BANK_TRANSFER_ERROR", null);
        }
    }

    /**
     * Process digital wallet payment
     */
    private GatewayResponse processDigitalWalletPayment(Payment payment, Object paymentRequest) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            String gatewayName = paymentType.getDisplayName();
            String transactionId = "DW_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // In real implementation, this would integrate with digital wallet APIs
            return new GatewayResponse(true, "Digital wallet payment processed successfully", 
                transactionId, gatewayName, "SUCCESS", 
                "{\"status\":\"completed\",\"transactionId\":\"" + transactionId + "\"}");

        } catch (Exception e) {
            return new GatewayResponse(false, "Digital wallet processing error: " + e.getMessage(), 
                null, null, "DIGITAL_WALLET_ERROR", null);
        }
    }

    /**
     * Process QR payment
     */
    private GatewayResponse processQRPayment(Payment payment, QRPaymentRequest request) {
        try {
            String transactionId = "QR_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // In real implementation, this would process QR code and integrate with QR payment providers
            return new GatewayResponse(true, "QR payment processed successfully", 
                transactionId, "QR Payment Gateway", "SUCCESS", 
                "{\"status\":\"completed\",\"transactionId\":\"" + transactionId + "\"}");

        } catch (Exception e) {
            return new GatewayResponse(false, "QR payment processing error: " + e.getMessage(), 
                null, null, "QR_PAYMENT_ERROR", null);
        }
    }

    /**
     * Process bill payment
     */
    private GatewayResponse processBillPayment(Payment payment, BillPaymentRequest request) {
        try {
            String transactionId = "BP_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // In real implementation, this would integrate with bill payment providers
            return new GatewayResponse(true, "Bill payment processed successfully", 
                transactionId, "Bill Payment Gateway", "SUCCESS", 
                "{\"status\":\"completed\",\"transactionId\":\"" + transactionId + "\"}");

        } catch (Exception e) {
            return new GatewayResponse(false, "Bill payment processing error: " + e.getMessage(), 
                null, null, "BILL_PAYMENT_ERROR", null);
        }
    }

    /**
     * Process cryptocurrency payment
     */
    private GatewayResponse processCryptocurrencyPayment(Payment payment, Object paymentRequest) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            String gatewayName = paymentType.getDisplayName();
            String transactionId = "CRYPTO_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // In real implementation, this would integrate with cryptocurrency exchanges
            return new GatewayResponse(true, "Cryptocurrency payment processed successfully", 
                transactionId, gatewayName, "SUCCESS", 
                "{\"status\":\"completed\",\"transactionId\":\"" + transactionId + "\"}");

        } catch (Exception e) {
            return new GatewayResponse(false, "Cryptocurrency processing error: " + e.getMessage(), 
                null, null, "CRYPTOCURRENCY_ERROR", null);
        }
    }

    /**
     * Process gateway response
     */
    private GatewayResponse processGatewayResponse(ResponseEntity<Map> response, String gatewayName, Payment payment) {
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Map<String, Object> responseBody = response.getBody();
            boolean success = (Boolean) responseBody.getOrDefault("success", false);
            String message = (String) responseBody.getOrDefault("message", "Payment processed");
            String transactionId = (String) responseBody.getOrDefault("transactionId", null);
            String responseCode = (String) responseBody.getOrDefault("code", "SUCCESS");
            
            return new GatewayResponse(success, message, transactionId, gatewayName, responseCode, 
                responseBody.toString());
        } else {
            return new GatewayResponse(false, "Gateway returned error status", 
                null, gatewayName, "GATEWAY_ERROR", response.getBody() != null ? response.getBody().toString() : null);
        }
    }

    /**
     * Refund payment through gateway
     */
    public GatewayResponse refundPayment(Payment originalPayment, BigDecimal refundAmount, String reason) {
        try {
            PaymentType paymentType = originalPayment.getPaymentType();
            
            if (paymentType.isCardPayment()) {
                return refundCardPayment(originalPayment, refundAmount, reason);
            } else if (paymentType.isMobileMoneyPayment()) {
                return refundMobileMoneyPayment(originalPayment, refundAmount, reason);
            } else {
                return new GatewayResponse(false, "Refund not supported for this payment type", 
                    null, null, "REFUND_NOT_SUPPORTED", null);
            }
        } catch (Exception e) {
            return new GatewayResponse(false, "Refund processing error: " + e.getMessage(), 
                null, null, "REFUND_ERROR", null);
        }
    }

    /**
     * Refund card payment
     */
    private GatewayResponse refundCardPayment(Payment originalPayment, BigDecimal refundAmount, String reason) {
        try {
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (originalPayment.getPaymentType()) {
                case VISA:
                    gatewayUrl = visaApiUrl;
                    apiKey = visaApiKey;
                    gatewayName = "Visa";
                    break;
                case MASTERCARD:
                    gatewayUrl = mastercardApiUrl;
                    apiKey = mastercardApiKey;
                    gatewayName = "Mastercard";
                    break;
                default:
                    return new GatewayResponse(false, "Refund not supported for this card type", null, null, null, null);
            }

            // Prepare refund payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("originalTransactionId", originalPayment.getGatewayTransactionId());
            payload.put("refundAmount", refundAmount);
            payload.put("currency", originalPayment.getCurrency().name());
            payload.put("reason", reason);
            payload.put("refundReference", "REF_" + originalPayment.getPaymentReference());

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/refunds", HttpMethod.POST, entity, Map.class);

            return processGatewayResponse(response, gatewayName, originalPayment);

        } catch (Exception e) {
            return new GatewayResponse(false, "Card refund processing error: " + e.getMessage(), 
                null, null, "CARD_REFUND_ERROR", null);
        }
    }

    /**
     * Refund mobile money payment
     */
    private GatewayResponse refundMobileMoneyPayment(Payment originalPayment, BigDecimal refundAmount, String reason) {
        try {
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (originalPayment.getPaymentType()) {
                case MTN_MOBILE_MONEY:
                    gatewayUrl = mtnApiUrl;
                    apiKey = mtnApiKey;
                    gatewayName = "MTN Mobile Money";
                    break;
                case AIRTEL_MONEY:
                    gatewayUrl = airtelApiUrl;
                    apiKey = airtelApiKey;
                    gatewayName = "Airtel Money";
                    break;
                default:
                    return new GatewayResponse(false, "Refund not supported for this mobile money provider", null, null, null, null);
            }

            // Prepare refund payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("originalTransactionId", originalPayment.getGatewayTransactionId());
            payload.put("refundAmount", refundAmount);
            payload.put("currency", originalPayment.getCurrency().name());
            payload.put("reason", reason);
            payload.put("refundReference", "REF_" + originalPayment.getPaymentReference());

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/mobile-money/refunds", HttpMethod.POST, entity, Map.class);

            return processGatewayResponse(response, gatewayName, originalPayment);

        } catch (Exception e) {
            return new GatewayResponse(false, "Mobile money refund processing error: " + e.getMessage(), 
                null, null, "MOBILE_MONEY_REFUND_ERROR", null);
        }
    }

    /**
     * Check payment status with gateway
     */
    public GatewayResponse checkPaymentStatus(Payment payment) {
        try {
            PaymentType paymentType = payment.getPaymentType();
            
            if (paymentType.isCardPayment()) {
                return checkCardPaymentStatus(payment);
            } else if (paymentType.isMobileMoneyPayment()) {
                return checkMobileMoneyPaymentStatus(payment);
            } else {
                return new GatewayResponse(false, "Status check not supported for this payment type", 
                    null, null, "STATUS_CHECK_NOT_SUPPORTED", null);
            }
        } catch (Exception e) {
            return new GatewayResponse(false, "Status check error: " + e.getMessage(), 
                null, null, "STATUS_CHECK_ERROR", null);
        }
    }

    /**
     * Check card payment status
     */
    private GatewayResponse checkCardPaymentStatus(Payment payment) {
        try {
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (payment.getPaymentType()) {
                case VISA:
                    gatewayUrl = visaApiUrl;
                    apiKey = visaApiKey;
                    gatewayName = "Visa";
                    break;
                case MASTERCARD:
                    gatewayUrl = mastercardApiUrl;
                    apiKey = mastercardApiKey;
                    gatewayName = "Mastercard";
                    break;
                default:
                    return new GatewayResponse(false, "Status check not supported for this card type", null, null, null, null);
            }

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/payments/" + payment.getGatewayTransactionId(), HttpMethod.GET, entity, Map.class);

            return processGatewayResponse(response, gatewayName, payment);

        } catch (Exception e) {
            return new GatewayResponse(false, "Card status check error: " + e.getMessage(), 
                null, null, "CARD_STATUS_CHECK_ERROR", null);
        }
    }

    /**
     * Check mobile money payment status
     */
    private GatewayResponse checkMobileMoneyPaymentStatus(Payment payment) {
        try {
            String gatewayUrl;
            String apiKey;
            String gatewayName;

            switch (payment.getPaymentType()) {
                case MTN_MOBILE_MONEY:
                    gatewayUrl = mtnApiUrl;
                    apiKey = mtnApiKey;
                    gatewayName = "MTN Mobile Money";
                    break;
                case AIRTEL_MONEY:
                    gatewayUrl = airtelApiUrl;
                    apiKey = airtelApiKey;
                    gatewayName = "Airtel Money";
                    break;
                default:
                    return new GatewayResponse(false, "Status check not supported for this mobile money provider", null, null, null, null);
            }

            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Content-Type", "application/json");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                gatewayUrl + "/mobile-money/payments/" + payment.getGatewayTransactionId(), HttpMethod.GET, entity, Map.class);

            return processGatewayResponse(response, gatewayName, payment);

        } catch (Exception e) {
            return new GatewayResponse(false, "Mobile money status check error: " + e.getMessage(), 
                null, null, "MOBILE_MONEY_STATUS_CHECK_ERROR", null);
        }
    }

    /**
     * Gateway response class
     */
    public static class GatewayResponse {
        private final boolean success;
        private final String message;
        private final String transactionId;
        private final String gatewayName;
        private final String responseCode;
        private final String rawResponse;

        public GatewayResponse(boolean success, String message, String transactionId, 
                             String gatewayName, String responseCode, String rawResponse) {
            this.success = success;
            this.message = message;
            this.transactionId = transactionId;
            this.gatewayName = gatewayName;
            this.responseCode = responseCode;
            this.rawResponse = rawResponse;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public String getGatewayName() {
            return gatewayName;
        }

        public String getResponseCode() {
            return responseCode;
        }

        public String getRawResponse() {
            return rawResponse;
        }
    }
}
