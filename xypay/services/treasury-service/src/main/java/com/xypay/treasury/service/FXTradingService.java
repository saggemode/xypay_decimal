package com.xypay.treasury.service;

import com.xypay.treasury.domain.FXTrade;
import com.xypay.treasury.dto.FXTradeRequest;
import com.xypay.treasury.repository.FXTradeRepository;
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
public class FXTradingService {

    @Autowired
    private FXTradeRepository fxTradeRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createFXTrade(FXTradeRequest request) {
        FXTrade fxTrade = new FXTrade();
        fxTrade.setTradeReference(generateTradeReference(request.getTradeType()));
        fxTrade.setTradeType(request.getTradeType());
        fxTrade.setBaseCurrency(request.getBaseCurrency());
        fxTrade.setQuoteCurrency(request.getQuoteCurrency());
        fxTrade.setBaseAmount(request.getBaseAmount());
        fxTrade.setQuoteAmount(request.getQuoteAmount());
        fxTrade.setExchangeRate(request.getExchangeRate());
        fxTrade.setTradeDate(request.getTradeDate());
        fxTrade.setValueDate(request.getValueDate());
        fxTrade.setCounterparty(request.getCounterparty());
        fxTrade.setCounterpartyBank(request.getCounterpartyBank());
        fxTrade.setCounterpartySwift(request.getCounterpartySwift());
        fxTrade.setOurBank(request.getOurBank());
        fxTrade.setOurSwift(request.getOurSwift());
        fxTrade.setTradeDirection(request.getTradeDirection());
        fxTrade.setCommission(request.getCommission());
        fxTrade.setSpread(request.getSpread());
        fxTrade.setMarketRate(request.getMarketRate());
        fxTrade.setHedgeRatio(request.getHedgeRatio());
        fxTrade.setRiskCategory(request.getRiskCategory());
        fxTrade.setRegulatoryReporting(request.getRegulatoryReporting());
        fxTrade.setCreatedBy(request.getCreatedBy());
        fxTrade.setStatus("PENDING");

        // Calculate profit/loss if market rate is provided
        if (request.getMarketRate() != null && request.getExchangeRate() != null) {
            BigDecimal rateDifference = request.getExchangeRate().subtract(request.getMarketRate());
            BigDecimal profitLoss = rateDifference.multiply(request.getBaseAmount());
            fxTrade.setProfitLoss(profitLoss);
        }

        fxTrade = fxTradeRepository.save(fxTrade);

        // Publish FX trade event
        publishFXTradeEvent("FX_TRADE_CREATED", fxTrade);

        Map<String, Object> result = new HashMap<>();
        result.put("tradeId", fxTrade.getId());
        result.put("tradeReference", fxTrade.getTradeReference());
        result.put("status", "created");
        return result;
    }

    public List<FXTrade> getTradesByCurrencyAndStatus(String currency, String status) {
        List<FXTrade> baseTrades = fxTradeRepository.findByBaseCurrencyAndStatus(currency, status);
        List<FXTrade> quoteTrades = fxTradeRepository.findByQuoteCurrencyAndStatus(currency, status);
        
        Set<FXTrade> allTrades = new HashSet<>(baseTrades);
        allTrades.addAll(quoteTrades);
        return new ArrayList<>(allTrades);
    }

    public List<FXTrade> getTradesByTypeAndStatus(String tradeType, String status) {
        return fxTradeRepository.findByTradeTypeAndStatus(tradeType, status);
    }

    public List<FXTrade> getTradesByCounterparty(String counterparty, String status) {
        return fxTradeRepository.getTradesByCounterparty(counterparty, status);
    }

