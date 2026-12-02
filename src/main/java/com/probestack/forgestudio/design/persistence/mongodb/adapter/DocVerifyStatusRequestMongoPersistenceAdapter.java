package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.DocVerifyStatusRequestDomainRepository;
import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyStatusRequestDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.DocVerifyStatusRequestMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class DocVerifyStatusRequestMongoPersistenceAdapter implements DocVerifyStatusRequestDomainRepository {
    private final DocVerifyStatusRequestMongoRepository repository;

    public DocVerifyStatusRequestMongoPersistenceAdapter(
            DocVerifyStatusRequestMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public DocVerifyStatusRequest save(DocVerifyStatusRequest docVerifyStatusRequest) {
        DocVerifyStatusRequestDocument document = toDocument(docVerifyStatusRequest);
        return toDomain(repository.save(document));
    }

    @Override
    public Optional<DocVerifyStatusRequest> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<DocVerifyStatusRequest> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsById(String id) {
        return repository.existsById(id);
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    @Override
    public long count() {
        return repository.count();
    }

    private DocVerifyStatusRequestDocument toDocument(
            DocVerifyStatusRequest docVerifyStatusRequest) {
        DocVerifyStatusRequestDocument document = new DocVerifyStatusRequestDocument();
        BeanUtils.copyProperties(docVerifyStatusRequest, document);
        return document;
    }

    private DocVerifyStatusRequest toDomain(DocVerifyStatusRequestDocument document) {
        DocVerifyStatusRequest domain = new DocVerifyStatusRequest();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
