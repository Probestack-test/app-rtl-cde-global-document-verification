package com.probestack.forgestudio.design.service;

import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyResponse;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** Verifies document and selfie images sent in the request body. Answered by the provider. */
@Service
public class StandaloneDocumentVerificationApiService {

    private final EquifaxProxy proxy;

    /**
     * Creates the service.
     *
     * @param proxy sends the request to the provider
     */
    public StandaloneDocumentVerificationApiService(EquifaxProxy proxy) {
        this.proxy = proxy;
    }

    /**
     * Asks the provider to verify the images sent in the request.
     *
     * @param efxClientCorrelationId       the correlation id of the caller
     * @param standaloneDocVerifyRequest   the request, forwarded as it was received
     * @return the provider's answer, unchanged
     */
    public ResponseEntity<StandaloneDocVerifyResponse> standaloneDocumentVerificationAPI(
            String efxClientCorrelationId, StandaloneDocVerifyRequest standaloneDocVerifyRequest) {
        return proxy.forwardJson("standaloneDocumentVerificationAPI", "/image-verification", efxClientCorrelationId, standaloneDocVerifyRequest);
    }
}
