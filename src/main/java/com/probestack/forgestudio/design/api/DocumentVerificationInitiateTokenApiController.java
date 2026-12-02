package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import com.probestack.forgestudio.design.model.DocVerifyTokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.DocumentVerificationInitiateTokenService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")
@Controller
@RequestMapping("${openapi.globalDocumentVerification.base-path:/virts/efxus/Global_Document_Verification/v3.1}")
public class DocumentVerificationInitiateTokenApiController implements DocumentVerificationInitiateTokenApi {

    private static final Logger log = LoggerFactory.getLogger(DocumentVerificationInitiateTokenApiController.class);

    private final DocumentVerificationInitiateTokenService documentVerificationInitiateTokenService;

    private final GeneratedRequestValidator generatedRequestValidator;

    /** Creates the document verification initiate token api controller. */
    @Autowired()
    public DocumentVerificationInitiateTokenApiController(DocumentVerificationInitiateTokenService documentVerificationInitiateTokenService, GeneratedRequestValidator generatedRequestValidator) {
        this.documentVerificationInitiateTokenService = documentVerificationInitiateTokenService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    /** Document verification initiate token. */
    @Override()
    public ResponseEntity<DocVerifyTokenResponse> documentVerificationInitiateToken(String efxClientCorrelationId, @RequestBody() DocVerifyTokenRequest docVerifyTokenRequest) {
        log.info("Processing documentVerificationInitiateToken request");
        try {
            generatedRequestValidator.validate("documentVerificationInitiateToken", docVerifyTokenRequest);
            var response = documentVerificationInitiateTokenService.documentVerificationInitiateToken(efxClientCorrelationId, docVerifyTokenRequest);
            log.info("documentVerificationInitiateToken completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process documentVerificationInitiateToken: {}", e.getMessage(), e);
            throw e;
        }
    }
}
