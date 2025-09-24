package com.xypay.transaction.service;

import com.xypay.transaction.domain.ReconciliationRecord;
import com.xypay.transaction.domain.ReconciliationStatus;
import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.dto.ReconciliationRequest;
import com.xypay.transaction.repository.ReconciliationRecordRepository;
import com.xypay.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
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
public class ReconciliationService {

    @Autowired
    private ReconciliationRecordRepository reconciliationRecordRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionValidationService validationService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Creates a reconciliation record
     */
    public ReconciliationRecord createReconciliationRecord(ReconciliationRequest request) {
        // Validate the request
        List<String> errors = validationService.validateReconciliationRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        // Get the transaction
        Transaction transaction = transactionRepository.findById(request.getTransactionId())
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        ReconciliationRecord record = new ReconciliationRecord();
        record.setTransactionId(request.getTransactionId());
        record.setReconciliationReference(request.getReconciliationReference());
        record.setExternalReference(request.getExternalReference());
        record.setExternalSystem(request.getExternalSystem());
        record.setAmount(request.getAmount());
        record.setCurrencyCode(request.getCurrencyCode());
        record.setReconciliationDate(request.getReconciliationDate() != null ? request.getReconciliationDate() : LocalDateTime.now());
        record.setValueDate(request.getValueDate());
        record.setDescription(request.getDescription());
        record.setVarianceAmount(request.getVarianceAmount());
        record.setVarianceReason(request.getVarianceReason());
        record.setGlAccountCode(request.getGlAccountCode());
        record.setReconciledBy(request.getReconciledBy());
        record.setApprovedBy(request.getApprovedBy());
        record.setNotes(request.getNotes());

        // Calculate variance if not provided
        if (record.getVarianceAmount() == null && record.getAmount() != null) {
            BigDecimal variance = record.getAmount().subtract(transaction.getAmount());
            record.setVarianceAmount(variance);
        }

        // Set status based on variance
        if (record.getVarianceAmount() != null && record.getVarianceAmount().compareTo(BigDecimal.ZERO) != 0) {
            record.setStatus(ReconciliationStatus.UNMATCHED);
        } else {
            record.setStatus(ReconciliationStatus.MATCHED);
        }

        record = reconciliationRecordRepository.save(record);

        // Update transaction reconciliation status
        transaction.setReconciliationStatus(record.getStatus().name());
        transaction.setReconciliationDate(record.getReconciliationDate());
        transaction.setReconciliationReference(record.getReconciliationReference());
        transactionRepository.save(transaction);

        // Publish event
        publishReconciliationEvent("RECONCILIATION_CREATED", record, transaction);

        return record;
    }

