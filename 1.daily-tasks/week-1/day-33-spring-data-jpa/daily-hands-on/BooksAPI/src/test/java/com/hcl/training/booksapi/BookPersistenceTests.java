package com.hcl.training.booksapi;

import com.hcl.training.booksapi.dto.BookRequest;
import com.hcl.training.booksapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BookPersistenceTests {
    @Autowired BookService books;

    @Test
    void findsPartialAuthorAndCombinesFilters() {
        assertEquals("James Gosling", books.getAllBooks(null, "GoSL").getFirst().author());
        assertEquals(1, books.getAllBooks("PROGRAM", "gosling").size());
        assertTrue(books.getAllBooks("Python", "gosling").isEmpty());
    }

    @Test
    void exactAuthorQueryUsesStableAuthorId() {
        int count = books.getBooksByAuthor(1L).size();
        books.createBook(new BookRequest("JVM", "JAMES GOSLING", 90.0));
        assertEquals(count + 1, books.getBooksByAuthor(1L).size());
    }
}
