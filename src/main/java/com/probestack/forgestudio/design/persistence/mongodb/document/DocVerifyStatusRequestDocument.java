package com.probestack.forgestudio.design.persistence.mongodb.document;

import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(
        collection = "global_document_verification_document_verification_status"
)
public class DocVerifyStatusRequestDocument extends DocVerifyStatusRequest {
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
