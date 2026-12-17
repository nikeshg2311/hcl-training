package com.hcl.students;

import com.hcl.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class StudentApiTest {
    private static final String API = "/api/students";
    private static final String STUDENT = """
            {"name":"Asha Rao","email":"Asha@example.org","course":"Java"}
            """;
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired StudentRepository repository) {
        repository.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String create() throws Exception {
        return mvc.perform(post(API).contentType("application/json").content(STUDENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("asha@example.org"))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void completeLifecycle() throws Exception {
        String path = create();
        mvc.perform(get(API)).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Asha Rao"));
        mvc.perform(put(path).contentType("application/json").content("""
                {"name":"Asha R","email":"r@example.org","course":"SQL"}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.course").value("SQL"));
        mvc.perform(patch(path).contentType("application/json").content("{\"course\":\"Spring Boot\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Asha R"));
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("r@example.org"))
                .andExpect(jsonPath("$.course").value("Spring Boot"));
        mvc.perform(delete(path)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(path)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validatesFieldsAndBadInput() throws Exception {
        mvc.perform(post(API).contentType("application/json").content("{\"email\":\"bad\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists()).andExpect(jsonPath("$.errors.course").exists());
        mvc.perform(post(API).contentType("application/json").content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.body").exists());
        mvc.perform(get(API + "/x")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.id").exists());
    }

    @Test
    void invalidUpdatesKeepOriginalRecord() throws Exception {
        String path = create();
        mvc.perform(put(path).contentType("application/json").content("{\"name\":\"New\"}"))
                .andExpect(status().isBadRequest());
        for (String body : new String[]{"{}", "{\"name\":\" \"}", "{\"course\":null}", "{\"id\":5}", "{\"email\":\"bad\"}"}) {
            mvc.perform(patch(path).contentType("application/json").content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").isNotEmpty());
        }
        mvc.perform(get(path)).andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.course").value("Java"));
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        create();
        mvc.perform(post(API).contentType("application/json").content(STUDENT.toLowerCase()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void publishesOpenApi() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/students'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].patch.responses['400']").exists());
    }
}
