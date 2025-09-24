package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.dto.*;
import com.xypay.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private CardPaymentProcessor cardPaymentProcessor;

    @Autowired
    private MobileMoneyProcessor mobileMoneyProcessor;

    @Autowired
    private BillPaymentProcessor billPaymentProcessor;

    @Autowired
    private QRPaymentProcessor qrPaymentProcessor;

    public PaymentResponse processCardPayment(CardPaymentRequest request) {
        try {
            // Validate payment limits
            validatePaymentLimits(request.getAccountId(), request.getAmount());

            // Create payment record
            Payment payment = createPaymentRecord(request.getAccountId(), request.getCustomerId(),
                    request.getAmount(), request.getCurrency(), "CARD", request.getPaymentType(),
                    request.getDescription(), request.getMerchantId(), request.getMerchantName(),
                    request.getChannel(), request.getDeviceFingerprint(), request.getIpAddress(),
                    request.getLocation());

            // Process card payment
            PaymentResult result = cardPaymentProcessor.processPayment(request, payment);

            // Update payment with result
            updatePaymentWithResult(payment, result);

            // Publish payment event
            publishPaymentEvent("CARD_PAYMENT_PROCESSED", payment);

            return createPaymentResponse(payment, result);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public PaymentResponse processMobileMoneyPayment(MobileMoneyRequest request) {
        try {
            // Validate payment limits
            validatePaymentLimits(request.getAccountId(), request.getAmount());

            // Create payment record
            Payment payment = createPaymentRecord(request.getAccountId(), request.getCustomerId(),
                    request.getAmount(), request.getCurrency(), "MOBILE_MONEY", request.getProvider(),
                    request.getDescription(), request.getMerchantId(), request.getMerchantName(),
                    request.getChannel(), request.getDeviceFingerprint(), request.getIpAddress(),
                    request.getLocation());

            // Process mobile money payment
            PaymentResult result = mobileMoneyProcessor.processPayment(request, payment);

            // Update payment with result
            updatePaymentWithResult(payment, result);

            // Publish payment event
            publishPaymentEvent("MOBILE_MONEY_PAYMENT_PROCESSED", payment);

            return createPaymentResponse(payment, result);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public PaymentResponse processBillPayment(BillPaymentRequest request) {
        try {
            // Validate payment limits
            validatePaymentLimits(request.getAccountId(), request.getAmount());

            // Create payment record
            Payment payment = createPaymentRecord(request.getAccountId(), request.getCustomerId(),
                    request.getAmount(), request.getCurrency(), "BILL_PAYMENT", request.getProvider(),
                    request.getDescription(), request.getMerchantId(), request.getMerchantName(),
                    request.getChannel(), request.getDeviceFingerprint(), request.getIpAddress(),
                    request.getLocation());

            // Process bill payment
            PaymentResult result = billPaymentProcessor.processPayment(request, payment);

            // Update payment with result
            updatePaymentWithResult(payment, result);

            // Publish payment event
            publishPaymentEvent("BILL_PAYMENT_PROCESSED", payment);

            return createPaymentResponse(payment, result);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public PaymentResponse processQRPayment(QRPaymentRequest request) {
        try {
            // Validate payment limits
            validatePaymentLimits(request.getAccountId(), request.getAmount());

            // Create payment record
            Payment payment = createPaymentRecord(request.getAccountId(), request.getCustomerId(),
                    request.getAmount(), request.getCurrency(), "QR_PAYMENT", "QR",
                    request.getDescription(), request.getMerchantId(), request.getMerchantName(),
                    request.getChannel(), request.getDeviceFingerprint(), request.getIpAddress(),
                    request.getLocation());

            // Process QR payment
            PaymentResult result = qrPaymentProcessor.processPayment(request, payment);

            // Update payment with result
            updatePaymentWithResult(payment, result);

            // Publish payment event
            publishPaymentEvent("QR_PAYMENT_PROCESSED", payment);

            return createPaymentResponse(payment, result);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public Payment getPayment(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public List<Payment> getAccountPayments(UUID accountId) {
        return paymentRepository.findByAccountIdOrderByPaymentDateDesc(accountId);
    }

    public List<Payment> getCustomerPayments(UUID customerId) {
        return paymentRepository.findByCustomerIdOrderByPaymentDateDesc(customerId);
    }

    public PaymentResponse reversePayment(UUID paymentId, String reason) {
        try {
            Payment payment = getPayment(paymentId);
            
            if (!"COMPLETED".equals(payment.getStatus())) {
                throw new RuntimeException("Only completed payments can be reversed");
            }

            // Create reversal payment
            Payment reversal = new Payment();
            reversal.setAccountId(payment.getAccountId());
            reversal.setCustomerId(payment.getCustomerId());
            reversal.setAmount(payment.getAmount().negate());
            reversal.setCurrency(payment.getCurrency());
            reversal.setPaymentType(payment.getPaymentType());
            reversal.setPaymentMethod(payment.getPaymentMethod());
            reversal.setStatus("COMPLETED");
            reversal.setDescription("Reversal: " + reason);
            reversal.setPaymentReference("REV_" + payment.getPaymentReference());
            reversal.setPaymentDate(LocalDateTime.now());
            reversal.setProcessedDate(LocalDateTime.now());

            reversal = paymentRepository.save(reversal);

            // Update original payment status
            payment.setStatus("REVERSED");
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            // Publish reversal event
            publishPaymentEvent("PAYMENT_REVERSED", reversal);

            return createPaymentResponse(reversal, new PaymentResult(true, "Payment reversed successfully", null));

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    private Payment createPaymentRecord(UUID accountId, UUID customerId, BigDecimal amount, String currency,
                                      String paymentType, String paymentMethod, String description,
                                      String merchantId, String merchantName, String channel,
                                      String deviceFingerprint, String ipAddress, String location) {
        Payment payment = new Payment();
        payment.setAccountId(accountId);
        payment.setCustomerId(customerId);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setPaymentType(paymentType);
        payment.setPaymentMethod(paymentMethod);
        payment.setDescription(description);
        payment.setMerchantId(merchantId);
        payment.setMerchantName(merchantName);
        payment.setChannel(channel);
        payment.setDeviceFingerprint(deviceFingerprint);
        payment.setIpAddress(ipAddress);
        payment.setLocation(location);
        payment.setStatus("PENDING");
        payment.setPaymentReference(generatePaymentReference());
        payment.setPaymentDate(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    private void validatePaymentLimits(UUID accountId, BigDecimal amount) {
        // Check daily limit
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        BigDecimal dailyTotal = paymentRepository.sumPaymentsByAccountSince(accountId, startOfDay);
        
        if (dailyTotal != null && dailyTotal.add(amount).compareTo(new BigDecimal("1000000.00")) > 0) {
            throw new RuntimeException("Daily payment limit exceeded");
        }

        // Check transaction limit
        if (amount.compareTo(new BigDecimal("100000.00")) > 0) {
            throw new RuntimeException("Transaction amount exceeds limit");
        }
    }

    private void updatePaymentWithResult(Payment payment, PaymentResult result) {
        payment.setStatus(result.isSuccess() ? "COMPLETED" : "FAILED");
        payment.setGatewayResponse(result.getGatewayResponse());
        payment.setGatewayTransactionId(result.getGatewayTransactionId());
        payment.setFeeAmount(result.getFeeAmount());
        payment.setNetAmount(result.getNetAmount());
        payment.setProcessedDate(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        paymentRepository.save(payment);
    }

    private PaymentResponse createPaymentResponse(Payment payment, PaymentResult result) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(payment.getId());
        response.setPaymentReference(payment.getPaymentReference());
        response.setStatus(payment.getStatus());
        response.setMessage(result.getMessage());
        response.setAmount(payment.getAmount());
        response.setFeeAmount(payment.getFeeAmount());
        response.setNetAmount(payment.getNetAmount());
        response.setCurrency(payment.getCurrency());
        response.setPaymentType(payment.getPaymentType());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setGatewayTransactionId(payment.getGatewayTransactionId());
        response.setPaymentDate(payment.getPaymentDate());
        response.setProcessedDate(payment.getProcessedDate());
        response.setMerchantId(payment.getMerchantId());
        response.setMerchantName(payment.getMerchantName());
        response.setChannel(payment.getChannel());
        response.setGatewayResponse(payment.getGatewayResponse());
        response.setSuccess(result.isSuccess());
        
        return response;
    }

    private PaymentResponse createErrorResponse(String errorMessage) {
        PaymentResponse response = new PaymentResponse();
        response.setSuccess(false);
        response.setStatus("FAILED");
        response.setMessage(errorMessage);
        response.setErrorMessage(errorMessage);
        return response;
    }

    private String generatePaymentReference() {
        return "PAY_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private void publishPaymentEvent(String eventType, Payment payment) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("paymentId", payment.getId());
            event.put("paymentReference", payment.getPaymentReference());
            event.put("accountId", payment.getAccountId());
            event.put("customerId", payment.getCustomerId());
            event.put("amount", payment.getAmount());
            event.put("currency", payment.getCurrency());
            event.put("paymentType", payment.getPaymentType());
            event.put("status", payment.getStatus());
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "payment-service");

            kafkaTemplate.send("payment-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish payment event: " + e.getMessage());
        }
    }
}
