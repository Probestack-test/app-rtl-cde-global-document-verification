package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import com.probestack.forgestudio.design.audit.AuditEvent;
import com.probestack.forgestudio.design.audit.AuditRecorder;
import com.probestack.forgestudio.design.audit.AuditRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * The whole service, started for real, against a small server that plays the provider: a client gets a token from
 * this service, calls it, and the provider's answer comes back unchanged.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureObservability
class ProxyEndToEndTest extends AbstractServiceTest {

    private static final StubProvider provider = new StubProvider();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        register(registry, provider);
    }

    @AfterAll
    static void stopProvider() {
        provider.stop();
    }

    @MockitoBean
    private AuditRepository auditRepository;

    @Autowired
    private AuditRecorder auditRecorder;

    @BeforeEach
    void clear() {
        provider.clear();
    }

    @Test
    void statusIsAnsweredByTheProviderAndComesBackUnchanged() throws IOException {
        String providerAnswer = "{\n  \"referenceTransactionId\" : \"abc\",\n  \"details\" : [ {\"key\":\"documentFrontScan\",\"value\":\"Y\"} ]\n}";
        provider.reply("/status", 200, "application/json;charset=utf-8", providerAnswer);

        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders(serviceToken(), "corr-77"));

        assertEquals(200, answer.getStatusCode().value());
        assertEquals(providerAnswer, new String(answer.getBody(), StandardCharsets.UTF_8));
        assertEquals("tx-from-provider", answer.getHeaders().getFirst("efx-transaction-id"));
        assertTrue(answer.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_JSON));

        StubProvider.Received call = provider.received().get(0);
        assertEquals("POST", call.method());
        assertEquals(API + "/status", call.path());
        assertTrue(call.headers().getFirst("Authorization").startsWith("Bearer provider-token-"));
        assertEquals("corr-77", call.headers().getFirst("efx-client-correlationId"));
    }

    @Test
    void theCallerTokenIsNotPassedToTheProviderTheProviderTokenIs() throws IOException {
        provider.reply("/status", 200, "application/json", "{}");
        String callerToken = serviceToken();

        post("/status", STATUS_REQUEST, jsonHeaders(callerToken, "c"));

        String sent = provider.received().get(0).headers().getFirst("Authorization");
        assertTrue(sent.startsWith("Bearer provider-token-"));
        assertFalse(sent.contains(callerToken));
    }

    @Test
    void theRequestBodyReachesTheProviderByteForByte() throws IOException {
        provider.reply("/initiate", 200, "application/json", "{\"result\":{\"message\":\"DELIVERED\"}}");
        // "61" is a string and countryCode is a number in the generated model; one extra field the model does not know
        String body = "{ " + IDS + ", \"identity\": {\"contact\": {\"countryCode\":\"61\", \"phone\":\"1231231234\"}}, \"extra\" : [1, 2] }";

        post("/initiate", body, jsonHeaders(serviceToken(), "c"));

        assertEquals(body, new String(provider.received().get(0).body(), StandardCharsets.UTF_8));
    }

    @Test
    void aLargeImageRequestIsForwardedWhole() throws IOException {
        provider.reply("/image-verification", 200, "application/json", "{\"ok\":true}");
        String image = "A".repeat(1_300_000);
        String body = "{" + IDS + ",\"data\":{\"documentVerification\":{\"documentFront\":\"" + image + "\",\"documentBack\":\"\",\"selfieImage\":\"\"}}}";

        ResponseEntity<byte[]> answer = post("/image-verification", body, jsonHeaders(serviceToken(), "c"));

        assertEquals(200, answer.getStatusCode().value());
        assertEquals(body.length(), provider.received().get(0).body().length);
    }

    @Test
    void aProviderErrorKeepsItsStatusAndBody() throws IOException {
        String error = "{\"efxErrorCode\":\"422.01\",\"description\":\"Unprocessable Entity\"}";
        provider.reply("/status", 422, "application/json", error);

        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders(serviceToken(), "c"));

        assertEquals(422, answer.getStatusCode().value());
        assertEquals(error, new String(answer.getBody(), StandardCharsets.UTF_8));
    }

    @Test
    void imagesComeBackAsBytesWithTheirType() throws IOException {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 74, 70, 73, 70, 0};
        provider.reply("/image-requests", 200, "image/jpeg", jpeg);
        HttpHeaders headers = jsonHeaders(serviceToken(), "c");
        headers.setAccept(List.of(MediaType.IMAGE_JPEG));

        ResponseEntity<byte[]> answer = post("/image-requests", "{" + IDS + ",\"imageType\":\"front\"}", headers);

        assertEquals(200, answer.getStatusCode().value());
        assertEquals(MediaType.IMAGE_JPEG, answer.getHeaders().getContentType());
        assertArrayEquals(jpeg, answer.getBody());
        assertEquals("image/jpeg", provider.received().get(0).headers().getFirst("Accept"));
    }

    @Test
    void aCallWithoutATokenIsRefusedAndNeverReachesTheProvider() {
        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders(null, "c"));

        assertEquals(401, answer.getStatusCode().value());
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void aCallWithAForgedTokenIsRefused() {
        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders("not.a.token", "c"));

        assertEquals(401, answer.getStatusCode().value());
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void theServiceTokenEndpointRefusesAWrongSecret() {
        org.springframework.util.LinkedMultiValueMap<String, String> form = new org.springframework.util.LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        ResponseEntity<String> answer = rest.withBasicAuth("generated-service-client", "wrong")
                .postForEntity("/oauth2/token", new HttpEntity<>(form, formHeaders()), String.class);

        assertEquals(401, answer.getStatusCode().value());
    }

    @Test
    void aMissingCorrelationIdIsABadRequestNotAServerError() throws IOException {
        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, jsonHeaders(serviceToken(), null));

        assertEquals(400, answer.getStatusCode().value());
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void aBodyThatIsNotJsonIsABadRequest() throws IOException {
        ResponseEntity<byte[]> answer = post("/status", "this is not json", jsonHeaders(serviceToken(), "c"));

        assertEquals(400, answer.getStatusCode().value());
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void aBodyThatBreaksTheSchemaIsRefusedBeforeItReachesTheProvider() throws IOException {
        // tenantId may have 16 characters at most
        String body = "{\"tenantId\":\"this-is-much-too-long\",\"applicationId\":\"a\",\"consumerId\":\"c\",\"referenceTransactionId\":\"r\"}";

        ResponseEntity<byte[]> answer = post("/status", body, jsonHeaders(serviceToken(), "c"));

        assertEquals(400, answer.getStatusCode().value());
        assertTrue(new String(answer.getBody(), StandardCharsets.UTF_8).contains("validation_error"));
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void theApiIsAtTheProviderPathAndNotAtTheDeadMockPath() throws IOException {
        ResponseEntity<byte[]> answer = rest.exchange("/virts/efxus/Global_Document_Verification/v3.1/status",
                HttpMethod.POST, new HttpEntity<>(STATUS_REQUEST, jsonHeaders(serviceToken(), "c")), byte[].class);

        assertEquals(404, answer.getStatusCode().value());
        assertTrue(provider.received().isEmpty());
    }

    @Test
    void theProviderTokenIsAskedForOnceForManyCalls() throws IOException {
        provider.reply("/status", 200, "application/json", "{}");
        int before = provider.tokensIssued();
        String token = serviceToken();
        post("/status", STATUS_REQUEST, jsonHeaders(token, "a"));
        post("/status", STATUS_REQUEST, jsonHeaders(token, "b"));
        post("/status", STATUS_REQUEST, jsonHeaders(token, "c"));

        assertEquals(3, provider.received().size());
        assertTrue(provider.tokensIssued() - before <= 1, "the provider token is cached");
        String first = provider.received().get(0).headers().getFirst("Authorization");
        assertNotNull(first);
        assertEquals(first, provider.received().get(2).headers().getFirst("Authorization"));
    }

    @Test
    void theCorrelationIdOfTheCallerReachesTheProviderAndTheResponse() throws IOException {
        provider.reply("/status", 200, "application/json", "{}");
        HttpHeaders headers = jsonHeaders(serviceToken(), "corr-xyz");
        headers.set("X-Correlation-ID", "trace-123");

        ResponseEntity<byte[]> answer = post("/status", STATUS_REQUEST, headers);

        assertEquals("trace-123", answer.getHeaders().getFirst("X-Correlation-ID"));
        assertEquals("trace-123", provider.received().get(0).headers().getFirst("X-Correlation-Id"));
        assertEquals("corr-xyz", provider.received().get(0).headers().getFirst("efx-client-correlationId"));
    }

    @Test
    void aRepeatedKeyIsAnsweredWithoutAskingTheProviderAgain() throws IOException {
        provider.reply("/initiate", 200, "application/json", "{\"result\":{\"message\":\"DELIVERED\"}}");
        String body = "{" + IDS + ",\"identity\":{\"contact\":{\"countryCode\":61,\"phone\":1231231234}}}";
        HttpHeaders headers = jsonHeaders(serviceToken(), "c");
        headers.set("Idempotency-Key", "key-" + System.nanoTime());

        ResponseEntity<byte[]> first = post("/initiate", body, headers);
        ResponseEntity<byte[]> second = post("/initiate", body, headers);

        assertEquals(200, first.getStatusCode().value());
        assertNull(first.getHeaders().getFirst("Idempotent-Replayed"));
        assertEquals(200, second.getStatusCode().value());
        assertEquals("true", second.getHeaders().getFirst("Idempotent-Replayed"));
        assertEquals(new String(first.getBody(), StandardCharsets.UTF_8), new String(second.getBody(), StandardCharsets.UTF_8));
        assertEquals(1, provider.received().size(), "the text message is sent once");
    }

    @Test
    void theSameKeyWithAnotherBodyIsRefused() throws IOException {
        provider.reply("/initiate", 200, "application/json", "{}");
        HttpHeaders headers = jsonHeaders(serviceToken(), "c");
        headers.set("Idempotency-Key", "key-" + System.nanoTime());
        post("/initiate", "{" + IDS + ",\"identity\":{\"contact\":{\"countryCode\":61,\"phone\":1231231234}}}", headers);

        ResponseEntity<byte[]> second = post("/initiate", "{" + IDS + ",\"identity\":{\"contact\":{\"countryCode\":61,\"phone\":999}}}", headers);

        assertEquals(422, second.getStatusCode().value());
        assertTrue(new String(second.getBody(), StandardCharsets.UTF_8).contains("idempotency_key_reused"));
        assertEquals(1, provider.received().size());
    }

    @Test
    void everyCallLeavesAnAuditRecordWithoutPersonalData() throws IOException {
        provider.reply("/initiate", 200, "application/json", "{\"result\":{\"message\":\"DELIVERED\"}}");
        String body = "{" + IDS + ",\"identity\":{\"contact\":{\"countryCode\":61,\"phone\":1231231234}}}";

        post("/initiate", body, jsonHeaders(serviceToken(), "audit-corr-1"));
        assertTrue(auditRecorder.flush(5000));

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditRepository, atLeastOnce()).save(captor.capture());
        AuditEvent event = captor.getAllValues().stream().filter(e -> "audit-corr-1".equals(e.correlationId())).findFirst().orElseThrow();
        assertEquals("generated-service-client", event.actor());
        assertEquals("documentVerificationInitiate", event.operation());
        assertEquals("POST", event.method());
        assertEquals("/initiate", event.path());
        assertEquals("SUCCESS", event.outcome());
        assertEquals(200, event.upstreamStatus());
        assertEquals("tx-from-provider", event.upstreamTransactionId());
        assertEquals("companyCustomer", event.tenantId());
        assertEquals("2fdkjs543-asdf23wdfs-asdf2", event.referenceTransactionId());
        assertNotNull(event.occurredAt());
        String everything = event.toString();
        assertFalse(everything.contains("1231231234"), "the phone number is not recorded");
        assertFalse(everything.contains("3e14c589921981bcaeb03e29a97a1023"), "the consumer id is recorded only as a hash");
        assertEquals(64, event.consumerHash().length());
    }

    @Test
    void aFailedCallIsAuditedWithItsErrorCode() throws IOException {
        provider.reply("/status", 502, "application/json", "{\"efxErrorCode\":\"502.00\"}");

        post("/status", STATUS_REQUEST, jsonHeaders(serviceToken(), "audit-corr-2"));
        assertTrue(auditRecorder.flush(5000));

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditRepository, atLeastOnce()).save(captor.capture());
        AuditEvent event = captor.getAllValues().stream().filter(e -> "audit-corr-2".equals(e.correlationId())).findFirst().orElseThrow();
        assertEquals("UPSTREAM_ERROR", event.outcome());
        assertEquals(502, event.upstreamStatus());
    }

    @Test
    void theOpenApiDocumentIsPublicAndDeclaresTheScopes() {
        ResponseEntity<String> answer = rest.getForEntity("/openapi/global-document-verification.yaml", String.class);

        assertEquals(200, answer.getStatusCode().value());
        assertTrue(answer.getBody().contains("clientCredentials"));
        assertTrue(answer.getBody().contains("api.write"));
        assertTrue(answer.getBody().contains("Retry-After"));
    }

    @Test
    void healthIsPublicAndFast() {
        long started = System.nanoTime();
        ResponseEntity<String> answer = rest.getForEntity("/actuator/health", String.class);

        assertEquals(200, answer.getStatusCode().value());
        assertTrue(answer.getBody().contains("UP"));
        assertTrue((System.nanoTime() - started) / 1_000_000 < 1000, "health answers within a second");
    }

    @Test
    void metricsForPrometheusArePublic() {
        assertEquals(200, rest.getForEntity("/actuator/prometheus", String.class).getStatusCode().value());
    }

    @Test
    void theLogLevelCanBeChangedAtRuntimeOnlyWithAWriteToken() throws IOException {
        HttpEntity<String> change = new HttpEntity<>("{\"configuredLevel\":\"DEBUG\"}", jsonHeaders(null, null));
        assertEquals(401, rest.exchange("/actuator/loggers/ROOT", HttpMethod.POST, change, String.class).getStatusCode().value());

        HttpEntity<String> withToken = new HttpEntity<>("{\"configuredLevel\":\"INFO\"}", jsonHeaders(serviceToken(), null));
        assertEquals(204, rest.exchange("/actuator/loggers/ROOT", HttpMethod.POST, withToken, String.class).getStatusCode().value());
    }

    @Test
    void readingMetricsNeedsAToken() throws IOException {
        assertEquals(401, rest.getForEntity("/actuator/metrics", String.class).getStatusCode().value());
        HttpEntity<Void> withToken = new HttpEntity<>(jsonHeaders(serviceToken(), null));
        assertEquals(200, rest.exchange("/actuator/metrics", HttpMethod.GET, withToken, String.class).getStatusCode().value());
    }

    @Test
    void getResponsesAreNotCached() {
        ResponseEntity<String> answer = rest.getForEntity("/actuator/health", String.class);

        assertEquals("no-store", answer.getHeaders().getCacheControl());
    }

    @Test
    void noOriginIsAllowedByDefault() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Origin", "https://evil.example");
        headers.set("Access-Control-Request-Method", "POST");

        ResponseEntity<String> answer = rest.exchange(API + "/status", HttpMethod.OPTIONS, new HttpEntity<>(headers), String.class);

        assertNull(answer.getHeaders().getFirst("Access-Control-Allow-Origin"));
        assertFalse(answer.getStatusCode().is2xxSuccessful());
    }

    @Test
    void initiateTokenIsAnsweredByTheProvider() throws IOException {
        provider.reply("/initiate-token", 200, "application/json", "{\"result\":{\"token\":\"abc\"}}");

        ResponseEntity<byte[]> answer = post("/initiate-token", STATUS_REQUEST, jsonHeaders(serviceToken(), "c"));

        assertEquals(200, answer.getStatusCode().value());
        assertEquals("{\"result\":{\"token\":\"abc\"}}", new String(answer.getBody(), StandardCharsets.UTF_8));
        assertEquals(API + "/initiate-token", provider.received().get(0).path());
    }

    /** Whether the answer is the API reference page (followed) or a redirect to it. */
    private static boolean isApiReference(ResponseEntity<String> answer) {
        if (answer.getStatusCode().is3xxRedirection()) {
            return String.valueOf(answer.getHeaders().getLocation()).contains("forgecatalog-ui");
        }
        return answer.getStatusCode().is2xxSuccessful() && answer.getBody().contains("Global Document Verification");
    }

    @Test
    void theHomePageAndTheDefaultSwaggerPageOpenTheApiReference() {
        assertTrue(isApiReference(rest.getForEntity("/", String.class)));
        assertTrue(isApiReference(rest.getForEntity("/swagger-ui/index.html", String.class)));
    }

    @Test
    void allThreeApiReferencePagesAreServedForThisService() {
        for (String page : new String[] {"/forgecatalog-ui/index.html", "/forgecatalog-ui-v2/index.html", "/forgecatalog-ui-v3/index.html"}) {
            ResponseEntity<String> answer = rest.getForEntity(page, String.class);

            assertEquals(200, answer.getStatusCode().value(), page);
            assertTrue(answer.getBody().contains("Global Document Verification"), page);
            assertFalse(answer.getBody().contains("Blast Radius"), page);
        }
    }

    @Test
    void theSwaggerFilesThatTheReferencePageLoadsAreStillThere() {
        assertEquals(200, rest.getForEntity("/swagger-ui/swagger-ui.css", String.class).getStatusCode().value());
        assertEquals(200, rest.getForEntity("/swagger-ui/swagger-ui-bundle.js", String.class).getStatusCode().value());
    }

    @Test
    void theDocumentTheReferencePagesReadDeclaresTheOauth2ScopesOfEveryOperation() {
        String document = rest.getForObject("/v3/api-docs", String.class);

        assertTrue(document.contains("clientCredentials"));
        assertTrue(document.contains("/oauth2/token"));
        assertTrue(document.contains("api.read") && document.contains("api.write"));
        assertFalse(document.contains("scopes: https://api.equifax.com"));
    }

    @Test
    void aFormatTheEndpointCannotGiveIsA406AndNotAServerError() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<String> answer = rest.exchange("/actuator/prometheus", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertEquals(406, answer.getStatusCode().value());
        assertTrue(answer.getBody().contains("not_acceptable"));
        assertTrue(answer.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void prometheusAnswersTextWhenTextIsAsked() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.TEXT_PLAIN));

        ResponseEntity<String> answer = rest.exchange("/actuator/prometheus", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertEquals(200, answer.getStatusCode().value());
        assertTrue(answer.getBody().contains("jvm_"));
    }
}
