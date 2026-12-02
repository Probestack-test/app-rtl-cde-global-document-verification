package com.probestack.forgestudio.design.upstream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.probestack.forgestudio.design.exception.ApiException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Gets the access token of the provider with the client credentials grant and keeps it until shortly before it
 * ends. One token serves every request, so the provider is asked for a token about once every 24 minutes rather than
 * once per call.
 */
@Component
public class EquifaxTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(EquifaxTokenProvider.class);

    private final RestClient restClient;
    private final EquifaxProperties properties;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    private String token;
    private Instant refreshAt = Instant.EPOCH;

    /**
     * Creates the provider.
     *
     * @param equifaxRestClient HTTP client with the provider timeouts
     * @param properties        address and credentials of the provider
     * @param objectMapper      reads the token response
     */
    @Autowired
    public EquifaxTokenProvider(RestClient equifaxRestClient, EquifaxProperties properties, ObjectMapper objectMapper) {
        this(equifaxRestClient, properties, objectMapper, Clock.systemUTC());
    }

    EquifaxTokenProvider(RestClient restClient, EquifaxProperties properties, ObjectMapper objectMapper, Clock clock) {
        this.restClient = restClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /**
     * Gives the current token; a new one is fetched when there is none or it is about to end.
     *
     * @return the access token
     */
    public synchronized String accessToken() {
        if (token == null || !clock.instant().isBefore(refreshAt)) {
            fetch();
        }
        return token;
    }

    /** Throws the cached token away, for the case where the provider refused it before it should have ended. */
    public synchronized void invalidate() {
        token = null;
        refreshAt = Instant.EPOCH;
    }

    private void fetch() {
        if (!properties.isConfigured()) {
            throw ApiException.of(HttpStatus.SERVICE_UNAVAILABLE, "upstream_not_configured",
                    "The verification provider is not configured",
                    "Set EQUIFAX_CLIENT_ID and EQUIFAX_CLIENT_SECRET (and EQUIFAX_BASE_URL / EQUIFAX_TOKEN_URL if they differ from the defaults)");
        }
        UpstreamResponse answer = requestToken();
        if (!answer.isSuccess()) {
            // The body of a failed token request says why (invalid_client, invalid_scope); it holds no secret.
            log.warn("Provider token request failed. status={}", answer.status());
            throw ApiException.of(HttpStatus.BAD_GATEWAY, "upstream_auth_failed",
                    "The verification provider did not accept the service credentials",
                    "Token request answered " + answer.status() + ": " + abbreviate(new String(answer.body(), StandardCharsets.UTF_8)));
        }
        store(answer);
    }

    private UpstreamResponse requestToken() {
        String basic = Base64.getEncoder().encodeToString(
                (properties.getClientId() + ":" + properties.getClientSecret()).getBytes(StandardCharsets.UTF_8));
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        if (properties.getScope() != null && !properties.getScope().isBlank()) {
            form.add("scope", properties.getScope());
        }
        try {
            return restClient.post()
                    .uri(properties.getTokenUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(form)
                    .exchange((request, response) -> {
                        try (InputStream stream = response.getBody()) {
                            return new UpstreamResponse(response.getStatusCode().value(), null, Map.of(), stream.readAllBytes());
                        }
                    });
        } catch (ResourceAccessException exception) {
            throw EquifaxClient.unreachable("token request", exception);
        }
    }

    private void store(UpstreamResponse answer) {
        try {
            JsonNode json = objectMapper.readTree(answer.body());
            String accessToken = json.path("access_token").asText("");
            if (accessToken.isBlank()) {
                throw new IllegalStateException("no access_token in the response");
            }
            long expiresIn = json.path("expires_in").asLong(0);
            Duration lifetime = Duration.ofSeconds(Math.max(expiresIn, 0));
            Duration skew = properties.getTokenRefreshSkew();
            // A token that lives shorter than the skew is used once and replaced on the next call.
            Duration usable = lifetime.compareTo(skew) > 0 ? lifetime.minus(skew) : Duration.ZERO;
            this.token = accessToken;
            this.refreshAt = clock.instant().plus(usable);
            log.info("Provider access token obtained. expiresInSeconds={}, scope={}", expiresIn, json.path("scope").asText("-"));
        } catch (IOException | RuntimeException exception) {
            throw ApiException.of(HttpStatus.BAD_GATEWAY, "upstream_auth_failed",
                    "The verification provider did not accept the service credentials",
                    "Token response could not be read: " + exception.getMessage());
        }
    }

    private static String abbreviate(String text) {
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() > 300 ? flat.substring(0, 300) + "..." : flat;
    }
}
