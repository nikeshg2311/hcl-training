package com.hcl.jfs27.ticket;

import com.hcl.jfs27.ticket.dto.*;
import com.hcl.jfs27.ticket.repository.TicketRecordRepository;
import com.hcl.jfs27.ticket.service.TicketApiService;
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
    @Autowired TicketApiService service;
    @Autowired TicketRecordRepository tickets;
    @Autowired EntityManagerFactory factory;

    private TicketResponse add(String name) {
        return service.createTicket(new TicketCreateRequest(name, "Offline", name, "HIGH", name));
    }

    @Test
    void boundedTicketList() {
        add("Storage");
        add("Printer");
        add("Network");
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        for (int size : new int[]{1, 3}) {
            stats.clear();
            var page = service.getAllTickets("OPEN", "HIGH", PageRequest.of(0, size, Sort.by("title")));
            assertEquals(size, page.getNumberOfElements());
            long statements = stats.getPrepareStatementCount();
            assertTrue(statements <= 2, "SQL count " + statements);
            System.out.printf("Tickets | rows=%d | SQL=%d (including count)%n", size, statements);
        }
    }

    @Test
    void rollbackAfterFlush() {
        var first = add("VPN");
        var second = add("Laptop");
        var update = new TicketUpdateRequest("IN_PROGRESS", null, null);
        var batch = new TicketBatchRequest(List.of(
                new TicketBatchRequest.Change(first.ticketId(), first.version(), update),
                new TicketBatchRequest.Change(second.ticketId(), second.version() + 1, update)));
        var failure = assertThrows(ResponseStatusException.class, () -> service.updateBatch(batch));
        assertEquals(409, failure.getStatusCode().value());
        assertEquals(first, service.getTicketById(first.ticketId()));
        assertEquals(second, service.getTicketById(second.ticketId()));
        System.out.println("Tickets | second change rejected | first status and version unchanged");
    }

    @Test
    void optimisticConflict() {
        var original = add("Support");
        var stale = tickets.findById(original.ticketId()).orElseThrow();
        var winner = service.updateTicket(original.ticketId(), new TicketUpdateRequest("IN_PROGRESS", null, null));
        assertEquals(original.version() + 1, winner.version());
        stale.update("CLOSED", "LOW", "Stale");
        assertThrows(OptimisticLockingFailureException.class, () -> tickets.saveAndFlush(stale));
        assertEquals(winner, service.getTicketById(original.ticketId()));
        System.out.println("Tickets | stale @Version rejected | winning update retained");
    }
}
