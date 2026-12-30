package com.hcl.training.booksapi;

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
                .andExpect(jsonPath("$.components.schemas.BookPatchRequest.properties.author.pattern").value("\\S"))
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.0.")))
                .andExpect(jsonPath("$.components.schemas.BookRequest.example.isbn").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['400'].content['application/problem+json'].example.status").value(400))
                .andExpect(jsonPath("$.paths['/api/v1/books/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/authors/{id}/books'].get.description").isNotEmpty());
    }
}
