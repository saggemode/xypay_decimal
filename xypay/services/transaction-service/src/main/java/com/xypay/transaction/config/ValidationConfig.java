package com.xypay.transaction.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "transaction.validation")
public class ValidationConfig {

    private BigDecimal maxSingleTransactionAmount = new BigDecimal("50000");
    private BigDecimal maxDailyTransactionAmount = new BigDecimal("100000");
    private int maxDecimalPlaces = 4;
    private int maxExchangeRateDecimalPlaces = 8;
    private int duplicateTransactionCheckMinutes = 5;
    private int reversalAllowedDays = 30;
    private List<String> allowedCurrencies = List.of("USD", "EUR", "GBP", "JPY", "CAD", "AUD");
    private List<String> requiredFieldsForExternalTransfers = List.of("beneficiaryName", "beneficiaryAccountNumber", "beneficiaryBankCode");
    private List<String> requiredFieldsForStandingInstructions = List.of("accountId", "amount", "transactionType", "frequency", "startDate");

    // Getters and Setters
    public BigDecimal getMaxSingleTransactionAmount() {
        return maxSingleTransactionAmount;
    }

    public void setMaxSingleTransactionAmount(BigDecimal maxSingleTransactionAmount) {
        this.maxSingleTransactionAmount = maxSingleTransactionAmount;
    }

    public BigDecimal getMaxDailyTransactionAmount() {
        return maxDailyTransactionAmount;
    }

    public void setMaxDailyTransactionAmount(BigDecimal maxDailyTransactionAmount) {
        this.maxDailyTransactionAmount = maxDailyTransactionAmount;
    }

    public int getMaxDecimalPlaces() {
        return maxDecimalPlaces;
    }

    public void setMaxDecimalPlaces(int maxDecimalPlaces) {
        this.maxDecimalPlaces = maxDecimalPlaces;
    }

    public int getMaxExchangeRateDecimalPlaces() {
        return maxExchangeRateDecimalPlaces;
    }

    public void setMaxExchangeRateDecimalPlaces(int maxExchangeRateDecimalPlaces) {
        this.maxExchangeRateDecimalPlaces = maxExchangeRateDecimalPlaces;
    }

    public int getDuplicateTransactionCheckMinutes() {
        return duplicateTransactionCheckMinutes;
    }

    public void setDuplicateTransactionCheckMinutes(int duplicateTransactionCheckMinutes) {
        this.duplicateTransactionCheckMinutes = duplicateTransactionCheckMinutes;
    }

    public int getReversalAllowedDays() {
        return reversalAllowedDays;
    }

    public void setReversalAllowedDays(int reversalAllowedDays) {
        this.reversalAllowedDays = reversalAllowedDays;
    }

    public List<String> getAllowedCurrencies() {
        return allowedCurrencies;
    }

    public void setAllowedCurrencies(List<String> allowedCurrencies) {
        this.allowedCurrencies = allowedCurrencies;
    }

    public List<String> getRequiredFieldsForExternalTransfers() {
        return requiredFieldsForExternalTransfers;
    }

    public void setRequiredFieldsForExternalTransfers(List<String> requiredFieldsForExternalTransfers) {
        this.requiredFieldsForExternalTransfers = requiredFieldsForExternalTransfers;
    }

    public List<String> getRequiredFieldsForStandingInstructions() {
        return requiredFieldsForStandingInstructions;
    }

    public void setRequiredFieldsForStandingInstructions(List<String> requiredFieldsForStandingInstructions) {
        this.requiredFieldsForStandingInstructions = requiredFieldsForStandingInstructions;
    }
}
