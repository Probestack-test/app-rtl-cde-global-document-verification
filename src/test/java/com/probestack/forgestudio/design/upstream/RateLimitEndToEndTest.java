package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.probestack.forgestudio.design.audit.AuditRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** The fourth call of a consumer in a minute is answered with 429 and a Retry-After header. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RateLimitEndToEndTest extends AbstractServiceTest {

    private static final StubProvider provider = new StubProvider();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        register(registry, provider);
        registry.add("app.rate-limit.requests-per-minute", () -> "6");
    }

    @AfterAll
    static void stopProvider() {
        provider.stop();
    }

    @MockitoBean
    private AuditRepository auditRepository;

    @Test
    void callsPastTheLimitAreAnsweredWith429AndRetryAfter() throws IOException {
        provider.reply("/status", 200, "application/json", "{}");
        String token = serviceToken(); // one call of the budget of 6 (the token endpoint is counted too)
        int accepted = 0;
        ResponseEntity<byte[]> refused = null;
        for (int i = 0; i < 10 && refused == null; i++) {
            ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders(token, "c" + i));
            if (answer.getStatusCode().value() == 429) {
                refused = answer;
            } else {
                accepted++;
            }
        }

        assertNotNull(refused, "the limit was reached");
        assertTrue(accepted >= 3 && accepted <= 6, "accepted " + accepted);
        HttpHeaders headers = refused.getHeaders();
        assertTrue(Integer.parseInt(headers.getFirst("Retry-After")) >= 1);
        assertEquals("6", headers.getFirst("X-RateLimit-Limit"));
        assertEquals("0", headers.getFirst("X-RateLimit-Remaining"));
        assertTrue(new String(refused.getBody(), StandardCharsets.UTF_8).contains("rate_limit_exceeded"));
    }

    @Test
    void probesAreNotLimited() {
        for (int i = 0; i < 20; i++) {
            assertEquals(200, rest.getForEntity("/actuator/health", String.class).getStatusCode().value());
        }
    }
}
