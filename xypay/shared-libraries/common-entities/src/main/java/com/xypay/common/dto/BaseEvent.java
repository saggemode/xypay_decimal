package com.xypay.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseEvent {
    
    private String eventType;
    private UUID entityId;
    private Object data;
    private LocalDateTime timestamp;
    private String source;
    private String version = "1.0";
    private UUID correlationId;
}
