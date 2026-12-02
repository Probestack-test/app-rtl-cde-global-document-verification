package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.probestack.forgestudio.design.exception.ApiException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class EquifaxTokenProviderTest {

    private static final String TOKEN_URL = "https://auth.example.test/v2/oauth/token";

    private final MutableClock clock = new MutableClock();
    private EquifaxProperties properties;
    private MockRestServiceServer server;
    private EquifaxTokenProvider provider;

    @BeforeEach
    void setUp() {
        properties = new EquifaxProperties();
        properties.setTokenUrl(TOKEN_URL);
        properties.setClientId("my-id");
        properties.setClientSecret("my-secret");
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        provider = new EquifaxTokenProvider(builder.build(), properties, new ObjectMapper(), clock);
    }

    private static String tokenBody(String token, int expiresIn) {
        return "{\"access_token\":\"" + token + "\",\"expires_in\":" + expiresIn + ",\"scope\":\"s\"}";
    }

    @Test
    void asksWithClientCredentialsAndBasicAuthentication() {
        String basic = "Basic " + Base64.getEncoder().encodeToString("my-id:my-secret".getBytes(StandardCharsets.UTF_8));
        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", basic))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string("grant_type=client_credentials"))
                .andRespond(withSuccess(tokenBody("tok-1", 1449), MediaType.APPLICATION_JSON));

        assertEquals("tok-1", provider.accessToken());
        server.verify();
    }

    @Test
    void sendsTheScopeOnlyWhenOneIsConfigured() {
        properties.setScope("https://api.equifax.com/business/doc-verification");
        server.expect(requestTo(TOKEN_URL))
                .andExpect(content().string("grant_type=client_credentials&scope=https%3A%2F%2Fapi.equifax.com%2Fbusiness%2Fdoc-verification"))
                .andRespond(withSuccess(tokenBody("tok-1", 1449), MediaType.APPLICATION_JSON));

        provider.accessToken();
        server.verify();
    }

    @Test
    void keepsTheTokenUntilShortlyBeforeItEnds() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-1", 1449), MediaType.APPLICATION_JSON));

        assertEquals("tok-1", provider.accessToken());
        clock.advance(Duration.ofSeconds(1449 - 61)); // 61 seconds before the end: still used
        assertEquals("tok-1", provider.accessToken());
        server.verify(); // exactly one token request
    }

    @Test
    void getsANewTokenWhenTheOldOneIsAboutToEnd() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-1", 1449), MediaType.APPLICATION_JSON));
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-2", 1449), MediaType.APPLICATION_JSON));

        assertEquals("tok-1", provider.accessToken());
        clock.advance(Duration.ofSeconds(1449 - 59)); // inside the 60 second skew
        assertEquals("tok-2", provider.accessToken());
        server.verify();
    }

    @Test
    void invalidateForcesANewToken() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-1", 1449), MediaType.APPLICATION_JSON));
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-2", 1449), MediaType.APPLICATION_JSON));

        assertEquals("tok-1", provider.accessToken());
        provider.invalidate();
        assertEquals("tok-2", provider.accessToken());
    }

    @Test
    void aTokenShorterThanTheSkewIsReplacedOnTheNextCall() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-1", 30), MediaType.APPLICATION_JSON));
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess(tokenBody("tok-2", 30), MediaType.APPLICATION_JSON));

        assertEquals("tok-1", provider.accessToken());
        assertEquals("tok-2", provider.accessToken());
    }

    @Test
    void withoutCredentialsTheServiceAnswers503AndSaysWhatToSet() {
        properties.setClientSecret("");

        ApiException failure = assertThrows(ApiException.class, provider::accessToken);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, failure.getStatus());
        assertEquals("upstream_not_configured", failure.getCode());
        assertTrue(failure.getSystemMessage().contains("EQUIFAX_CLIENT_SECRET"));
    }

    @Test
    void rejectedCredentialsAre502AndNeverRepeatTheSecret() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"invalid_client\"}"));

        ApiException failure = assertThrows(ApiException.class, provider::accessToken);

        assertEquals(HttpStatus.BAD_GATEWAY, failure.getStatus());
        assertEquals("upstream_auth_failed", failure.getCode());
        assertTrue(failure.getSystemMessage().contains("401"));
        assertTrue(failure.getSystemMessage().contains("invalid_client"));
        assertFalse(failure.getSystemMessage().contains("my-secret"));
    }

    @Test
    void aResponseWithoutATokenIs502() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("{\"expires_in\":100}", MediaType.APPLICATION_JSON));

        ApiException failure = assertThrows(ApiException.class, provider::accessToken);

        assertEquals(HttpStatus.BAD_GATEWAY, failure.getStatus());
    }

    @Test
    void aTimeoutOnTheTokenRequestIs504() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(request -> {
                    throw new java.net.SocketTimeoutException("Read timed out");
                });

        ApiException failure = assertThrows(ApiException.class, provider::accessToken);

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, failure.getStatus());
        assertEquals("upstream_timeout", failure.getCode());
    }

    /** A clock the test moves by hand. */
    static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-03T10:00:00Z");

        void advance(Duration by) {
            now = now.plus(by);
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
