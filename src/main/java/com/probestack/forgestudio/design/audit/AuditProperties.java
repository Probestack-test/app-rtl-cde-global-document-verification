package com.probestack.forgestudio.design.audit;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings of the audit trail. */
@ConfigurationProperties(prefix = "app.audit")
public class AuditProperties {

    private boolean enabled = true;
    private int queueCapacity = 500;
    private Duration databaseTimeout = Duration.ofSeconds(3);

    /**
     * Tells whether audit records are written.
     *
     * @return true when they are
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Switches the audit trail on or off.
     *
     * @param enabled true to write audit records
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Number of records that may wait to be written; a call never waits for the database, and a record that finds
     * the queue full is dropped with a warning.
     *
     * @return the capacity of the queue
     */
    public int getQueueCapacity() {
        return queueCapacity;
    }

    /**
     * Sets the number of records that may wait to be written.
     *
     * @param queueCapacity the capacity of the queue
     */
    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    /**
     * How long the database may take to connect or to answer before the driver gives up.
     *
     * @return the timeout
     */
    public Duration getDatabaseTimeout() {
        return databaseTimeout;
    }

    /**
     * Sets how long the database may take to connect or to answer.
     *
     * @param databaseTimeout the timeout
     */
    public void setDatabaseTimeout(Duration databaseTimeout) {
        this.databaseTimeout = databaseTimeout;
    }
}
