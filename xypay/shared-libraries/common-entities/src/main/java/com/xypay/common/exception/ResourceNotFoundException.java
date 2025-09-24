package com.xypay.common.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ResourceNotFoundException extends BusinessException {
    
    private final String resourceType;
    private final UUID resourceId;
    
    public ResourceNotFoundException(String resourceType, UUID resourceId) {
        super(String.format("%s with ID %s not found", resourceType, resourceId), "RESOURCE_NOT_FOUND");
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    
    public ResourceNotFoundException(String resourceType, String identifier) {
        super(String.format("%s with identifier %s not found", resourceType, identifier), "RESOURCE_NOT_FOUND");
        this.resourceType = resourceType;
        this.resourceId = null;
    }
}
