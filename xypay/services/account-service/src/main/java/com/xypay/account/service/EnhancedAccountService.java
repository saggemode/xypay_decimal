package com.xypay.account.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AccountDTO;
import com.xypay.common.entity.Account;
import com.xypay.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class EnhancedAccountService {

    private final AccountRepository accountRepository;
    private final AccountLifecycleService lifecycleService;
    private final SubAccountService subAccountService;
    private final AccountLimitService accountLimitService;
    private final AccountHoldService accountHoldService;

    public ApiResponse<AccountDTO> createAccount(AccountDTO accountDTO) {
        try {
            log.info("Creating new account for customer: {}", accountDTO.getCustomerId());
            
            // Check if customer already has an account of this type
            if (accountRepository.findByCustomerIdAndAccountType(
                UUID.fromString(accountDTO.getCustomerId()), 
                Account.AccountType.valueOf(accountDTO.getAccountType())).isPresent()) {
                return ApiResponse.error("Customer already has an account of this type", "ACCOUNT_TYPE_EXISTS");
            }

            Account account = mapToEntity(accountDTO);
            account.setAccountNumber(generateAccountNumber(account.getAccountType()));
            account.setStatus(Account.AccountStatus.ACTIVE);
            account.setBalance(BigDecimal.ZERO);
            account.setAvailableBalance(BigDecimal.ZERO);
            account.setOpenedDate(LocalDateTime.now());
            
            Account savedAccount = accountRepository.save(account);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                savedAccount.getId(), 
                null, 
                com.xypay.common.entity.AccountLifecycleEvent.EventType.ACCOUNT_CREATED,
                "Account created successfully",
                null,
                savedAccount.getStatus().name(),
                "SYSTEM",
                "Account creation",
                false,
                false
            );
            
            // Create default limits for the account
            accountLimitService.createDefaultLimits(savedAccount);
            
            AccountDTO responseDTO = mapToDTO(savedAccount);
            return ApiResponse.success(responseDTO, "Account created successfully");
            
        } catch (Exception e) {
            log.error("Error creating account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to create account: " + e.getMessage());
        }
    }

    public ApiResponse<AccountDTO> getAccountById(UUID accountId) {
        try {
            Optional<Account> account = accountRepository.findById(accountId);
            if (account.isEmpty() || account.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            
            AccountDTO accountDTO = mapToDTO(account.get());
            
            // Add additional information
            accountDTO.setSubAccounts(subAccountService.getSubAccountIds(accountId));
            accountDTO.setAccountLimits(accountLimitService.getAccountLimitIds(accountId));
            accountDTO.setAccountHolds(accountHoldService.getAccountHoldIds(accountId));
            accountDTO.setTotalHolds(accountHoldService.getTotalActiveHolds(accountId));
            accountDTO.setAvailableForWithdrawal(calculateAvailableForWithdrawal(account.get()));
            
            return ApiResponse.success(accountDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve account: " + e.getMessage());
        }
    }

    public ApiResponse<AccountDTO> getAccountByAccountNumber(String accountNumber) {
        try {
            Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
            if (account.isEmpty() || account.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            
            AccountDTO accountDTO = mapToDTO(account.get());
            return ApiResponse.success(accountDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving account by number: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve account: " + e.getMessage());
        }
    }

    public ApiResponse<AccountDTO> updateAccount(UUID accountId, AccountDTO accountDTO) {
        try {
            Optional<Account> existingAccount = accountRepository.findById(accountId);
            if (existingAccount.isEmpty() || existingAccount.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }

            Account account = existingAccount.get();
            String previousStatus = account.getStatus().name();
            
            // Update fields
            updateAccountFields(account, accountDTO);
            account.setUpdatedAt(LocalDateTime.now());
            
            Account savedAccount = accountRepository.save(account);
            
            // Record lifecycle event if status changed
            if (!previousStatus.equals(savedAccount.getStatus().name())) {
                lifecycleService.recordEvent(
                    savedAccount.getId(),
                    null,
                    com.xypay.common.entity.AccountLifecycleEvent.EventType.ACCOUNT_SUSPENDED,
                    "Account status updated",
                    previousStatus,
                    savedAccount.getStatus().name(),
                    "SYSTEM",
                    "Status update",
                    false,
                    false
                );
            }
            
            AccountDTO responseDTO = mapToDTO(savedAccount);
            return ApiResponse.success(responseDTO, "Account updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update account: " + e.getMessage());
        }
    }

    public ApiResponse<Void> closeAccount(UUID accountId, String reason) {
        try {
            Optional<Account> account = accountRepository.findById(accountId);
            if (account.isEmpty() || account.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }

            Account existingAccount = account.get();
            
            // Check if account has zero balance
            if (existingAccount.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                return ApiResponse.error("Account must have zero balance to be closed", "NON_ZERO_BALANCE");
            }
            
            // Check if account has active holds
            if (accountHoldService.hasActiveHolds(accountId)) {
                return ApiResponse.error("Account has active holds and cannot be closed", "ACTIVE_HOLDS");
            }
            
            existingAccount.setStatus(Account.AccountStatus.CLOSED);
            existingAccount.setClosedDate(LocalDateTime.now());
            existingAccount.setUpdatedAt(LocalDateTime.now());
            
            accountRepository.save(existingAccount);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                existingAccount.getId(),
                null,
                com.xypay.common.entity.AccountLifecycleEvent.EventType.ACCOUNT_CLOSED,
                "Account closed: " + reason,
                "ACTIVE",
                "CLOSED",
                "SYSTEM",
                "Account closure",
                false,
                false
            );
            
            return ApiResponse.success(null, "Account closed successfully");
            
        } catch (Exception e) {
            log.error("Error closing account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to close account: " + e.getMessage());
        }
    }

    public ApiResponse<AccountDTO> freezeAccount(UUID accountId, String reason) {
        try {
            Optional<Account> account = accountRepository.findById(accountId);
            if (account.isEmpty() || account.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }

            Account existingAccount = account.get();
            String previousStatus = existingAccount.getStatus().name();
            
            existingAccount.setStatus(Account.AccountStatus.SUSPENDED);
            existingAccount.setUpdatedAt(LocalDateTime.now());
            
            Account savedAccount = accountRepository.save(existingAccount);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                savedAccount.getId(),
                null,
                com.xypay.common.entity.AccountLifecycleEvent.EventType.ACCOUNT_FROZEN,
                "Account frozen: " + reason,
                previousStatus,
                "SUSPENDED",
                "SYSTEM",
                "Account freeze",
                false,
                false
            );
            
            AccountDTO responseDTO = mapToDTO(savedAccount);
            return ApiResponse.success(responseDTO, "Account frozen successfully");
            
        } catch (Exception e) {
            log.error("Error freezing account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to freeze account: " + e.getMessage());
        }
    }

    public ApiResponse<AccountDTO> unfreezeAccount(UUID accountId, String reason) {
        try {
            Optional<Account> account = accountRepository.findById(accountId);
            if (account.isEmpty() || account.get().getIsDeleted()) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }

            Account existingAccount = account.get();
            String previousStatus = existingAccount.getStatus().name();
            
            existingAccount.setStatus(Account.AccountStatus.ACTIVE);
            existingAccount.setUpdatedAt(LocalDateTime.now());
            
            Account savedAccount = accountRepository.save(existingAccount);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                savedAccount.getId(),
                null,
                com.xypay.common.entity.AccountLifecycleEvent.EventType.ACCOUNT_UNFROZEN,
                "Account unfrozen: " + reason,
                previousStatus,
                "ACTIVE",
                "SYSTEM",
                "Account unfreeze",
                false,
                false
            );
            
            AccountDTO responseDTO = mapToDTO(savedAccount);
            return ApiResponse.success(responseDTO, "Account unfrozen successfully");
            
        } catch (Exception e) {
            log.error("Error unfreezing account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to unfreeze account: " + e.getMessage());
        }
    }

    public ApiResponse<Page<AccountDTO>> getAllAccounts(Pageable pageable) {
        try {
            Page<Account> accounts = accountRepository.findAll(pageable);
            Page<AccountDTO> accountDTOs = accounts.map(this::mapToDTO);
            return ApiResponse.success(accountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving accounts: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve accounts: " + e.getMessage());
        }
    }

    public ApiResponse<List<AccountDTO>> getAccountsByCustomerId(UUID customerId) {
        try {
            List<Account> accounts = accountRepository.findByCustomerId(customerId);
            List<AccountDTO> accountDTOs = accounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(accountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving customer accounts: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customer accounts: " + e.getMessage());
        }
    }

    public ApiResponse<List<AccountDTO>> getAccountsByType(Account.AccountType accountType) {
        try {
            List<Account> accounts = accountRepository.findByAccountType(accountType);
            List<AccountDTO> accountDTOs = accounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(accountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving accounts by type: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve accounts: " + e.getMessage());
        }
    }

    public ApiResponse<List<AccountDTO>> getAccountsByStatus(Account.AccountStatus status) {
        try {
            List<Account> accounts = accountRepository.findByStatus(status);
            List<AccountDTO> accountDTOs = accounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(accountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving accounts by status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve accounts: " + e.getMessage());
        }
    }

    // Helper methods
    private String generateAccountNumber(Account.AccountType accountType) {
        String prefix = getAccountTypePrefix(accountType);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return prefix + timestamp + random;
    }

    private String getAccountTypePrefix(Account.AccountType accountType) {
        return switch (accountType) {
            case SAVINGS -> "10";
            case CURRENT -> "20";
            case FIXED_DEPOSIT -> "30";
            case LOAN -> "40";
            case CREDIT_CARD -> "50";
            case INVESTMENT -> "60";
        };
    }

    private BigDecimal calculateAvailableForWithdrawal(Account account) {
        BigDecimal totalHolds = accountHoldService.getTotalActiveHolds(account.getId());
        return account.getAvailableBalance().subtract(totalHolds);
    }

    private Account mapToEntity(AccountDTO dto) {
        Account account = new Account();
        account.setCustomerId(UUID.fromString(dto.getCustomerId()));
        account.setAccountName(dto.getAccountName());
        account.setAccountType(Account.AccountType.valueOf(dto.getAccountType()));
        account.setCurrency(dto.getCurrency());
        account.setInterestRate(dto.getInterestRate());
        account.setMinimumBalance(dto.getMinimumBalance());
        account.setMaximumBalance(dto.getMaximumBalance());
        account.setDailyTransactionLimit(dto.getDailyTransactionLimit());
        account.setMonthlyTransactionLimit(dto.getMonthlyTransactionLimit());
        account.setBranchCode(dto.getBranchCode());
        account.setProductCode(dto.getProductCode());
        if (dto.getAccountManagerId() != null) {
            account.setAccountManagerId(UUID.fromString(dto.getAccountManagerId()));
        }
        account.setRiskRating(dto.getRiskRating());
        account.setNotes(dto.getNotes());
        return account;
    }

    private AccountDTO mapToDTO(Account account) {
        return AccountDTO.builder()
            .id(account.getId().toString())
            .accountNumber(account.getAccountNumber())
            .customerId(account.getCustomerId().toString())
            .accountName(account.getAccountName())
            .accountType(account.getAccountType().name())
            .status(account.getStatus().name())
            .balance(account.getBalance())
            .availableBalance(account.getAvailableBalance())
            .currency(account.getCurrency())
            .interestRate(account.getInterestRate())
            .minimumBalance(account.getMinimumBalance())
            .maximumBalance(account.getMaximumBalance())
            .dailyTransactionLimit(account.getDailyTransactionLimit())
            .monthlyTransactionLimit(account.getMonthlyTransactionLimit())
            .openedDate(account.getOpenedDate())
            .closedDate(account.getClosedDate())
            .lastInterestCalculation(account.getLastInterestCalculation())
            .nextInterestCalculation(account.getNextInterestCalculation())
            .branchCode(account.getBranchCode())
            .productCode(account.getProductCode())
            .accountManagerId(account.getAccountManagerId() != null ? account.getAccountManagerId().toString() : null)
            .riskRating(account.getRiskRating())
            .notes(account.getNotes())
            .createdAt(account.getCreatedAt())
            .updatedAt(account.getUpdatedAt())
            .build();
    }

    private void updateAccountFields(Account account, AccountDTO dto) {
        if (dto.getAccountName() != null) account.setAccountName(dto.getAccountName());
        if (dto.getInterestRate() != null) account.setInterestRate(dto.getInterestRate());
        if (dto.getMinimumBalance() != null) account.setMinimumBalance(dto.getMinimumBalance());
        if (dto.getMaximumBalance() != null) account.setMaximumBalance(dto.getMaximumBalance());
        if (dto.getDailyTransactionLimit() != null) account.setDailyTransactionLimit(dto.getDailyTransactionLimit());
        if (dto.getMonthlyTransactionLimit() != null) account.setMonthlyTransactionLimit(dto.getMonthlyTransactionLimit());
        if (dto.getBranchCode() != null) account.setBranchCode(dto.getBranchCode());
        if (dto.getProductCode() != null) account.setProductCode(dto.getProductCode());
        if (dto.getAccountManagerId() != null) account.setAccountManagerId(UUID.fromString(dto.getAccountManagerId()));
        if (dto.getRiskRating() != null) account.setRiskRating(dto.getRiskRating());
        if (dto.getNotes() != null) account.setNotes(dto.getNotes());
    }
}
