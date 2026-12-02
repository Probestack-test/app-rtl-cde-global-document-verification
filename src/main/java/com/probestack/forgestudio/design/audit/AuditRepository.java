package com.probestack.forgestudio.design.audit;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Stores and finds the audit trail of the service. */
public interface AuditRepository extends MongoRepository<AuditEvent, String> {

    /**
     * Finds the records of one verification.
     *
     * @param referenceTransactionId reference of the verification
     * @return the records, in no particular order
     */
    List<AuditEvent> findByReferenceTransactionId(String referenceTransactionId);

    /**
     * Finds the records of one call, by the correlation id the caller sent.
     *
     * @param correlationId the {@code efx-client-correlationId} of the call
     * @return the records, in no particular order
     */
    List<AuditEvent> findByCorrelationId(String correlationId);
}
