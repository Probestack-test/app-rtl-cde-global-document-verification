package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.DocumentVerificationImagesService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")
@Controller
@RequestMapping("${openapi.globalDocumentVerification.base-path:/virts/efxus/Global_Document_Verification/v3.1}")
public class DocumentVerificationImagesApiController implements DocumentVerificationImagesApi {

    private static final Logger log = LoggerFactory.getLogger(DocumentVerificationImagesApiController.class);

    private final DocumentVerificationImagesService documentVerificationImagesService;

    private final GeneratedRequestValidator generatedRequestValidator;

    /** Creates the document verification images api controller. */
    @Autowired()
    public DocumentVerificationImagesApiController(DocumentVerificationImagesService documentVerificationImagesService, GeneratedRequestValidator generatedRequestValidator) {
        this.documentVerificationImagesService = documentVerificationImagesService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    /** Document verification images. */
    @Override()
    public ResponseEntity<org.springframework.core.io.Resource> documentVerificationImages(String efxClientCorrelationId, @RequestBody() DocVerifyImageRequest docVerifyImageRequest) {
        log.info("Processing documentVerificationImages request");
        try {
            generatedRequestValidator.validate("documentVerificationImages", docVerifyImageRequest);
            var response = documentVerificationImagesService.documentVerificationImages(efxClientCorrelationId, docVerifyImageRequest);
            log.info("documentVerificationImages completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process documentVerificationImages: {}", e.getMessage(), e);
            throw e;
        }
    }
}
