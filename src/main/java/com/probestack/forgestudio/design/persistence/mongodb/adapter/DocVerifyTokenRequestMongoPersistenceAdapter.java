package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.DocVerifyTokenRequestDomainRepository;
import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyTokenRequestDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.DocVerifyTokenRequestMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class DocVerifyTokenRequestMongoPersistenceAdapter implements DocVerifyTokenRequestDomainRepository {
    private final DocVerifyTokenRequestMongoRepository repository;

    /** Creates the doc verify token request mongo persistence adapter. */
    public DocVerifyTokenRequestMongoPersistenceAdapter(
            DocVerifyTokenRequestMongoRepository repository) {
        this.repository = repository;
    }

    /** Save. */
    @Override
    public DocVerifyTokenRequest save(DocVerifyTokenRequest docVerifyTokenRequest) {
        DocVerifyTokenRequestDocument document = toDocument(docVerifyTokenRequest);
        return toDomain(repository.save(document));
    }

    /** Find by id. */
    @Override
    public Optional<DocVerifyTokenRequest> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    /** Find all. */
    @Override
    public List<DocVerifyTokenRequest> findAll() {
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

    private DocVerifyTokenRequestDocument toDocument(DocVerifyTokenRequest docVerifyTokenRequest) {
        DocVerifyTokenRequestDocument document = new DocVerifyTokenRequestDocument();
        BeanUtils.copyProperties(docVerifyTokenRequest, document);
        return document;
    }

    private DocVerifyTokenRequest toDomain(DocVerifyTokenRequestDocument document) {
        DocVerifyTokenRequest domain = new DocVerifyTokenRequest();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
