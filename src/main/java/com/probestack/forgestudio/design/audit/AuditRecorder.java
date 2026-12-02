package com.probestack.forgestudio.design.audit;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Writes audit records without ever holding up or failing the call they describe. A record is queued and written by
 * a background thread; when the database is away or the queue is full the record is dropped and a warning is logged,
 * because an answer for the caller matters more than its audit line.
 */
@Component
public class AuditRecorder {

    private static final Logger log = LoggerFactory.getLogger(AuditRecorder.class);

    private final AuditRepository repository;
    private final AuditProperties properties;
    private final ThreadPoolExecutor executor;

    /**
     * Creates the recorder.
     *
     * @param repository where records are stored
     * @param properties the audit settings
     */
    public AuditRecorder(AuditRepository repository, AuditProperties properties) {
        this.repository = repository;
        this.properties = properties;
        this.executor = new ThreadPoolExecutor(1, 2, 30, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(Math.max(1, properties.getQueueCapacity())), runnable -> {
                    Thread thread = new Thread(runnable, "audit-writer");
                    thread.setDaemon(true);
                    return thread;
                }, (runnable, pool) -> log.warn("Audit queue is full, a record was dropped"));
    }

    /**
     * Queues a record to be written.
     *
     * @param event the record
     */
    public void record(AuditEvent event) {
        if (!properties.isEnabled()) {
            return;
        }
        executor.execute(() -> write(event));
    }

    private void write(AuditEvent event) {
        try {
            repository.save(event);
        } catch (RuntimeException exception) {
            // only the type is logged: the message of a driver error can carry the connection string
            log.warn("Audit record could not be written. operation={}, correlationId={}, errorType={}",
                    event.operation(), event.correlationId(), exception.getClass().getSimpleName());
        }
    }

    /**
     * Waits until the queued records are written; used by tests and at shutdown.
     *
     * @param timeoutMillis the longest time to wait
     * @return true when everything was written in time
     */
    public boolean flush(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            if (executor.getQueue().isEmpty() && executor.getActiveCount() == 0) {
                return true;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    /** Lets the queued records be written before the service stops. */
    @jakarta.annotation.PreDestroy
    void shutdown() {
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
