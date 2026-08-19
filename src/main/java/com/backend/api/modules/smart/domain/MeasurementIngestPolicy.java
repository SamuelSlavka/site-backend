package com.backend.api.modules.smart.domain;

import org.springframework.stereotype.Component;

@Component
public class MeasurementIngestPolicy {
    public boolean isApiKeyValid(String providedApiKey, String expectedApiKey) {
        return expectedApiKey != null && expectedApiKey.equals(providedApiKey);
    }
}
