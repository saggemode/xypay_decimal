package com.xypay.account.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.entity.Account;
import com.xypay.common.entity.AccountHold;
import com.xypay.account.repository.AccountRepository;
import com.xypay.account.repository.AccountHoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceService {

    private final AccountRepository accountRepository;
    private final AccountHoldRepository accountHoldRepository;
    private final AccountLifecycleService lifecycleService;

    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> getAccountBalance(UUID accountId) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            return ApiResponse.success(account.getBalance(), "Account balance retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving account balance for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving account balance", "BALANCE_RETRIEVAL_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> getAvailableBalance(UUID accountId) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            BigDecimal totalHolds = getTotalHolds(accountId).getData();
            BigDecimal availableBalance = account.getBalance().subtract(totalHolds);
            return ApiResponse.success(availableBalance, "Available balance retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving available balance for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving available balance", "AVAILABLE_BALANCE_RETRIEVAL_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> getTotalHolds(UUID accountId) {
        try {
            List<AccountHold> activeHolds = accountHoldRepository.findActiveByAccountIdAndStatus(accountId, AccountHold.HoldStatus.ACTIVE);
            BigDecimal totalHolds = activeHolds.stream()
                    .map(AccountHold::getHoldAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return ApiResponse.success(totalHolds, "Total holds retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving total holds for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving total holds", "HOLDS_RETRIEVAL_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<BigDecimal> getAvailableForWithdrawal(UUID accountId) {
        try {
            ApiResponse<BigDecimal> availableBalanceResponse = getAvailableBalance(accountId);
            if (!availableBalanceResponse.isSuccess()) {
                return availableBalanceResponse;
            }
            BigDecimal availableBalance = availableBalanceResponse.getData();
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account != null && account.getMinimumBalance() != null) {
                BigDecimal availableForWithdrawal = availableBalance.subtract(account.getMinimumBalance());
                availableForWithdrawal = availableForWithdrawal.max(BigDecimal.ZERO);
                return ApiResponse.success(availableForWithdrawal, "Available for withdrawal retrieved successfully");
            }
            return ApiResponse.success(availableBalance, "Available for withdrawal retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving available for withdrawal for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving available for withdrawal", "WITHDRAWAL_AVAILABILITY_ERROR");
        }
    }

    @Transactional
    public ApiResponse<BigDecimal> creditAccount(UUID accountId, BigDecimal amount, String reference, String description) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            if (account.getStatus() != Account.AccountStatus.ACTIVE) {
                return ApiResponse.error("Account is not active", "ACCOUNT_NOT_ACTIVE");
            }
            BigDecimal newBalance = account.getBalance().add(amount);
            account.setBalance(newBalance);
            account.setLastTransactionDate(LocalDateTime.now());
            accountRepository.save(account);
            log.info("Account {} credited with amount: {}, new balance: {}", accountId, amount, newBalance);
            return ApiResponse.success(newBalance, "Account credited successfully");
        } catch (Exception e) {
            log.error("Error crediting account: {} with amount: {}", accountId, amount, e);
            return ApiResponse.error("Error crediting account", "CREDIT_ERROR");
        }
    }

    @Transactional
    public ApiResponse<BigDecimal> debitAccount(UUID accountId, BigDecimal amount, String reference, String description) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            if (account.getStatus() != Account.AccountStatus.ACTIVE) {
                return ApiResponse.error("Account is not active", "ACCOUNT_NOT_ACTIVE");
            }
            ApiResponse<BigDecimal> availableBalanceResponse = getAvailableForWithdrawal(accountId);
            if (!availableBalanceResponse.isSuccess()) {
                return availableBalanceResponse;
            }
            BigDecimal availableForWithdrawal = availableBalanceResponse.getData();
            if (availableForWithdrawal.compareTo(amount) < 0) {
                return ApiResponse.error("Insufficient available balance", "INSUFFICIENT_BALANCE");
            }
            BigDecimal newBalance = account.getBalance().subtract(amount);
            account.setBalance(newBalance);
            account.setLastTransactionDate(LocalDateTime.now());
            accountRepository.save(account);
            log.info("Account {} debited with amount: {}, new balance: {}", accountId, amount, newBalance);
            return ApiResponse.success(newBalance, "Account debited successfully");
        } catch (Exception e) {
            log.error("Error debiting account: {} with amount: {}", accountId, amount, e);
            return ApiResponse.error("Error debiting account", "DEBIT_ERROR");
        }
    }

    @Transactional
    public ApiResponse<BigDecimal> holdAmount(UUID accountId, BigDecimal amount, String reference, String reason) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            ApiResponse<BigDecimal> availableBalanceResponse = getAvailableForWithdrawal(accountId);
            if (!availableBalanceResponse.isSuccess()) {
                return availableBalanceResponse;
            }
            BigDecimal availableForWithdrawal = availableBalanceResponse.getData();
            if (availableForWithdrawal.compareTo(amount) < 0) {
                return ApiResponse.error("Insufficient available balance for hold", "INSUFFICIENT_BALANCE");
            }
            AccountHold hold = new AccountHold();
            hold.setAccount(account);
            hold.setHoldAmount(amount);
            hold.setOriginalAmount(amount);
            hold.setRemainingAmount(amount);
            hold.setHoldType(AccountHold.HoldType.MANUAL_HOLD);
            hold.setStatus(AccountHold.HoldStatus.ACTIVE);
            hold.setHoldReference(reference);
            hold.setReason(reason);
            hold.setPlacedDate(LocalDateTime.now());
            accountHoldRepository.save(hold);
            log.info("Amount {} held on account: {}", amount, accountId);
            return ApiResponse.success(amount, "Amount held successfully");
        } catch (Exception e) {
            log.error("Error holding amount: {} on account: {}", amount, accountId, e);
            return ApiResponse.error("Error holding amount", "HOLD_ERROR");
        }
    }

    @Transactional
    public ApiResponse<BigDecimal> releaseHold(UUID accountId, String holdReference, String releasedBy) {
        try {
            AccountHold hold = accountHoldRepository.findByAccountIdAndHoldReference(accountId, holdReference).orElse(null);
            if (hold == null) {
                return ApiResponse.error("Hold not found", "HOLD_NOT_FOUND");
            }
            if (hold.getStatus() != AccountHold.HoldStatus.ACTIVE) {
                return ApiResponse.error("Hold is not active", "HOLD_NOT_ACTIVE");
            }
            hold.setStatus(AccountHold.HoldStatus.RELEASED);
            hold.setReleasedBy(releasedBy);
            hold.setReleasedDate(LocalDateTime.now());
            accountHoldRepository.save(hold);
            log.info("Hold {} released on account: {}", holdReference, accountId);
            return ApiResponse.success(hold.getAmount(), "Hold released successfully");
        } catch (Exception e) {
            log.error("Error releasing hold: {} on account: {}", holdReference, accountId, e);
            return ApiResponse.error("Error releasing hold", "RELEASE_HOLD_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Object> getBalanceHistory(UUID accountId, String startDate, String endDate) {
        try {
            Map<String, Object> history = new HashMap<>();
            history.put("accountId", accountId);
            history.put("startDate", startDate);
            history.put("endDate", endDate);
            history.put("message", "Balance history feature to be implemented");
            return ApiResponse.success(history, "Balance history retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving balance history for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving balance history", "BALANCE_HISTORY_ERROR");
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<Object> getBalanceSummary(UUID accountId) {
        try {
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return ApiResponse.error("Account not found", "ACCOUNT_NOT_FOUND");
            }
            ApiResponse<BigDecimal> totalBalanceResponse = getAccountBalance(accountId);
            ApiResponse<BigDecimal> availableBalanceResponse = getAvailableBalance(accountId);
            ApiResponse<BigDecimal> totalHoldsResponse = getTotalHolds(accountId);
            ApiResponse<BigDecimal> availableForWithdrawalResponse = getAvailableForWithdrawal(accountId);
            Map<String, Object> summary = new HashMap<>();
            summary.put("accountId", accountId);
            summary.put("accountNumber", account.getAccountNumber());
            summary.put("totalBalance", totalBalanceResponse.getData());
            summary.put("availableBalance", availableBalanceResponse.getData());
            summary.put("totalHolds", totalHoldsResponse.getData());
            summary.put("availableForWithdrawal", availableForWithdrawalResponse.getData());
            summary.put("minimumBalance", account.getMinimumBalance());
            summary.put("lastTransactionDate", account.getLastTransactionDate());
            return ApiResponse.success(summary, "Balance summary retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving balance summary for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving balance summary", "BALANCE_SUMMARY_ERROR");
        }
    }
}