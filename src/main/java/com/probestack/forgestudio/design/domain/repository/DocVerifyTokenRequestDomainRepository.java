package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for DocVerifyTokenRequest domain operations.
 */
public interface DocVerifyTokenRequestDomainRepository {
    DocVerifyTokenRequest save(DocVerifyTokenRequest docVerifyTokenRequest);

    Optional<DocVerifyTokenRequest> findById(String id);

    List<DocVerifyTokenRequest> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
