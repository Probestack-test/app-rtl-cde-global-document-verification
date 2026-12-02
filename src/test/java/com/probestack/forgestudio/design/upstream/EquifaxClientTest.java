package com.probestack.forgestudio.design.upstream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.probestack.forgestudio.design.exception.ApiException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class EquifaxClientTest {

    private static final String BASE = "https://api.example.test/business/global-docs-verification/v1";
    private static final String TOKEN_URL = "https://auth.example.test/v2/oauth/token";

    private MockRestServiceServer server;
    private EquifaxClient client;

    @BeforeEach
    void setUp() {
        EquifaxProperties properties = new EquifaxProperties();
        properties.setBaseUrl(BASE + "/"); // a trailing slash must not double up
        properties.setTokenUrl(TOKEN_URL);
        properties.setClientId("id");
        properties.setClientSecret("secret");
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).ignoreExpectOrder(false).build();
        RestClient restClient = builder.build();
        EquifaxTokenProvider tokens = new EquifaxTokenProvider(restClient, properties, new ObjectMapper());
        client = new EquifaxClient(restClient, properties, tokens);
    }

    private void expectToken(String token) {
        server.expect(once(), requestTo(TOKEN_URL))
                .andRespond(withSuccess("{\"access_token\":\"" + token + "\",\"expires_in\":1449}", MediaType.APPLICATION_JSON));
    }

    @Test
    void sendsTheBodyUntouchedWithTokenAndCorrelationId() {
        // the string "1" and the extra field must reach the provider exactly as written
        String body = "{\"contact\":{\"countryCode\":\"1\",\"phone\":\"1231231234\"},\"somethingNew\":true}";
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/initiate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer tok-1"))
                .andExpect(header("efx-client-correlationId", "corr-9"))
                .andExpect(header("Accept", "application/json"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(body))
                .andRespond(withSuccess("{\"result\":{\"message\":\"DELIVERED\"}}", MediaType.APPLICATION_JSON));

        UpstreamResponse answer = client.post("/initiate", body.getBytes(StandardCharsets.UTF_8), "corr-9", null);

        assertEquals(200, answer.status());
        assertEquals("{\"result\":{\"message\":\"DELIVERED\"}}", new String(answer.body(), StandardCharsets.UTF_8));
        server.verify();
    }

    @Test
    void passesOnTheCallersAcceptHeader() {
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/image-requests"))
                .andExpect(header("Accept", "image/jpeg"))
                .andRespond(withSuccess(new byte[] {(byte) 0xFF, (byte) 0xD8, 1, 2}, MediaType.IMAGE_JPEG));

        UpstreamResponse answer = client.post("/image-requests", "{}".getBytes(StandardCharsets.UTF_8), "c", "image/jpeg");

        assertEquals("image/jpeg", answer.contentType());
        assertArrayEquals(new byte[] {(byte) 0xFF, (byte) 0xD8, 1, 2}, answer.body());
    }

    @Test
    void anErrorStatusIsHandedBackAsItIsNotTurnedIntoAnException() {
        String errorBody = "{\"efxErrorCode\":\"404.01\",\"description\":\"Not Found\"}";
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/status"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON).body(errorBody)
                        .header("efx-transaction-id", "tx-1").header("X-Internal", "hidden"));

        UpstreamResponse answer = client.post("/status", "{}".getBytes(StandardCharsets.UTF_8), "c", null);

        assertEquals(404, answer.status());
        assertEquals(errorBody, new String(answer.body(), StandardCharsets.UTF_8));
        assertEquals("tx-1", answer.headers().get("efx-transaction-id"));
        assertTrue(answer.headers().keySet().stream().noneMatch(name -> name.equalsIgnoreCase("X-Internal")));
    }

    @Test
    void aRefusedTokenIsReplacedOnceAndTheCallRepeated() {
        expectToken("tok-old");
        server.expect(once(), requestTo(BASE + "/status"))
                .andExpect(header("Authorization", "Bearer tok-old"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON).body("{\"efxErrorCode\":\"401.03\"}"));
        expectToken("tok-new");
        server.expect(once(), requestTo(BASE + "/status"))
                .andExpect(header("Authorization", "Bearer tok-new"))
                .andRespond(withSuccess("{\"ok\":true}", MediaType.APPLICATION_JSON));

        UpstreamResponse answer = client.post("/status", "{}".getBytes(StandardCharsets.UTF_8), "c", null);

        assertEquals(200, answer.status());
        server.verify();
    }

    @Test
    void aSecond401IsHandedBackAndNotRepeatedAgain() {
        expectToken("tok-old");
        server.expect(once(), requestTo(BASE + "/status"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON).body("{}"));
        expectToken("tok-new");
        server.expect(once(), requestTo(BASE + "/status"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON).body("{\"efxErrorCode\":\"401.02\"}"));

        UpstreamResponse answer = client.post("/status", "{}".getBytes(StandardCharsets.UTF_8), "c", null);

        assertEquals(401, answer.status());
        server.verify();
    }

    @Test
    void aServerErrorIsNeverRepeatedBecauseInitiateSendsATextMessage() {
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/initiate"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON).body("{\"efxErrorCode\":\"500.00\"}"));

        UpstreamResponse answer = client.post("/initiate", "{}".getBytes(StandardCharsets.UTF_8), "c", null);

        assertEquals(500, answer.status());
        server.verify(); // one call only: a second one would have failed the order of expectations
    }

    @Test
    void aTimeoutIs504() {
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/status"))
                .andRespond(request -> {
                    throw new java.net.SocketTimeoutException("Read timed out");
                });

        ApiException failure = assertThrows(ApiException.class,
                () -> client.post("/status", "{}".getBytes(StandardCharsets.UTF_8), "c", null));

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, failure.getStatus());
        assertEquals("upstream_timeout", failure.getCode());
    }

    @Test
    void aProviderThatCannotBeReachedIs502() {
        expectToken("tok-1");
        server.expect(once(), requestTo(BASE + "/status"))
                .andRespond(request -> {
                    throw new java.net.ConnectException("Connection refused");
                });

        ApiException failure = assertThrows(ApiException.class,
                () -> client.post("/status", "{}".getBytes(StandardCharsets.UTF_8), "c", null));

        assertEquals(HttpStatus.BAD_GATEWAY, failure.getStatus());
        assertEquals("upstream_unreachable", failure.getCode());
    }
}
