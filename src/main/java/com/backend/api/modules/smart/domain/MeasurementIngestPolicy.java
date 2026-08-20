package com.backend.api.modules.smart.domain;

import org.springframework.stereotype.Component;

@Component
public class MeasurementIngestPolicy {
    
    public boolean isApiKeyValid(String providedKey, String expectedKey) {
        if (expectedKey == null) {
            return false;
        }
        return providedKey.equals(expectedKey);
    }
}
