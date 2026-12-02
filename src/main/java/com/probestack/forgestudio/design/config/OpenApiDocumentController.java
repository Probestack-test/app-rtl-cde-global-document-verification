package com.probestack.forgestudio.design.config;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves the versioned OpenAPI document of the service under {@code /openapi}. Kept out of the API reference itself:
 * it is the file the reference describes.
 */
@Hidden
@RestController
public class OpenApiDocumentController {

    /**
     * The OpenAPI document that describes this service: its paths, scopes, limits and examples.
     *
     * @return the document as YAML
     */
    @GetMapping(value = "/openapi/global-document-verification.yaml", produces = "application/yaml")
    public Resource document() {
        return new ClassPathResource("openapi.yaml");
    }
}
