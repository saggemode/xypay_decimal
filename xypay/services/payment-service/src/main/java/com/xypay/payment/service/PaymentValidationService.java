package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.domain.enums.*;
import com.xypay.payment.dto.*;
import com.xypay.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PaymentValidationService {

    @Autowired
    private PaymentRepository paymentRepository;

    // Validation patterns
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("^[0-9]{13,19}$");
    private static final Pattern CVV_PATTERN = Pattern.compile("^[0-9]{3,4}$");
    private static final Pattern EXPIRY_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[1-9]\\d{1,14}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    private static final Pattern IBAN_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{2}[A-Z0-9]{4}[0-9]{7}([A-Z0-9]?){0,16}$");
    private static final Pattern SWIFT_PATTERN = Pattern.compile("^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$");

    // Payment limits
    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");
    private static final BigDecimal DAILY_LIMIT = new BigDecimal("100000.00");
    private static final BigDecimal MONTHLY_LIMIT = new BigDecimal("1000000.00");

    /**
     * Validate card payment request
     */
    public ValidationResult validateCardPayment(CardPaymentRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Basic validations
        validateBasicPaymentRequest(request, errors);
        
        // Card-specific validations
        if (request.getCardNumber() == null || !CARD_NUMBER_PATTERN.matcher(request.getCardNumber()).matches()) {
            errors.add("Invalid card number format");
        }
        
        if (request.getCardHolderName() == null || request.getCardHolderName().trim().isEmpty()) {
            errors.add("Card holder name is required");
        }
        
        if (request.getExpiryDate() == null || !EXPIRY_PATTERN.matcher(request.getExpiryDate()).matches()) {
            errors.add("Invalid expiry date format (MM/YY)");
        } else {
            validateExpiryDate(request.getExpiryDate(), errors);
        }
        
        if (request.getCvv() == null || !CVV_PATTERN.matcher(request.getCvv()).matches()) {
            errors.add("Invalid CVV format");
        }
        
        // Validate payment type
        if (request.getPaymentType() == null) {
            errors.add("Payment type is required");
        } else {
            try {
                PaymentType paymentType = PaymentType.valueOf(request.getPaymentType().toUpperCase());
                if (!paymentType.isCardPayment()) {
                    errors.add("Invalid payment type for card payment");
                }
            } catch (IllegalArgumentException e) {
                errors.add("Invalid payment type");
            }
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validate mobile money payment request
     */
    public ValidationResult validateMobileMoneyPayment(MobileMoneyRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Basic validations
        validateBasicPaymentRequest(request, errors);
        
        // Mobile money specific validations
        if (request.getPhoneNumber() == null || !PHONE_PATTERN.matcher(request.getPhoneNumber()).matches()) {
            errors.add("Invalid phone number format");
        }
        
        if (request.getProvider() == null || request.getProvider().trim().isEmpty()) {
            errors.add("Mobile money provider is required");
        } else {
            try {
                PaymentType provider = PaymentType.valueOf(request.getProvider().toUpperCase());
                if (!provider.isMobileMoneyPayment()) {
                    errors.add("Invalid mobile money provider");
                }
            } catch (IllegalArgumentException e) {
                errors.add("Invalid mobile money provider");
            }
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validate bill payment request
     */
    public ValidationResult validateBillPayment(BillPaymentRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Basic validations
        validateBasicPaymentRequest(request, errors);
        
        // Bill payment specific validations
        if (request.getBillNumber() == null || request.getBillNumber().trim().isEmpty()) {
            errors.add("Bill number is required");
        }
        
        if (request.getProvider() == null || request.getProvider().trim().isEmpty()) {
            errors.add("Bill provider is required");
        } else {
            try {
                PaymentType provider = PaymentType.valueOf(request.getProvider().toUpperCase());
                if (!provider.isBillPayment()) {
                    errors.add("Invalid bill provider");
                }
            } catch (IllegalArgumentException e) {
                errors.add("Invalid bill provider");
            }
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validate QR payment request
     */
    public ValidationResult validateQRPayment(QRPaymentRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Basic validations
        validateBasicPaymentRequest(request, errors);
        
        // QR payment specific validations
        if (request.getQrCode() == null || request.getQrCode().trim().isEmpty()) {
            errors.add("QR code is required");
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validate basic payment request fields
     */
    private void validateBasicPaymentRequest(BasePaymentRequest request, List<String> errors) {
        if (request.getAccountId() == null) {
            errors.add("Account ID is required");
        }
        
        if (request.getCustomerId() == null) {
            errors.add("Customer ID is required");
        }
        
        if (request.getAmount() == null) {
            errors.add("Amount is required");
        } else {
            if (request.getAmount().compareTo(MIN_AMOUNT) < 0) {
                errors.add("Amount must be greater than " + MIN_AMOUNT);
            }
            if (request.getAmount().compareTo(MAX_AMOUNT) > 0) {
                errors.add("Amount exceeds maximum limit of " + MAX_AMOUNT);
            }
        }
        
        if (request.getCurrency() == null || request.getCurrency().trim().isEmpty()) {
            errors.add("Currency is required");
        } else {
            try {
                Currency.valueOf(request.getCurrency().toUpperCase());
            } catch (IllegalArgumentException e) {
                errors.add("Invalid currency");
            }
        }
        
        // Validate payment limits
        validatePaymentLimits(request.getAccountId(), request.getAmount(), errors);
    }

    /**
     * Validate payment limits
     */
    private void validatePaymentLimits(UUID accountId, BigDecimal amount, List<String> errors) {
        if (accountId == null || amount == null) return;
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        
        // Check daily limit
        BigDecimal dailyTotal = paymentRepository.sumPaymentsByAccountSince(accountId, startOfDay);
        if (dailyTotal != null && dailyTotal.add(amount).compareTo(DAILY_LIMIT) > 0) {
            errors.add("Daily payment limit exceeded");
        }
        
        // Check monthly limit
        BigDecimal monthlyTotal = paymentRepository.sumPaymentsByAccountSince(accountId, startOfMonth);
        if (monthlyTotal != null && monthlyTotal.add(amount).compareTo(MONTHLY_LIMIT) > 0) {
            errors.add("Monthly payment limit exceeded");
        }
    }

    /**
     * Validate expiry date
     */
    private void validateExpiryDate(String expiryDate, List<String> errors) {
        try {
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]) + 2000; // Convert YY to YYYY
            
            LocalDateTime expiry = LocalDateTime.of(year, month, 1, 0, 0);
            LocalDateTime now = LocalDateTime.now();
            
            if (expiry.isBefore(now)) {
                errors.add("Card has expired");
            }
        } catch (Exception e) {
            errors.add("Invalid expiry date format");
        }
    }

    /**
     * Validate payment status transition
     */
    public ValidationResult validateStatusTransition(PaymentStatus currentStatus, PaymentStatus newStatus) {
        List<String> errors = new ArrayList<>();
        
        if (currentStatus == null || newStatus == null) {
            errors.add("Payment status cannot be null");
            return new ValidationResult(false, errors);
        }
        
        // Define valid status transitions
        Map<PaymentStatus, Set<PaymentStatus>> validTransitions = getValidStatusTransitions();
        
        if (!validTransitions.getOrDefault(currentStatus, Collections.emptySet()).contains(newStatus)) {
            errors.add("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Get valid status transitions
     */
    private Map<PaymentStatus, Set<PaymentStatus>> getValidStatusTransitions() {
        Map<PaymentStatus, Set<PaymentStatus>> transitions = new HashMap<>();
        
        // From PENDING
        transitions.put(PaymentStatus.PENDING, Set.of(
            PaymentStatus.PROCESSING, PaymentStatus.VALIDATING, PaymentStatus.CANCELLED,
            PaymentStatus.FAILED, PaymentStatus.EXPIRED, PaymentStatus.REJECTED
        ));
        
        // From PROCESSING
        transitions.put(PaymentStatus.PROCESSING, Set.of(
            PaymentStatus.COMPLETED, PaymentStatus.FAILED, PaymentStatus.CANCELLED,
            PaymentStatus.REJECTED, PaymentStatus.MANUAL_REVIEW, PaymentStatus.SECURITY_CHECK
        ));
        
        // From VALIDATING
        transitions.put(PaymentStatus.VALIDATING, Set.of(
            PaymentStatus.PROCESSING, PaymentStatus.FAILED, PaymentStatus.REJECTED,
            PaymentStatus.VALIDATION_ERROR
        ));
        
        // From COMPLETED
        transitions.put(PaymentStatus.COMPLETED, Set.of(
            PaymentStatus.REFUNDED, PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.DISPUTED,
            PaymentStatus.CHARGEBACK, PaymentStatus.REVERSED
        ));
        
        // From FAILED
        transitions.put(PaymentStatus.FAILED, Set.of(
            PaymentStatus.PROCESSING, PaymentStatus.RETRY, PaymentStatus.CANCELLED
        ));
        
        // From REFUNDED
        transitions.put(PaymentStatus.REFUNDED, Set.of(
            PaymentStatus.REFUND_FAILED, PaymentStatus.REFUND_COMPLETED
        ));
        
        return transitions;
    }

    /**
     * Validate payment for fraud detection
     */
    public ValidationResult validateForFraud(Payment payment) {
        List<String> errors = new ArrayList<>();
        
        if (payment == null) {
            errors.add("Payment cannot be null");
            return new ValidationResult(false, errors);
        }
        
        // Check for suspicious patterns
        if (isSuspiciousAmount(payment.getAmount())) {
            errors.add("Suspicious payment amount");
        }
        
        if (isSuspiciousTime(payment.getPaymentDate())) {
            errors.add("Suspicious payment time");
        }
        
        if (isSuspiciousLocation(payment.getLocation())) {
            errors.add("Suspicious payment location");
        }
        
        if (isSuspiciousDevice(payment.getDeviceFingerprint())) {
            errors.add("Suspicious device fingerprint");
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Check for suspicious amount
     */
    private boolean isSuspiciousAmount(BigDecimal amount) {
        if (amount == null) return false;
        
        // Check for round numbers (potential test amounts)
        return amount.remainder(new BigDecimal("100")).compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Check for suspicious time
     */
    private boolean isSuspiciousTime(LocalDateTime paymentTime) {
        if (paymentTime == null) return false;
        
        int hour = paymentTime.getHour();
        // Suspicious if payment is made between 2 AM and 5 AM
        return hour >= 2 && hour <= 5;
    }

    /**
     * Check for suspicious location
     */
    private boolean isSuspiciousLocation(String location) {
        if (location == null || location.trim().isEmpty()) return false;
        
        // Check for known suspicious locations
        Set<String> suspiciousLocations = Set.of("UNKNOWN", "TBD", "N/A", "NULL");
        return suspiciousLocations.contains(location.toUpperCase());
    }

    /**
     * Check for suspicious device
     */
    private boolean isSuspiciousDevice(String deviceFingerprint) {
        if (deviceFingerprint == null || deviceFingerprint.trim().isEmpty()) return false;
        
        // Check for known suspicious device patterns
        return deviceFingerprint.contains("BOT") || deviceFingerprint.contains("TEST");
    }

    /**
     * Validate payment method compatibility
     */
    public ValidationResult validatePaymentMethodCompatibility(PaymentType paymentType, PaymentMethod paymentMethod) {
        List<String> errors = new ArrayList<>();
        
        if (paymentType == null || paymentMethod == null) {
            errors.add("Payment type and method cannot be null");
            return new ValidationResult(false, errors);
        }
        
        // Check compatibility
        if (paymentType.isCardPayment() && !paymentMethod.isCardPayment()) {
            errors.add("Payment method is not compatible with card payment type");
        }
        
        if (paymentType.isMobileMoneyPayment() && !paymentMethod.isMobileMoney()) {
            errors.add("Payment method is not compatible with mobile money payment type");
        }
        
        if (paymentType.isBankTransfer() && !paymentMethod.isBankTransfer()) {
            errors.add("Payment method is not compatible with bank transfer payment type");
        }
        
        if (paymentType.isDigitalWallet() && !paymentMethod.isDigitalWallet()) {
            errors.add("Payment method is not compatible with digital wallet payment type");
        }
        
        if (paymentType.isQRPayment() && !paymentMethod.isQRPayment()) {
            errors.add("Payment method is not compatible with QR payment type");
        }
        
        if (paymentType.isBillPayment() && !paymentMethod.isCategory("BILL_PAYMENT")) {
            errors.add("Payment method is not compatible with bill payment type");
        }
        
        if (paymentType.isCryptocurrency() && !paymentMethod.isCryptocurrency()) {
            errors.add("Payment method is not compatible with cryptocurrency payment type");
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;
        
        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors != null ? errors : new ArrayList<>();
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public List<String> getErrors() {
            return errors;
        }
        
        public String getErrorMessage() {
            return String.join(", ", errors);
        }
    }

    /**
     * Base payment request interface for common fields
     */
    public interface BasePaymentRequest {
        UUID getAccountId();
        UUID getCustomerId();
        BigDecimal getAmount();
        String getCurrency();
    }
}
