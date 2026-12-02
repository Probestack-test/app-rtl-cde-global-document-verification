package com.probestack.forgestudio.design.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

/**
 * Creates the indexes of the audit trail once the service is up, in the background. Automatic index creation is
 * left off because it connects to the database while the service starts, and a database that is away must never
 * stop the service.
 */
@Component
public class AuditIndexes {

    private static final Logger log = LoggerFactory.getLogger(AuditIndexes.class);

    private final MongoTemplate mongoTemplate;
    private final AuditProperties properties;

    /**
     * Creates the initializer.
     *
     * @param mongoTemplate talks to the database
     * @param properties    the audit settings
     */
    public AuditIndexes(MongoTemplate mongoTemplate, AuditProperties properties) {
        this.mongoTemplate = mongoTemplate;
        this.properties = properties;
    }

    /** Starts creating the indexes; failure is logged and tried again at the next start. */
    @EventListener(ApplicationReadyEvent.class)
    public void createInBackground() {
        if (!properties.isEnabled()) {
            return;
        }
        Thread thread = new Thread(this::create, "audit-indexes");
        thread.setDaemon(true);
        thread.start();
    }

    void create() {
        try {
            var indexes = mongoTemplate.indexOps(AuditEvent.class);
            indexes.ensureIndex(new Index().on("occurredAt", Sort.Direction.DESC).named("occurredAt_desc"));
            indexes.ensureIndex(new Index().on("correlationId", Sort.Direction.ASC).named("correlationId"));
            indexes.ensureIndex(new Index().on("referenceTransactionId", Sort.Direction.ASC).named("referenceTransactionId"));
            log.info("Audit indexes are in place");
        } catch (RuntimeException exception) {
            log.warn("Audit indexes could not be created, errorType={}", exception.getClass().getSimpleName());
        }
    }
}
