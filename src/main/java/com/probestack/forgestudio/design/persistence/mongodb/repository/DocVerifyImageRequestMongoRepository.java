package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyImageRequestDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for DocVerifyImageRequest documents.
 */
public interface DocVerifyImageRequestMongoRepository extends MongoRepository<DocVerifyImageRequestDocument, String> {
}
