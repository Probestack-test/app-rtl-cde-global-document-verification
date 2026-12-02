package com.probestack.forgestudio.design.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/** Personal data and credentials must never reach the logs. */
class SensitiveDataMaskerTest {

    private final LoggingProperties properties = new LoggingProperties();
    private final SensitiveDataMasker masker = new SensitiveDataMasker(properties, new ObjectMapper());

    @Test
    void credentialsAndPersonalFieldsAreMaskedByName() {
        for (String name : new String[] {"Authorization", "cookie", "client_secret", "phone", "email", "ssn", "consumerId", "documentFront", "selfieImage"}) {
            assertEquals("***", masker.mask(name, "value"), name);
        }
    }

    @Test
    void otherValuesAreKept() {
        assertEquals("companyCustomer", masker.mask("tenantId", "companyCustomer"));
    }

    @Test
    void aMissingValueIsEmpty() {
        assertEquals("", masker.mask("phone", null));
    }

    @Test
    void lineBreaksCannotForgeALogLine() {
        assertFalse(masker.mask("note", "first\nsecond\r\nthird").contains("\n"));
    }

    @Test
    void maskingCanBeSwitchedOff() {
        properties.getMasking().setEnabled(false);

        assertEquals("value", masker.mask("phone", "value"));
        assertEquals("{\"phone\":\"1\"}", masker.maskJsonBody("{\"phone\":\"1\"}"));
    }

    @Test
    void aQueryStringKeepsItsShapeAndMasksTheSecrets() {
        String masked = masker.maskQueryString("page=2&token=abc&phone=123%2045&flag");

        assertTrue(masked.contains("page=2"));
        assertTrue(masked.contains("token=***"));
        assertTrue(masked.contains("phone=***"));
        assertTrue(masked.endsWith("flag"));
        assertEquals("", masker.maskQueryString(" "));
        assertEquals("", masker.maskQueryString(null));
    }

    @Test
    void aJsonBodyIsMaskedAtEveryDepth() {
        String body = "{\"tenantId\":\"t\",\"identity\":{\"contact\":{\"countryCode\":61,\"phone\":1231231234}},"
                + "\"list\":[{\"email\":\"a@b.c\"},{\"ok\":1}],\"consumerId\":\"3e14\"}";

        String masked = masker.maskJsonBody(body);

        assertTrue(masked.contains("\"tenantId\":\"t\""));
        assertTrue(masked.contains("\"phone\":\"***\""));
        assertTrue(masked.contains("\"email\":\"***\""));
        assertTrue(masked.contains("\"consumerId\":\"***\""));
        assertFalse(masked.contains("1231231234"));
        assertFalse(masked.contains("a@b.c"));
        assertTrue(masked.contains("\"ok\":1"));
    }

    @Test
    void aBodyThatIsNotJsonIsReturnedSanitizedAndNeverFailsTheRequest() {
        assertEquals("not json", masker.maskJsonBody("not json"));
        assertEquals("", masker.maskJsonBody(null));
        assertEquals(" ", masker.maskJsonBody(" ")); // a blank body has nothing to hide
    }
}
