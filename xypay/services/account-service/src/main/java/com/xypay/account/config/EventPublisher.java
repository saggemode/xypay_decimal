package com.xypay.account.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xypay.common.entity.Account;
import com.xypay.common.entity.AccountLifecycleEvent;
import com.xypay.common.entity.AccountHold;
import com.xypay.common.entity.AccountLimit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishAccountCreated(Account account) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ACCOUNT_CREATED");
        event.put("accountId", account.getId());
        event.put("accountNumber", account.getAccountNumber());
        event.put("customerId", account.getCustomerId());
        event.put("accountType", account.getAccountType());
        event.put("status", account.getStatus());
        event.put("balance", account.getBalance());
        event.put("timestamp", LocalDateTime.now());
        event.put("branchCode", account.getBranchCode());

        publishEvent("account-events", event);
    }

    public void publishAccountUpdated(Account account, String updatedBy) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ACCOUNT_UPDATED");
        event.put("accountId", account.getId());
        event.put("accountNumber", account.getAccountNumber());
        event.put("customerId", account.getCustomerId());
        event.put("accountType", account.getAccountType());
        event.put("status", account.getStatus());
        event.put("balance", account.getBalance());
        event.put("updatedBy", updatedBy);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("account-events", event);
    }

    public void publishAccountClosed(Account account, String reason, String closedBy) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ACCOUNT_CLOSED");
        event.put("accountId", account.getId());
        event.put("accountNumber", account.getAccountNumber());
        event.put("customerId", account.getCustomerId());
        event.put("reason", reason);
        event.put("closedBy", closedBy);
        event.put("finalBalance", account.getBalance());
        event.put("timestamp", LocalDateTime.now());

        publishEvent("account-events", event);
    }

    public void publishAccountFrozen(Account account, String reason, String frozenBy) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ACCOUNT_FROZEN");
        event.put("accountId", account.getId());
        event.put("accountNumber", account.getAccountNumber());
        event.put("customerId", account.getCustomerId());
        event.put("reason", reason);
        event.put("frozenBy", frozenBy);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("account-events", event);
    }

    public void publishAccountUnfrozen(Account account, String reason, String unfrozenBy) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ACCOUNT_UNFROZEN");
        event.put("accountId", account.getId());
        event.put("accountNumber", account.getAccountNumber());
        event.put("customerId", account.getCustomerId());
        event.put("reason", reason);
        event.put("unfrozenBy", unfrozenBy);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("account-events", event);
    }

    public void publishBalanceChanged(UUID accountId, String accountNumber, BigDecimal oldBalance, 
                                    BigDecimal newBalance, BigDecimal amount, String transactionType, 
                                    String reference, String description) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "BALANCE_CHANGED");
        event.put("accountId", accountId);
        event.put("accountNumber", accountNumber);
        event.put("oldBalance", oldBalance);
        event.put("newBalance", newBalance);
        event.put("amount", amount);
        event.put("transactionType", transactionType);
        event.put("reference", reference);
        event.put("description", description);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("balance-events", event);
    }

    public void publishHoldPlaced(AccountHold hold) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "HOLD_PLACED");
        event.put("holdId", hold.getId());
        event.put("accountId", hold.getAccountId());
        event.put("amount", hold.getAmount());
        event.put("holdType", hold.getHoldType());
        event.put("holdReference", hold.getHoldReference());
        event.put("reason", hold.getReason());
        event.put("placedBy", hold.getPlacedBy());
        event.put("timestamp", LocalDateTime.now());

        publishEvent("hold-events", event);
    }

    public void publishHoldReleased(AccountHold hold, String releasedBy) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "HOLD_RELEASED");
        event.put("holdId", hold.getId());
        event.put("accountId", hold.getAccountId());
        event.put("amount", hold.getAmount());
        event.put("holdType", hold.getHoldType());
        event.put("holdReference", hold.getHoldReference());
        event.put("releasedBy", releasedBy);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("hold-events", event);
    }

    public void publishLimitCreated(AccountLimit limit) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "LIMIT_CREATED");
        event.put("limitId", limit.getId());
        event.put("accountId", limit.getAccountId());
        event.put("limitType", limit.getLimitType());
        event.put("limitAmount", limit.getLimitAmount());
        event.put("currentUsage", limit.getCurrentUsage());
        event.put("timestamp", LocalDateTime.now());

        publishEvent("limit-events", event);
    }

    public void publishLimitExceeded(AccountLimit limit, BigDecimal attemptedAmount) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "LIMIT_EXCEEDED");
        event.put("limitId", limit.getId());
        event.put("accountId", limit.getAccountId());
        event.put("limitType", limit.getLimitType());
        event.put("limitAmount", limit.getLimitAmount());
        event.put("currentUsage", limit.getCurrentUsage());
        event.put("attemptedAmount", attemptedAmount);
        event.put("timestamp", LocalDateTime.now());

        publishEvent("limit-events", event);
    }

    public void publishLifecycleEvent(AccountLifecycleEvent lifecycleEvent) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "LIFECYCLE_EVENT");
        event.put("eventId", lifecycleEvent.getId());
        event.put("accountId", lifecycleEvent.getAccountId());
        event.put("subAccountId", lifecycleEvent.getSubAccountId());
        event.put("eventType", lifecycleEvent.getEventType());
        event.put("description", lifecycleEvent.getDescription());
        event.put("triggeredBy", lifecycleEvent.getTriggeredBy());
        event.put("isAutomated", lifecycleEvent.getIsAutomated());
        event.put("requiresApproval", lifecycleEvent.getRequiresApproval());
        event.put("channel", lifecycleEvent.getChannel());
        event.put("branchCode", lifecycleEvent.getBranchCode());
        event.put("transactionId", lifecycleEvent.getTransactionId());
        event.put("customerId", lifecycleEvent.getCustomerId());
        event.put("timestamp", LocalDateTime.now());

        publishEvent("lifecycle-events", event);
    }

    private void publishEvent(String topic, Map<String, Object> event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, eventJson);
            log.debug("Published event to topic {}: {}", topic, eventJson);
        } catch (JsonProcessingException e) {
            log.error("Error publishing event to topic {}: {}", topic, event, e);
        }
    }
}
