package com.backend.api.modules.smart.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeasurementIngestPolicyTest {
    private final MeasurementIngestPolicy policy = new MeasurementIngestPolicy();

    @Test
    void acceptsMatchingApiKey() {
        assertTrue(policy.isApiKeyValid("abc", "abc"));
    }

    @Test
    void rejectsWrongApiKey() {
        assertFalse(policy.isApiKeyValid("abc", "def"));
    }

    @Test
    void rejectsWhenExpectedIsMissing() {
        assertFalse(policy.isApiKeyValid("abc", null));
    }
}
