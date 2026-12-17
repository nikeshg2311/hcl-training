package com.hcl.jfs27.ticket;

import com.hcl.jfs27.ticket.dto.*;
import com.hcl.jfs27.ticket.service.TicketApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TicketPersistenceTests {
    @Autowired TicketApiService api;
    @Autowired JdbcTemplate jdbc;

    private Long create() {
        return api.createTicket(new TicketCreateRequest("Network issue", "Offline", "Network", "HIGH", "Sam")).ticketId();
    }

    @Test
    void onlyPublicCommentsAreReturned() {
        Long id = create();
        var comment = api.addComment(id, new CommentCreateRequest("Sam", "Help"));
        assertEquals("Help", api.getComments(id).getFirst().content());
        jdbc.update("update `comment` set is_internal = true where comment_id = ?", comment.commentId());
        assertTrue(api.getComments(id).isEmpty());
    }

    @Test
    void closedTicketsRespectThreeDayLimit() {
        Long id = create();
        api.updateTicket(id, new TicketUpdateRequest("CLOSED", null, null));
        assertNotNull(api.getTicketById(id).closedAt());
        assertNull(api.updateTicket(id, new TicketUpdateRequest("OPEN", null, null)).closedAt());
        api.updateTicket(id, new TicketUpdateRequest("CLOSED", null, null));
        var past = java.time.LocalDateTime.now().minusDays(4);
        jdbc.update("update ticket set created_at = ?, closed_at = ? where ticket_id = ?", past.minusHours(1), past, id);
        var ex = assertThrows(ResponseStatusException.class,
                () -> api.updateTicket(id, new TicketUpdateRequest("OPEN", null, null)));
        assertEquals(409, ex.getStatusCode().value());
        assertEquals("CLOSED", api.getTicketById(id).status());
    }
}
