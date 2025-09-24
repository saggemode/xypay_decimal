package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountDTO {
    
    private String id;
    private String accountNumber;
    private String customerId;
    private String accountName;
    private String accountType;
    private String status;
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private String currency;
    private BigDecimal interestRate;
    private BigDecimal minimumBalance;
    private BigDecimal maximumBalance;
    private BigDecimal dailyTransactionLimit;
    private BigDecimal monthlyTransactionLimit;
    private LocalDateTime openedDate;
    private LocalDateTime closedDate;
    private LocalDateTime lastInterestCalculation;
    private LocalDateTime nextInterestCalculation;
    private String branchCode;
    private String productCode;
    private String accountManagerId;
    private String riskRating;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for enhanced functionality
    private List<String> subAccounts;
    private List<String> accountLimits;
    private List<String> accountHolds;
    private BigDecimal totalHolds;
    private BigDecimal availableForWithdrawal;
    private Boolean isOverdraftEnabled;
    private BigDecimal overdraftLimit;
    private BigDecimal overdraftUsed;
    private String lastTransactionDate;
    private Integer transactionCount;
    private String accountManagerName;
    private List<String> permissions;
}
