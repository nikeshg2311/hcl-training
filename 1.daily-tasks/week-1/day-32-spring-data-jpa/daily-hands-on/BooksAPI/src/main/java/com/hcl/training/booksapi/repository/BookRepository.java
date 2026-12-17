package com.hcl.training.booksapi.repository;

import com.hcl.training.booksapi.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(String title, String author);

    @Query("select b from Book b where lower(b.author) = lower(:name) order by b.id")
    List<Book> booksByExactAuthor(@Param("name") String name);
}
