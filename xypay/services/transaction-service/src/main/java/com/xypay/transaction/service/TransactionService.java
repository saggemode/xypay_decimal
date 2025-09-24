package com.xypay.transaction.service;

import com.xypay.transaction.dto.*;
import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.repository.TransactionRepository;
import com.xypay.transaction.domain.StandingInstruction;
import com.xypay.transaction.domain.ReconciliationRecord;
import com.xypay.transaction.domain.TransactionChannel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionValidationService validationService;

    @Autowired
    private StandingInstructionService standingInstructionService;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private ExternalTransferService externalTransferService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> processTransfer(TransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateInternalTransferRequest(convertToInternalTransferRequest(request));
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create debit transaction
        Transaction debitTransaction = createTransaction(
            request.getFromAccountId(),
            request.getToAccountId(),
            request.getAmount().negate(),
            TransactionType.TRANSFER_DEBIT,
            request.getDescription(),
            request.getReference(),
            request.getChannel().name(),
            request.getDeviceFingerprint(),
            request.getIpAddress(),
            request.getLocation(),
            request.getCurrencyCode(),
            request.getFeeAmount(),
            request.getTaxAmount(),
            request.getCreatedBy()
        );

        // Create credit transaction
        Transaction creditTransaction = createTransaction(
            request.getToAccountId(),
            request.getFromAccountId(),
            request.getAmount(),
            TransactionType.TRANSFER_CREDIT,
            request.getDescription(),
            request.getReference(),
            request.getChannel().name(),
            request.getDeviceFingerprint(),
            request.getIpAddress(),
            request.getLocation(),
            request.getCurrencyCode(),
            request.getFeeAmount(),
            request.getTaxAmount(),
            request.getCreatedBy()
        );

        // Save transactions first to generate IDs
        debitTransaction = transactionRepository.save(debitTransaction);
        creditTransaction = transactionRepository.save(creditTransaction);
        
        // Now we can link transactions using their IDs
        debitTransaction.setParentTransactionId(debitTransaction.getId());
        creditTransaction.setParentTransactionId(debitTransaction.getId());

        // Update the transactions with parent IDs
        debitTransaction = transactionRepository.save(debitTransaction);
        creditTransaction = transactionRepository.save(creditTransaction);

        // Publish transfer event
        publishTransactionEvent("TRANSFER_PROCESSED", debitTransaction, creditTransaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", debitTransaction.getId());
        result.put("debitTransactionId", debitTransaction.getId());
        result.put("creditTransactionId", creditTransaction.getId());
        return result;
    }

    public Map<String, Object> processDeposit(TransactionCreateRequest request) {
        // Validate the request
        List<String> errors = validationService.validateTransactionCreateRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Check for duplicate transactions
        List<String> duplicateErrors = validationService.validateDuplicateTransaction(request);
        if (!duplicateErrors.isEmpty()) {
            throw new RuntimeException("Duplicate transaction detected: " + String.join(", ", duplicateErrors));
        }

        // Check transaction limits
        List<String> limitErrors = validationService.validateTransactionLimits(request);
        if (!limitErrors.isEmpty()) {
            throw new RuntimeException("Transaction limit exceeded: " + String.join(", ", limitErrors));
        }

        Transaction transaction = createTransaction(
            request.getAccountId(),
            null,
            request.getAmount(),
            request.getTransactionType(),
            request.getDescription(),
            request.getReference(),
            request.getChannel().name(),
            request.getDeviceFingerprint(),
            request.getIpAddress(),
            request.getLocation(),
            request.getCurrencyCode(),
            request.getFeeAmount(),
            request.getTaxAmount(),
            request.getCreatedBy()
        );

        transaction = transactionRepository.save(transaction);
        publishTransactionEvent("DEPOSIT_PROCESSED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        return result;
    }

    public Map<String, Object> processWithdrawal(TransactionCreateRequest request) {
        // Validate the request
        List<String> errors = validationService.validateTransactionCreateRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Check for duplicate transactions
        List<String> duplicateErrors = validationService.validateDuplicateTransaction(request);
        if (!duplicateErrors.isEmpty()) {
            throw new RuntimeException("Duplicate transaction detected: " + String.join(", ", duplicateErrors));
        }

        // Check transaction limits
        List<String> limitErrors = validationService.validateTransactionLimits(request);
        if (!limitErrors.isEmpty()) {
            throw new RuntimeException("Transaction limit exceeded: " + String.join(", ", limitErrors));
        }

        Transaction transaction = createTransaction(
            request.getAccountId(),
            null,
            request.getAmount().negate(), // Withdrawal is negative
            request.getTransactionType(),
            request.getDescription(),
            request.getReference(),
            request.getChannel().name(),
            request.getDeviceFingerprint(),
            request.getIpAddress(),
            request.getLocation(),
            request.getCurrencyCode(),
            request.getFeeAmount(),
            request.getTaxAmount(),
            request.getCreatedBy()
        );

        transaction = transactionRepository.save(transaction);
        publishTransactionEvent("WITHDRAWAL_PROCESSED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        return result;
    }

    public Transaction getTransaction(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    public List<Transaction> getAccountTransactions(UUID accountId) {
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);
    }

    public Map<String, Object> reverseTransaction(UUID transactionId) {
        Transaction originalTransaction = getTransaction(transactionId);
        
        // Validate reversal
        List<String> errors = validationService.validateTransactionReversal(originalTransaction);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Cannot reverse transaction: " + String.join(", ", errors));
        }

        // Create reversal transaction
        Transaction reversalTransaction = createTransaction(
            originalTransaction.getAccountId(),
            originalTransaction.getCounterpartAccountId(),
            originalTransaction.getAmount().negate(),
            TransactionType.REVERSAL,
            "Reversal of transaction: " + originalTransaction.getTransactionReference(),
            "REV_" + originalTransaction.getTransactionReference(),
            originalTransaction.getChannel().name(),
            originalTransaction.getDeviceFingerprint(),
            originalTransaction.getIpAddress(),
            originalTransaction.getLocation(),
            originalTransaction.getCurrencyCode(),
            originalTransaction.getFeeAmount(),
            originalTransaction.getTaxAmount(),
            "SYSTEM"
        );

        reversalTransaction.setParentTransactionId(originalTransaction.getId());
        reversalTransaction = transactionRepository.save(reversalTransaction);

        // Update original transaction status
        originalTransaction.setStatus(TransactionStatus.REVERSED);
        transactionRepository.save(originalTransaction);

        publishTransactionEvent("TRANSACTION_REVERSED", reversalTransaction);

        Map<String, Object> result = new HashMap<>();
        result.put("reversalTransactionId", reversalTransaction.getId());
        return result;
    }

    private Transaction createTransaction(UUID accountId, UUID counterpartAccountId, BigDecimal amount, 
                                        TransactionType type, String description, String reference, 
                                        String channel, String deviceFingerprint, String ipAddress, 
                                        String location, String currencyCode, BigDecimal feeAmount, 
                                        BigDecimal taxAmount, String createdBy) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setCounterpartAccountId(counterpartAccountId);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setDescription(description);
        transaction.setTransactionReference(reference != null ? reference : generateTransactionReference());
        transaction.setChannel(TransactionChannel.valueOf(channel));
        transaction.setDeviceFingerprint(deviceFingerprint);
        transaction.setIpAddress(ipAddress);
        transaction.setLocation(location);
        transaction.setCurrencyCode(currencyCode);
        transaction.setFeeAmount(feeAmount);
        transaction.setTaxAmount(taxAmount);
        transaction.setNetAmount(calculateNetAmount(amount, feeAmount, taxAmount));
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setValueDate(LocalDateTime.now());
        transaction.setProcessedDate(LocalDateTime.now());
        transaction.setCreatedBy(createdBy);
        return transaction;
    }

    // New methods for enhanced functionality

    /**
     * Processes an internal transfer
     */
    public Map<String, Object> processInternalTransfer(InternalTransferRequest request) {
        return processTransfer(convertToTransferRequest(request));
    }

    /**
     * Processes an external transfer
     */
    public Map<String, Object> processExternalTransfer(ExternalTransferRequest request) {
        switch (request.getChannel().name()) {
            case "SWIFT":
                return externalTransferService.processSwiftTransfer(request);
            case "ISO_20022":
                return externalTransferService.processIso20022Transfer(request);
            case "ACH":
                return externalTransferService.processAchTransfer(request);
            case "WIRE":
                return externalTransferService.processWireTransfer(request);
            case "PAYMENT_GATEWAY":
                return externalTransferService.processPaymentGatewayTransfer(request);
            default:
                throw new RuntimeException("Unsupported external transfer channel: " + request.getChannel());
        }
    }

    /**
     * Creates a standing instruction
     */
    public StandingInstruction createStandingInstruction(StandingInstructionRequest request) {
        return standingInstructionService.createStandingInstruction(request);
    }

    /**
     * Creates a reconciliation record
     */
    public ReconciliationRecord createReconciliationRecord(ReconciliationRequest request) {
        return reconciliationService.createReconciliationRecord(request);
    }

    /**
     * Gets transactions by date range
     */
    public List<Transaction> getTransactionsByDateRange(UUID accountId, LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findByAccountIdAndDateRange(accountId, startDate, endDate);
    }

    /**
     * Gets transactions by type
     */
    public List<Transaction> getTransactionsByType(UUID accountId, TransactionType transactionType) {
        return transactionRepository.findByAccountIdAndTransactionType(accountId, transactionType);
    }

    /**
     * Gets transactions by status
     */
    public List<Transaction> getTransactionsByStatus(UUID accountId, TransactionStatus status) {
        return transactionRepository.findByAccountIdAndStatus(accountId, status);
    }

    /**
     * Gets unreconciled transactions
     */
    public List<Transaction> getUnreconciledTransactions() {
        return reconciliationService.getUnreconciledTransactions();
    }

    /**
     * Gets variance records
     */
    public List<ReconciliationRecord> getVarianceRecords() {
        return reconciliationService.getVarianceRecords();
    }

    /**
     * Calculates net amount
     */
    private BigDecimal calculateNetAmount(BigDecimal amount, BigDecimal feeAmount, BigDecimal taxAmount) {
        BigDecimal netAmount = amount;
        if (feeAmount != null) {
            netAmount = netAmount.subtract(feeAmount);
        }
        if (taxAmount != null) {
            netAmount = netAmount.subtract(taxAmount);
        }
        return netAmount;
    }

    private String generateTransactionReference() {
        return "TXN_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private void publishTransactionEvent(String eventType, Transaction... transactions) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("transactions", Arrays.asList(transactions));
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "transaction-service");

            kafkaTemplate.send("transaction-events", event);
        } catch (Exception e) {
            // Log error but don't fail the transaction
            System.err.println("Failed to publish transaction event: " + e.getMessage());
        }
    }

    /**
     * Converts TransferRequest to InternalTransferRequest
     */
    private InternalTransferRequest convertToInternalTransferRequest(TransferRequest request) {
        InternalTransferRequest internalRequest = new InternalTransferRequest();
        internalRequest.setFromAccountId(request.getFromAccountId());
        internalRequest.setToAccountId(request.getToAccountId());
        internalRequest.setAmount(request.getAmount());
        internalRequest.setDescription(request.getDescription());
        internalRequest.setReference(request.getReference());
        internalRequest.setChannel(request.getChannel());
        internalRequest.setDeviceFingerprint(request.getDeviceFingerprint());
        internalRequest.setIpAddress(request.getIpAddress());
        internalRequest.setLocation(request.getLocation());
        internalRequest.setCurrencyCode(request.getCurrencyCode());
        internalRequest.setFeeAmount(request.getFeeAmount());
        internalRequest.setTaxAmount(request.getTaxAmount());
        internalRequest.setCreatedBy(request.getCreatedBy());
        internalRequest.setMetadata(request.getMetadata());
        return internalRequest;
    }

    /**
     * Converts InternalTransferRequest to TransferRequest
     */
    private TransferRequest convertToTransferRequest(InternalTransferRequest request) {
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountId(request.getFromAccountId());
        transferRequest.setToAccountId(request.getToAccountId());
        transferRequest.setAmount(request.getAmount());
        transferRequest.setDescription(request.getDescription());
        transferRequest.setReference(request.getReference());
        transferRequest.setChannel(request.getChannel());
        transferRequest.setDeviceFingerprint(request.getDeviceFingerprint());
        transferRequest.setIpAddress(request.getIpAddress());
        transferRequest.setLocation(request.getLocation());
        transferRequest.setCurrencyCode(request.getCurrencyCode());
        transferRequest.setFeeAmount(request.getFeeAmount());
        transferRequest.setTaxAmount(request.getTaxAmount());
        transferRequest.setCreatedBy(request.getCreatedBy());
        transferRequest.setMetadata(request.getMetadata());
        return transferRequest;
    }
}
