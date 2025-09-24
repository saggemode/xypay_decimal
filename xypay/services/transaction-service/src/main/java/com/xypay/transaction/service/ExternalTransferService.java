package com.xypay.transaction.service;

import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.dto.ExternalTransferRequest;
import com.xypay.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ExternalTransferService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionValidationService validationService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Processes a SWIFT transfer
     */
    public Map<String, Object> processSwiftTransfer(ExternalTransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateExternalTransferRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create SWIFT transaction
        Transaction transaction = createExternalTransferTransaction(request, TransactionType.SWIFT_TRANSFER);
        transaction.setSwiftMessageId(request.getSwiftMessageId());
        transaction.setExternalSystem("SWIFT");
        transaction.setExternalReference(request.getExternalReference());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("SWIFT_TRANSFER_INITIATED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        result.put("swiftMessageId", transaction.getSwiftMessageId());
        result.put("status", transaction.getStatus());
        return result;
    }

    /**
     * Processes an ISO 20022 transfer
     */
    public Map<String, Object> processIso20022Transfer(ExternalTransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateExternalTransferRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create ISO 20022 transaction
        Transaction transaction = createExternalTransferTransaction(request, TransactionType.ISO_20022_TRANSFER);
        transaction.setIsoMessageId(request.getIsoMessageId());
        transaction.setExternalSystem("ISO_20022");
        transaction.setExternalReference(request.getExternalReference());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("ISO_20022_TRANSFER_INITIATED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        result.put("isoMessageId", transaction.getIsoMessageId());
        result.put("status", transaction.getStatus());
        return result;
    }

    /**
     * Processes an ACH transfer
     */
    public Map<String, Object> processAchTransfer(ExternalTransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateExternalTransferRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create ACH transaction
        Transaction transaction = createExternalTransferTransaction(request, TransactionType.ACH_TRANSFER);
        transaction.setExternalSystem("ACH");
        transaction.setExternalReference(request.getExternalReference());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("ACH_TRANSFER_INITIATED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        result.put("status", transaction.getStatus());
        return result;
    }

    /**
     * Processes a wire transfer
     */
    public Map<String, Object> processWireTransfer(ExternalTransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateExternalTransferRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create wire transfer transaction
        Transaction transaction = createExternalTransferTransaction(request, TransactionType.WIRE_TRANSFER);
        transaction.setExternalSystem("WIRE");
        transaction.setExternalReference(request.getExternalReference());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("WIRE_TRANSFER_INITIATED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        result.put("status", transaction.getStatus());
        return result;
    }

    /**
     * Processes a payment gateway transfer
     */
    public Map<String, Object> processPaymentGatewayTransfer(ExternalTransferRequest request) {
        // Validate the request
        List<String> errors = validationService.validateExternalTransferRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Create payment gateway transaction
        Transaction transaction = createExternalTransferTransaction(request, TransactionType.EXTERNAL_TRANSFER);
        transaction.setExternalSystem("PAYMENT_GATEWAY");
        transaction.setExternalReference(request.getExternalReference());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("PAYMENT_GATEWAY_TRANSFER_INITIATED", transaction);

        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", transaction.getId());
        result.put("status", transaction.getStatus());
        return result;
    }

    /**
     * Updates external transfer status
     */
    public Transaction updateExternalTransferStatus(UUID transactionId, TransactionStatus status, String externalReference) {
        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transaction.setStatus(status);
        transaction.setExternalReference(externalReference);
        transaction.setProcessedDate(LocalDateTime.now());

        transaction = transactionRepository.save(transaction);

        // Publish event
        publishExternalTransferEvent("EXTERNAL_TRANSFER_STATUS_UPDATED", transaction);

        return transaction;
    }

    /**
     * Gets external transfers by system
     */
    public List<Transaction> getExternalTransfersBySystem(String externalSystem) {
        return transactionRepository.findByExternalSystem(externalSystem);
    }

    /**
     * Gets external transfers by reference
     */
    public List<Transaction> getExternalTransfersByReference(String externalReference) {
        return transactionRepository.findByExternalReference(externalReference);
    }

    /**
     * Gets SWIFT transfers by message ID
     */
    public List<Transaction> getSwiftTransfersByMessageId(String swiftMessageId) {
        return transactionRepository.findBySwiftMessageId(swiftMessageId);
    }

    /**
     * Gets ISO 20022 transfers by message ID
     */
    public List<Transaction> getIso20022TransfersByMessageId(String isoMessageId) {
        return transactionRepository.findByIsoMessageId(isoMessageId);
    }

    /**
     * Creates an external transfer transaction
     */
    private Transaction createExternalTransferTransaction(ExternalTransferRequest request, TransactionType transactionType) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(request.getFromAccountId());
        transaction.setAmount(request.getAmount().negate()); // External transfers are debits
        transaction.setTransactionType(transactionType);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.getDescription());
        transaction.setTransactionReference(request.getReference());
        transaction.setChannel(request.getChannel());
        transaction.setDeviceFingerprint(request.getDeviceFingerprint());
        transaction.setIpAddress(request.getIpAddress());
        transaction.setLocation(request.getLocation());
        transaction.setCurrencyCode(request.getCurrencyCode());
        transaction.setExchangeRate(request.getExchangeRate());
        transaction.setBaseAmount(request.getAmount());
        transaction.setFeeAmount(request.getFeeAmount());
        transaction.setTaxAmount(request.getTaxAmount());
        transaction.setNetAmount(calculateNetAmount(request));
        transaction.setValueDate(request.getValueDate());
        transaction.setExpiryDate(request.getExpiryDate());
        transaction.setCreatedBy(request.getCreatedBy());
        transaction.setTransactionDate(LocalDateTime.now());

        return transaction;
    }

    /**
     * Calculates net amount for external transfer
     */
    private BigDecimal calculateNetAmount(ExternalTransferRequest request) {
        BigDecimal netAmount = request.getAmount();
        
        if (request.getFeeAmount() != null) {
            netAmount = netAmount.subtract(request.getFeeAmount());
        }
        
        if (request.getTaxAmount() != null) {
            netAmount = netAmount.subtract(request.getTaxAmount());
        }
        
        return netAmount;
    }

    /**
     * Publishes external transfer events
     */
    private void publishExternalTransferEvent(String eventType, Transaction transaction) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("transaction", transaction);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "transaction-service");

            kafkaTemplate.send("external-transfer-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish external transfer event: " + e.getMessage());
        }
    }
}
