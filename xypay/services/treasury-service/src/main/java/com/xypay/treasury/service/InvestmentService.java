package com.xypay.treasury.service;

import com.xypay.treasury.domain.Investment;
import com.xypay.treasury.dto.InvestmentRequest;
import com.xypay.treasury.repository.InvestmentRepository;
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
public class InvestmentService {

    @Autowired
    private InvestmentRepository investmentRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createInvestment(InvestmentRequest request) {
        Investment investment = new Investment();
        investment.setInvestmentReference(generateInvestmentReference(request.getInvestmentType()));
        investment.setInvestmentType(request.getInvestmentType());
        investment.setCurrency(request.getCurrency());
        investment.setPrincipalAmount(request.getPrincipalAmount());
        investment.setCurrentValue(request.getPrincipalAmount()); // Initially same as principal
        investment.setInterestRate(request.getInterestRate());
        investment.setMaturityDate(request.getMaturityDate());
        investment.setPurchaseDate(request.getPurchaseDate());
        investment.setIssuerName(request.getIssuerName());
        investment.setIssuerRating(request.getIssuerRating());
        investment.setCusipNumber(request.getCusipNumber());
        investment.setIsinNumber(request.getIsinNumber());
        investment.setQuantity(request.getQuantity());
        investment.setUnitPrice(request.getUnitPrice());
        investment.setCouponRate(request.getCouponRate());
        investment.setCouponFrequency(request.getCouponFrequency());
        investment.setNextCouponDate(request.getNextCouponDate());
        investment.setRiskRating(request.getRiskRating());
        investment.setLiquidityRating(request.getLiquidityRating());
        investment.setCreatedBy(request.getCreatedBy());
        investment.setStatus("ACTIVE");

        investment = investmentRepository.save(investment);

        // Publish investment event
        publishInvestmentEvent("INVESTMENT_CREATED", investment);

        Map<String, Object> result = new HashMap<>();
        result.put("investmentId", investment.getId());
        result.put("investmentReference", investment.getInvestmentReference());
        result.put("status", "created");
        return result;
    }

    public List<Investment> getInvestmentsByCurrencyAndStatus(String currency, String status) {
        return investmentRepository.findByCurrencyAndStatus(currency, status);
    }

    public List<Investment> getInvestmentsByTypeAndStatus(String investmentType, String status) {
        return investmentRepository.findByInvestmentTypeAndStatus(investmentType, status);
    }

    public List<Investment> getInvestmentsMaturingBetween(LocalDate startDate, LocalDate endDate) {
        return investmentRepository.getInvestmentsMaturingBetween(startDate, endDate, "ACTIVE");
    }

    public Map<String, Object> getInvestmentSummary(String currency) {
        List<Investment> investments = investmentRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        BigDecimal totalValue = investmentRepository.getTotalValueByCurrencyAndStatus(currency, "ACTIVE");
        if (totalValue == null) totalValue = BigDecimal.ZERO;
        
        Map<String, BigDecimal> valueByType = new HashMap<>();
        List<Object[]> typeValues = investmentRepository.getTotalValueByTypeAndCurrency(currency, "ACTIVE");
        for (Object[] typeValue : typeValues) {
            valueByType.put((String) typeValue[0], (BigDecimal) typeValue[1]);
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("currency", currency);
        summary.put("totalValue", totalValue);
        summary.put("investmentCount", investments.size());
        summary.put("valueByType", valueByType);
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }

    public Map<String, Object> updateInvestmentValue(UUID investmentId, BigDecimal newValue, String updatedBy) {
        Investment investment = investmentRepository.findById(investmentId)
            .orElseThrow(() -> new RuntimeException("Investment not found"));
        
        BigDecimal previousValue = investment.getCurrentValue();
        investment.setCurrentValue(newValue);
        investment.setUpdatedAt(LocalDateTime.now());
        investmentRepository.save(investment);
        
        // Publish value update event
        publishInvestmentEvent("INVESTMENT_VALUE_UPDATED", investment);
        
        Map<String, Object> result = new HashMap<>();
        result.put("investmentId", investmentId);
        result.put("previousValue", previousValue);
        result.put("newValue", newValue);
        result.put("valueChange", newValue.subtract(previousValue));
        result.put("updatedAt", investment.getUpdatedAt());
        return result;
    }

    public Map<String, Object> calculateInvestmentReturns(String currency, LocalDate fromDate, LocalDate toDate) {
        List<Investment> investments = investmentRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        BigDecimal totalPrincipal = investments.stream()
            .map(Investment::getPrincipalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCurrentValue = investments.stream()
            .map(Investment::getCurrentValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalReturn = totalCurrentValue.subtract(totalPrincipal);
        BigDecimal returnPercentage = totalPrincipal.compareTo(BigDecimal.ZERO) > 0 
            ? totalReturn.divide(totalPrincipal, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"))
            : BigDecimal.ZERO;
        
        Map<String, Object> returns = new HashMap<>();
        returns.put("currency", currency);
        returns.put("totalPrincipal", totalPrincipal);
        returns.put("totalCurrentValue", totalCurrentValue);
        returns.put("totalReturn", totalReturn);
        returns.put("returnPercentage", returnPercentage);
        returns.put("investmentCount", investments.size());
        returns.put("calculatedAt", LocalDateTime.now());
        
        return returns;
    }

    public Map<String, Object> getRiskAnalysis(String currency) {
        List<Investment> investments = investmentRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        Map<String, Long> riskDistribution = new HashMap<>();
        Map<String, Long> liquidityDistribution = new HashMap<>();
        
        for (Investment investment : investments) {
            riskDistribution.merge(investment.getRiskRating(), 1L, Long::sum);
            liquidityDistribution.merge(investment.getLiquidityRating(), 1L, Long::sum);
        }
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("currency", currency);
        analysis.put("totalInvestments", investments.size());
        analysis.put("riskDistribution", riskDistribution);
        analysis.put("liquidityDistribution", liquidityDistribution);
        analysis.put("generatedAt", LocalDateTime.now());
        
        return analysis;
    }

    private String generateInvestmentReference(String investmentType) {
        String prefix = switch (investmentType) {
            case "BOND" -> "BND";
            case "STOCK" -> "STK";
            case "MUTUAL_FUND" -> "MF";
            case "CD" -> "CD";
            case "MONEY_MARKET" -> "MM";
            case "TREASURY_BILL" -> "TB";
            default -> "INV";
        };
        return prefix + "-" + System.currentTimeMillis();
    }

    private void publishInvestmentEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "investment-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish investment event: " + e.getMessage());
        }
    }
}
