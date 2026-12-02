package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.StandaloneDocVerifyRequestDomainRepository;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import com.probestack.forgestudio.design.persistence.mongodb.document.StandaloneDocVerifyRequestDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.StandaloneDocVerifyRequestMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class StandaloneDocVerifyRequestMongoPersistenceAdapter implements StandaloneDocVerifyRequestDomainRepository {
    private final StandaloneDocVerifyRequestMongoRepository repository;

    /** Creates the standalone doc verify request mongo persistence adapter. */
    public StandaloneDocVerifyRequestMongoPersistenceAdapter(
            StandaloneDocVerifyRequestMongoRepository repository) {
        this.repository = repository;
    }

    /** Save. */
    @Override
    public StandaloneDocVerifyRequest save(StandaloneDocVerifyRequest standaloneDocVerifyRequest) {
        StandaloneDocVerifyRequestDocument document = toDocument(standaloneDocVerifyRequest);
        return toDomain(repository.save(document));
    }

    /** Find by id. */
    @Override
    public Optional<StandaloneDocVerifyRequest> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    /** Find all. */
    @Override
    public List<StandaloneDocVerifyRequest> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    /** Exists by id. */
    @Override
    public boolean existsById(String id) {
        return repository.existsById(id);
    }

    /** Delete by id. */
    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    /** Count. */
    @Override
    public long count() {
        return repository.count();
    }

    private StandaloneDocVerifyRequestDocument toDocument(
            StandaloneDocVerifyRequest standaloneDocVerifyRequest) {
        StandaloneDocVerifyRequestDocument document = new StandaloneDocVerifyRequestDocument();
        BeanUtils.copyProperties(standaloneDocVerifyRequest, document);
        return document;
    }

    private StandaloneDocVerifyRequest toDomain(StandaloneDocVerifyRequestDocument document) {
        StandaloneDocVerifyRequest domain = new StandaloneDocVerifyRequest();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
