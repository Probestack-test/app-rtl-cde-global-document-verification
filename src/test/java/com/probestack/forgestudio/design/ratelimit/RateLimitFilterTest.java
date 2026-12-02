package com.probestack.forgestudio.design.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class RateLimitFilterTest {

    private final MovableClock clock = new MovableClock();
    private final RateLimitProperties properties = new RateLimitProperties();
    private final AtomicInteger passed = new AtomicInteger();
    private final FilterChain chain = (request, response) -> passed.incrementAndGet();
    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        properties.setRequestsPerMinute(3);
        filter = new RateLimitFilter(properties, new ObjectMapper(), clock);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletResponse call(String path, String address) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
        request.setRemoteAddr(address);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    private void signInAs(String client) {
        TestingAuthenticationToken authentication = new TestingAuthenticationToken(client, "n/a", "SCOPE_api.read");
        authentication.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void callsUpToTheLimitPassAndCarryTheCounters() throws Exception {
        signInAs("client-a");

        MockHttpServletResponse first = call("/x", "10.0.0.1");

        assertEquals(1, passed.get());
        assertEquals("3", first.getHeader("X-RateLimit-Limit"));
        assertEquals("2", first.getHeader("X-RateLimit-Remaining"));
    }

    @Test
    void theCallPastTheLimitIsRefusedWithRetryAfter() throws Exception {
        signInAs("client-a");
        call("/x", "10.0.0.1");
        call("/x", "10.0.0.1");
        call("/x", "10.0.0.1");

        clock.advance(Duration.ofSeconds(20));
        MockHttpServletResponse refused = call("/x", "10.0.0.1");

        assertEquals(429, refused.getStatus());
        assertEquals(3, passed.get());
        assertEquals("40", refused.getHeader("Retry-After"));
        assertEquals("0", refused.getHeader("X-RateLimit-Remaining"));
        assertTrue(refused.getContentAsString().contains("rate_limit_exceeded"));
        assertTrue(refused.getContentType().startsWith("application/json"));
    }

    @Test
    void theLimitStartsAgainInTheNextMinute() throws Exception {
        signInAs("client-a");
        for (int i = 0; i < 4; i++) {
            call("/x", "10.0.0.1");
        }
        clock.advance(Duration.ofSeconds(61));

        MockHttpServletResponse again = call("/x", "10.0.0.1");

        assertEquals(200, again.getStatus());
        assertEquals(4, passed.get());
    }

    @Test
    void eachConsumerHasItsOwnBudget() throws Exception {
        signInAs("client-a");
        for (int i = 0; i < 4; i++) {
            call("/x", "10.0.0.1");
        }
        signInAs("client-b");

        assertEquals(200, call("/x", "10.0.0.1").getStatus());
    }

    @Test
    void callsWithoutATokenAreCountedByAddress() throws Exception {
        for (int i = 0; i < 3; i++) {
            call("/x", "10.0.0.7");
        }

        assertEquals(429, call("/x", "10.0.0.7").getStatus());
        assertEquals(200, call("/x", "10.0.0.8").getStatus());
    }

    @Test
    void probesAreNeverLimited() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertEquals(200, call("/actuator/health", "10.0.0.1").getStatus());
        }
        assertEquals(10, passed.get());
    }

    @Test
    void aDisabledLimitLetsEverythingPass() throws Exception {
        properties.setEnabled(false);
        for (int i = 0; i < 10; i++) {
            assertEquals(200, call("/x", "10.0.0.1").getStatus());
        }
        assertEquals(10, passed.get());
    }

    @Test
    void thePropertiesHoldTheirValues() {
        RateLimitProperties other = new RateLimitProperties();
        other.setEnabled(false);
        other.setRequestsPerMinute(5);

        assertEquals(5, other.getRequestsPerMinute());
        assertTrue(!other.isEnabled());
        assertNotNull(new RateLimitProperties());
    }

    /** A clock the test moves by hand. */
    static final class MovableClock extends Clock {
        private Instant now = Instant.parse("2026-12-03T10:00:00Z");

        void advance(Duration by) {
            now = now.plus(by);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
