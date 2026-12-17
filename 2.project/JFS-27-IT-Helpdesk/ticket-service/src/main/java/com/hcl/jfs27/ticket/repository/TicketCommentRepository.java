package com.hcl.jfs27.ticket.repository;

import com.hcl.jfs27.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "author")
    java.util.List<TicketComment> findByTicketIdAndInternalFalseOrderByIdAsc(Long ticketId);
}
