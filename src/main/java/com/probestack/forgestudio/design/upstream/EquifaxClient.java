package com.probestack.forgestudio.design.upstream;

import com.probestack.forgestudio.design.exception.ApiException;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Sends one request to the provider and hands back its answer unchanged, whatever the status. The body goes out
 * exactly as the caller sent it, so nothing is dropped or reformatted on the way.
 */
@Component
public class EquifaxClient {

    private static final Logger log = LoggerFactory.getLogger(EquifaxClient.class);

    /** Headers of the provider's answer that are passed on to the caller. */
    private static final Set<String> RELAYED_HEADERS = Set.of("efx-transaction-id", "retry-after", "content-disposition");

    static final String CORRELATION_HEADER = "efx-client-correlationId";
    static final String TRACE_HEADER = "X-Correlation-Id";

    private final RestClient restClient;
    private final EquifaxProperties properties;
    private final EquifaxTokenProvider tokenProvider;

    /**
     * Creates the client.
     *
     * @param equifaxRestClient HTTP client with the provider timeouts
     * @param properties        address of the provider
     * @param tokenProvider     gets the access token
     */
    public EquifaxClient(RestClient equifaxRestClient, EquifaxProperties properties, EquifaxTokenProvider tokenProvider) {
        this.restClient = equifaxRestClient;
        this.properties = properties;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Posts {@code body} to {@code path} (for example {@code /status}) of the provider.
     *
     * <p>A 401 is retried once with a new token: it means the request was refused before it was processed, so
     * sending it again cannot do anything twice. Any other status, a 5xx included, is never retried, because
     * /initiate sends a text message and must not be repeated.</p>
     *
     * @param path          path of the operation at the provider
     * @param body          the request body, sent as it is
     * @param correlationId the {@code efx-client-correlationId} of the caller
     * @param accept        the {@code Accept} header of the caller, or null for JSON
     * @return what the provider answered
     */
    public UpstreamResponse post(String path, byte[] body, String correlationId, String accept) {
        UpstreamResponse answer = send(path, body, correlationId, accept);
        if (answer.status() == HttpStatus.UNAUTHORIZED.value()) {
            log.info("Provider answered 401, getting a new token and trying once more. path={}", path);
            tokenProvider.invalidate();
            answer = send(path, body, correlationId, accept);
        }
        return answer;
    }

    private UpstreamResponse send(String path, byte[] body, String correlationId, String accept) {
        String token = tokenProvider.accessToken();
        try {
            RestClient.RequestBodySpec request = restClient.post()
                    .uri(properties.getBaseUrl() + path)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header(CORRELATION_HEADER, correlationId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.ACCEPT, accept == null || accept.isBlank() ? MediaType.APPLICATION_JSON_VALUE : accept);
            String traceId = MDC.get("correlationId");
            if (traceId != null && !traceId.isBlank()) {
                request.header(TRACE_HEADER, traceId);
            }
            return request.body(body).exchange((req, response) -> read(response));
        } catch (ResourceAccessException exception) {
            throw unreachable(path, exception);
        }
    }

    private static UpstreamResponse read(ClientHttpResponse response) throws IOException {
        Map<String, String> relayed = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        response.getHeaders().forEach((name, values) -> {
            if (RELAYED_HEADERS.contains(name.toLowerCase()) && !values.isEmpty()) {
                relayed.put(name, values.get(0));
            }
        });
        MediaType contentType = response.getHeaders().getContentType();
        try (InputStream stream = response.getBody()) {
            return new UpstreamResponse(response.getStatusCode().value(),
                    contentType == null ? null : contentType.toString(), relayed, stream.readAllBytes());
        }
    }

    /**
     * Describes a call that never got an answer: a timeout is a 504, anything else (refused, unknown host) a 502.
     *
     * @param what      what was being called, for the message
     * @param exception the failure of the HTTP client
     * @return the exception to throw
     */
    static ApiException unreachable(String what, ResourceAccessException exception) {
        boolean timedOut = exception.getCause() instanceof SocketTimeoutException;
        log.warn("Provider not reachable. what={}, timedOut={}, reason={}", what, timedOut, exception.getMessage());
        if (timedOut) {
            return ApiException.of(HttpStatus.GATEWAY_TIMEOUT, "upstream_timeout",
                    "The verification provider did not answer in time",
                    "Timed out on " + what + ": " + exception.getMessage());
        }
        return ApiException.of(HttpStatus.BAD_GATEWAY, "upstream_unreachable",
                "The verification provider could not be reached",
                "Could not reach the provider on " + what + ": " + exception.getMessage());
    }
}
