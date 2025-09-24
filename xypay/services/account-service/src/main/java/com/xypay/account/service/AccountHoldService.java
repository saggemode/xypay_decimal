package com.xypay.account.service;

import com.xypay.common.entity.Account;
import com.xypay.common.entity.AccountHold;
import com.xypay.common.dto.AccountHoldDTO;
import com.xypay.common.dto.ApiResponse;
import com.xypay.account.repository.AccountHoldRepository;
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
public class AccountHoldService {

    private final AccountHoldRepository accountHoldRepository;

    public List<String> getAccountHoldIds(UUID accountId) {
        List<AccountHold> holds = accountHoldRepository.findActiveByAccountId(accountId);
        return holds.stream()
            .map(hold -> hold.getId().toString())
            .collect(Collectors.toList());
    }

    public BigDecimal getTotalActiveHolds(UUID accountId) {
        String totalHolds = accountHoldRepository.getTotalActiveHoldsForAccount(accountId);
        return totalHolds != null ? new BigDecimal(totalHolds) : BigDecimal.ZERO;
    }

    public boolean hasActiveHolds(UUID accountId) {
        List<AccountHold> activeHolds = accountHoldRepository.findActiveByAccountIdAndStatus(accountId, AccountHold.HoldStatus.ACTIVE);
        return !activeHolds.isEmpty();
    }

    public void placeHold(Account account, AccountHold.HoldType holdType, BigDecimal amount, 
                         String reason, String description, String transactionReference) {
        try {
            AccountHold hold = new AccountHold();
            hold.setAccount(account);
            hold.setHoldReference(generateHoldReference());
            hold.setHoldType(holdType);
            hold.setHoldAmount(amount);
            hold.setOriginalAmount(amount);
            hold.setRemainingAmount(amount);
            hold.setStatus(AccountHold.HoldStatus.ACTIVE);
            hold.setCurrency(account.getCurrency());
            hold.setReason(reason);
            hold.setDescription(description);
            hold.setPlacedDate(LocalDateTime.now());
            hold.setTransactionReference(transactionReference);
            hold.setIsAutomaticRelease(false);
            hold.setPriority("NORMAL");
            hold.setCreatedAt(LocalDateTime.now());
            
            accountHoldRepository.save(hold);
            
            log.info("Placed hold on account {} for amount {}", account.getAccountNumber(), amount);
            
        } catch (Exception e) {
            log.error("Error placing hold: {}", e.getMessage(), e);
        }
    }

    public void releaseHold(String holdReference, String releasedBy, String releasedReason) {
        try {
            Optional<AccountHold> hold = accountHoldRepository.findActiveByHoldReference(holdReference);
            if (hold.isPresent()) {
                AccountHold accountHold = hold.get();
                accountHold.setStatus(AccountHold.HoldStatus.RELEASED);
                accountHold.setReleasedDate(LocalDateTime.now());
                accountHold.setReleasedBy(releasedBy);
                accountHold.setReleasedReason(releasedReason);
                accountHold.setUpdatedAt(LocalDateTime.now());
                
                accountHoldRepository.save(accountHold);
                
                log.info("Released hold: {}", holdReference);
            }
            
        } catch (Exception e) {
            log.error("Error releasing hold: {}", e.getMessage(), e);
        }
    }

