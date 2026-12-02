package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.DocVerifyImageRequestDomainRepository;
import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import com.probestack.forgestudio.design.persistence.mongodb.document.DocVerifyImageRequestDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.DocVerifyImageRequestMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class DocVerifyImageRequestMongoPersistenceAdapter implements DocVerifyImageRequestDomainRepository {
    private final DocVerifyImageRequestMongoRepository repository;

    /** Creates the doc verify image request mongo persistence adapter. */
    public DocVerifyImageRequestMongoPersistenceAdapter(
            DocVerifyImageRequestMongoRepository repository) {
        this.repository = repository;
    }

    /** Save. */
    @Override
    public DocVerifyImageRequest save(DocVerifyImageRequest docVerifyImageRequest) {
        DocVerifyImageRequestDocument document = toDocument(docVerifyImageRequest);
        return toDomain(repository.save(document));
    }

    /** Find by id. */
    @Override
    public Optional<DocVerifyImageRequest> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    /** Find all. */
    @Override
    public List<DocVerifyImageRequest> findAll() {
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

    private DocVerifyImageRequestDocument toDocument(DocVerifyImageRequest docVerifyImageRequest) {
        DocVerifyImageRequestDocument document = new DocVerifyImageRequestDocument();
        BeanUtils.copyProperties(docVerifyImageRequest, document);
        return document;
    }

    private DocVerifyImageRequest toDomain(DocVerifyImageRequestDocument document) {
        DocVerifyImageRequest domain = new DocVerifyImageRequest();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
