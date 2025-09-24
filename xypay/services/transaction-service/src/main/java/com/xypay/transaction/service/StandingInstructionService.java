package com.xypay.transaction.service;

import com.xypay.transaction.domain.StandingInstruction;
import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.domain.StandingInstructionStatus;
import com.xypay.transaction.domain.TransactionChannel;
import com.xypay.transaction.dto.StandingInstructionRequest;
import com.xypay.transaction.repository.StandingInstructionRepository;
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
public class StandingInstructionService {

    @Autowired
    private StandingInstructionRepository standingInstructionRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionValidationService validationService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Creates a new standing instruction
     */
    public StandingInstruction createStandingInstruction(StandingInstructionRequest request) {
        // Validate the request
        List<String> errors = validationService.validateStandingInstructionRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        StandingInstruction instruction = new StandingInstruction();
        instruction.setAccountId(request.getAccountId());
        instruction.setCounterpartAccountId(request.getCounterpartAccountId());
        instruction.setAmount(request.getAmount());
        instruction.setTransactionType(request.getTransactionType());
        instruction.setFrequency(request.getFrequency());
        instruction.setDescription(request.getDescription());
        instruction.setReference(request.getReference());
        instruction.setStartDate(request.getStartDate());
        instruction.setEndDate(request.getEndDate());
        instruction.setMaxExecutions(request.getMaxExecutions());
        instruction.setCurrencyCode(request.getCurrencyCode());
        instruction.setFeeAmount(request.getFeeAmount());
        instruction.setChannel(request.getChannel().name());
        instruction.setCreatedBy(request.getCreatedBy());
        instruction.setNextExecutionDate(request.getStartDate());

        instruction = standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_CREATED", instruction);

        return instruction;
    }

    /**
     * Updates an existing standing instruction
     */
    public StandingInstruction updateStandingInstruction(UUID instructionId, StandingInstructionRequest request) {
        StandingInstruction instruction = standingInstructionRepository.findById(instructionId)
            .orElseThrow(() -> new RuntimeException("Standing instruction not found"));

        // Validate the request
        List<String> errors = validationService.validateStandingInstructionRequest(request);
        if (!errors.isEmpty()) {
            throw new RuntimeException("Validation failed: " + String.join(", ", errors));
        }

        instruction.setAmount(request.getAmount());
        instruction.setDescription(request.getDescription());
        instruction.setReference(request.getReference());
        instruction.setEndDate(request.getEndDate());
        instruction.setMaxExecutions(request.getMaxExecutions());
        instruction.setFeeAmount(request.getFeeAmount());
        instruction.setUpdatedBy(request.getCreatedBy());

        instruction = standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_UPDATED", instruction);

        return instruction;
    }

    /**
     * Cancels a standing instruction
     */
    public StandingInstruction cancelStandingInstruction(UUID instructionId, String cancelledBy) {
        StandingInstruction instruction = standingInstructionRepository.findById(instructionId)
            .orElseThrow(() -> new RuntimeException("Standing instruction not found"));

        instruction.setStatus(StandingInstructionStatus.CANCELLED);
        instruction.setUpdatedBy(cancelledBy);

        instruction = standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_CANCELLED", instruction);

        return instruction;
    }

    /**
     * Suspends a standing instruction
     */
    public StandingInstruction suspendStandingInstruction(UUID instructionId, String suspendedBy) {
        StandingInstruction instruction = standingInstructionRepository.findById(instructionId)
            .orElseThrow(() -> new RuntimeException("Standing instruction not found"));

        instruction.setStatus(StandingInstructionStatus.SUSPENDED);
        instruction.setUpdatedBy(suspendedBy);

        instruction = standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_SUSPENDED", instruction);

        return instruction;
    }

    /**
     * Reactivates a standing instruction
     */
    public StandingInstruction reactivateStandingInstruction(UUID instructionId, String reactivatedBy) {
        StandingInstruction instruction = standingInstructionRepository.findById(instructionId)
            .orElseThrow(() -> new RuntimeException("Standing instruction not found"));

        instruction.setStatus(StandingInstructionStatus.ACTIVE);
        instruction.setUpdatedBy(reactivatedBy);

        instruction = standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_REACTIVATED", instruction);

        return instruction;
    }

    /**
     * Gets standing instructions for an account
     */
    public List<StandingInstruction> getAccountStandingInstructions(UUID accountId) {
        return standingInstructionRepository.findByAccountIdOrderByNextExecutionDateAsc(accountId);
    }

