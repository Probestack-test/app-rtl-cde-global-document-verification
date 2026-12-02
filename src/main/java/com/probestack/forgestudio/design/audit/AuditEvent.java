package com.probestack.forgestudio.design.audit;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * One line of the audit trail: who called which operation, when, what the provider answered.
 *
 * <p>Nothing here is personal data. The phone number, the images and the document details never reach the audit
 * trail; the consumer is kept only as a one way hash, so a record can be matched to a consumer by someone who
 * already knows the id, and cannot be read back into one.</p>
 *
 * @param id                      identifier of the record, set by the database
 * @param occurredAt              when the call was received
 * @param actor                   the client the access token was issued to (the {@code sub} of the token)
 * @param operation               name of the operation, for example {@code documentVerificationStatus}
 * @param method                  HTTP method of the call
 * @param path                    path of the call
 * @param correlationId           the {@code efx-client-correlationId} sent by the caller
 * @param idempotencyKey          the {@code Idempotency-Key} of the call, when there was one
 * @param replayed                true when the answer was repeated from an earlier call with the same key
 * @param outcome                 SUCCESS, UPSTREAM_ERROR (the provider answered with an error) or FAILED (no answer)
 * @param upstreamStatus          status the caller received, absent when no answer was available
 * @param upstreamTransactionId   {@code efx-transaction-id} of the provider's answer
 * @param errorCode               code of the failure when there was no answer from the provider
 * @param durationMs              time the call took, in milliseconds
 * @param tenantId                tenant of the request
 * @param applicationId           application of the request
 * @param referenceTransactionId  reference of the verification
 * @param consumerHash            SHA-256 of the consumer id
 */
@Document(collection = "global_document_verification_audit_log")
public record AuditEvent(
        @Id String id,
        Instant occurredAt,
        String actor,
        String operation,
        String method,
        String path,
        String correlationId,
        String idempotencyKey,
        boolean replayed,
        String outcome,
        Integer upstreamStatus,
        String upstreamTransactionId,
        String errorCode,
        long durationMs,
        String tenantId,
        String applicationId,
        String referenceTransactionId,
        String consumerHash) {
}
