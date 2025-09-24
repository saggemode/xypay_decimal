package com.xypay.customer.service;

import com.xypay.common.entity.Customer;
import com.xypay.common.entity.CorporateCustomer;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.customer.repository.CustomerLifecycleEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerLifecycleService {

    private final CustomerLifecycleEventRepository lifecycleEventRepository;

    public void recordEvent(UUID customerId, UUID corporateCustomerId, 
                          CustomerLifecycleEvent.EventType eventType, 
                          String eventDescription, String previousStatus, 
                          String newStatus, String triggeredBy, 
                          String triggerReason, Boolean isAutomated, 
                          Boolean requiresApproval) {
        try {
            CustomerLifecycleEvent event = new CustomerLifecycleEvent();
            
            if (customerId != null) {
                Customer customer = new Customer();
                customer.setId(customerId);
                event.setCustomer(customer);
            }
            
            if (corporateCustomerId != null) {
                CorporateCustomer corporateCustomer = new CorporateCustomer();
                corporateCustomer.setId(corporateCustomerId);
                event.setCorporateCustomer(corporateCustomer);
            }
            
            event.setEventType(eventType);
            event.setEventTimestamp(LocalDateTime.now());
            event.setEventDescription(eventDescription);
            event.setPreviousStatus(previousStatus);
            event.setNewStatus(newStatus);
            event.setTriggeredBy(triggeredBy);
            event.setTriggerReason(triggerReason);
            event.setIsAutomated(isAutomated);
            event.setRequiresApproval(requiresApproval);
            event.setCreatedAt(LocalDateTime.now());
            
            lifecycleEventRepository.save(event);
            
            log.info("Recorded lifecycle event: {} for customer: {}", eventType, customerId);
            
        } catch (Exception e) {
            log.error("Error recording lifecycle event: {}", e.getMessage(), e);
        }
    }

    public List<CustomerLifecycleEvent> getCustomerLifecycleEvents(UUID customerId) {
        return lifecycleEventRepository.findActiveByCustomerIdOrderByTimestamp(customerId);
    }

    public List<CustomerLifecycleEvent> getCorporateCustomerLifecycleEvents(UUID corporateCustomerId) {
        return lifecycleEventRepository.findActiveByCorporateCustomerIdOrderByTimestamp(corporateCustomerId);
    }
}