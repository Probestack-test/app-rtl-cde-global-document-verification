package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.StandaloneDocVerifyRequestDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for StandaloneDocVerifyRequest documents.
 */
public interface StandaloneDocVerifyRequestMongoRepository extends MongoRepository<StandaloneDocVerifyRequestDocument, String> {
}
