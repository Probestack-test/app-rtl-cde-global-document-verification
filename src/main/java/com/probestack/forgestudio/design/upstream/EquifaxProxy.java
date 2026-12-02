package com.probestack.forgestudio.design.upstream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.probestack.forgestudio.design.audit.AuditEvent;
import com.probestack.forgestudio.design.audit.AuditRecorder;
import com.probestack.forgestudio.design.exception.ApiException;
import com.probestack.forgestudio.design.logging.BusinessOperationEvent;
import com.probestack.forgestudio.design.logging.BusinessOperationLogger;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

/**
 * The business logic of this service: an operation is answered by the provider. The request is passed on exactly
 * as it came, the provider's status and body come back exactly as they were sent. Every call leaves one audit
 * record, and a call that carries an {@code Idempotency-Key} is never sent to the provider twice.
 */
@Component
public class EquifaxProxy {

    static final String IDEMPOTENCY_HEADER = "Idempotency-Key";
    static final String REPLAY_HEADER = "Idempotent-Replayed";

    private final EquifaxClient client;
    private final IdempotencyStore idempotency;
    private final AuditRecorder audit;
    private final ObjectMapper objectMapper;
    private final BusinessOperationLogger businessOperationLogger;

    /**
     * Creates the proxy.
     *
     * @param client                  sends requests to the provider
     * @param idempotency             remembers answers by idempotency key
     * @param audit                   records every call
     * @param objectMapper            reads the request body for the audit record
     * @param businessOperationLogger writes the business operation log line
     */
    public EquifaxProxy(EquifaxClient client, IdempotencyStore idempotency, AuditRecorder audit,
            ObjectMapper objectMapper, BusinessOperationLogger businessOperationLogger) {
        this.client = client;
        this.idempotency = idempotency;
        this.audit = audit;
        this.objectMapper = objectMapper;
        this.businessOperationLogger = businessOperationLogger;
    }

    /**
     * Forwards an operation that answers with JSON.
     *
     * <p>The generated response types of some operations are interfaces without a single property, so the answer
     * is carried as the bytes the provider sent. The cast only changes the declared type: Spring writes the entity
     * by the class of the body it holds, and the body is {@code byte[]}.</p>
     *
     * @param operation    name of the operation, for the logs
     * @param path         path of the operation at the provider, for example {@code /status}
     * @param correlationId the {@code efx-client-correlationId} of the caller
     * @param typedRequest the request as the controller read it; used only when the raw body is not available
     * @param <T>          the declared response type of the operation
     * @return the provider's status, headers and body
     */
    @SuppressWarnings("unchecked")
    public <T> ResponseEntity<T> forwardJson(String operation, String path, String correlationId, Object typedRequest) {
        UpstreamResponse answer = call(operation, path, correlationId, typedRequest);
        return (ResponseEntity<T>) toEntity(answer, answer.body());
    }

    /**
     * Forwards /image-requests, which answers with an image or a PDF when it succeeds and with JSON when it does not.
     *
     * @param operation    name of the operation, for the logs
     * @param path         path of the operation at the provider
     * @param correlationId the {@code efx-client-correlationId} of the caller
     * @param typedRequest the request as the controller read it
     * @return the provider's status, headers and body
     */
    public ResponseEntity<Resource> forwardBinary(String operation, String path, String correlationId, Object typedRequest) {
        UpstreamResponse answer = call(operation, path, correlationId, typedRequest);
        return toEntity(answer, new ByteArrayResource(answer.body()));
    }

    private UpstreamResponse call(String operation, String path, String correlationId, Object typedRequest) {
        long startedAt = System.nanoTime();
        Instant occurredAt = Instant.now();
        HttpServletRequest current = currentRequest();
        String actor = actor();
        String key = current == null ? null : current.getHeader(IDEMPOTENCY_HEADER);
        byte[] body = null;
        IdempotencyStore.Result result = null;
        RuntimeException failure = null;
        try {
            byte[] sent = rawBody(current, typedRequest);
            body = sent;
            String accept = current == null ? null : current.getHeader(HttpHeaders.ACCEPT);
            result = idempotency.execute(actor, path, key, sent, () -> client.post(path, sent, correlationId, accept));
            return result.replayed() ? withReplayMarker(result.response()) : result.response();
        } catch (RuntimeException exception) {
            failure = exception;
            throw exception;
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000L;
            logOperation(operation, result, failure, durationMs);
            audit.record(auditEvent(operation, path, actor, correlationId, key, body, result, failure, occurredAt, durationMs));
        }
    }

