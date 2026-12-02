package com.probestack.forgestudio.design.service;

import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import com.probestack.forgestudio.design.model.DocumentVerificationStatus200Response;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** The result of a verification, or PENDING_DECISION while it is not ready. Answered by the provider. */
@Service
public class DocumentVerificationStatusService {

    private final EquifaxProxy proxy;

    /**
     * Creates the service.
     *
     * @param proxy sends the request to the provider
     */
    public DocumentVerificationStatusService(EquifaxProxy proxy) {
        this.proxy = proxy;
    }

    /**
     * Asks the provider for the result of a verification.
     *
     * @param efxClientCorrelationId the correlation id of the caller
     * @param docVerifyStatusRequest the request, forwarded as it was received
     * @return the provider's answer, unchanged
     */
    public ResponseEntity<DocumentVerificationStatus200Response> documentVerificationStatus(
            String efxClientCorrelationId, DocVerifyStatusRequest docVerifyStatusRequest) {
        return proxy.forwardJson("documentVerificationStatus", "/status", efxClientCorrelationId, docVerifyStatusRequest);
    }
}
