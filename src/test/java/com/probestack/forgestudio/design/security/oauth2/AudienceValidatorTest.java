package com.probestack.forgestudio.design.security.oauth2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class AudienceValidatorTest {

    private static Jwt tokenFor(List<String> audience) {
        Jwt.Builder builder = Jwt.withTokenValue("t").header("alg", "none").subject("client").issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60));
        if (audience != null) {
            builder.audience(audience);
        }
        return builder.build();
    }

    @Test
    void aTokenForThisServiceIsAccepted() {
        assertFalse(new AudienceValidator("global-document-verification")
                .validate(tokenFor(List.of("other", "global-document-verification"))).hasErrors());
    }

    @Test
    void aTokenForAnotherServiceIsRefused() {
        assertTrue(new AudienceValidator("global-document-verification").validate(tokenFor(List.of("other"))).hasErrors());
    }

    @Test
    void aTokenWithoutAudienceIsRefused() {
        assertTrue(new AudienceValidator("global-document-verification").validate(tokenFor(null)).hasErrors());
    }

    @Test
    void whenNoAudienceIsExpectedEveryTokenPasses() {
        assertFalse(new AudienceValidator("").validate(tokenFor(null)).hasErrors());
    }
}
