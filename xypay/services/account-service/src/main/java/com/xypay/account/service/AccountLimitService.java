package com.xypay.account.service;

import com.xypay.common.entity.Account;
import com.xypay.common.entity.AccountLimit;
import com.xypay.common.dto.AccountLimitDTO;
import com.xypay.common.dto.ApiResponse;
import com.xypay.account.repository.AccountLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountLimitService {

    private final AccountLimitRepository accountLimitRepository;

    public void createDefaultLimits(Account account) {
        try {
            // Create daily transaction limit
            createAccountLimit(account, AccountLimit.LimitType.DAILY_TRANSACTION_LIMIT, 
                new BigDecimal("100000"), "DAILY", "Default daily transaction limit");
            
            // Create monthly transaction limit
            createAccountLimit(account, AccountLimit.LimitType.MONTHLY_TRANSACTION_LIMIT, 
                new BigDecimal("2000000"), "MONTHLY", "Default monthly transaction limit");
            
            // Create daily withdrawal limit
            createAccountLimit(account, AccountLimit.LimitType.DAILY_WITHDRAWAL_LIMIT, 
                new BigDecimal("50000"), "DAILY", "Default daily withdrawal limit");
            
            log.info("Created default limits for account: {}", account.getAccountNumber());
            
        } catch (Exception e) {
            log.error("Error creating default limits: {}", e.getMessage(), e);
        }
    }

    private void createAccountLimit(Account account, AccountLimit.LimitType limitType, 
                                  BigDecimal limitAmount, String resetFrequency, String description) {
        AccountLimit limit = new AccountLimit();
        limit.setAccount(account);
        limit.setLimitType(limitType);
        limit.setLimitAmount(limitAmount);
        limit.setUsedAmount(BigDecimal.ZERO);
        limit.setAvailableAmount(limitAmount);
        limit.setStatus(AccountLimit.LimitStatus.ACTIVE);
        limit.setEffectiveDate(LocalDateTime.now());
        limit.setResetFrequency(resetFrequency);
        limit.setAutoResetEnabled(true);
        limit.setAlertThresholdPercentage(new BigDecimal("80"));
        limit.setCurrency(account.getCurrency());
        limit.setDescription(description);
        limit.setCreatedAt(LocalDateTime.now());
        
        accountLimitRepository.save(limit);
    }

    public List<String> getAccountLimitIds(UUID accountId) {
        List<AccountLimit> limits = accountLimitRepository.findActiveByAccountId(accountId);
        return limits.stream()
            .map(limit -> limit.getId().toString())
            .collect(Collectors.toList());
    }

    public boolean checkLimit(UUID accountId, AccountLimit.LimitType limitType, BigDecimal amount) {
        Optional<AccountLimit> limit = accountLimitRepository.findActiveByAccountIdAndLimitType(accountId, limitType);
        if (limit.isEmpty()) {
            return true; // No limit set
        }
        
        AccountLimit accountLimit = limit.get();
        BigDecimal newUsedAmount = accountLimit.getUsedAmount().add(amount);
        return newUsedAmount.compareTo(accountLimit.getLimitAmount()) <= 0;
    }

    public void updateUsedAmount(UUID accountId, AccountLimit.LimitType limitType, BigDecimal amount) {
        Optional<AccountLimit> limit = accountLimitRepository.findActiveByAccountIdAndLimitType(accountId, limitType);
        if (limit.isPresent()) {
            AccountLimit accountLimit = limit.get();
            accountLimit.setUsedAmount(accountLimit.getUsedAmount().add(amount));
            accountLimit.setAvailableAmount(accountLimit.getLimitAmount().subtract(accountLimit.getUsedAmount()));
            accountLimit.setUpdatedAt(LocalDateTime.now());
            accountLimitRepository.save(accountLimit);
        }
    }

    // Additional methods required by controller
    public ApiResponse<List<AccountLimitDTO>> getAccountLimits(UUID accountId) {
        try {
            List<AccountLimit> limits = accountLimitRepository.findByAccountId(accountId);
            List<AccountLimitDTO> limitDTOs = limits.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(limitDTOs, "Account limits retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving account limits for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving account limits", "LIMITS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<AccountLimitDTO> createAccountLimit(UUID accountId, AccountLimitDTO limitDTO) {
        try {
            // Implementation for creating account limit
            return ApiResponse.error("Create account limit not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error creating account limit for account: {}", accountId, e);
            return ApiResponse.error("Error creating account limit", "CREATE_LIMIT_ERROR");
        }
    }

    public ApiResponse<AccountLimitDTO> updateAccountLimit(UUID limitId, AccountLimitDTO limitDTO) {
        try {
            // Implementation for updating account limit
            return ApiResponse.error("Update account limit not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error updating account limit: {}", limitId, e);
            return ApiResponse.error("Error updating account limit", "UPDATE_LIMIT_ERROR");
        }
    }

    public ApiResponse<Boolean> deleteAccountLimit(UUID limitId) {
        try {
            // Implementation for deleting account limit
            return ApiResponse.error("Delete account limit not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error deleting account limit: {}", limitId, e);
            return ApiResponse.error("Error deleting account limit", "DELETE_LIMIT_ERROR");
        }
    }

    public ApiResponse<Boolean> checkLimitExceeded(UUID accountId, AccountLimit.LimitType limitType, BigDecimal amount) {
        try {
            boolean exceeded = isLimitExceeded(accountId, limitType, amount);
            return ApiResponse.success(exceeded, "Limit check completed");
        } catch (Exception e) {
            log.error("Error checking limit for account: {}", accountId, e);
            return ApiResponse.error("Error checking limit", "LIMIT_CHECK_ERROR");
        }
    }

    private boolean isLimitExceeded(UUID accountId, AccountLimit.LimitType limitType, BigDecimal amount) {
        Optional<AccountLimit> limit = accountLimitRepository.findActiveByAccountIdAndLimitType(accountId, limitType);
        if (limit.isEmpty()) {
            return false; // No limit set, so not exceeded
        }
        
        AccountLimit accountLimit = limit.get();
        BigDecimal newUsedAmount = accountLimit.getUsedAmount().add(amount);
        return newUsedAmount.compareTo(accountLimit.getLimitAmount()) > 0;
    }

    public ApiResponse<Boolean> resetAccountLimits(UUID accountId, String resetBy) {
        try {
            // Implementation for resetting account limits
            return ApiResponse.error("Reset account limits not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error resetting account limits for account: {}", accountId, e);
            return ApiResponse.error("Error resetting account limits", "RESET_LIMITS_ERROR");
        }
    }

    public ApiResponse<List<AccountLimitDTO>> getExceededLimits() {
        try {
            // Implementation for getting exceeded limits
            return ApiResponse.error("Get exceeded limits not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving exceeded limits", e);
            return ApiResponse.error("Error retrieving exceeded limits", "EXCEEDED_LIMITS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountLimitDTO>> getExpiringLimits() {
        try {
            // Implementation for getting expiring limits
            return ApiResponse.error("Get expiring limits not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving expiring limits", e);
            return ApiResponse.error("Error retrieving expiring limits", "EXPIRING_LIMITS_RETRIEVAL_ERROR");
        }
    }

    // Helper method to convert entity to DTO
    private AccountLimitDTO convertToDTO(AccountLimit limit) {
        return AccountLimitDTO.builder()
            .id(limit.getId() != null ? limit.getId().toString() : null)
            .accountId(limit.getAccountId() != null ? limit.getAccountId().toString() : null)
            .limitType(limit.getLimitType() != null ? limit.getLimitType().toString() : null)
            .limitAmount(limit.getLimitAmount())
            .usedAmount(limit.getUsedAmount())
            .availableAmount(limit.getAvailableAmount())
            .status(limit.getStatus() != null ? limit.getStatus().toString() : null)
            .effectiveDate(limit.getEffectiveDate())
            .expiryDate(limit.getExpiryDate())
            .resetFrequency(limit.getResetFrequency())
            .lastResetDate(limit.getLastResetDate())
            .nextResetDate(limit.getNextResetDate())
            .autoResetEnabled(limit.getAutoResetEnabled())
            .alertThresholdPercentage(limit.getAlertThresholdPercentage())
            .alertSent(limit.getAlertSent())
            .lastAlertSent(limit.getLastAlertSent())
            .currency(limit.getCurrency())
            .description(limit.getDescription())
            .approvedBy(limit.getApprovedBy())
            .approvedAt(limit.getApprovedAt())
            .notes(limit.getNotes())
            .createdAt(limit.getCreatedAt())
            .updatedAt(limit.getUpdatedAt())
            .build();
    }
}
