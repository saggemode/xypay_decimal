package com.xypay.transaction.service;

import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.dto.*;
import com.xypay.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionValidationService {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Validates a transaction create request
     */
    public List<String> validateTransactionCreateRequest(TransactionCreateRequest request) {
        List<String> errors = new ArrayList<>();

        // Basic validations
        if (request.getAccountId() == null) {
            errors.add("Account ID is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be positive");
        }
        if (request.getTransactionType() == null) {
            errors.add("Transaction type is required");
        }
        if (request.getChannel() == null) {
            errors.add("Channel is required");
        }

        // Amount validations
        if (request.getAmount() != null) {
            if (request.getAmount().scale() > 4) {
                errors.add("Amount cannot have more than 4 decimal places");
            }
            if (request.getAmount().compareTo(new BigDecimal("999999999999999.9999")) > 0) {
                errors.add("Amount exceeds maximum allowed value");
            }
        }

        // Fee and tax validations
        if (request.getFeeAmount() != null && request.getFeeAmount().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Fee amount cannot be negative");
        }
        if (request.getTaxAmount() != null && request.getTaxAmount().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Tax amount cannot be negative");
        }

        // Currency validation
        if (request.getCurrencyCode() != null && !request.getCurrencyCode().matches("^[A-Z]{3}$")) {
            errors.add("Currency code must be 3 uppercase letters");
        }

        // Business rule validations
        if (request.getTransactionType() != null) {
            validateTransactionTypeRules(request, errors);
        }

        return errors;
    }

    /**
     * Validates an internal transfer request
     */
    public List<String> validateInternalTransferRequest(InternalTransferRequest request) {
        List<String> errors = new ArrayList<>();

        // Basic validations
        if (request.getFromAccountId() == null) {
            errors.add("From account ID is required");
        }
        if (request.getToAccountId() == null) {
            errors.add("To account ID is required");
        }
        if (request.getFromAccountId() != null && request.getToAccountId() != null && 
            request.getFromAccountId().equals(request.getToAccountId())) {
            errors.add("Cannot transfer to the same account");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be positive");
        }

        // Amount validations
        if (request.getAmount() != null) {
            if (request.getAmount().scale() > 4) {
                errors.add("Amount cannot have more than 4 decimal places");
            }
            if (request.getAmount().compareTo(new BigDecimal("999999999999999.9999")) > 0) {
                errors.add("Amount exceeds maximum allowed value");
            }
        }

        // Fee and tax validations
        if (request.getFeeAmount() != null && request.getFeeAmount().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Fee amount cannot be negative");
        }
        if (request.getTaxAmount() != null && request.getTaxAmount().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Tax amount cannot be negative");
        }

        // Currency validation
        if (request.getCurrencyCode() != null && !request.getCurrencyCode().matches("^[A-Z]{3}$")) {
            errors.add("Currency code must be 3 uppercase letters");
        }

        return errors;
    }

    /**
     * Validates an external transfer request
     */
    public List<String> validateExternalTransferRequest(ExternalTransferRequest request) {
        List<String> errors = new ArrayList<>();

        // Basic validations
        if (request.getFromAccountId() == null) {
            errors.add("From account ID is required");
        }
        if (request.getBeneficiaryName() == null || request.getBeneficiaryName().trim().isEmpty()) {
            errors.add("Beneficiary name is required");
        }
        if (request.getBeneficiaryAccountNumber() == null || request.getBeneficiaryAccountNumber().trim().isEmpty()) {
            errors.add("Beneficiary account number is required");
        }
        if (request.getBeneficiaryBankCode() == null || request.getBeneficiaryBankCode().trim().isEmpty()) {
            errors.add("Beneficiary bank code is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be positive");
        }

        // Amount validations
        if (request.getAmount() != null) {
            if (request.getAmount().scale() > 4) {
                errors.add("Amount cannot have more than 4 decimal places");
            }
            if (request.getAmount().compareTo(new BigDecimal("999999999999999.9999")) > 0) {
                errors.add("Amount exceeds maximum allowed value");
            }
        }

        // Exchange rate validation
        if (request.getExchangeRate() != null) {
            if (request.getExchangeRate().compareTo(BigDecimal.ZERO) <= 0) {
                errors.add("Exchange rate must be positive");
            }
            if (request.getExchangeRate().scale() > 8) {
                errors.add("Exchange rate cannot have more than 8 decimal places");
            }
        }

        // Currency validation
        if (request.getCurrencyCode() != null && !request.getCurrencyCode().matches("^[A-Z]{3}$")) {
            errors.add("Currency code must be 3 uppercase letters");
        }

        // External system validations
        if (request.getChannel() != null && request.getChannel().isExternalSystem()) {
            if (request.getChannel().name().equals("SWIFT") && 
                (request.getSwiftMessageId() == null || request.getSwiftMessageId().trim().isEmpty())) {
                errors.add("SWIFT message ID is required for SWIFT transfers");
            }
            if (request.getChannel().name().equals("ISO_20022") && 
                (request.getIsoMessageId() == null || request.getIsoMessageId().trim().isEmpty())) {
                errors.add("ISO message ID is required for ISO 20022 transfers");
            }
        }

        return errors;
    }

    /**
     * Validates a standing instruction request
     */
    public List<String> validateStandingInstructionRequest(StandingInstructionRequest request) {
        List<String> errors = new ArrayList<>();

        // Basic validations
        if (request.getAccountId() == null) {
            errors.add("Account ID is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be positive");
        }
        if (request.getTransactionType() == null) {
            errors.add("Transaction type is required");
        }
        if (request.getFrequency() == null) {
            errors.add("Frequency is required");
        }
        if (request.getStartDate() == null) {
            errors.add("Start date is required");
        }

        // Date validations
        if (request.getStartDate() != null && request.getStartDate().isBefore(LocalDateTime.now())) {
            errors.add("Start date must be in the future");
        }
        if (request.getEndDate() != null && request.getStartDate() != null && 
            request.getEndDate().isBefore(request.getStartDate())) {
            errors.add("End date must be after start date");
        }

        // Amount validations
        if (request.getAmount() != null) {
            if (request.getAmount().scale() > 4) {
                errors.add("Amount cannot have more than 4 decimal places");
            }
            if (request.getAmount().compareTo(new BigDecimal("999999999999999.9999")) > 0) {
                errors.add("Amount exceeds maximum allowed value");
            }
        }

        // Currency validation
        if (request.getCurrencyCode() != null && !request.getCurrencyCode().matches("^[A-Z]{3}$")) {
            errors.add("Currency code must be 3 uppercase letters");
        }

        return errors;
    }

    /**
     * Validates a reconciliation request
     */
    public List<String> validateReconciliationRequest(ReconciliationRequest request) {
        List<String> errors = new ArrayList<>();

        // Basic validations
        if (request.getTransactionId() == null) {
            errors.add("Transaction ID is required");
        }
        if (request.getReconciliationReference() == null || request.getReconciliationReference().trim().isEmpty()) {
            errors.add("Reconciliation reference is required");
        }

        // Amount validations
        if (request.getAmount() != null) {
            if (request.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                errors.add("Amount cannot be negative");
            }
            if (request.getAmount().scale() > 4) {
                errors.add("Amount cannot have more than 4 decimal places");
            }
        }

        // Variance amount validation
        if (request.getVarianceAmount() != null) {
            if (request.getVarianceAmount().scale() > 4) {
                errors.add("Variance amount cannot have more than 4 decimal places");
            }
        }

        // Currency validation
        if (request.getCurrencyCode() != null && !request.getCurrencyCode().matches("^[A-Z]{3}$")) {
            errors.add("Currency code must be 3 uppercase letters");
        }

        return errors;
    }

    /**
     * Validates transaction type specific rules
     */
    private void validateTransactionTypeRules(TransactionCreateRequest request, List<String> errors) {
        TransactionType type = request.getTransactionType();

        switch (type) {
            case DEPOSIT:
                if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add("Deposit amount must be positive");
                }
                break;
            case WITHDRAWAL:
                if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add("Withdrawal amount must be positive");
                }
                break;
            case FEE:
                if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) >= 0) {
                    errors.add("Fee amount must be negative");
                }
                break;
            case INTEREST:
                if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add("Interest amount must be positive");
                }
                break;
        }
    }

    /**
     * Validates if a transaction can be reversed
     */
    public List<String> validateTransactionReversal(Transaction transaction) {
        List<String> errors = new ArrayList<>();

        if (transaction == null) {
            errors.add("Transaction not found");
            return errors;
        }

        if (transaction.getStatus() == TransactionStatus.REVERSED) {
            errors.add("Transaction is already reversed");
        }

        if (transaction.getStatus() == TransactionStatus.FAILED) {
            errors.add("Cannot reverse a failed transaction");
        }

        if (transaction.getStatus() == TransactionStatus.CANCELLED) {
            errors.add("Cannot reverse a cancelled transaction");
        }

        if (!transaction.getStatus().allowsReversal()) {
            errors.add("Transaction status does not allow reversal");
        }

        // Check if transaction is too old for reversal (e.g., more than 30 days)
        if (transaction.getTransactionDate() != null && 
            transaction.getTransactionDate().isBefore(LocalDateTime.now().minusDays(30))) {
            errors.add("Transaction is too old for reversal");
        }

        return errors;
    }

    /**
     * Validates duplicate transactions
     */
    public List<String> validateDuplicateTransaction(TransactionCreateRequest request) {
        List<String> errors = new ArrayList<>();

        if (request.getAccountId() != null && request.getAmount() != null && 
            request.getTransactionType() != null) {
            
            List<Transaction> similarTransactions = transactionRepository.findSimilarTransactions(
                request.getAccountId(),
                request.getAmount(),
                request.getTransactionType(),
                TransactionStatus.COMPLETED
            );

            // Check for recent duplicate transactions (within last 5 minutes)
            LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
            long recentDuplicates = similarTransactions.stream()
                .filter(t -> t.getTransactionDate().isAfter(fiveMinutesAgo))
                .count();

            if (recentDuplicates > 0) {
                errors.add("Duplicate transaction detected within the last 5 minutes");
            }
        }

        return errors;
    }

    /**
     * Validates transaction limits
     */
    public List<String> validateTransactionLimits(TransactionCreateRequest request) {
        List<String> errors = new ArrayList<>();

        if (request.getAccountId() != null && request.getAmount() != null) {
            // Check daily transaction limit
            LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999999999);
            
            BigDecimal dailyTotal = transactionRepository.sumAmountByAccountAndTypeAndStatus(
                request.getAccountId(),
                request.getTransactionType(),
                TransactionStatus.COMPLETED
            );

            if (dailyTotal != null) {
                BigDecimal newTotal = dailyTotal.add(request.getAmount());
                // Assuming daily limit is $100,000
                if (newTotal.compareTo(new BigDecimal("100000")) > 0) {
                    errors.add("Transaction would exceed daily limit");
                }
            }

            // Check single transaction limit
            if (request.getAmount().compareTo(new BigDecimal("50000")) > 0) {
                errors.add("Single transaction amount exceeds limit");
            }
        }

        return errors;
    }
}
