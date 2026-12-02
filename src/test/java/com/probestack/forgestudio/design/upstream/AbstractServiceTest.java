package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** What the tests that start the whole service have in common: a stand-in provider, a token and a few helpers. */
abstract class AbstractServiceTest {

    static final String API = StubProvider.API;

    /** The four identifiers every request of this API carries. */
    static final String IDS = "\"tenantId\":\"companyCustomer\",\"applicationId\":\"demoApp\","
            + "\"consumerId\":\"3e14c589921981bcaeb03e29a97a1023\",\"referenceTransactionId\":\"2fdkjs543-asdf23wdfs-asdf2\"";
    static final String STATUS_REQUEST = "{" + IDS + "}";

    /** Chosen at random for each run, so no secret is written in the tests. */
    static final String SERVICE_CLIENT_PASSWORD = UUID.randomUUID().toString();
    static final String PROVIDER_CLIENT_PASSWORD = UUID.randomUUID().toString();

    final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    TestRestTemplate rest;

    static void register(DynamicPropertyRegistry registry, StubProvider provider) {
        registry.add("app.equifax.base-url", () -> provider.root() + API);
        registry.add("app.equifax.token-url", () -> provider.root() + "/v2/oauth/token");
        registry.add("app.equifax.client-id", () -> "provider-client");
        registry.add("app.equifax.client-secret", () -> PROVIDER_CLIENT_PASSWORD);
        registry.add("app.security.oauth2.client-secret", () -> SERVICE_CLIENT_PASSWORD);
        registry.add("app.equifax.read-timeout", () -> "2s");
        registry.add("app.audit.database-timeout", () -> "500ms");
        registry.add("spring.data.mongodb.uri", () -> "mongodb://localhost:27017/test");
    }

    /** The service issues its own tokens (client credentials) to the callers of its API. */
    String serviceToken() throws IOException {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        ResponseEntity<String> answer = rest.withBasicAuth("generated-service-client", SERVICE_CLIENT_PASSWORD)
                .postForEntity("/oauth2/token", new HttpEntity<>(form, formHeaders()), String.class);
        assertEquals(200, answer.getStatusCode().value(), answer.getBody());
        return mapper.readTree(answer.getBody()).get("access_token").asText();
    }

    static HttpHeaders formHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    HttpHeaders jsonHeaders(String token, String correlationId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        if (token != null) {
            headers.setBearerAuth(token);
        }
        if (correlationId != null) {
            headers.set("efx-client-correlationId", correlationId);
        }
        return headers;
    }

    ResponseEntity<byte[]> post(String path, String body, HttpHeaders headers) {
        return rest.exchange(API + path, HttpMethod.POST, new HttpEntity<>(body, headers), byte[].class);
    }
}
