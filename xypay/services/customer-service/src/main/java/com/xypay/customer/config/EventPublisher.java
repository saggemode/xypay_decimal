package com.xypay.customer.config;

import com.xypay.common.dto.BaseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishEvent(String topic, BaseEvent event) {
        try {
            log.info("Publishing event to topic {}: {}", topic, event.getEventType());
            kafkaTemplate.send(topic, event);
        } catch (Exception e) {
            log.error("Error publishing event to topic {}: {}", topic, e.getMessage(), e);
        }
    }

    public void publishCustomerEvent(BaseEvent event) {
        publishEvent("customer-events", event);
    }

    public void publishKYCEvent(BaseEvent event) {
        publishEvent("kyc-events", event);
    }

    public void publishAuthenticationEvent(BaseEvent event) {
        publishEvent("authentication-events", event);
    }

    public void publishLifecycleEvent(BaseEvent event) {
        publishEvent("lifecycle-events", event);
    }
}
