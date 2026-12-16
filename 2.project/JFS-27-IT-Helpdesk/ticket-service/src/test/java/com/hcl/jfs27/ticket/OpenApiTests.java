package com.hcl.jfs27.ticket;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class OpenApiTests {
    @Test
    void publishesExamplesAndExpectedResponses(@Autowired WebApplicationContext context) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.TicketUpdateRequest.properties.description.pattern").value("\\S"))
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.0.")))
                .andExpect(jsonPath("$.components.schemas.TicketCreateRequest.example.priority").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tickets'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tickets'].post.responses['400'].content['application/problem+json'].example.status").value(400))
                .andExpect(jsonPath("$.paths['/api/v1/tickets/{id}'].patch.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/tickets/summary'].get.description").isNotEmpty());
    }
}
