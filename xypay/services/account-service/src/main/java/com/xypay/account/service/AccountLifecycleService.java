package com.xypay.account.service;

import com.xypay.common.entity.Account;
import com.xypay.common.entity.AccountLifecycleEvent;
import com.xypay.common.entity.SubAccount;
import com.xypay.common.dto.AccountLifecycleEventDTO;
import com.xypay.common.dto.ApiResponse;
import com.xypay.account.repository.AccountLifecycleEventRepository;
import com.xypay.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountLifecycleService {

    private final AccountLifecycleEventRepository lifecycleEventRepository;
    private final AccountRepository accountRepository;

    public void recordEvent(UUID accountId, UUID subAccountId, 
                          AccountLifecycleEvent.EventType eventType, 
                          String eventDescription, String previousStatus, 
                          String newStatus, String triggeredBy, 
                          String triggerReason, Boolean isAutomated, 
                          Boolean requiresApproval) {
        try {
            AccountLifecycleEvent event = new AccountLifecycleEvent();
            if (accountId != null) {
                // Set account reference
                Optional<Account> account = accountRepository.findById(accountId);
                account.ifPresent(event::setAccount);
            }
            // Note: SubAccount repository would be needed for subAccountId
            event.setEventType(eventType);
            event.setEventTimestamp(LocalDateTime.now());
            event.setEventDescription(eventDescription);
            event.setPreviousStatus(previousStatus);
            event.setNewStatus(newStatus);
            event.setTriggeredBy(triggeredBy);
            event.setTriggerReason(triggerReason);
            event.setIsAutomated(isAutomated);
            event.setRequiresApproval(requiresApproval);
            
            lifecycleEventRepository.save(event);
            
            log.info("Recorded account lifecycle event: {} for account: {}", eventType, accountId);
            
        } catch (Exception e) {
            log.error("Error recording account lifecycle event: {}", e.getMessage(), e);
        }
    }

    public List<AccountLifecycleEvent> getAccountLifecycleEvents(UUID accountId) {
        return lifecycleEventRepository.findActiveByAccountIdOrderByTimestamp(accountId);
    }

    public List<AccountLifecycleEvent> getSubAccountLifecycleEvents(UUID subAccountId) {
        return lifecycleEventRepository.findActiveBySubAccountIdOrderByTimestamp(subAccountId);
    }

    // Additional methods required by controller
    public ApiResponse<Page<AccountLifecycleEventDTO>> getEventsByType(AccountLifecycleEvent.EventType eventType, Pageable pageable) {
        try {
            // Implementation for getting events by type
            return ApiResponse.error("Get events by type not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by type: {}", eventType, e);
            return ApiResponse.error("Error retrieving events by type", "EVENTS_BY_TYPE_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<Page<AccountLifecycleEventDTO>> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        try {
            // Implementation for getting events by date range
            return ApiResponse.error("Get events by date range not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by date range", e);
            return ApiResponse.error("Error retrieving events by date range", "EVENTS_BY_DATE_RANGE_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<Page<AccountLifecycleEventDTO>> getEventsByTriggeredBy(String triggeredBy, Pageable pageable) {
        try {
            // Implementation for getting events by triggered by
            return ApiResponse.error("Get events by triggered by not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by triggered by: {}", triggeredBy, e);
            return ApiResponse.error("Error retrieving events by triggered by", "EVENTS_BY_TRIGGERED_BY_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<Page<AccountLifecycleEventDTO>> getEventsByAutomationStatus(Boolean isAutomated, Pageable pageable) {
        try {
            // Implementation for getting events by automation status
            return ApiResponse.error("Get events by automation status not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by automation status: {}", isAutomated, e);
            return ApiResponse.error("Error retrieving events by automation status", "EVENTS_BY_AUTOMATION_STATUS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<Page<AccountLifecycleEventDTO>> getEventsByApprovalRequired(Boolean approvalRequired, Pageable pageable) {
        try {
            // Implementation for getting events by approval required
            return ApiResponse.error("Get events by approval required not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by approval required: {}", approvalRequired, e);
            return ApiResponse.error("Error retrieving events by approval required", "EVENTS_BY_APPROVAL_REQUIRED_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountLifecycleEventDTO>> getEventsByChannel(String channel) {
        try {
            // Implementation for getting events by channel
            return ApiResponse.error("Get events by channel not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by channel: {}", channel, e);
            return ApiResponse.error("Error retrieving events by channel", "EVENTS_BY_CHANNEL_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountLifecycleEventDTO>> getEventsByBranch(String branch) {
        try {
            // Implementation for getting events by branch
            return ApiResponse.error("Get events by branch not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by branch: {}", branch, e);
            return ApiResponse.error("Error retrieving events by branch", "EVENTS_BY_BRANCH_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountLifecycleEventDTO>> getEventsByTransaction(String transactionId) {
        try {
            // Implementation for getting events by transaction
            return ApiResponse.error("Get events by transaction not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by transaction: {}", transactionId, e);
            return ApiResponse.error("Error retrieving events by transaction", "EVENTS_BY_TRANSACTION_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<AccountLifecycleEventDTO>> getEventsByCustomer(String customerId) {
        try {
            // Implementation for getting events by customer
            return ApiResponse.error("Get events by customer not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by customer: {}", customerId, e);
            return ApiResponse.error("Error retrieving events by customer", "EVENTS_BY_CUSTOMER_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<Object>> getEventsByTypeAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Implementation for getting events by type analytics
            return ApiResponse.error("Get events by type analytics not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by type analytics", e);
            return ApiResponse.error("Error retrieving events by type analytics", "EVENTS_BY_TYPE_ANALYTICS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<Object>> getEventsByTriggeredByAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Implementation for getting events by triggered by analytics
            return ApiResponse.error("Get events by triggered by analytics not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by triggered by analytics", e);
            return ApiResponse.error("Error retrieving events by triggered by analytics", "EVENTS_BY_TRIGGERED_BY_ANALYTICS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<Object>> getEventsByChannelAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Implementation for getting events by channel analytics
            return ApiResponse.error("Get events by channel analytics not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by channel analytics", e);
            return ApiResponse.error("Error retrieving events by channel analytics", "EVENTS_BY_CHANNEL_ANALYTICS_RETRIEVAL_ERROR");
        }
    }

    public ApiResponse<List<Object>> getEventsByBranchAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Implementation for getting events by branch analytics
            return ApiResponse.error("Get events by branch analytics not implemented", "NOT_IMPLEMENTED");
        } catch (Exception e) {
            log.error("Error retrieving events by branch analytics", e);
            return ApiResponse.error("Error retrieving events by branch analytics", "EVENTS_BY_BRANCH_ANALYTICS_RETRIEVAL_ERROR");
        }
    }

    // Helper method to convert entity to DTO
    private AccountLifecycleEventDTO convertToDTO(AccountLifecycleEvent event) {
        return AccountLifecycleEventDTO.builder()
            .id(event.getId() != null ? event.getId().toString() : null)
            .accountId(event.getAccountId() != null ? event.getAccountId().toString() : null)
            .customerId(event.getCustomerId())
            .eventType(event.getEventType() != null ? event.getEventType().toString() : null)
            .eventTimestamp(event.getEventTimestamp())
            .eventDescription(event.getEventDescription())
            .previousStatus(event.getPreviousStatus())
            .newStatus(event.getNewStatus())
            .triggeredBy(event.getTriggeredBy())
            .triggerReason(event.getTriggerReason())
            .eventData(event.getEventData())
            .isAutomated(event.getIsAutomated())
            .requiresApproval(event.getRequiresApproval())
            .approvedBy(event.getApprovedBy())
            .approvedAt(event.getApprovedAt())
            .notes(event.getNotes())
            .createdAt(event.getCreatedAt())
            .updatedAt(event.getUpdatedAt())
            .build();
    }
}
