package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for DocVerifyStatusRequest domain operations.
 */
public interface DocVerifyStatusRequestDomainRepository {
    DocVerifyStatusRequest save(DocVerifyStatusRequest docVerifyStatusRequest);

    Optional<DocVerifyStatusRequest> findById(String id);

    List<DocVerifyStatusRequest> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
