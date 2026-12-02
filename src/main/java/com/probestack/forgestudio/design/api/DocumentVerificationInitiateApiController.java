package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import com.probestack.forgestudio.design.model.DocVerifyInitiateResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.DocumentVerificationInitiateService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")
@Controller
@RequestMapping("${openapi.globalDocumentVerification.base-path:/virts/efxus/Global_Document_Verification/v3.1}")
public class DocumentVerificationInitiateApiController implements DocumentVerificationInitiateApi {

    private static final Logger log = LoggerFactory.getLogger(DocumentVerificationInitiateApiController.class);

    private final DocumentVerificationInitiateService documentVerificationInitiateService;

    private final GeneratedRequestValidator generatedRequestValidator;

    /** Creates the document verification initiate api controller. */
    @Autowired()
    public DocumentVerificationInitiateApiController(DocumentVerificationInitiateService documentVerificationInitiateService, GeneratedRequestValidator generatedRequestValidator) {
        this.documentVerificationInitiateService = documentVerificationInitiateService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    /** Document verification initiate. */
    @Override()
    public ResponseEntity<DocVerifyInitiateResponse> documentVerificationInitiate(String efxClientCorrelationId, @RequestBody() DocVerifyInitiateRequest docVerifyInitiateRequest) {
        log.info("Processing documentVerificationInitiate request");
        try {
            generatedRequestValidator.validate("documentVerificationInitiate", docVerifyInitiateRequest);
            var response = documentVerificationInitiateService.documentVerificationInitiate(efxClientCorrelationId, docVerifyInitiateRequest);
            log.info("documentVerificationInitiate completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process documentVerificationInitiate: {}", e.getMessage(), e);
            throw e;
        }
    }
}
