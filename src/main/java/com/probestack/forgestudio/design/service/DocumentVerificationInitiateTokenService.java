package com.probestack.forgestudio.design.service;

import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import com.probestack.forgestudio.design.model.DocVerifyTokenResponse;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** Gives a token to start the capture without a text message. Answered by the provider. */
@Service
public class DocumentVerificationInitiateTokenService {

    private final EquifaxProxy proxy;

    /**
     * Creates the service.
     *
     * @param proxy sends the request to the provider
     */
    public DocumentVerificationInitiateTokenService(EquifaxProxy proxy) {
        this.proxy = proxy;
    }

    /**
     * Asks the provider for a token that starts the capture without a text message.
     *
     * @param efxClientCorrelationId the correlation id of the caller
     * @param docVerifyTokenRequest  the request, forwarded as it was received
     * @return the provider's answer, unchanged
     */
    public ResponseEntity<DocVerifyTokenResponse> documentVerificationInitiateToken(
            String efxClientCorrelationId, DocVerifyTokenRequest docVerifyTokenRequest) {
        return proxy.forwardJson("documentVerificationInitiateToken", "/initiate-token", efxClientCorrelationId, docVerifyTokenRequest);
    }
}
