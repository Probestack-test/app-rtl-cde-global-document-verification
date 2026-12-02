package com.probestack.forgestudio.design.audit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;

class AuditIndexesTest {

    private final MongoTemplate template = mock(MongoTemplate.class);
    private final IndexOperations indexOperations = mock(IndexOperations.class);
    private final AuditProperties properties = new AuditProperties();

    @Test
    void theIndexesOfTheAuditTrailAreCreated() {
        when(template.indexOps(AuditEvent.class)).thenReturn(indexOperations);

        new AuditIndexes(template, properties).create();

        verify(indexOperations, times(3)).ensureIndex(any());
    }

    @Test
    void aDatabaseThatIsAwayNeverBreaksTheStart() {
        when(template.indexOps(AuditEvent.class)).thenThrow(new IllegalStateException("db is away"));

        assertDoesNotThrow(() -> new AuditIndexes(template, properties).create());
    }

    @Test
    void nothingIsDoneWhenTheAuditTrailIsOff() throws Exception {
        properties.setEnabled(false);

        new AuditIndexes(template, properties).createInBackground();
        Thread.sleep(100);

        verify(template, never()).indexOps(AuditEvent.class);
    }

    @Test
    void theIndexesAreCreatedInTheBackgroundOnceTheServiceIsUp() throws Exception {
        when(template.indexOps(AuditEvent.class)).thenReturn(indexOperations);

        new AuditIndexes(template, properties).createInBackground();

        verify(indexOperations, org.mockito.Mockito.timeout(2000).times(3)).ensureIndex(any());
    }
}
