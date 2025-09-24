package com.xypay.account.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.SubAccountDTO;
import com.xypay.common.entity.SubAccount;
import com.xypay.account.repository.SubAccountRepository;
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
public class SubAccountService {

    private final SubAccountRepository subAccountRepository;
    private final AccountLifecycleService lifecycleService;

    public ApiResponse<SubAccountDTO> createSubAccount(SubAccountDTO subAccountDTO) {
        try {
            log.info("Creating new sub-account: {}", subAccountDTO.getSubAccountName());
            
            SubAccount subAccount = mapToEntity(subAccountDTO);
            subAccount.setSubAccountNumber(generateSubAccountNumber(subAccount.getSubAccountType()));
            subAccount.setStatus(SubAccount.SubAccountStatus.ACTIVE);
            subAccount.setBalance(BigDecimal.ZERO);
            subAccount.setAvailableBalance(BigDecimal.ZERO);
            subAccount.setOpenedDate(LocalDateTime.now());
            subAccount.setCreatedAt(LocalDateTime.now());
            
            SubAccount savedSubAccount = subAccountRepository.save(subAccount);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                savedSubAccount.getId(),
                com.xypay.common.entity.AccountLifecycleEvent.EventType.SUB_ACCOUNT_CREATED,
                "Sub-account created successfully",
                null,
                savedSubAccount.getStatus().name(),
                "SYSTEM",
                "Sub-account creation",
                false,
                false
            );
            
            SubAccountDTO responseDTO = mapToDTO(savedSubAccount);
            return ApiResponse.success(responseDTO, "Sub-account created successfully");
            
        } catch (Exception e) {
            log.error("Error creating sub-account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to create sub-account: " + e.getMessage());
        }
    }

    public ApiResponse<SubAccountDTO> getSubAccountById(UUID subAccountId) {
        try {
            Optional<SubAccount> subAccount = subAccountRepository.findById(subAccountId);
            if (subAccount.isEmpty() || subAccount.get().getIsDeleted()) {
                return ApiResponse.error("Sub-account not found", "SUB_ACCOUNT_NOT_FOUND");
            }
            
            SubAccountDTO subAccountDTO = mapToDTO(subAccount.get());
            return ApiResponse.success(subAccountDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving sub-account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve sub-account: " + e.getMessage());
        }
    }

    public ApiResponse<List<SubAccountDTO>> getSubAccountsByParentAccount(UUID parentAccountId) {
        try {
            List<SubAccount> subAccounts = subAccountRepository.findActiveByParentAccountId(parentAccountId);
            List<SubAccountDTO> subAccountDTOs = subAccounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(subAccountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving sub-accounts: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve sub-accounts: " + e.getMessage());
        }
    }

    public ApiResponse<List<SubAccountDTO>> getSubAccountsByCustomer(String customerId) {
        try {
            List<SubAccount> subAccounts = subAccountRepository.findActiveByCustomerId(customerId);
            List<SubAccountDTO> subAccountDTOs = subAccounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(subAccountDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving customer sub-accounts: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve sub-accounts: " + e.getMessage());
        }
    }

    public ApiResponse<SubAccountDTO> closeSubAccount(UUID subAccountId, String reason) {
        try {
            Optional<SubAccount> subAccount = subAccountRepository.findById(subAccountId);
            if (subAccount.isEmpty() || subAccount.get().getIsDeleted()) {
                return ApiResponse.error("Sub-account not found", "SUB_ACCOUNT_NOT_FOUND");
            }

            SubAccount existingSubAccount = subAccount.get();
            existingSubAccount.setStatus(SubAccount.SubAccountStatus.CLOSED);
            existingSubAccount.setClosedDate(LocalDateTime.now());
            existingSubAccount.setUpdatedAt(LocalDateTime.now());
            
            SubAccount savedSubAccount = subAccountRepository.save(existingSubAccount);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                savedSubAccount.getId(),
                com.xypay.common.entity.AccountLifecycleEvent.EventType.SUB_ACCOUNT_CLOSED,
                "Sub-account closed: " + reason,
                "ACTIVE",
                "CLOSED",
                "SYSTEM",
                "Sub-account closure",
                false,
                false
            );
            
            SubAccountDTO responseDTO = mapToDTO(savedSubAccount);
            return ApiResponse.success(responseDTO, "Sub-account closed successfully");
            
        } catch (Exception e) {
            log.error("Error closing sub-account: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to close sub-account: " + e.getMessage());
        }
    }

    public List<String> getSubAccountIds(UUID parentAccountId) {
        List<SubAccount> subAccounts = subAccountRepository.findActiveByParentAccountId(parentAccountId);
        return subAccounts.stream()
            .map(subAccount -> subAccount.getId().toString())
            .collect(Collectors.toList());
    }

    // Helper methods
    private String generateSubAccountNumber(SubAccount.SubAccountType subAccountType) {
        String prefix = getSubAccountTypePrefix(subAccountType);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return prefix + timestamp + random;
    }

    private String getSubAccountTypePrefix(SubAccount.SubAccountType subAccountType) {
        return switch (subAccountType) {
            case SAVINGS_POCKET -> "SP";
            case EMERGENCY_FUND -> "EF";
            case INVESTMENT_POOL -> "IP";
            case BUSINESS_OPERATIONS -> "BO";
            case BILL_PAYMENT -> "BP";
            case VACATION_FUND -> "VF";
            case EDUCATION_FUND -> "ED";
            case RETIREMENT_FUND -> "RF";
            case VIRTUAL_ACCOUNT -> "VA";
            case TEMPORARY_ACCOUNT -> "TA";
            case ESCROW_ACCOUNT -> "EA";
            case TRUST_ACCOUNT -> "TR";
        };
    }

    private SubAccount mapToEntity(SubAccountDTO dto) {
        SubAccount subAccount = new SubAccount();
        subAccount.setCustomerId(dto.getCustomerId());
        subAccount.setSubAccountName(dto.getSubAccountName());
        subAccount.setSubAccountType(SubAccount.SubAccountType.valueOf(dto.getSubAccountType()));
        subAccount.setCurrency(dto.getCurrency());
        subAccount.setPurpose(dto.getPurpose());
        subAccount.setAllocationPercentage(dto.getAllocationPercentage());
        subAccount.setAutoTransferEnabled(dto.getAutoTransferEnabled());
        subAccount.setAutoTransferAmount(dto.getAutoTransferAmount());
        subAccount.setAutoTransferFrequency(dto.getAutoTransferFrequency());
        subAccount.setMinimumBalance(dto.getMinimumBalance());
        subAccount.setMaximumBalance(dto.getMaximumBalance());
        subAccount.setDailyTransactionLimit(dto.getDailyTransactionLimit());
        subAccount.setMonthlyTransactionLimit(dto.getMonthlyTransactionLimit());
        subAccount.setIsVirtual(dto.getIsVirtual());
        subAccount.setVirtualAccountPurpose(dto.getVirtualAccountPurpose());
        subAccount.setExpiryDate(dto.getExpiryDate());
        subAccount.setNotes(dto.getNotes());
        return subAccount;
    }

    private SubAccountDTO mapToDTO(SubAccount subAccount) {
        return SubAccountDTO.builder()
            .id(subAccount.getId().toString())
            .parentAccountId(subAccount.getParentAccount().getId().toString())
            .subAccountNumber(subAccount.getSubAccountNumber())
            .customerId(subAccount.getCustomerId())
            .subAccountName(subAccount.getSubAccountName())
            .subAccountType(subAccount.getSubAccountType().name())
            .status(subAccount.getStatus().name())
            .balance(subAccount.getBalance())
            .availableBalance(subAccount.getAvailableBalance())
            .currency(subAccount.getCurrency())
            .purpose(subAccount.getPurpose())
            .allocationPercentage(subAccount.getAllocationPercentage())
            .autoTransferEnabled(subAccount.getAutoTransferEnabled())
            .autoTransferAmount(subAccount.getAutoTransferAmount())
            .autoTransferFrequency(subAccount.getAutoTransferFrequency())
            .minimumBalance(subAccount.getMinimumBalance())
            .maximumBalance(subAccount.getMaximumBalance())
            .dailyTransactionLimit(subAccount.getDailyTransactionLimit())
            .monthlyTransactionLimit(subAccount.getMonthlyTransactionLimit())
            .openedDate(subAccount.getOpenedDate())
            .closedDate(subAccount.getClosedDate())
            .lastActivityDate(subAccount.getLastActivityDate())
            .isVirtual(subAccount.getIsVirtual())
            .virtualAccountPurpose(subAccount.getVirtualAccountPurpose())
            .expiryDate(subAccount.getExpiryDate())
            .notes(subAccount.getNotes())
            .createdAt(subAccount.getCreatedAt())
            .updatedAt(subAccount.getUpdatedAt())
            .build();
    }
}
