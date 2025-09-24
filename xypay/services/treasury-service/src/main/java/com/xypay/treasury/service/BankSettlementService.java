package com.xypay.treasury.service;

import com.xypay.treasury.domain.BankSettlement;
import com.xypay.treasury.dto.BankSettlementRequest;
import com.xypay.treasury.repository.BankSettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class BankSettlementService {

    @Autowired
    private BankSettlementRepository bankSettlementRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createSettlement(BankSettlementRequest request) {
        BankSettlement settlement = new BankSettlement();
        settlement.setSettlementReference(generateSettlementReference(request.getSettlementType()));
        settlement.setSettlementType(request.getSettlementType());
        settlement.setCurrency(request.getCurrency());
        settlement.setAmount(request.getAmount());
        settlement.setSourceBankCode(request.getSourceBankCode());
        settlement.setSourceBankName(request.getSourceBankName());
        settlement.setSourceAccountNumber(request.getSourceAccountNumber());
        settlement.setDestinationBankCode(request.getDestinationBankCode());
        settlement.setDestinationBankName(request.getDestinationBankName());
        settlement.setDestinationAccountNumber(request.getDestinationAccountNumber());
        settlement.setBeneficiaryName(request.getBeneficiaryName());
        settlement.setBeneficiaryAddress(request.getBeneficiaryAddress());
        settlement.setPaymentPurpose(request.getPaymentPurpose());
        settlement.setValueDate(request.getValueDate());
        settlement.setPriority(request.getPriority());
        settlement.setCreatedBy(request.getCreatedBy());
        settlement.setExchangeRate(request.getExchangeRate());
        settlement.setOriginalCurrency(request.getOriginalCurrency());
        settlement.setOriginalAmount(request.getOriginalAmount());
        settlement.setStatus("INITIATED");

        settlement = bankSettlementRepository.save(settlement);

        // Publish settlement event
        publishSettlementEvent("SETTLEMENT_CREATED", settlement);

        Map<String, Object> result = new HashMap<>();
        result.put("settlementId", settlement.getId());
        result.put("settlementReference", settlement.getSettlementReference());
        result.put("status", "initiated");
        return result;
    }

    public Map<String, Object> processSettlement(UUID settlementId, String processedBy) {
        BankSettlement settlement = bankSettlementRepository.findById(settlementId)
            .orElseThrow(() -> new RuntimeException("Settlement not found"));

        // Simulate settlement processing based on type
        String status = processSettlementByType(settlement);
        settlement.setStatus(status);
        settlement.setSettlementDate(LocalDate.now());
        settlement.setApprovedBy(processedBy);
        settlement.setApprovalDate(LocalDateTime.now());

        // Generate appropriate reference numbers
        generateSettlementReferences(settlement);

        settlement = bankSettlementRepository.save(settlement);

        // Publish processing event
        publishSettlementEvent("SETTLEMENT_PROCESSED", settlement);

        Map<String, Object> result = new HashMap<>();
        result.put("settlementId", settlementId);
        result.put("status", status);
        result.put("settlementDate", settlement.getSettlementDate());
        return result;
    }

    public List<BankSettlement> getSettlementsByStatus(String status) {
        return bankSettlementRepository.findByStatus(status);
    }

    public List<BankSettlement> getSettlementsByTypeAndStatus(String settlementType, String status) {
        return bankSettlementRepository.findBySettlementTypeAndStatus(settlementType, status);
    }

    public Map<String, Object> getSettlementSummary(String currency, LocalDate startDate, LocalDate endDate) {
        List<BankSettlement> settlements = bankSettlementRepository.findByCurrencyAndValueDateBetween(currency, startDate, endDate);
        
        BigDecimal totalAmount = settlements.stream()
            .map(BankSettlement::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Long> statusCounts = new HashMap<>();
        Map<String, Long> typeCounts = new HashMap<>();
        
        for (BankSettlement settlement : settlements) {
            statusCounts.merge(settlement.getStatus(), 1L, Long::sum);
            typeCounts.merge(settlement.getSettlementType(), 1L, Long::sum);
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("currency", currency);
        summary.put("period", startDate + " to " + endDate);
        summary.put("totalAmount", totalAmount);
        summary.put("settlementCount", settlements.size());
        summary.put("statusBreakdown", statusCounts);
        summary.put("typeBreakdown", typeCounts);
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }

    public Map<String, Object> getPendingSettlements() {
        List<BankSettlement> pendingSettlements = bankSettlementRepository.getPendingSettlementsByDate("PENDING", LocalDate.now());
        
        Map<String, Object> result = new HashMap<>();
        result.put("pendingCount", pendingSettlements.size());
        result.put("settlements", pendingSettlements);
        result.put("generatedAt", LocalDateTime.now());
        
        return result;
    }

    private String generateSettlementReference(String settlementType) {
        String prefix = switch (settlementType) {
            case "SWIFT" -> "SW";
            case "ACH" -> "ACH";
            case "RTGS" -> "RT";
            case "FEDWIRE" -> "FW";
            case "SEPA" -> "SP";
            default -> "ST";
        };
        return prefix + "-" + System.currentTimeMillis();
    }

    private String processSettlementByType(BankSettlement settlement) {
        return switch (settlement.getSettlementType()) {
            case "SWIFT" -> processSWIFTSettlement(settlement);
            case "ACH" -> processACHSettlement(settlement);
            case "RTGS" -> processRTGSSettlement(settlement);
            case "FEDWIRE" -> processFedwireSettlement(settlement);
            case "SEPA" -> processSEPASettlement(settlement);
            default -> "FAILED";
        };
    }

    private String processSWIFTSettlement(BankSettlement settlement) {
        // Simulate SWIFT processing
        settlement.setSwiftMessageId("SW" + System.currentTimeMillis());
        return "SETTLED";
    }

    private String processACHSettlement(BankSettlement settlement) {
        // Simulate ACH processing
        settlement.setAchTraceNumber("ACH" + System.currentTimeMillis());
        return "SETTLED";
    }

    private String processRTGSSettlement(BankSettlement settlement) {
        // Simulate RTGS processing
        return "SETTLED";
    }

    private String processFedwireSettlement(BankSettlement settlement) {
        // Simulate Fedwire processing
        return "SETTLED";
    }

    private String processSEPASettlement(BankSettlement settlement) {
        // Simulate SEPA processing
        return "SETTLED";
    }

    private void generateSettlementReferences(BankSettlement settlement) {
        switch (settlement.getSettlementType()) {
            case "SWIFT" -> settlement.setSwiftMessageId("SW" + System.currentTimeMillis());
            case "ACH" -> settlement.setAchTraceNumber("ACH" + System.currentTimeMillis());
        }
    }

    private void publishSettlementEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "bank-settlement-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish settlement event: " + e.getMessage());
        }
    }
}
