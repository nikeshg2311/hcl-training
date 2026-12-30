package com.hcl.training.booksapi.repository;

import com.hcl.training.booksapi.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    java.util.Optional<Author> findByNameIgnoreCase(String name);
}
