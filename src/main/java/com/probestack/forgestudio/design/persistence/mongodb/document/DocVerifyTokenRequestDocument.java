package com.probestack.forgestudio.design.persistence.mongodb.document;

import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(
        collection = "global_document_verification_document_verification_initiate_token"
)
public class DocVerifyTokenRequestDocument extends DocVerifyTokenRequest {
    @Id
    private String id;

    /** Returns the id. */
    public String getId() {
        return id;
    }

    /** Sets the id. */
    public void setId(String id) {
        this.id = id;
    }
}
