package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.probestack.forgestudio.design.exception.ApiException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class IdempotencyStoreTest {

    private final IdempotencyStore store = new IdempotencyStore(Duration.ofHours(24), new MutableClock());
    private final AtomicInteger calls = new AtomicInteger();

    private UpstreamResponse answer(int status) {
        calls.incrementAndGet();
        return new UpstreamResponse(status, "application/json", Map.of(), ("{\"n\":" + calls.get() + "}").getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] body(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void withoutAKeyEveryCallGoesThrough() {
        store.execute("a", "/initiate", null, body("x"), () -> answer(200));
        store.execute("a", "/initiate", " ", body("x"), () -> answer(200));

        assertEquals(2, calls.get());
    }

    @Test
    void aRepeatWithTheSameKeyAndBodyIsAnsweredFromTheFirstCall() {
        IdempotencyStore.Result first = store.execute("a", "/initiate", "k1", body("x"), () -> answer(200));
        IdempotencyStore.Result second = store.execute("a", "/initiate", "k1", body("x"), () -> answer(200));

        assertFalse(first.replayed());
        assertTrue(second.replayed());
        assertEquals(1, calls.get());
        assertEquals(new String(first.response().body()), new String(second.response().body()));
    }

    @Test
    void theSameKeyWithAnotherBodyIsRefusedWith422() {
        store.execute("a", "/initiate", "k1", body("x"), () -> answer(200));

        ApiException refused = assertThrows(ApiException.class,
                () -> store.execute("a", "/initiate", "k1", body("different"), () -> answer(200)));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, refused.getStatus());
        assertEquals("idempotency_key_reused", refused.getCode());
        assertEquals(1, calls.get());
    }

    @Test
    void theSameKeyOnAnotherOperationOrByAnotherCallerIsAnotherCall() {
        store.execute("a", "/initiate", "k1", body("x"), () -> answer(200));
        store.execute("a", "/initiate-token", "k1", body("x"), () -> answer(200));
        store.execute("b", "/initiate", "k1", body("x"), () -> answer(200));

        assertEquals(3, calls.get());
    }

    @Test
    void aFailedCallIsNotKeptSoItCanBeTriedAgain() {
        store.execute("a", "/initiate", "k1", body("x"), () -> answer(500));
        IdempotencyStore.Result again = store.execute("a", "/initiate", "k1", body("x"), () -> answer(200));

        assertFalse(again.replayed());
        assertEquals(2, calls.get());
    }

    @Test
    void anAnswerIsForgottenAfterItsTime() {
        MutableClock clock = new MutableClock();
        IdempotencyStore shortLived = new IdempotencyStore(Duration.ofMinutes(10), clock);
        shortLived.execute("a", "/initiate", "k1", body("x"), () -> answer(200));

        clock.advance(Duration.ofMinutes(11));
        IdempotencyStore.Result later = shortLived.execute("a", "/initiate", "k1", body("x"), () -> answer(200));

        assertFalse(later.replayed());
        assertEquals(2, calls.get());
    }

    @Test
    void twoCallsAtOnceWithTheSameKeySendOnlyOneRequest() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<IdempotencyStore.Result> one = pool.submit(() -> store.execute("a", "/initiate", "k1", body("x"), () -> {
                sleep(150);
                return answer(200);
            }));
            Future<IdempotencyStore.Result> two = pool.submit(() -> store.execute("a", "/initiate", "k1", body("x"), () -> {
                sleep(150);
                return answer(200);
            }));

            boolean replayed = one.get(5, TimeUnit.SECONDS).replayed() ^ two.get(5, TimeUnit.SECONDS).replayed();

            assertTrue(replayed, "one of the two was answered from the other");
            assertEquals(1, calls.get());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void theStoreStaysWithinItsSize() {
        for (int i = 0; i < 5_100; i++) {
            store.execute("a", "/initiate", "key-" + i, body("x"), () -> answer(200));
        }
        // the oldest key has been dropped, the newest is still kept
        assertFalse(store.execute("a", "/initiate", "key-0", body("x"), () -> answer(200)).replayed());
        assertTrue(store.execute("a", "/initiate", "key-5099", body("x"), () -> answer(200)).replayed());
    }

    @Test
    void theHashOfAConsumerIsStableAndHidesIt() {
        String hash = IdempotencyStore.hashOf("3e14c589921981bcaeb03e29a97a1023");

        assertEquals(64, hash.length());
        assertEquals(hash, IdempotencyStore.hashOf("3e14c589921981bcaeb03e29a97a1023"));
        assertFalse(hash.contains("3e14c589"));
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /** A clock the test moves by hand. */
    static final class MutableClock extends Clock {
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
