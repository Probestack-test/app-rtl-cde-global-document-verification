package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyTokenRequestDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for DocVerifyTokenRequest documents.
 */
public interface DocVerifyTokenRequestMongoRepository extends MongoRepository<DocVerifyTokenRequestDocument, String> {
}
