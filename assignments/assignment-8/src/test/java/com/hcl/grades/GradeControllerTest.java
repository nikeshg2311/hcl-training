package com.hcl.grades;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class GradeControllerTest {
    private final StudentRepository repository = new GradeApplication().studentRepository();
    private final StudentService service = new StudentService(repository);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new GradeController(service)).build();

    @Test
    void returnsGradeAsJson() throws Exception {
        mvc.perform(get("/students/1/grade").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("\"DISTINCTION\""));
    }

    @Test
    void unknownStudentReturnsNotFound() throws Exception {
        mvc.perform(get("/students/99/grade"))
                .andExpect(status().isNotFound());
    }

    @Test
    void nonNumericIdReturnsBadRequest() throws Exception {
        mvc.perform(get("/students/abc/grade"))
                .andExpect(status().isBadRequest());
    }
}
