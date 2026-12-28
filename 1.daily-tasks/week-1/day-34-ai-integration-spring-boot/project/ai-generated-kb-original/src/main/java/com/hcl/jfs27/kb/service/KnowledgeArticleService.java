package com.hcl.jfs27.kb.service;

import com.hcl.jfs27.kb.ArticleStatus;
import com.hcl.jfs27.kb.dto.ArticleCreateRequest;
import com.hcl.jfs27.kb.dto.ArticleResponse;
import com.hcl.jfs27.kb.dto.ArticleStatusRequest;
import com.hcl.jfs27.kb.dto.ArticleUpdateRequest;
import com.hcl.jfs27.kb.entity.KnowledgeArticle;
import com.hcl.jfs27.kb.exception.ResourceConflictException;
import com.hcl.jfs27.kb.exception.ResourceNotFoundException;
import com.hcl.jfs27.kb.repository.KnowledgeArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeArticleService {

    private final KnowledgeArticleRepository repository;

    public KnowledgeArticleService(KnowledgeArticleRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ArticleResponse create(ArticleCreateRequest request) {
        if (!repository.authorExists(request.authorId())) {
            throw new ResourceConflictException("Author does not exist: " + request.authorId());
        }
        ArticleStatus status = request.status() == null ? ArticleStatus.DRAFT : request.status();
        KnowledgeArticle article = new KnowledgeArticle(
                request.authorId(), request.title(), request.content(), status);
        return toResponse(repository.save(article));
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ArticleResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ArticleResponse update(Long id, ArticleUpdateRequest request) {
        KnowledgeArticle article = findEntity(id);
        article.setTitle(request.title());
        article.setContent(request.content());
        return toResponse(repository.save(article));
    }

    @Transactional
    public ArticleResponse updateStatus(Long id, ArticleStatusRequest request) {
        KnowledgeArticle article = findEntity(id);
        article.setStatus(request.status());
        return toResponse(repository.save(article));
    }

    @Transactional
    public void delete(Long id) {
        findEntity(id);
        if (repository.isLinkedToTicket(id)) {
            throw new ResourceConflictException("Article is linked to one or more tickets");
        }
        repository.deleteById(id);
    }

    private KnowledgeArticle findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + id));
    }

    private ArticleResponse toResponse(KnowledgeArticle article) {
        return new ArticleResponse(article.getId(), article.getAuthorId(), article.getTitle(),
                article.getContent(), article.getStatus(), article.getCreatedAt(), article.getUpdatedAt());
    }
}
