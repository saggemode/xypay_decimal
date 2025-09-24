package com.xypay.treasury.service;

import com.xypay.treasury.domain.Deposit;
import com.xypay.treasury.dto.DepositRequest;
import com.xypay.treasury.repository.DepositRepository;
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
public class DepositService {

    @Autowired
    private DepositRepository depositRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> createDeposit(DepositRequest request) {
        Deposit deposit = new Deposit();
        deposit.setDepositReference(generateDepositReference(request.getDepositType()));
        deposit.setDepositType(request.getDepositType());
        deposit.setCurrency(request.getCurrency());
        deposit.setPrincipalAmount(request.getPrincipalAmount());
        deposit.setCurrentBalance(request.getPrincipalAmount()); // Initially same as principal
        deposit.setInterestRate(request.getInterestRate());
        deposit.setMaturityDate(request.getMaturityDate());
        deposit.setOpeningDate(request.getOpeningDate());
        deposit.setBankName(request.getBankName());
        deposit.setBankCode(request.getBankCode());
        deposit.setAccountNumber(request.getAccountNumber());
        deposit.setRoutingNumber(request.getRoutingNumber());
        deposit.setSwiftCode(request.getSwiftCode());
        deposit.setInterestCalculationMethod(request.getInterestCalculationMethod());
        deposit.setCompoundingFrequency(request.getCompoundingFrequency());
        deposit.setMinimumBalance(request.getMinimumBalance());
        deposit.setPenaltyRate(request.getPenaltyRate());
        deposit.setRiskRating(request.getRiskRating());
        deposit.setInsuredAmount(request.getInsuredAmount());
        deposit.setInsuranceProvider(request.getInsuranceProvider());
        deposit.setCreatedBy(request.getCreatedBy());
        deposit.setStatus("ACTIVE");

        deposit = depositRepository.save(deposit);

        // Publish deposit event
        publishDepositEvent("DEPOSIT_CREATED", deposit);

        Map<String, Object> result = new HashMap<>();
        result.put("depositId", deposit.getId());
        result.put("depositReference", deposit.getDepositReference());
        result.put("status", "created");
        return result;
    }

    public List<Deposit> getDepositsByCurrencyAndStatus(String currency, String status) {
        return depositRepository.findByCurrencyAndStatus(currency, status);
    }

    public List<Deposit> getDepositsByTypeAndStatus(String depositType, String status) {
        return depositRepository.findByDepositTypeAndStatus(depositType, status);
    }

    public List<Deposit> getDepositsByBank(String bankName, String status) {
        return depositRepository.findByBankNameAndStatus(bankName, status);
    }

    public List<Deposit> getDepositsMaturingBetween(LocalDate startDate, LocalDate endDate) {
        return depositRepository.getDepositsMaturingBetween(startDate, endDate, "ACTIVE");
    }

