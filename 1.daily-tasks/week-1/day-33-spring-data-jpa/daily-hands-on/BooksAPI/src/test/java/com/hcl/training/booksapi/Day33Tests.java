package com.hcl.training.booksapi;

import com.hcl.training.booksapi.dto.*;
import com.hcl.training.booksapi.repository.BookRepository;
import com.hcl.training.booksapi.service.BookService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class Day33Tests {
    @Autowired BookService service;
    @Autowired BookRepository books;
    @Autowired EntityManagerFactory factory;

    private BookResponse add(String name) {
        return service.createBook(new BookRequest(name, name, 45.0));
    }

    @Test
    void boundedBookList() {
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        for (int size : new int[]{1, 3}) {
            stats.clear();
            var page = service.search(null, null, PageRequest.of(0, size, Sort.by("price")));
            assertEquals(size, page.getNumberOfElements());
            long statements = stats.getPrepareStatementCount();
            assertTrue(statements <= 2, "SQL count " + statements);
            System.out.printf("Books | rows=%d | SQL=%d (including count)%n", size, statements);
        }
    }

    @Test
    void rollbackAfterFlush() {
        var first = add("First loan");
        var second = add("Existing loan");
        var item = new BorrowRequest.Item(second.id(), second.version());
        var taken = service.borrow(new BorrowRequest("Sam", List.of(item))).getFirst();
        var request = new BorrowRequest("Ravi", List.of(new BorrowRequest.Item(first.id(), first.version()),
                new BorrowRequest.Item(taken.id(), taken.version())));
        var failure = assertThrows(ResponseStatusException.class, () -> service.borrow(request));
        assertEquals(409, failure.getStatusCode().value());
        assertEquals(first, service.getBookById(first.id()));
        assertEquals(taken, service.getBookById(second.id()));
        System.out.println("Books | second loan rejected | first borrower and version unchanged");
    }

    @Test
    void optimisticConflict() {
        var original = add("Concurrent loan");
        var stale = books.findById(original.id()).orElseThrow();
        service.borrow(new BorrowRequest("Sam", List.of(new BorrowRequest.Item(original.id(), original.version()))));
        stale.borrow("Ravi");
        assertThrows(OptimisticLockingFailureException.class, () -> books.saveAndFlush(stale));
        assertEquals("Sam", service.getBookById(original.id()).borrower());
        System.out.println("Books | stale @Version rejected | winning borrower retained");
    }
}
