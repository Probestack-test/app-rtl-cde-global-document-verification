package com.probestack.forgestudio.design.upstream;

import java.util.Map;

/**
 * What the provider answered, kept as it came.
 *
 * @param status      the HTTP status
 * @param contentType the content type, or null when none was sent
 * @param headers     the headers worth passing on
 * @param body        the body bytes
 */
public record UpstreamResponse(int status, String contentType, Map<String, String> headers, byte[] body) {

    /**
     * Tells whether the provider answered with a 2xx status.
     *
     * @return true for a success status
     */
    public boolean isSuccess() {
        return status >= 200 && status < 300;
    }
}
