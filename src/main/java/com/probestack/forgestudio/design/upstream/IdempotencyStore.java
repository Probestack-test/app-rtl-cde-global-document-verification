package com.probestack.forgestudio.design.upstream;

import com.probestack.forgestudio.design.exception.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Honors the {@code Idempotency-Key} header: a call repeated with the same key and the same body is answered with
 * the answer of the first call and is not sent to the provider again, so a retry after a lost answer cannot send a
 * second text message. The same key with another body is refused with 422.
 *
 * <p>Only successful answers are kept, so a call that failed can be tried again with the same key. The records live
 * in memory of the instance for the configured time.</p>
 */
@Component
public class IdempotencyStore {

    private static final int LOCKS = 64;
    private static final int MAX_ENTRIES = 5_000;

    private record Entry(String bodyHash, UpstreamResponse response, Instant expiresAt) {}

    private final Duration ttl;
    private final Clock clock;
    private final Object[] locks = new Object[LOCKS];
    private final Map<String, Entry> entries = new LinkedHashMap<>();

    /**
     * Creates the store.
     *
     * @param ttl how long an answer is kept
     */
    @org.springframework.beans.factory.annotation.Autowired
    public IdempotencyStore(@Value("${app.idempotency.ttl:24h}") Duration ttl) {
        this(ttl, Clock.systemUTC());
    }

    IdempotencyStore(Duration ttl, Clock clock) {
        this.ttl = ttl;
        this.clock = clock;
        for (int i = 0; i < LOCKS; i++) {
            locks[i] = new Object();
        }
    }

    /**
     * Runs {@code call} unless an answer for the same actor, operation and key is kept.
     *
     * @param actor  who is calling
     * @param path   the operation
     * @param key    the {@code Idempotency-Key}, or null when the caller sent none
     * @param body   the request body
     * @param call   what sends the request to the provider
     * @return the answer and whether it was repeated from an earlier call
     */
    public Result execute(String actor, String path, String key, byte[] body, Supplier<UpstreamResponse> call) {
        if (key == null || key.isBlank()) {
            return new Result(call.get(), false);
        }
        String id = actor + '|' + path + '|' + key;
        String hash = sha256(body);
        synchronized (locks[Math.floorMod(id.hashCode(), LOCKS)]) {
            Optional<Entry> kept = find(id);
            if (kept.isPresent()) {
                if (!kept.get().bodyHash().equals(hash)) {
                    throw ApiException.of(HttpStatus.UNPROCESSABLE_ENTITY, "idempotency_key_reused",
                            "This Idempotency-Key was used with a different request",
                            "Idempotency-Key '" + key + "' was already used for " + path + " with another body");
                }
                return new Result(kept.get().response(), true);
            }
            UpstreamResponse answer = call.get();
            if (answer.isSuccess()) {
                keep(id, new Entry(hash, answer, clock.instant().plus(ttl)));
            }
            return new Result(answer, false);
        }
    }

    private Optional<Entry> find(String id) {
        synchronized (entries) {
            Entry entry = entries.get(id);
            if (entry != null && !entry.expiresAt().isAfter(clock.instant())) {
                entries.remove(id);
                return Optional.empty();
            }
            return Optional.ofNullable(entry);
        }
    }

    private void keep(String id, Entry entry) {
        synchronized (entries) {
            if (entries.size() >= MAX_ENTRIES) {
                Instant now = clock.instant();
                entries.values().removeIf(old -> !old.expiresAt().isAfter(now));
            }
            if (entries.size() >= MAX_ENTRIES) {
                entries.remove(entries.keySet().iterator().next());
            }
            entries.put(id, entry);
        }
    }

    private static String sha256(byte[] body) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is part of every Java runtime", exception);
        }
    }

    /**
     * The outcome of {@link #execute}.
     *
     * @param response the answer of the provider
     * @param replayed true when it was repeated from an earlier call
     */
    public record Result(UpstreamResponse response, boolean replayed) {}

    /**
     * Hash of a text, used to refer to a consumer without keeping the consumer id.
     *
     * @param text the text
     * @return the SHA-256 of the text as hexadecimal
     */
    public static String hashOf(String text) {
        return sha256(text.getBytes(StandardCharsets.UTF_8));
    }
}