    private String generateHoldReference() {
        return "HOLD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    // Additional methods required by controller
    public ApiResponse<List<AccountHoldDTO>> getAccountHolds(UUID accountId) {
        try {
            List<AccountHold> holds = accountHoldRepository.findByAccountId(accountId);
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Account holds retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving account holds for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving account holds", "HOLDS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountHoldDTO>> getActiveAccountHolds(UUID accountId) {
        try {
            List<AccountHold> holds = accountHoldRepository.findActiveByAccountId(accountId);
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Active account holds retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving active account holds for account: {}", accountId, e);
            return ApiResponse.error("Error retrieving active account holds", "ACTIVE_HOLDS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<AccountHoldDTO> placeHold(UUID accountId, AccountHoldDTO holdDTO) {
        try {
            // Implementation for placing hold
            return ApiResponse.error("Place hold not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error placing hold for account: {}", accountId, e);
            return ApiResponse.error("Error placing hold", "PLACE_HOLD_ERROR");
        }
    }

    public ApiResponse<AccountHoldDTO> releaseHold(UUID holdId, String releasedBy, String releasedReason) {
        try {
            // Implementation for releasing hold
            return ApiResponse.error("Release hold not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error releasing hold: {}", holdId, e);
            return ApiResponse.error("Error releasing hold", "RELEASE_HOLD_ERROR");
        }
    }

    public ApiResponse<AccountHoldDTO> partialReleaseHold(UUID holdId, BigDecimal amount, String releasedBy, String releasedReason) {
        try {
            // Implementation for partial release
            return ApiResponse.error("Partial release hold not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error partially releasing hold: {}", holdId, e);
            return ApiResponse.error("Error partially releasing hold", "PARTIAL_RELEASE_HOLD_ERROR");
        }
    }

    public ApiResponse<AccountHoldDTO> getHoldById(UUID holdId) {
        try {
            Optional<AccountHold> hold = accountHoldRepository.findById(holdId);
            if (hold.isPresent()) {
                return ApiResponse.success(convertToDTO(hold.get()), "Hold retrieved successfully");
            } else {
                return ApiResponse.error("Hold not found", "HOLD_NOT_FOUND");
            }
        } catch (Exception e) {
            log.error("Error retrieving hold: {}", holdId, e);
            return ApiResponse.error("Error retrieving hold", "HOLD_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<AccountHoldDTO> getHoldByReference(String holdReference) {
        try {
            Optional<AccountHold> hold = accountHoldRepository.findByHoldReference(holdReference);
            if (hold.isPresent()) {
                return ApiResponse.success(convertToDTO(hold.get()), "Hold retrieved successfully");
            } else {
                return ApiResponse.error("Hold not found", "HOLD_NOT_FOUND");
            }
        } catch (Exception e) {
            log.error("Error retrieving hold by reference: {}", holdReference, e);
            return ApiResponse.error("Error retrieving hold", "HOLD_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountHoldDTO>> getExpiredHolds() {
        try {
            List<AccountHold> holds = accountHoldRepository.findExpiredHolds();
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Expired holds retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving expired holds", e);
            return ApiResponse.error("Error retrieving expired holds", "EXPIRED_HOLDS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountHoldDTO>> getExpiringHolds() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime futureDate = now.plusDays(7); // Expiring in next 7 days
            List<AccountHold> holds = accountHoldRepository.findExpiringHolds(now, futureDate);
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Expiring holds retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving expiring holds", e);
            return ApiResponse.error("Error retrieving expiring holds", "EXPIRING_HOLDS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountHoldDTO>> getHoldsByType(AccountHold.HoldType holdType) {
        try {
            List<AccountHold> holds = accountHoldRepository.findByHoldType(holdType);
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Holds by type retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving holds by type: {}", holdType, e);
            return ApiResponse.error("Error retrieving holds by type", "HOLDS_BY_TYPE_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountHoldDTO>> getHoldsByTransaction(String transactionReference) {
        try {
            List<AccountHold> holds = accountHoldRepository.findByTransactionReference(transactionReference);
            List<AccountHoldDTO> holdDTOs = holds.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(holdDTOs, "Holds by transaction retrieved successfully");
        } catch (Exception e) {
            log.error("Error retrieving holds by transaction: {}", transactionReference, e);
            return ApiResponse.error("Error retrieving holds by transaction", "HOLDS_BY_TRANSACTION_RETRIEVAL_ERROR");
        }
    }

    // Helper method to convert entity to DTO
    private AccountHoldDTO convertToDTO(AccountHold hold) {
        return AccountHoldDTO.builder()
            .id(hold.getId() != null ? hold.getId().toString() : null)
            .accountId(hold.getAccountId() != null ? hold.getAccountId().toString() : null)
            .holdReference(hold.getHoldReference())
            .holdType(hold.getHoldType() != null ? hold.getHoldType().toString() : null)
            .holdAmount(hold.getHoldAmount())
            .originalAmount(hold.getOriginalAmount())
            .remainingAmount(hold.getRemainingAmount())
            .status(hold.getStatus() != null ? hold.getStatus().toString() : null)
            .currency(hold.getCurrency())
            .reason(hold.getReason())
            .description(hold.getDescription())
            .placedDate(hold.getPlacedDate())
            .expiryDate(hold.getExpiryDate())
            .releasedDate(hold.getReleasedDate())
            .releasedBy(hold.getReleasedBy())
            .releasedReason(hold.getReleasedReason())
            .transactionReference(hold.getTransactionReference())
            .externalReference(hold.getExternalReference())
            .isAutomaticRelease(hold.getIsAutomaticRelease())
            .autoReleaseConditions(hold.getAutoReleaseConditions())
            .relatedHoldId(hold.getRelatedHoldId())
            .priority(hold.getPriority())
            .notes(hold.getNotes())
            .createdAt(hold.getCreatedAt())
            .updatedAt(hold.getUpdatedAt())
            .build();
    }
}
