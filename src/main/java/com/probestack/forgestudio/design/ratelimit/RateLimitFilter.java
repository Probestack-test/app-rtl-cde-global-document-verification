package com.probestack.forgestudio.design.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Allows each consumer a number of calls per minute. The consumer is the client of the access token; a call without
 * a usable token is counted against its address, so a flood of refused calls is limited too. Past the limit the
 * answer is 429 with a {@code Retry-After} header that says how many seconds remain until the minute ends.
 *
 * <p>The counters are kept in memory, per instance. With several instances the limit is per instance.</p>
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MILLIS = 60_000L;
    private static final int MAX_TRACKED_CONSUMERS = 10_000;

    private final RateLimitProperties properties;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    /**
     * Creates the filter.
     *
     * @param properties   the limit
     * @param objectMapper writes the 429 body
     */
    public RateLimitFilter(RateLimitProperties properties, ObjectMapper objectMapper) {
        this(properties, objectMapper, Clock.systemUTC());
    }

    RateLimitFilter(RateLimitProperties properties, ObjectMapper objectMapper, Clock clock) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // probes and metrics must keep answering when a consumer is over its limit
        return !properties.isEnabled() || request.getRequestURI().startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long now = clock.millis();
        Window window = windowOf(consumerOf(request), now);
        int used = window.count().incrementAndGet();
        int limit = properties.getRequestsPerMinute();
        response.setHeader("X-RateLimit-Limit", String.valueOf(limit));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, limit - used)));
        if (used > limit) {
            long retryAfter = Math.max(1, (window.start() + WINDOW_MILLIS - now + 999) / 1000);
            reject(request, response, retryAfter);
            return;
        }
        chain.doFilter(request, response);
    }

    private Window windowOf(String consumer, long now) {
        if (windows.size() > MAX_TRACKED_CONSUMERS) {
            windows.values().removeIf(window -> now - window.start() >= WINDOW_MILLIS);
        }
        return windows.compute(consumer, (key, current) ->
                current == null || now - current.start() >= WINDOW_MILLIS ? new Window(now) : current);
    }

    private static String consumerOf(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            return "client:" + authentication.getName();
        }
        return "address:" + request.getRemoteAddr();
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, long retryAfterSeconds)
            throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now(clock).toString());
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("code", "rate_limit_exceeded");
        body.put("userMessage", "Too many requests");
        body.put("systemMessage", "Limit of " + properties.getRequestsPerMinute() + " requests per minute exceeded; retry after "
                + retryAfterSeconds + " seconds");
        body.put("path", request.getRequestURI());
        objectMapper.writeValue(response.getWriter(), body);
    }

    /** The calls counted since {@code start}. */
    private record Window(long start, java.util.concurrent.atomic.AtomicInteger count) {
        Window(long start) {
            this(start, new java.util.concurrent.atomic.AtomicInteger());
        }
    }
}
