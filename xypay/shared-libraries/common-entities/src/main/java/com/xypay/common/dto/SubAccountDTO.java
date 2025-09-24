package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubAccountDTO {
    
    private String id;
    private String parentAccountId;
    private String subAccountNumber;
    private String customerId;
    private String subAccountName;
    private String subAccountType;
    private String status;
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private String currency;
    private String purpose;
    private BigDecimal allocationPercentage;
    private Boolean autoTransferEnabled;
    private BigDecimal autoTransferAmount;
    private String autoTransferFrequency;
    private BigDecimal minimumBalance;
    private BigDecimal maximumBalance;
    private BigDecimal dailyTransactionLimit;
    private BigDecimal monthlyTransactionLimit;
    private LocalDateTime openedDate;
    private LocalDateTime closedDate;
    private LocalDateTime lastActivityDate;
    private Boolean isVirtual;
    private String virtualAccountPurpose;
    private LocalDateTime expiryDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
