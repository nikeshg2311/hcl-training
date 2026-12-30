package com.hcl.training.booksapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class ValidationTests {
    private static final String API = "/api/v1/books";
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void rejectsEmptyPatch() throws Exception {
        mvc.perform(patch(API + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("request"));
    }

    @Test
    void reportsAllMissingFields() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(3));
    }

    @Test
    void handlesBrokenJson() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("body"));
    }

    @Test
    void distinguishesInvalidAndMissingIds() throws Exception {
        mvc.perform(get(API + "/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));
        mvc.perform(get(API + "/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void acceptsValidChecksumsAndPreservesIsbnOnPatch() throws Exception {
        for (String isbn : new String[]{"0-306-40615-2", "080442957X", "9780306406157"}) {
            String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"title":"Java","author":"Sam","price":10,"isbn":"%s"}
                        """.formatted(isbn)))
                    .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
            mvc.perform(patch(location).contentType(MediaType.APPLICATION_JSON).content("{\"price\":12}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.isbn").value(isbn));
        }
    }

    @Test
    void rejectsBadChecksumsAndNonPositivePrices() throws Exception {
        for (String isbn : new String[]{"0306406153", "9780306406158", "123", ""}) {
            mvc.perform(put(API + "/1").contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"title":"Java","author":"Sam","price":0,"isbn":"%s"}
                        """.formatted(isbn)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("isbn"))
                    .andExpect(jsonPath("$.errors[1].field").value("price"));
        }
    }
}
