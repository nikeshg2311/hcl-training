package com.hcl.jfs27.kb.repository;

import com.hcl.jfs27.kb.entity.KnowledgeArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    @Query(value = "SELECT COUNT(*) > 0 FROM app_user WHERE user_id = :authorId",
            nativeQuery = true)
    boolean authorExists(@Param("authorId") Long authorId);

    @Query(value = "SELECT COUNT(*) > 0 FROM ticket_kb_article WHERE article_id = :articleId",
            nativeQuery = true)
    boolean isLinkedToTicket(@Param("articleId") Long articleId);
}