    public Map<String, Object> getTradingSummary(String currency, LocalDate startDate, LocalDate endDate) {
        List<FXTrade> trades = fxTradeRepository.getTradesByValueDateRange(startDate, endDate, "SETTLED");
        
        BigDecimal totalBaseAmount = trades.stream()
            .filter(t -> t.getBaseCurrency().equals(currency))
            .map(FXTrade::getBaseAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalQuoteAmount = trades.stream()
            .filter(t -> t.getQuoteCurrency().equals(currency))
            .map(FXTrade::getQuoteAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Long> typeCounts = new HashMap<>();
        List<Object[]> typeCountsData = fxTradeRepository.getTradeCountsByTypeAndDateRange(startDate, endDate);
        for (Object[] typeCount : typeCountsData) {
            typeCounts.put((String) typeCount[0], (Long) typeCount[1]);
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("currency", currency);
        summary.put("period", startDate + " to " + endDate);
        summary.put("totalBaseAmount", totalBaseAmount);
        summary.put("totalQuoteAmount", totalQuoteAmount);
        summary.put("tradeCount", trades.size());
        summary.put("typeBreakdown", typeCounts);
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }

    public Map<String, Object> calculatePnL(String currency, LocalDate startDate, LocalDate endDate) {
        List<FXTrade> trades = getTradesByCurrencyAndStatus(currency, "SETTLED");
        
        BigDecimal totalPnL = trades.stream()
            .filter(t -> t.getProfitLoss() != null)
            .map(FXTrade::getProfitLoss)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCommission = trades.stream()
            .filter(t -> t.getCommission() != null)
            .map(FXTrade::getCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal netPnL = totalPnL.subtract(totalCommission);
        
        Map<String, Object> pnl = new HashMap<>();
        pnl.put("currency", currency);
        pnl.put("period", startDate + " to " + endDate);
        pnl.put("totalPnL", totalPnL);
        pnl.put("totalCommission", totalCommission);
        pnl.put("netPnL", netPnL);
        pnl.put("tradeCount", trades.size());
        pnl.put("calculatedAt", LocalDateTime.now());
        
        return pnl;
    }

    public Map<String, Object> getExposureAnalysis(String currency) {
        List<FXTrade> trades = getTradesByCurrencyAndStatus(currency, "SETTLED");
        
        Map<String, BigDecimal> counterpartyExposure = new HashMap<>();
        Map<String, Long> counterpartyCounts = new HashMap<>();
        
        for (FXTrade trade : trades) {
            String counterparty = trade.getCounterparty();
            BigDecimal exposure = trade.getBaseAmount();
            counterpartyExposure.merge(counterparty, exposure, BigDecimal::add);
            counterpartyCounts.merge(counterparty, 1L, Long::sum);
        }
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("currency", currency);
        analysis.put("totalExposure", counterpartyExposure.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        analysis.put("counterpartyExposure", counterpartyExposure);
        analysis.put("counterpartyCounts", counterpartyCounts);
        analysis.put("uniqueCounterparties", counterpartyExposure.size());
        analysis.put("generatedAt", LocalDateTime.now());
        
        return analysis;
    }

    public Map<String, Object> updateTradeStatus(UUID tradeId, String status, String updatedBy) {
        FXTrade trade = fxTradeRepository.findById(tradeId)
            .orElseThrow(() -> new RuntimeException("FX Trade not found"));
        
        trade.setStatus(status);
        trade.setUpdatedAt(LocalDateTime.now());
        trade.setApprovedBy(updatedBy);
        trade.setApprovalDate(LocalDateTime.now());
        
        if (status.equals("CONFIRMED")) {
            trade.setConfirmationNumber("CONF-" + System.currentTimeMillis());
        }
        
        trade = fxTradeRepository.save(trade);
        
        // Publish status update event
        publishFXTradeEvent("FX_TRADE_STATUS_UPDATED", trade);
        
        Map<String, Object> result = new HashMap<>();
        result.put("tradeId", tradeId);
        result.put("status", status);
        result.put("confirmationNumber", trade.getConfirmationNumber());
        result.put("updatedAt", trade.getUpdatedAt());
        return result;
    }

    public Map<String, Object> getCurrencyExposure() {
        List<FXTrade> allTrades = fxTradeRepository.findAll();
        
        Map<String, BigDecimal> currencyExposure = new HashMap<>();
        
        for (FXTrade trade : allTrades) {
            if (trade.getStatus().equals("SETTLED")) {
                currencyExposure.merge(trade.getBaseCurrency(), trade.getBaseAmount(), BigDecimal::add);
                currencyExposure.merge(trade.getQuoteCurrency(), trade.getQuoteAmount().negate(), BigDecimal::add);
            }
        }
        
        Map<String, Object> exposure = new HashMap<>();
        exposure.put("currencyExposure", currencyExposure);
        exposure.put("generatedAt", LocalDateTime.now());
        
        return exposure;
    }

    private String generateTradeReference(String tradeType) {
        String prefix = switch (tradeType) {
            case "SPOT" -> "SPT";
            case "FORWARD" -> "FWD";
            case "SWAP" -> "SWP";
            case "OPTION" -> "OPT";
            default -> "FX";
        };
        return prefix + "-" + System.currentTimeMillis();
    }

    private void publishFXTradeEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "fx-trading-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish FX trade event: " + e.getMessage());
        }
    }
}
