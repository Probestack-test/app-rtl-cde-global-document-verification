package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.probestack.forgestudio.design.audit.AuditRepository;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** A token that holds only the read scope may read results and may not start anything. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ScopeEnforcementTest extends AbstractServiceTest {

    private static final StubProvider provider = new StubProvider();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        register(registry, provider);
        registry.add("app.security.oauth2.default-scopes", () -> "api.read");
    }

    @AfterAll
    static void stopProvider() {
        provider.stop();
    }

    @MockitoBean
    private AuditRepository auditRepository;

    @BeforeEach
    void clear() {
        provider.clear();
    }

    @Test
    void aReadTokenCanReadAStatus() throws IOException {
        provider.reply("/status", 200, "application/json", "{}");

        assertEquals(200, post("/status", STATUS_REQUEST, jsonHeaders(serviceToken(), "c")).getStatusCode().value());
    }

    @Test
    void aReadTokenCanNotStartAVerification() throws IOException {
        for (String path : new String[] {"/initiate", "/initiate-token", "/image-verification"}) {
            ResponseEntity<byte[]> answer = post(path, STATUS_REQUEST, jsonHeaders(serviceToken(), "c"));

            assertEquals(403, answer.getStatusCode().value(), path);
            assertTrue(new String(answer.getBody()).contains("access_denied"), path);
        }
        assertTrue(provider.received().isEmpty(), "nothing reached the provider");
    }

    @Test
    void aReadTokenCanNotChangeALogLevel() throws IOException {
        org.springframework.http.HttpEntity<String> change =
                new org.springframework.http.HttpEntity<>("{\"configuredLevel\":\"DEBUG\"}", jsonHeaders(serviceToken(), null));

        assertEquals(403, rest.exchange("/actuator/loggers/ROOT", org.springframework.http.HttpMethod.POST, change, String.class)
                .getStatusCode().value());
    }
}
