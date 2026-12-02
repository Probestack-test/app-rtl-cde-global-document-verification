package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for DocVerifyInitiateRequest domain operations.
 */
public interface DocVerifyInitiateRequestDomainRepository {
    DocVerifyInitiateRequest save(DocVerifyInitiateRequest docVerifyInitiateRequest);

    Optional<DocVerifyInitiateRequest> findById(String id);

    List<DocVerifyInitiateRequest> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
