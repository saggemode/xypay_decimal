package com.xypay.treasury.service;

import com.xypay.treasury.domain.CashFlow;
import com.xypay.treasury.dto.CashFlowRequest;
import com.xypay.treasury.repository.CashFlowRepository;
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
public class CashFlowService {

    @Autowired
    private CashFlowRepository cashFlowRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createCashFlow(CashFlowRequest request) {
        CashFlow cashFlow = new CashFlow();
        cashFlow.setCurrency(request.getCurrency());
        cashFlow.setAmount(request.getAmount());
        cashFlow.setFlowType(request.getFlowType());
        cashFlow.setCategory(request.getCategory());
        cashFlow.setSubCategory(request.getSubCategory());
        cashFlow.setSourceAccountId(request.getSourceAccountId());
        cashFlow.setDestinationAccountId(request.getDestinationAccountId());
        cashFlow.setReferenceNumber(request.getReferenceNumber());
        cashFlow.setDescription(request.getDescription());
        cashFlow.setValueDate(request.getValueDate());
        cashFlow.setSettlementDate(request.getSettlementDate());
        cashFlow.setPriority(request.getPriority());
        cashFlow.setCreatedBy(request.getCreatedBy());
        cashFlow.setStatus("PENDING");

        cashFlow = cashFlowRepository.save(cashFlow);

        // Publish cash flow event
        publishCashFlowEvent("CASH_FLOW_CREATED", cashFlow);

        Map<String, Object> result = new HashMap<>();
        result.put("cashFlowId", cashFlow.getId());
        result.put("status", "created");
        return result;
    }

    public List<CashFlow> getCashFlowsByCurrencyAndDateRange(String currency, LocalDate startDate, LocalDate endDate) {
        return cashFlowRepository.findByCurrencyAndValueDateBetween(currency, startDate, endDate);
    }

    public List<CashFlow> getCashFlowsByStatus(String currency, String status) {
        return cashFlowRepository.findByCurrencyAndStatus(currency, status);
    }

    public Map<String, Object> getCashFlowSummary(String currency, LocalDate startDate, LocalDate endDate) {
        List<CashFlow> cashFlows = getCashFlowsByCurrencyAndDateRange(currency, startDate, endDate);
        
        BigDecimal totalInflows = cashFlowRepository.getTotalAmountByCurrencyAndFlowTypeAndDateRange(
            currency, "INFLOW", startDate, endDate);
        BigDecimal totalOutflows = cashFlowRepository.getTotalAmountByCurrencyAndFlowTypeAndDateRange(
            currency, "OUTFLOW", startDate, endDate);
        
        BigDecimal netFlow = totalInflows.subtract(totalOutflows != null ? totalOutflows : BigDecimal.ZERO);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("currency", currency);
        summary.put("period", startDate + " to " + endDate);
        summary.put("totalInflows", totalInflows != null ? totalInflows : BigDecimal.ZERO);
        summary.put("totalOutflows", totalOutflows != null ? totalOutflows : BigDecimal.ZERO);
        summary.put("netFlow", netFlow);
        summary.put("transactionCount", cashFlows.size());
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }

    public Map<String, Object> getCashFlowProjection(String currency, LocalDate fromDate, int days) {
        LocalDate toDate = fromDate.plusDays(days);
        List<CashFlow> projectedFlows = getCashFlowsByCurrencyAndDateRange(currency, fromDate, toDate);
        
        Map<LocalDate, BigDecimal> dailyProjections = new HashMap<>();
        for (CashFlow flow : projectedFlows) {
            LocalDate date = flow.getValueDate();
            BigDecimal amount = flow.getAmount();
            if (flow.getFlowType().equals("OUTFLOW")) {
                amount = amount.negate();
            }
            dailyProjections.merge(date, amount, BigDecimal::add);
        }
        
        Map<String, Object> projection = new HashMap<>();
        projection.put("currency", currency);
        projection.put("projectionPeriod", fromDate + " to " + toDate);
        projection.put("dailyProjections", dailyProjections);
        projection.put("totalProjectedInflows", projectedFlows.stream()
            .filter(f -> f.getFlowType().equals("INFLOW"))
            .map(CashFlow::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        projection.put("totalProjectedOutflows", projectedFlows.stream()
            .filter(f -> f.getFlowType().equals("OUTFLOW"))
            .map(CashFlow::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        projection.put("generatedAt", LocalDateTime.now());
        
        return projection;
    }

    public Map<String, Object> updateCashFlowStatus(UUID cashFlowId, String status, String updatedBy) {
        CashFlow cashFlow = cashFlowRepository.findById(cashFlowId)
            .orElseThrow(() -> new RuntimeException("Cash flow not found"));
        
        cashFlow.setStatus(status);
        cashFlow.setUpdatedAt(LocalDateTime.now());
        cashFlowRepository.save(cashFlow);
        
        // Publish status update event
        publishCashFlowEvent("CASH_FLOW_STATUS_UPDATED", cashFlow);
        
        Map<String, Object> result = new HashMap<>();
        result.put("cashFlowId", cashFlowId);
        result.put("status", status);
        result.put("updatedAt", cashFlow.getUpdatedAt());
        return result;
    }

    private void publishCashFlowEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "cash-flow-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish cash flow event: " + e.getMessage());
        }
    }
}