    /**
     * Gets active standing instructions for an account
     */
    public List<StandingInstruction> getActiveAccountStandingInstructions(UUID accountId) {
        return standingInstructionRepository.findActiveInstructionsByAccount(accountId);
    }

    /**
     * Gets a standing instruction by ID
     */
    public StandingInstruction getStandingInstruction(UUID instructionId) {
        return standingInstructionRepository.findById(instructionId)
            .orElseThrow(() -> new RuntimeException("Standing instruction not found"));
    }

    /**
     * Scheduled method to execute standing instructions
     * Runs every minute
     */
    @Scheduled(fixedRate = 60000) // Every minute
    public void executeStandingInstructions() {
        LocalDateTime currentTime = LocalDateTime.now();
        List<StandingInstruction> instructions = standingInstructionRepository.findActiveInstructionsForExecution(currentTime);

        for (StandingInstruction instruction : instructions) {
            try {
                executeStandingInstruction(instruction);
            } catch (Exception e) {
                // Log error but continue with other instructions
                System.err.println("Failed to execute standing instruction " + instruction.getId() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Executes a single standing instruction
     */
    private void executeStandingInstruction(StandingInstruction instruction) {
        // Check if instruction has reached max executions
        if (instruction.getMaxExecutions() != null && 
            instruction.getExecutionCount() >= instruction.getMaxExecutions()) {
            instruction.setStatus(StandingInstructionStatus.EXPIRED);
            standingInstructionRepository.save(instruction);
            return;
        }

        // Check if instruction has expired
        if (instruction.getEndDate() != null && instruction.getEndDate().isBefore(LocalDateTime.now())) {
            instruction.setStatus(StandingInstructionStatus.EXPIRED);
            standingInstructionRepository.save(instruction);
            return;
        }

        // Create transaction
        Transaction transaction = createTransactionFromInstruction(instruction);
        transaction = transactionRepository.save(transaction);

        // Update instruction
        instruction.setExecutionCount(instruction.getExecutionCount() + 1);
        instruction.setLastExecutionDate(LocalDateTime.now());
        instruction.setNextExecutionDate(calculateNextExecutionDate(instruction));
        standingInstructionRepository.save(instruction);

        // Publish event
        publishStandingInstructionEvent("STANDING_INSTRUCTION_EXECUTED", instruction, transaction);
    }

    /**
     * Creates a transaction from a standing instruction
     */
    private Transaction createTransactionFromInstruction(StandingInstruction instruction) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(instruction.getAccountId());
        transaction.setCounterpartAccountId(instruction.getCounterpartAccountId());
        transaction.setAmount(instruction.getAmount());
        transaction.setTransactionType(instruction.getTransactionType());
        transaction.setStatus(TransactionStatus.SCHEDULED);
        transaction.setDescription(instruction.getDescription());
        transaction.setTransactionReference(instruction.getReference());
        transaction.setChannel(TransactionChannel.valueOf(instruction.getChannel()));
        transaction.setCurrencyCode(instruction.getCurrencyCode());
        transaction.setFeeAmount(instruction.getFeeAmount());
        transaction.setStandingInstructionId(instruction.getId());
        transaction.setScheduledDate(instruction.getNextExecutionDate());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setValueDate(instruction.getNextExecutionDate());
        transaction.setCreatedBy(instruction.getCreatedBy());

        return transaction;
    }

    /**
     * Calculates the next execution date based on frequency
     */
    private LocalDateTime calculateNextExecutionDate(StandingInstruction instruction) {
        LocalDateTime currentDate = instruction.getNextExecutionDate();
        
        switch (instruction.getFrequency()) {
            case DAILY:
                return currentDate.plusDays(1);
            case WEEKLY:
                return currentDate.plusWeeks(1);
            case MONTHLY:
                return currentDate.plusMonths(1);
            case QUARTERLY:
                return currentDate.plusMonths(3);
            case YEARLY:
                return currentDate.plusYears(1);
            default:
                return currentDate.plusDays(1);
        }
    }

    /**
     * Publishes standing instruction events
     */
    private void publishStandingInstructionEvent(String eventType, StandingInstruction instruction, Transaction... transactions) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("standingInstruction", instruction);
            event.put("transactions", List.of(transactions));
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "transaction-service");

            kafkaTemplate.send("standing-instruction-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish standing instruction event: " + e.getMessage());
        }
    }
}
