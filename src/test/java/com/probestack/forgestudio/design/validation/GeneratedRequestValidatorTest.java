package com.probestack.forgestudio.design.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.probestack.forgestudio.design.config.validation.ValidationProperties;
import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class GeneratedRequestValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final ValidationProperties properties = new ValidationProperties();
    private final GeneratedRequestValidator requestValidator = new GeneratedRequestValidator(properties, validator);

    private static DocVerifyStatusRequest valid() {
        DocVerifyStatusRequest request = new DocVerifyStatusRequest();
        request.setTenantId("companyCustomer");
        request.setApplicationId("demoApp");
        request.setConsumerId("consumer");
        request.setReferenceTransactionId("reference");
        return request;
    }

    @Test
    void aValidRequestPasses() {
        properties.setEnabled(true);

        assertDoesNotThrow(() -> requestValidator.validate("documentVerificationStatus", valid()));
    }

    @Test
    void aRequestThatBreaksTheSchemaIsRefusedWithEveryProblemSorted() {
        properties.setEnabled(true);
        DocVerifyStatusRequest request = valid();
        request.setTenantId("this-is-much-too-long");
        request.setConsumerId(null);

        GeneratedValidationException refused = assertThrows(GeneratedValidationException.class,
                () -> requestValidator.validate("documentVerificationStatus", request));

        assertTrue(refused.getErrors().size() >= 2, refused.getErrors().toString());
        assertTrue(refused.getErrors().get(0).startsWith("field consumerId"));
        assertTrue(refused.getErrors().stream().anyMatch(e -> e.startsWith("field tenantId")));
    }

    @Test
    void nothingIsCheckedWhenValidationIsOff() {
        properties.setEnabled(false);

        assertDoesNotThrow(() -> requestValidator.validate("documentVerificationStatus", new DocVerifyStatusRequest()));
    }

    @Test
    void aMissingBodyIsLeftToTheController() {
        properties.setEnabled(true);

        assertDoesNotThrow(() -> requestValidator.validate("documentVerificationStatus", null));
    }
}
