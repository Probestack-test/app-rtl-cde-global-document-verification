package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.probestack.forgestudio.design.audit.AuditEvent;
import com.probestack.forgestudio.design.audit.AuditRecorder;
import com.probestack.forgestudio.design.exception.ApiException;
import com.probestack.forgestudio.design.logging.BusinessOperationLogger;
import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** The proxy on its own, without a web server: what it hands to the client and what it records. */
class EquifaxProxyTest {

    private final EquifaxClient client = mock(EquifaxClient.class);
    private final AuditRecorder audit = mock(AuditRecorder.class);
    private final BusinessOperationLogger logger = mock(BusinessOperationLogger.class);
    private final EquifaxProxy proxy = new EquifaxProxy(client, new IdempotencyStore(Duration.ofHours(1)), audit, new ObjectMapper(), logger);

    private static DocVerifyStatusRequest typed() {
        DocVerifyStatusRequest request = new DocVerifyStatusRequest();
        request.setTenantId("companyCustomer");
        request.setApplicationId("demoApp");
        request.setConsumerId("consumer-1");
        request.setReferenceTransactionId("ref-1");
        return request;
    }

    private static UpstreamResponse answer(int status, String contentType, String body) {
        return new UpstreamResponse(status, contentType, Map.of("efx-transaction-id", "tx-9"), body.getBytes(StandardCharsets.UTF_8));
    }

    @BeforeEach
    void signIn() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("client-1", "n/a"));
    }

    @AfterEach
    void clean() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void withoutARequestContextTheTypedRequestIsWrittenAsJson() {
        when(client.post(eq("/status"), any(), eq("corr-1"), any())).thenReturn(answer(200, "application/json", "{\"ok\":true}"));

        ResponseEntity<Object> result = proxy.forwardJson("documentVerificationStatus", "/status", "corr-1", typed());

        assertEquals(200, result.getStatusCode().value());
        ArgumentCaptor<byte[]> sent = ArgumentCaptor.forClass(byte[].class);
        verify(client).post(eq("/status"), sent.capture(), eq("corr-1"), any());
        String json = new String(sent.getValue(), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"tenantId\":\"companyCustomer\""));
        assertTrue(json.contains("\"referenceTransactionId\":\"ref-1\""));
    }

    @Test
    void theAcceptHeaderAndKeyOfTheCallerAreUsed() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/x");
        request.addHeader("Accept", "image/jpeg");
        request.addHeader("Idempotency-Key", "key-1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        when(client.post(any(), any(), any(), any())).thenReturn(answer(200, "image/jpeg", "bytes"));

        proxy.forwardBinary("documentVerificationImages", "/image-requests", "corr-2", typed());
        ResponseEntity<Resource> second = proxy.forwardBinary("documentVerificationImages", "/image-requests", "corr-2", typed());

        verify(client).post(eq("/image-requests"), any(), eq("corr-2"), eq("image/jpeg"));
        assertEquals("true", second.getHeaders().getFirst("Idempotent-Replayed"));
    }

    @Test
    void anAnswerWithoutAContentTypeIsServedAsJson() {
        when(client.post(any(), any(), any(), any())).thenReturn(answer(200, null, "{}"));

        ResponseEntity<Object> result = proxy.forwardJson("documentVerificationStatus", "/status", "c", typed());

        assertEquals(MediaType.APPLICATION_JSON, result.getHeaders().getContentType());
    }

    @Test
    void aProviderErrorIsHandedBackAndAudited() {
        when(client.post(any(), any(), any(), any())).thenReturn(answer(422, "application/json", "{\"efxErrorCode\":\"422.01\"}"));

        ResponseEntity<Object> result = proxy.forwardJson("documentVerificationStatus", "/status", "c", typed());

        assertEquals(422, result.getStatusCode().value());
        assertArrayEquals("{\"efxErrorCode\":\"422.01\"}".getBytes(StandardCharsets.UTF_8), (byte[]) result.getBody());
        ArgumentCaptor<AuditEvent> event = ArgumentCaptor.forClass(AuditEvent.class);
        verify(audit).record(event.capture());
        assertEquals("UPSTREAM_ERROR", event.getValue().outcome());
        assertEquals(422, event.getValue().upstreamStatus());
        assertEquals("client-1", event.getValue().actor());
        assertEquals("tx-9", event.getValue().upstreamTransactionId());
    }

    @Test
    void aFailureIsAuditedWithItsCodeAndThrownOn() {
        when(client.post(any(), any(), any(), any()))
                .thenThrow(ApiException.of(HttpStatus.GATEWAY_TIMEOUT, "upstream_timeout", "slow", "slow"));

        ApiException failure = assertThrows(ApiException.class, () -> proxy.forwardJson("documentVerificationStatus", "/status", "c", typed()));

        assertEquals("upstream_timeout", failure.getCode());
        ArgumentCaptor<AuditEvent> event = ArgumentCaptor.forClass(AuditEvent.class);
        verify(audit).record(event.capture());
        assertEquals("FAILED", event.getValue().outcome());
        assertEquals("upstream_timeout", event.getValue().errorCode());
        assertNull(event.getValue().upstreamStatus());
    }

    @Test
    void anUnexpectedFailureIsAuditedAsABusinessFailure() {
        when(client.post(any(), any(), any(), any())).thenThrow(new IllegalStateException("boom"));

        assertThrows(IllegalStateException.class, () -> proxy.forwardJson("documentVerificationStatus", "/status", "c", typed()));

        ArgumentCaptor<AuditEvent> event = ArgumentCaptor.forClass(AuditEvent.class);
        verify(audit).record(event.capture());
        assertEquals("business_operation_failed", event.getValue().errorCode());
    }

    @Test
    void theAuditRecordKeepsTheConsumerOnlyAsAHash() {
        when(client.post(any(), any(), any(), any())).thenReturn(answer(200, "application/json", "{}"));

        proxy.forwardJson("documentVerificationStatus", "/status", "c", typed());

        ArgumentCaptor<AuditEvent> event = ArgumentCaptor.forClass(AuditEvent.class);
        verify(audit).record(event.capture());
        assertEquals(IdempotencyStore.hashOf("consumer-1"), event.getValue().consumerHash());
        assertTrue(!event.getValue().toString().contains("consumer-1"));
    }

    @Test
    void aCallWithoutASignedInClientIsAuditedAsAnonymous() {
        SecurityContextHolder.clearContext();
        when(client.post(any(), any(), any(), any())).thenReturn(answer(200, "application/json", "{}"));

        proxy.forwardJson("documentVerificationStatus", "/status", "c", typed());

        ArgumentCaptor<AuditEvent> event = ArgumentCaptor.forClass(AuditEvent.class);
        verify(audit).record(event.capture());
        assertEquals("anonymous", event.getValue().actor());
    }
}
