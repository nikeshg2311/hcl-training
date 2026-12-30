package com.hcl.jfs27.ticket;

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
    private static final String API = "/api/v1/tickets";
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .defaultRequest(get("/").principal(() -> "Sam")).build();
    }

    @Test
    void reportsAllMissingFields() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(5));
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
    void rejectsInvalidCommentFieldsBeforeServiceCall() throws Exception {
        mvc.perform(post(API + "/999999/comments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"author\":\" \",\"content\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    void invalidPatchDoesNotChangeTheTicket() throws Exception {
        String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"VPN","description":"Offline","createdBy":"Sam",
                     "category":"Network","priority":" high "}
                    """))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        mvc.perform(patch(location).contentType(MediaType.APPLICATION_JSON)
                .content("{\"priority\":\"urgent\",\"description\":\"Changed\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("priority"));
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Offline"));
    }
}
