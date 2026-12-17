package com.hcl.jfs27.ticket.repository;

import com.hcl.jfs27.ticket.entity.Requester;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequesterRepository extends JpaRepository<Requester, Long> {
    java.util.Optional<Requester> findByEmail(String email);
}
