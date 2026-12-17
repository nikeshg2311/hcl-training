package com.hcl.jfs27.ticket.repository;

import com.hcl.jfs27.ticket.entity.TicketRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TicketRecordRepository extends JpaRepository<TicketRecord, Long> {
    @EntityGraph(attributePaths = {"category", "requester"})
    @Query("""
            select t from TicketRecord t
            where (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
            order by t.id
            """)
    List<TicketRecord> search(@Param("status") String status, @Param("priority") String priority,
                              Pageable pageable);

    @Query(value = "select group_id from support_group where group_name = 'Service Desk'", nativeQuery = true)
    long defaultGroupId();

    @Query(value = "select policy_id from sla_policy where policy_name = 'Standard'", nativeQuery = true)
    long defaultPolicyId();
}