    /**
     * Updates a reconciliation record
     */
    public ReconciliationRecord updateReconciliationRecord(UUID recordId, ReconciliationRequest request) {
        ReconciliationRecord record = reconciliationRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Reconciliation record not found"));

        // Validate the request
        List<String> errors = validationService.validateReconciliationRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        record.setExternalReference(request.getExternalReference());
        record.setExternalSystem(request.getExternalSystem());
        record.setAmount(request.getAmount());
        record.setCurrencyCode(request.getCurrencyCode());
        record.setReconciliationDate(request.getReconciliationDate());
        record.setValueDate(request.getValueDate());
        record.setDescription(request.getDescription());
        record.setVarianceAmount(request.getVarianceAmount());
        record.setVarianceReason(request.getVarianceReason());
        record.setGlAccountCode(request.getGlAccountCode());
        record.setReconciledBy(request.getReconciledBy());
        record.setApprovedBy(request.getApprovedBy());
        record.setNotes(request.getNotes());

        // Recalculate variance if amount changed
        if (request.getAmount() != null) {
            Transaction transaction = transactionRepository.findById(record.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
            BigDecimal variance = request.getAmount().subtract(transaction.getAmount());
            record.setVarianceAmount(variance);
        }

        // Update status based on variance
        if (record.getVarianceAmount() != null && record.getVarianceAmount().compareTo(BigDecimal.ZERO) != 0) {
            record.setStatus(ReconciliationStatus.UNMATCHED);
        } else {
            record.setStatus(ReconciliationStatus.MATCHED);
        }

        record = reconciliationRecordRepository.save(record);

        // Update transaction reconciliation status
        Transaction transaction = transactionRepository.findById(record.getTransactionId())
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setReconciliationStatus(record.getStatus().name());
        transaction.setReconciliationDate(record.getReconciliationDate());
        transactionRepository.save(transaction);

        // Publish event
        publishReconciliationEvent("RECONCILIATION_UPDATED", record, transaction);

        return record;
    }

    /**
     * Approves a reconciliation record
     */
    public ReconciliationRecord approveReconciliationRecord(UUID recordId, String approvedBy) {
        ReconciliationRecord record = reconciliationRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Reconciliation record not found"));

        record.setStatus(ReconciliationStatus.APPROVED);
        record.setApprovedBy(approvedBy);
        record.setApprovalDate(LocalDateTime.now());

        record = reconciliationRecordRepository.save(record);

        // Update transaction reconciliation status
        Transaction transaction = transactionRepository.findById(record.getTransactionId())
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setReconciliationStatus("RECONCILED");
        transactionRepository.save(transaction);

        // Publish event
        publishReconciliationEvent("RECONCILIATION_APPROVED", record, transaction);

        return record;
    }

    /**
     * Rejects a reconciliation record
     */
    public ReconciliationRecord rejectReconciliationRecord(UUID recordId, String rejectedBy, String reason) {
        ReconciliationRecord record = reconciliationRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Reconciliation record not found"));

        record.setStatus(ReconciliationStatus.REJECTED);
        record.setApprovedBy(rejectedBy);
        record.setApprovalDate(LocalDateTime.now());
        record.setNotes(record.getNotes() + "\nRejection reason: " + reason);

        record = reconciliationRecordRepository.save(record);

        // Update transaction reconciliation status
        Transaction transaction = transactionRepository.findById(record.getTransactionId())
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setReconciliationStatus("UNRECONCILED");
        transactionRepository.save(transaction);

        // Publish event
        publishReconciliationEvent("RECONCILIATION_REJECTED", record, transaction);

        return record;
    }

    /**
     * Gets reconciliation records for a transaction
     */
    public List<ReconciliationRecord> getTransactionReconciliationRecords(UUID transactionId) {
        return reconciliationRecordRepository.findByTransactionId(transactionId);
    }

    /**
     * Gets reconciliation records by reference
     */
    public List<ReconciliationRecord> getReconciliationRecordsByReference(String reconciliationReference) {
        return reconciliationRecordRepository.findByReconciliationReference(reconciliationReference);
    }

    /**
     * Gets unreconciled transactions
     */
    public List<Transaction> getUnreconciledTransactions() {
        return transactionRepository.findUnreconciledTransactions();
    }

    /**
     * Gets variance records
     */
    public List<ReconciliationRecord> getVarianceRecords() {
        return reconciliationRecordRepository.findVarianceRecords();
    }

    /**
     * Gets pending reconciliations
     */
    public List<ReconciliationRecord> getPendingReconciliations() {
        return reconciliationRecordRepository.findPendingReconciliations();
    }

    /**
     * Gets disputed records
     */
    public List<ReconciliationRecord> getDisputedRecords() {
        return reconciliationRecordRepository.findDisputedRecords();
    }

    /**
     * Posts transactions to general ledger
     */
    public void postTransactionsToGL() {
        List<Transaction> transactions = transactionRepository.findTransactionsPendingGlPosting();
        
        for (Transaction transaction : transactions) {
            try {
                postTransactionToGL(transaction);
            } catch (Exception e) {
                // Log error but continue with other transactions
                System.err.println("Failed to post transaction " + transaction.getId() + " to GL: " + e.getMessage());
            }
        }
    }

    /**
     * Posts a single transaction to general ledger
     */
    private void postTransactionToGL(Transaction transaction) {
        // Simulate GL posting logic
        String glAccountCode = determineGLAccountCode(transaction);
        
        transaction.setGlAccountCode(glAccountCode);
        transaction.setGlPostingStatus("POSTED");
        transaction.setGlPostingDate(LocalDateTime.now());
        
        transactionRepository.save(transaction);

        // Publish event
        publishReconciliationEvent("GL_POSTING_COMPLETED", null, transaction);
    }

    /**
     * Determines GL account code for a transaction
     */
    private String determineGLAccountCode(Transaction transaction) {
        // This is a simplified logic - in reality, this would be more complex
        switch (transaction.getTransactionType()) {
            case DEPOSIT:
                return "1000"; // Cash account
            case WITHDRAWAL:
                return "1000"; // Cash account
            case INTERNAL_TRANSFER:
            case EXTERNAL_TRANSFER:
                return "2000"; // Transfer account
            case FEE:
                return "3000"; // Fee income account
            case INTEREST:
                return "4000"; // Interest income account
            default:
                return "9999"; // Other account
        }
    }

    /**
     * Scheduled method to process reconciliations
     * Runs every hour
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    public void processReconciliations() {
        // Process pending reconciliations
        List<ReconciliationRecord> pendingRecords = reconciliationRecordRepository.findPendingReconciliations();
        
        for (ReconciliationRecord record : pendingRecords) {
            try {
                processReconciliationRecord(record);
            } catch (Exception e) {
                System.err.println("Failed to process reconciliation record " + record.getId() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Processes a single reconciliation record
     */
    private void processReconciliationRecord(ReconciliationRecord record) {
        // Auto-approve matched records
        if (ReconciliationStatus.MATCHED.equals(record.getStatus())) {
            record.setStatus(ReconciliationStatus.APPROVED);
            record.setApprovalDate(LocalDateTime.now());
            reconciliationRecordRepository.save(record);

            // Update transaction
            Transaction transaction = transactionRepository.findById(record.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
            transaction.setReconciliationStatus("RECONCILED");
            transactionRepository.save(transaction);
        }
    }

    /**
     * Publishes reconciliation events
     */
    private void publishReconciliationEvent(String eventType, ReconciliationRecord record, Transaction transaction) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("reconciliationRecord", record);
            event.put("transaction", transaction);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "transaction-service");

            kafkaTemplate.send("reconciliation-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish reconciliation event: " + e.getMessage());
        }
    }
}
