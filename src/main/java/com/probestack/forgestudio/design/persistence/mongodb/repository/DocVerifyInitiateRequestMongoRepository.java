package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyInitiateRequestDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for DocVerifyInitiateRequest documents.
 */
public interface DocVerifyInitiateRequestMongoRepository extends MongoRepository<DocVerifyInitiateRequestDocument, String> {
}
