package com.probestack.forgestudio.design.advice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.probestack.forgestudio.design.exception.ApiError;
import com.probestack.forgestudio.design.exception.ApiException;
import com.probestack.forgestudio.design.validation.GeneratedValidationException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/business/global-docs-verification/v1/status");

    GlobalExceptionHandlerTest() {
        ReflectionTestUtils.setField(handler, "includeSystemMessage", true);
        ReflectionTestUtils.setField(handler, "includeStacktrace", false);
        ReflectionTestUtils.setField(handler, "includeCorrelationId", true);
    }

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    private void expect(ResponseEntity<ApiError> answer, HttpStatus status, String code) {
        assertEquals(status, answer.getStatusCode());
        assertEquals(code, answer.getBody().getCode());
        assertEquals("/business/global-docs-verification/v1/status", answer.getBody().getPath());
        assertNotNull(answer.getBody().getTimestamp());
    }

    @Test
    void anApiExceptionKeepsItsStatusAndCode() {
        expect(handler.handleApiException(ApiException.of(HttpStatus.BAD_GATEWAY, "upstream_unreachable", "user", "system"), request),
                HttpStatus.BAD_GATEWAY, "upstream_unreachable");
    }

    @Test
    void theFactoriesOfApiExceptionCarryTheRightStatus() {
        assertEquals(HttpStatus.BAD_REQUEST, ApiException.badRequest("u", "s").getStatus());
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ApiException.businessError("rule", "u", "s").getStatus());
        assertEquals(HttpStatus.CONFLICT, ApiException.conflict("u", "s").getStatus());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ApiException.databaseError("s").getStatus());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ApiException.internalError("s").getStatus());
        assertEquals(HttpStatus.NOT_IMPLEMENTED, ApiException.notImplemented("s").getStatus());
        ApiException notFound = ApiException.notFound("Thing", 7);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatus());
        assertTrue(notFound.getSystemMessage().contains("Thing was not found for id 7"));
        assertEquals("Requested resource was not found", notFound.getUserMessage());
        assertEquals(ApiException.RESOURCE_NOT_FOUND, notFound.getCode());
    }

    @Test
    void aValidationFailureIsA400WithTheFieldMessages() {
        ResponseEntity<ApiError> answer = handler.handleGeneratedValidation(
                new GeneratedValidationException(List.of("field tenantId size must be between 0 and 16")), request);

        expect(answer, HttpStatus.BAD_REQUEST, "validation_error");
        assertTrue(answer.getBody().getSystemMessage().contains("tenantId"));
    }

    @Test
    void aConstraintViolationIsA400() {
        expect(handler.handleConstraintViolation(new ConstraintViolationException("bad", Set.of()), request),
                HttpStatus.BAD_REQUEST, "validation_error");
    }

    @Test
    void aMissingHeaderNamesTheHeader() throws Exception {
        MissingRequestHeaderException exception = new MissingRequestHeaderException("efx-client-correlationId",
                new org.springframework.core.MethodParameter(GlobalExceptionHandlerTest.class.getDeclaredMethod("clearMdc"), -1));

        ResponseEntity<ApiError> answer = handler.handleMissingHeader(exception, request);

        expect(answer, HttpStatus.BAD_REQUEST, "missing_request_header");
        assertTrue(answer.getBody().getSystemMessage().contains("efx-client-correlationId"));
    }

    @Test
    void aMissingParameterNamesTheParameter() {
        ResponseEntity<ApiError> answer = handler.handleMissingParameter(new MissingServletRequestParameterException("page", "int"), request);

        expect(answer, HttpStatus.BAD_REQUEST, "missing_request_parameter");
        assertTrue(answer.getBody().getSystemMessage().contains("page"));
    }

    @Test
    void aParameterOfTheWrongTypeIsA400() {
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);
        when(exception.getName()).thenReturn("page");
        when(exception.getMessage()).thenReturn("not a number");

        expect(handler.handleTypeMismatch(exception, request), HttpStatus.BAD_REQUEST, "invalid_request_parameter");
    }

    @Test
    void anUnreadableBodyIsA400() {
        expect(handler.handleUnreadableBody(new HttpMessageNotReadableException("bad json", new MockHttpInputMessage(new byte[0])), request),
                HttpStatus.BAD_REQUEST, "invalid_request_body");
    }

    @Test
    void anUnknownPathIsA404() {
        expect(handler.handleNotFound(new NoHandlerFoundException("GET", "/x", null), request), HttpStatus.NOT_FOUND, "resource_not_found");
        expect(handler.handleNotFound(new NoResourceFoundException(org.springframework.http.HttpMethod.GET, "/x"), request),
                HttpStatus.NOT_FOUND, "resource_not_found");
    }

    @Test
    void aResponseStatusExceptionKeepsItsStatus() {
        expect(handler.handleResponseStatus(new ResponseStatusException(HttpStatus.NOT_FOUND, "nothing"), request),
                HttpStatus.NOT_FOUND, "resource_not_found");
        expect(handler.handleResponseStatus(new ResponseStatusException(HttpStatus.FORBIDDEN, "no"), request),
                HttpStatus.FORBIDDEN, "request_failed");
    }

    @Test
    void anythingElseIsA500WithoutALeak() {
        ResponseEntity<ApiError> answer = handler.handleGeneric(new IllegalStateException("boom"), request);

        expect(answer, HttpStatus.INTERNAL_SERVER_ERROR, "internal_server_error");
        assertEquals("Unexpected service error", answer.getBody().getUserMessage());
        assertNull(answer.getBody().getStackTrace());
    }

    @Test
    void theCorrelationIdComesFromTheLogContextOrTheHeader() {
        MDC.put("correlationId", "from-mdc");
        assertEquals("from-mdc", handler.handleGeneric(new RuntimeException("x"), request).getBody().getCorrelationId());

        MDC.clear();
        request.addHeader("X-Correlation-ID", "from\nheader");
        assertEquals("from_header", handler.handleGeneric(new RuntimeException("x"), request).getBody().getCorrelationId());
    }

    @Test
    void theStackTraceIsOnlyIncludedWhenAskedFor() {
        ReflectionTestUtils.setField(handler, "includeStacktrace", true);
        ReflectionTestUtils.setField(handler, "includeSystemMessage", false);

        ApiError error = handler.handleGeneric(new IllegalStateException("boom"), request).getBody();

        assertTrue(error.getStackTrace().startsWith("java.lang.IllegalStateException: boom"));
        assertTrue(error.getStackTrace().contains("\n\tat "));
        assertNull(error.getSystemMessage());
        assertFalse(error.getStackTrace().isEmpty());
    }

    @Test
    void theErrorObjectHoldsItsValues() {
        ApiError error = new ApiError();
        error.setStatus(418);
        error.setCode("teapot");
        error.setUserMessage("u");
        error.setSystemMessage("s");
        error.setPath("/p");
        error.setCorrelationId("c");
        error.setStackTrace("t");
        error.setTimestamp(java.time.Instant.EPOCH);

        assertEquals(418, error.getStatus());
        assertEquals("teapot", error.getCode());
        assertEquals("u", error.getUserMessage());
        assertEquals("s", error.getSystemMessage());
        assertEquals("/p", error.getPath());
        assertEquals("c", error.getCorrelationId());
        assertEquals("t", error.getStackTrace());
        assertEquals(java.time.Instant.EPOCH, error.getTimestamp());
    }

    @Test
    void aFormatThatCannotBeGivenIsA406WithTheFormatsThatCan() {
        HttpMediaTypeNotAcceptableException exception =
                new HttpMediaTypeNotAcceptableException(List.of(org.springframework.http.MediaType.TEXT_PLAIN));

        ResponseEntity<ApiError> answer = handler.handleNotAcceptable(exception, request);

        expect(answer, HttpStatus.NOT_ACCEPTABLE, "not_acceptable");
        assertTrue(answer.getBody().getSystemMessage().contains("text/plain"));
        assertEquals(org.springframework.http.MediaType.APPLICATION_JSON, answer.getHeaders().getContentType());
    }
}
