package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for StandaloneDocVerifyRequest domain operations.
 */
public interface StandaloneDocVerifyRequestDomainRepository {
    StandaloneDocVerifyRequest save(StandaloneDocVerifyRequest standaloneDocVerifyRequest);

    Optional<StandaloneDocVerifyRequest> findById(String id);

    List<StandaloneDocVerifyRequest> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
