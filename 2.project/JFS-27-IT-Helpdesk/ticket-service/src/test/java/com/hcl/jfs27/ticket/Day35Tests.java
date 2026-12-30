package com.hcl.jfs27.ticket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.http.MediaType.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.application.name=day35-review")
class Day35Tests {
    private static final String API = "/api/v1/tickets";
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .defaultRequest(get("/").principal(() -> "Sam")).build();
    }

    private long create(String title) throws Exception {
        String location = mvc.perform(post(API).contentType(APPLICATION_JSON).content("""
                {"title":"%s","description":"Offline","category":"Network","priority":"HIGH","createdBy":"Sam"}
                """.formatted(title)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.version").value(0))
                .andReturn().getResponse().getHeader("Location");
        return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
    }

    @Test
    void rejectsInvalidIdsVersionsAndNestedChanges() throws Exception {
        mvc.perform(get(API + "/0")).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        mvc.perform(get(API + "/-1/comments")).andExpect(status().isBadRequest());
        mvc.perform(patch(API + "/1?version=-1").contentType(APPLICATION_JSON)
                .content("{\"priority\":\"LOW\"}")).andExpect(status().isBadRequest());
        mvc.perform(post(API + "/batch").contentType(APPLICATION_JSON).content("""
                {"changes":[{"id":1,"version":0,"update":{"priority":"UNKNOWN"}}]}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("changes[0].update.priority"));
    }

    @Test
    void rollbackThenRetryAndReadCommittedChanges() throws Exception {
        long first = create("Router");
        long second = create("Switch");
        String batch = """
                {"changes":[{"id":%d,"version":0,"update":{"status":"IN_PROGRESS"}},
                            {"id":%d,"version":%d,"update":{"priority":"LOW"}}]}
                """;
        mvc.perform(post(API + "/batch").contentType(APPLICATION_JSON)
                .content(batch.formatted(first, second, 1)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        mvc.perform(get(API + "/" + first)).andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.status").value("OPEN"));
        mvc.perform(post(API + "/batch").contentType(APPLICATION_JSON)
                .content(batch.formatted(first, second, 0))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].version").value(1))
                .andExpect(jsonPath("$[1].version").value(1));
        mvc.perform(patch(API + "/" + first + "?version=1").contentType(APPLICATION_JSON)
                .content("{\"status\":\"RESOLVED\"}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2));
        mvc.perform(get(API + "?priority=LOW&size=1")).andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$[0].title").value("Switch"));
        String comments = API + "/" + first + "/comments";
        mvc.perform(post(comments).contentType(APPLICATION_JSON)
                .content("{\"author\":\"Sam\",\"content\":\"Fixed\"}")).andExpect(status().isCreated());
        mvc.perform(get(comments)).andExpect(jsonPath("$[0].content").value("Fixed"));
        mvc.perform(get("/api/tickets/summary")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTickets").value(2))
                .andExpect(jsonPath("$.ticketsByStatus.RESOLVED").value(1))
                .andExpect(jsonPath("$.ticketsByStatus.OPEN").value(1))
                .andExpect(jsonPath("$.ticketsByPriority.LOW").value(1))
                .andExpect(jsonPath("$.ticketsByPriority.HIGH").value(1));
    }

    @Test
    void publishesBatchContractAndOverviewEndpoints() throws Exception {
        mvc.perform(get("/api/tickets/welcome")).andExpect(status().isOk());
        mvc.perform(get("/api/tickets/config")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/tickets'].get.responses['200'].headers['X-Total-Count']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tickets/batch'].post.responses['409'].content['application/problem+json'].schema").exists())
                .andExpect(jsonPath("$.components.schemas.TicketBatchRequest.example.changes[0].version").value(0));
    }
}
