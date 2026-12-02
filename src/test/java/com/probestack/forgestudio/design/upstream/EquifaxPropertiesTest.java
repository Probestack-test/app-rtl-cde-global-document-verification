package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class EquifaxPropertiesTest {

    @Test
    void theDefaultsPointAtTheEquifaxSandboxWithTimeoutsWithinTenSeconds() {
        EquifaxProperties properties = new EquifaxProperties();

        assertEquals("https://api.sandbox.equifax.com/business/global-docs-verification/v1", properties.getBaseUrl());
        assertEquals("https://api.sandbox.equifax.com/v2/oauth/token", properties.getTokenUrl());
        assertTrue(properties.getConnectTimeout().compareTo(Duration.ofSeconds(10)) <= 0);
        assertTrue(properties.getReadTimeout().compareTo(Duration.ofSeconds(10)) <= 0);
    }

    @Test
    void itIsNotConfiguredUntilBothCredentialsAreSet() {
        EquifaxProperties properties = new EquifaxProperties();
        assertFalse(properties.isConfigured());

        properties.setClientId("id");
        assertFalse(properties.isConfigured());

        properties.setClientSecret(" ");
        assertFalse(properties.isConfigured());

        properties.setClientSecret("value");
        assertTrue(properties.isConfigured());
    }

    @Test
    void aTrailingSlashOfTheBaseUrlIsRemoved() {
        EquifaxProperties properties = new EquifaxProperties();

        properties.setBaseUrl("https://host.example/v1//");

        assertEquals("https://host.example/v1", properties.getBaseUrl());
    }

    @Test
    void allValuesCanBeChanged() {
        EquifaxProperties properties = new EquifaxProperties();
        properties.setTokenUrl("https://auth.example/token");
        properties.setScope("scope-a");
        properties.setConnectTimeout(Duration.ofSeconds(1));
        properties.setReadTimeout(Duration.ofSeconds(2));
        properties.setTokenRefreshSkew(Duration.ofSeconds(3));
        properties.setBaseUrl(null);

        assertEquals("https://auth.example/token", properties.getTokenUrl());
        assertEquals("scope-a", properties.getScope());
        assertEquals(Duration.ofSeconds(1), properties.getConnectTimeout());
        assertEquals(Duration.ofSeconds(2), properties.getReadTimeout());
        assertEquals(Duration.ofSeconds(3), properties.getTokenRefreshSkew());
        assertFalse(properties.isConfigured());
    }
}