    public Map<String, Object> getDepositSummary(String currency) {
        List<Deposit> deposits = depositRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        BigDecimal totalBalance = depositRepository.getTotalBalanceByCurrencyAndStatus(currency, "ACTIVE");
        if (totalBalance == null) totalBalance = BigDecimal.ZERO;
        
        Map<String, BigDecimal> balanceByType = new HashMap<>();
        List<Object[]> typeBalances = depositRepository.getTotalBalanceByTypeAndCurrency(currency, "ACTIVE");
        for (Object[] typeBalance : typeBalances) {
            balanceByType.put((String) typeBalance[0], (BigDecimal) typeBalance[1]);
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("currency", currency);
        summary.put("totalBalance", totalBalance);
        summary.put("depositCount", deposits.size());
        summary.put("balanceByType", balanceByType);
        summary.put("generatedAt", LocalDateTime.now());
        
        return summary;
    }

    public Map<String, Object> updateDepositBalance(UUID depositId, BigDecimal newBalance, String updatedBy) {
        Deposit deposit = depositRepository.findById(depositId)
            .orElseThrow(() -> new RuntimeException("Deposit not found"));
        
        BigDecimal previousBalance = deposit.getCurrentBalance();
        deposit.setCurrentBalance(newBalance);
        deposit.setUpdatedAt(LocalDateTime.now());
        depositRepository.save(deposit);
        
        // Publish balance update event
        publishDepositEvent("DEPOSIT_BALANCE_UPDATED", deposit);
        
        Map<String, Object> result = new HashMap<>();
        result.put("depositId", depositId);
        result.put("previousBalance", previousBalance);
        result.put("newBalance", newBalance);
        result.put("balanceChange", newBalance.subtract(previousBalance));
        result.put("updatedAt", deposit.getUpdatedAt());
        return result;
    }

    public Map<String, Object> calculateInterestAccrual(String currency, LocalDate calculationDate) {
        List<Deposit> deposits = depositRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        BigDecimal totalAccruedInterest = BigDecimal.ZERO;
        Map<UUID, BigDecimal> individualAccruals = new HashMap<>();
        
        for (Deposit deposit : deposits) {
            BigDecimal accruedInterest = calculateDepositInterest(deposit, calculationDate);
            totalAccruedInterest = totalAccruedInterest.add(accruedInterest);
            individualAccruals.put(deposit.getId(), accruedInterest);
        }
        
        Map<String, Object> accrual = new HashMap<>();
        accrual.put("currency", currency);
        accrual.put("calculationDate", calculationDate);
        accrual.put("totalAccruedInterest", totalAccruedInterest);
        accrual.put("depositCount", deposits.size());
        accrual.put("individualAccruals", individualAccruals);
        accrual.put("calculatedAt", LocalDateTime.now());
        
        return accrual;
    }

    public Map<String, Object> getBankConcentrationAnalysis(String currency) {
        List<Deposit> deposits = depositRepository.findByCurrencyAndStatus(currency, "ACTIVE");
        
        Map<String, BigDecimal> bankConcentration = new HashMap<>();
        Map<String, Long> bankCounts = new HashMap<>();
        
        for (Deposit deposit : deposits) {
            String bankName = deposit.getBankName();
            bankConcentration.merge(bankName, deposit.getCurrentBalance(), BigDecimal::add);
            bankCounts.merge(bankName, 1L, Long::sum);
        }
        
        BigDecimal totalBalance = bankConcentration.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, BigDecimal> bankPercentages = new HashMap<>();
        for (Map.Entry<String, BigDecimal> entry : bankConcentration.entrySet()) {
            BigDecimal percentage = totalBalance.compareTo(BigDecimal.ZERO) > 0 
                ? entry.getValue().divide(totalBalance, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
            bankPercentages.put(entry.getKey(), percentage);
        }
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("currency", currency);
        analysis.put("totalBalance", totalBalance);
        analysis.put("bankConcentration", bankConcentration);
        analysis.put("bankPercentages", bankPercentages);
        analysis.put("bankCounts", bankCounts);
        analysis.put("generatedAt", LocalDateTime.now());
        
        return analysis;
    }

    private BigDecimal calculateDepositInterest(Deposit deposit, LocalDate calculationDate) {
        if (deposit.getInterestRate() == null || deposit.getInterestRate().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        // Simple interest calculation for now
        // In a real system, this would be more complex based on compounding frequency
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(deposit.getOpeningDate(), calculationDate);
        BigDecimal dailyRate = deposit.getInterestRate().divide(new BigDecimal("365"), 6, BigDecimal.ROUND_HALF_UP);
        return deposit.getCurrentBalance().multiply(dailyRate).multiply(new BigDecimal(daysBetween));
    }

    private String generateDepositReference(String depositType) {
        String prefix = switch (depositType) {
            case "SAVINGS" -> "SAV";
            case "CHECKING" -> "CHK";
            case "TIME_DEPOSIT" -> "TD";
            case "CERTIFICATE_OF_DEPOSIT" -> "CD";
            default -> "DEP";
        };
        return prefix + "-" + System.currentTimeMillis();
    }

    private void publishDepositEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "deposit-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish deposit event: " + e.getMessage());
        }
    }
}
