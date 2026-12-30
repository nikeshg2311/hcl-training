package com.hcl.jfs27.ticket;

import com.hcl.jfs27.ticket.controller.TicketRestController;
import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.error.ApiExceptionHandler;
import com.hcl.jfs27.ticket.service.TicketApiService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.application.name=pagination-test")
@Transactional
class PaginationTests {
    private static final String API = "/api/v1/tickets";
    private final TicketApiService service;
    private final MockMvc mvc;

    @Autowired
    PaginationTests(TicketApiService service) {
        this.service = service;
        this.mvc = MockMvcBuilders.standaloneSetup(new TicketRestController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void filtersBeforePagingAndPreservesUnpagedRequests() throws Exception {
        for (int i = 0; i < 21; i++) {
            service.createTicket(new TicketCreateRequest("Ticket " + i, "Offline", "Network",
                    i % 2 == 0 ? "HIGH" : "LOW", "Sam"));
        }
        mvc.perform(get(API)).andExpect(jsonPath("$.length()").value(21));
        mvc.perform(get(API + "?sort=id,desc&size=2")).andExpect(header().string("X-Total-Count", "21"))
                .andExpect(jsonPath("$[0].title").value("Ticket 20"));
        mvc.perform(get(API + "?size=2")).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Ticket 0"));
        mvc.perform(get(API + "?page=1")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Ticket 20"));
        mvc.perform(get(API + "?priority=HIGH&page=1&size=2")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Ticket 4"))
                .andExpect(jsonPath("$[1].title").value("Ticket 6"));
        mvc.perform(get(API + "?priority=HIGH&page=2147483647&size=100"))
                .andExpect(header().string("X-Total-Count", "11"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsInvalidPagination() throws Exception {
        for (String query : new String[]{"page=-1", "size=0", "size=101", "page=abc", "sort=secret", "sort=id,wrong"}) {
            mvc.perform(get(API + "?" + query)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
    }
}
