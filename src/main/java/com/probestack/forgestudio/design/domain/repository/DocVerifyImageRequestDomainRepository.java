package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for DocVerifyImageRequest domain operations.
 */
public interface DocVerifyImageRequestDomainRepository {
    DocVerifyImageRequest save(DocVerifyImageRequest docVerifyImageRequest);

    Optional<DocVerifyImageRequest> findById(String id);

    List<DocVerifyImageRequest> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
