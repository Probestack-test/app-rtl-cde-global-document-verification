package com.probestack.forgestudio.design.service;

import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import com.probestack.forgestudio.design.model.DocVerifyInitiateResponse;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** Sends the consumer a one-time link by text message to start the capture. Answered by the provider. */
@Service
public class DocumentVerificationInitiateService {

    private final EquifaxProxy proxy;

    /**
     * Creates the service.
     *
     * @param proxy sends the request to the provider
     */
    public DocumentVerificationInitiateService(EquifaxProxy proxy) {
        this.proxy = proxy;
    }

    /**
     * Asks the provider to text the consumer a link that starts the capture.
     *
     * @param efxClientCorrelationId   the correlation id of the caller
     * @param docVerifyInitiateRequest the request, forwarded as it was received
     * @return the provider's answer, unchanged
     */
    public ResponseEntity<DocVerifyInitiateResponse> documentVerificationInitiate(
            String efxClientCorrelationId, DocVerifyInitiateRequest docVerifyInitiateRequest) {
        return proxy.forwardJson("documentVerificationInitiate", "/initiate", efxClientCorrelationId, docVerifyInitiateRequest);
    }
}