    private static UpstreamResponse withReplayMarker(UpstreamResponse answer) {
        Map<String, String> headers = new LinkedHashMap<>(answer.headers());
        headers.put(REPLAY_HEADER, "true");
        return new UpstreamResponse(answer.status(), answer.contentType(), headers, answer.body());
    }

    private <B> ResponseEntity<B> toEntity(UpstreamResponse answer, B body) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(answer.status());
        if (answer.contentType() != null) {
            builder.contentType(MediaType.parseMediaType(answer.contentType()));
        } else if (answer.body().length > 0) {
            builder.contentType(MediaType.APPLICATION_JSON);
        }
        answer.headers().forEach(builder::header);
        return builder.body(body);
    }

    /**
     * The bytes of the request as the caller sent them. Re-writing the parsed object would change values (the
     * generated model turns the string "1" into the number 1) and would lose anything the model does not know.
     */
    private byte[] rawBody(HttpServletRequest request, Object typedRequest) {
        ContentCachingRequestWrapper wrapper = request == null ? null
                : WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        if (wrapper != null && wrapper.getContentAsByteArray().length > 0) {
            return wrapper.getContentAsByteArray();
        }
        try {
            return objectMapper.writeValueAsBytes(typedRequest);
        } catch (JsonProcessingException exception) {
            throw ApiException.badRequest("Request body is invalid", exception.getOriginalMessage());
        }
    }

    private static HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes servlet ? servlet.getRequest() : null;
    }

    private static String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null || authentication.getName() == null ? "anonymous" : authentication.getName();
    }

    private void logOperation(String operation, IdempotencyStore.Result result, RuntimeException failure, long durationMs) {
        BusinessOperationEvent.Builder event = BusinessOperationEvent.builder()
                .operation(operation)
                .resource("GlobalDocumentVerification")
                .action("FORWARD")
                .durationMs(durationMs);
        if (failure == null) {
            UpstreamResponse answer = result.response();
            String status = answer.isSuccess() ? "SUCCESS" : "UPSTREAM_" + answer.status();
            businessOperationLogger.record(event.status(result.replayed() ? "REPLAYED" : status).build());
            return;
        }
        String code = failure instanceof ApiException api ? api.getCode() : "business_operation_failed";
        businessOperationLogger.record(event.status("FAILED").errorCode(code).errorMessage(failure.getMessage()).build(), failure);
    }

    private AuditEvent auditEvent(String operation, String path, String actor, String correlationId, String key,
            byte[] body, IdempotencyStore.Result result, RuntimeException failure, Instant occurredAt, long durationMs) {
        JsonNode json = parse(body);
        UpstreamResponse answer = result == null ? null : result.response();
        String outcome = failure != null ? "FAILED" : (answer.isSuccess() ? "SUCCESS" : "UPSTREAM_ERROR");
        String consumer = text(json, "consumerId");
        return new AuditEvent(null, occurredAt, actor, operation, "POST", path, correlationId, key,
                result != null && result.replayed(), outcome,
                answer == null ? null : answer.status(),
                answer == null ? null : answer.headers().get("efx-transaction-id"),
                failure instanceof ApiException api ? api.getCode() : (failure == null ? null : "business_operation_failed"),
                durationMs, text(json, "tenantId"), text(json, "applicationId"), text(json, "referenceTransactionId"),
                consumer == null ? null : IdempotencyStore.hashOf(consumer));
    }

    private JsonNode parse(byte[] body) {
        if (body == null) {
            return null;
        }
        try {
            return objectMapper.readTree(body);
        } catch (java.io.IOException exception) {
            return null;
        }
    }

    private static String text(JsonNode json, String field) {
        return json == null || !json.hasNonNull(field) ? null : json.get(field).asText();
    }
}
