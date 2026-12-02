package com.probestack.forgestudio.design.audit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class AuditRecorderTest {

    private final AuditRepository repository = mock(AuditRepository.class);
    private final AuditProperties properties = new AuditProperties();

    private static AuditEvent event(String operation) {
        return new AuditEvent(null, Instant.parse("2026-12-03T10:00:00Z"), "client", operation, "POST", "/status", "corr", null,
                false, "SUCCESS", 200, "tx", null, 12, "tenant", "app", "ref", "hash");
    }

    @Test
    void aRecordIsWrittenInTheBackground() {
        AuditRecorder recorder = new AuditRecorder(repository, properties);

        recorder.record(event("documentVerificationStatus"));

        assertTrue(recorder.flush(2000));
        verify(repository, timeout(2000)).save(any(AuditEvent.class));
        recorder.shutdown();
    }

    @Test
    void nothingIsWrittenWhenTheAuditTrailIsOff() {
        properties.setEnabled(false);
        AuditRecorder recorder = new AuditRecorder(repository, properties);

        recorder.record(event("documentVerificationStatus"));

        assertTrue(recorder.flush(500));
        verify(repository, never()).save(any(AuditEvent.class));
        recorder.shutdown();
    }

    @Test
    void aDatabaseThatFailsNeverReachesTheCaller() {
        when(repository.save(any(AuditEvent.class))).thenThrow(new IllegalStateException("mongodb://user:password@host is down"));
        AuditRecorder recorder = new AuditRecorder(repository, properties);

        assertDoesNotThrow(() -> recorder.record(event("documentVerificationStatus")));
        assertTrue(recorder.flush(2000));
        recorder.shutdown();
    }

    @Test
    void aFullQueueDropsTheRecordInsteadOfWaiting() throws Exception {
        properties.setQueueCapacity(1);
        CountDownLatch release = new CountDownLatch(1);
        when(repository.save(any(AuditEvent.class))).thenAnswer(call -> {
            release.await(5, TimeUnit.SECONDS);
            return call.getArgument(0);
        });
        AuditRecorder recorder = new AuditRecorder(repository, properties);

        long started = System.nanoTime();
        for (int i = 0; i < 20; i++) {
            recorder.record(event("op-" + i));
        }
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        release.countDown();

        assertTrue(tookMs < 1000, "recording never waits for the database, took " + tookMs + " ms");
        recorder.flush(3000);
        recorder.shutdown();
    }

    @Test
    void flushGivesUpWhenTheWorkDoesNotFinish() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        when(repository.save(any(AuditEvent.class))).thenAnswer(call -> {
            release.await(5, TimeUnit.SECONDS);
            return call.getArgument(0);
        });
        AuditRecorder recorder = new AuditRecorder(repository, properties);
        recorder.record(event("slow"));

        assertEquals(false, recorder.flush(100));
        release.countDown();
        recorder.flush(2000);
        recorder.shutdown();
    }

    @Test
    void thePropertiesHoldTheirValues() {
        properties.setDatabaseTimeout(Duration.ofSeconds(9));
        properties.setQueueCapacity(7);

        assertEquals(Duration.ofSeconds(9), properties.getDatabaseTimeout());
        assertEquals(7, properties.getQueueCapacity());
        assertTrue(properties.isEnabled());
    }
}
