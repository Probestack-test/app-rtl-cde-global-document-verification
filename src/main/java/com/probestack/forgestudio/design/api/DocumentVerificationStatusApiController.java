package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import com.probestack.forgestudio.design.model.DocumentVerificationStatus200Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.DocumentVerificationStatusService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")
@Controller
@RequestMapping("${openapi.globalDocumentVerification.base-path:/virts/efxus/Global_Document_Verification/v3.1}")
public class DocumentVerificationStatusApiController implements DocumentVerificationStatusApi {

    private static final Logger log = LoggerFactory.getLogger(DocumentVerificationStatusApiController.class);

    private final DocumentVerificationStatusService documentVerificationStatusService;

    private final GeneratedRequestValidator generatedRequestValidator;

    /** Creates the document verification status api controller. */
    @Autowired()
    public DocumentVerificationStatusApiController(DocumentVerificationStatusService documentVerificationStatusService, GeneratedRequestValidator generatedRequestValidator) {
        this.documentVerificationStatusService = documentVerificationStatusService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    /** Document verification status. */
    @Override()
    public ResponseEntity<DocumentVerificationStatus200Response> documentVerificationStatus(String efxClientCorrelationId, @RequestBody() DocVerifyStatusRequest docVerifyStatusRequest) {
        log.info("Processing documentVerificationStatus request");
        try {
            generatedRequestValidator.validate("documentVerificationStatus", docVerifyStatusRequest);
            var response = documentVerificationStatusService.documentVerificationStatus(efxClientCorrelationId, docVerifyStatusRequest);
            log.info("documentVerificationStatus completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process documentVerificationStatus: {}", e.getMessage(), e);
            throw e;
        }
    }
}
