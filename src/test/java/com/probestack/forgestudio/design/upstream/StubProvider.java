package com.probestack.forgestudio.design.upstream;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpHeaders;

/** A small server that plays the verification provider: it issues tokens and answers the paths it was told to. */
final class StubProvider {

    /** What the stand-in provider received. */
    record Received(String method, String path, HttpHeaders headers, byte[] body) {}

    /** What the stand-in provider answers for a path. */
    record Reply(int status, String contentType, byte[] body) {}

    static final String API = "/business/global-docs-verification/v1";

    private final HttpServer server;
    private final List<Received> received = new CopyOnWriteArrayList<>();
    private final Map<String, Reply> replies = new ConcurrentHashMap<>();
    private final AtomicInteger tokensIssued = new AtomicInteger();

    StubProvider() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
        server.createContext("/", this::handle);
        server.start();
    }

    String root() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    List<Received> received() {
        return received;
    }

    int tokensIssued() {
        return tokensIssued.get();
    }

    void stop() {
        server.stop(0);
    }

    void clear() {
        received.clear();
        replies.clear();
    }

    void reply(String path, int status, String contentType, String body) {
        replies.put(API + path, new Reply(status, contentType, body.getBytes(StandardCharsets.UTF_8)));
    }

    void reply(String path, int status, String contentType, byte[] body) {
        replies.put(API + path, new Reply(status, contentType, body));
    }

    private void handle(HttpExchange exchange) throws IOException {
        byte[] body = exchange.getRequestBody().readAllBytes();
        HttpHeaders headers = new HttpHeaders();
        exchange.getRequestHeaders().forEach(headers::addAll);
        String path = exchange.getRequestURI().getPath();
        Reply reply;
        if (path.equals("/v2/oauth/token")) {
            int number = tokensIssued.incrementAndGet();
            reply = new Reply(200, "application/json",
                    ("{\"access_token\":\"provider-token-" + number + "\",\"expires_in\":1449,\"scope\":\"doc-verification\"}")
                            .getBytes(StandardCharsets.UTF_8));
        } else {
            received.add(new Received(exchange.getRequestMethod(), path, headers, body));
            reply = replies.getOrDefault(path, new Reply(404, "application/json",
                    "{\"efxErrorCode\":\"404.01\",\"description\":\"Not Found\"}".getBytes(StandardCharsets.UTF_8)));
        }
        exchange.getResponseHeaders().add("Content-Type", reply.contentType());
        exchange.getResponseHeaders().add("efx-transaction-id", "tx-from-provider");
        exchange.sendResponseHeaders(reply.status(), reply.body().length == 0 ? -1 : reply.body().length);
        if (reply.body().length > 0) {
            exchange.getResponseBody().write(reply.body());
        }
        exchange.close();
    }
}
