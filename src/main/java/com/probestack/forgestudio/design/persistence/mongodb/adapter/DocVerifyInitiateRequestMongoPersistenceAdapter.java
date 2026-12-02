package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.DocVerifyInitiateRequestDomainRepository;
import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyInitiateRequestDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.DocVerifyInitiateRequestMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class DocVerifyInitiateRequestMongoPersistenceAdapter implements DocVerifyInitiateRequestDomainRepository {
    private final DocVerifyInitiateRequestMongoRepository repository;

    /** Creates the doc verify initiate request mongo persistence adapter. */
    public DocVerifyInitiateRequestMongoPersistenceAdapter(
            DocVerifyInitiateRequestMongoRepository repository) {
        this.repository = repository;
    }

    /** Save. */
    @Override
    public DocVerifyInitiateRequest save(DocVerifyInitiateRequest docVerifyInitiateRequest) {
        DocVerifyInitiateRequestDocument document = toDocument(docVerifyInitiateRequest);
        return toDomain(repository.save(document));
    }

    /** Find by id. */
    @Override
    public Optional<DocVerifyInitiateRequest> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    /** Find all. */
    @Override
    public List<DocVerifyInitiateRequest> findAll() {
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

    private DocVerifyInitiateRequestDocument toDocument(
            DocVerifyInitiateRequest docVerifyInitiateRequest) {
        DocVerifyInitiateRequestDocument document = new DocVerifyInitiateRequestDocument();
        BeanUtils.copyProperties(docVerifyInitiateRequest, document);
        return document;
    }

    private DocVerifyInitiateRequest toDomain(DocVerifyInitiateRequestDocument document) {
        DocVerifyInitiateRequest domain = new DocVerifyInitiateRequest();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
