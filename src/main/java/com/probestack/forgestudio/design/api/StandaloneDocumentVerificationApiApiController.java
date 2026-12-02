package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.StandaloneDocumentVerificationApiService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")
@Controller
@RequestMapping("${openapi.globalDocumentVerification.base-path:/virts/efxus/Global_Document_Verification/v3.1}")
public class StandaloneDocumentVerificationApiApiController implements StandaloneDocumentVerificationApiApi {

    private static final Logger log = LoggerFactory.getLogger(StandaloneDocumentVerificationApiApiController.class);

    private final StandaloneDocumentVerificationApiService standaloneDocumentVerificationApiService;

    private final GeneratedRequestValidator generatedRequestValidator;

    /** Creates the standalone document verification api api controller. */
    @Autowired()
    public StandaloneDocumentVerificationApiApiController(StandaloneDocumentVerificationApiService standaloneDocumentVerificationApiService, GeneratedRequestValidator generatedRequestValidator) {
        this.standaloneDocumentVerificationApiService = standaloneDocumentVerificationApiService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    /** Standalone document verification api. */
    @Override()
    public ResponseEntity<StandaloneDocVerifyResponse> standaloneDocumentVerificationAPI(String efxClientCorrelationId, @RequestBody() StandaloneDocVerifyRequest standaloneDocVerifyRequest) {
        log.info("Processing standaloneDocumentVerificationAPI request");
        try {
            generatedRequestValidator.validate("standaloneDocumentVerificationAPI", standaloneDocVerifyRequest);
            var response = standaloneDocumentVerificationApiService.standaloneDocumentVerificationAPI(efxClientCorrelationId, standaloneDocVerifyRequest);
            log.info("standaloneDocumentVerificationAPI completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process standaloneDocumentVerificationAPI: {}", e.getMessage(), e);
            throw e;
        }
    }
}
