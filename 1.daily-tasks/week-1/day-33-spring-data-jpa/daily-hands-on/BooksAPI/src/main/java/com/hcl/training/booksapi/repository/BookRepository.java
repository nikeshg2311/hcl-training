package com.hcl.training.booksapi.repository;

import com.hcl.training.booksapi.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    String FILTER = """
            where (:title is null or locate(lower(:title), lower(b.title)) > 0)
              and (:author is null or locate(lower(:author), lower(b.author.name)) > 0)
            """;

    @Query(value = "select b from Book b join fetch b.author " + FILTER,
           countQuery = "select count(b) from Book b " + FILTER)
    Page<Book> search(@Param("title") String title, @Param("author") String author, Pageable pageable);

    List<Book> findByAuthorNameContainingIgnoreCase(String author);

    @Query("select b from Book b join fetch b.author where lower(b.author.name) = lower(:name) order by b.id")
    List<Book> booksByExactAuthor(@Param("name") String name);
}
