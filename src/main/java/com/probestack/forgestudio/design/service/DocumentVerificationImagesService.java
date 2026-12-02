package com.probestack.forgestudio.design.service;

import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** The captured images of a verification: an image or a PDF, or JSON with the list of additional documents. */
@Service
public class DocumentVerificationImagesService {

    private final EquifaxProxy proxy;

    /**
     * Creates the service.
     *
     * @param proxy sends the request to the provider
     */
    public DocumentVerificationImagesService(EquifaxProxy proxy) {
        this.proxy = proxy;
    }

    /**
     * Asks the provider for a captured image, a PDF or the list of additional documents.
     *
     * @param efxClientCorrelationId the correlation id of the caller
     * @param docVerifyImageRequest  the request, forwarded as it was received
     * @return the provider's answer, unchanged
     */
    public ResponseEntity<Resource> documentVerificationImages(
            String efxClientCorrelationId, DocVerifyImageRequest docVerifyImageRequest) {
        return proxy.forwardBinary("documentVerificationImages", "/image-requests", efxClientCorrelationId, docVerifyImageRequest);
    }
}
