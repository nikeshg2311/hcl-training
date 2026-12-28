package com.hcl.jfs27.kb.controller;

import com.hcl.jfs27.kb.dto.ArticleCreateRequest;
import com.hcl.jfs27.kb.dto.ArticleResponse;
import com.hcl.jfs27.kb.dto.ArticleStatusRequest;
import com.hcl.jfs27.kb.dto.ArticleUpdateRequest;
import com.hcl.jfs27.kb.service.KnowledgeArticleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
@Validated
public class KnowledgeArticleController {

    private final KnowledgeArticleService service;

    public KnowledgeArticleController(KnowledgeArticleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleCreateRequest request) {
        ArticleResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/articles/" + response.id())).body(response);
    }

    @GetMapping
    public List<ArticleResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ArticleResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable @Positive Long id,
                                  @Valid @RequestBody ArticleUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public ArticleResponse updateStatus(@PathVariable @Positive Long id,
                                        @Valid @RequestBody ArticleStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
