package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyStatusRequestDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for DocVerifyStatusRequest documents.
 */
public interface DocVerifyStatusRequestMongoRepository extends MongoRepository<DocVerifyStatusRequestDocument, String> {
}
