package com.hcl.jfs27.kb.controller;

import com.hcl.jfs27.kb.dto.ArticleCreateRequest;
import com.hcl.jfs27.kb.dto.ArticlePageResponse;
import com.hcl.jfs27.kb.dto.ArticleResponse;
import com.hcl.jfs27.kb.dto.ArticleStatusRequest;
import com.hcl.jfs27.kb.dto.ArticleUpdateRequest;
import com.hcl.jfs27.kb.service.KnowledgeArticleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.Set;

@RestController
@RequestMapping("/api/articles")
@Validated
public class KnowledgeArticleController {

    private final KnowledgeArticleService service;
    private static final Set<String> SUPPORTED_SORT_FIELDS =
            Set.of("id", "title", "status", "authorId", "createdAt", "updatedAt");

    public KnowledgeArticleController(KnowledgeArticleService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','TEAM_LEAD') or @ownership.author(authentication.name, #p0.authorId())")
    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleCreateRequest request) {
        ArticleResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/articles/" + response.id())).body(response);
    }

    @GetMapping
    public ArticlePageResponse findAll(
            @RequestParam(name = "page", defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(name = "size", defaultValue = "10") @Positive @Max(100) int size,
            @RequestParam(name = "sort", defaultValue = "id,asc") String sort) {
        return service.findAll(PageRequest.of(page, size, parseSort(sort)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','TEAM_LEAD') or @ownership.article(authentication.name, #p0)")
    @GetMapping("/{id}")
    public ArticleResponse findById(@PathVariable("id") @Positive Long id) {
        return service.findById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','TEAM_LEAD') or @ownership.article(authentication.name, #p0)")
    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable("id") @Positive Long id,
                                  @Valid @RequestBody ArticleUpdateRequest request) {
        return service.update(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','TEAM_LEAD') or @ownership.article(authentication.name, #p0)")
    @PatchMapping("/{id}/status")
    public ArticleResponse updateStatus(@PathVariable("id") @Positive Long id,
                                        @Valid @RequestBody ArticleStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','TEAM_LEAD') or @ownership.article(authentication.name, #p0)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        if (parts.length < 1 || parts.length > 2) {
            throw new IllegalArgumentException("Sort must use field or field,direction");
        }
        String field = parts[0].trim();
        if (!SUPPORTED_SORT_FIELDS.contains(field)) {
            throw new IllegalArgumentException("Unsupported sorting field: " + field);
        }
        if (parts.length == 1) {
            return Sort.by(field).ascending();
        }
        String direction = parts[1].trim().toLowerCase();
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new IllegalArgumentException("Sort direction must be asc or desc");
        }
        return direction.equals("asc") ? Sort.by(field).ascending() : Sort.by(field).descending();
    }
}
