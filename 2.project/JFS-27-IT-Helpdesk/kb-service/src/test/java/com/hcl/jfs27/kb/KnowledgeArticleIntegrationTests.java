package com.hcl.jfs27.kb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class KnowledgeArticleIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @org.junit.jupiter.api.AfterEach
    void clearIdentity() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        // Controller regression fixtures exercise the privileged editorial workflow.
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        "editor", null, java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))));
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        jdbcTemplate.update("DELETE FROM ticket_kb_article");
        jdbcTemplate.update("DELETE FROM kb_article");
        jdbcTemplate.update("DELETE FROM app_user");
        jdbcTemplate.update("DELETE FROM ticket");
        jdbcTemplate.update("INSERT INTO app_user (user_id,name,email,password_hash,role,active) VALUES (1,'Author','author@example.com','x','EMPLOYEE',TRUE)");
        jdbcTemplate.update("INSERT INTO app_user (user_id,name,email,password_hash,role,active) VALUES (2,'Author Two','author2@example.com','x','EMPLOYEE',TRUE)");
        jdbcTemplate.update("INSERT INTO ticket (ticket_id) VALUES (1)");
    }

    @Test
    void validCreationReturns201AndLocation() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson("Title", "Content", "DRAFT")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void creationDefaultsToDraft() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"authorId\":1,\"title\":\"Title\",\"content\":\"Content\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void existingArticleRetrievalReturns200() throws Exception {
        String id = createArticle("Title", "Content", "DRAFT");
        mvc.perform(get("/api/articles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Title"));
    }

    @Test
    void contentUpdateReturns200AndPersists() throws Exception {
        String id = createArticle("Title", "Old", "DRAFT");
        mvc.perform(put("/api/articles/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New Title\",\"content\":\"New content\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("New content"));
        mvc.perform(get("/api/articles/" + id)).andExpect(jsonPath("$.content").value("New content"));
    }

    @Test
    void statusUpdateReturns200AndPersists() throws Exception {
        String id = createArticle("Title", "Content", "DRAFT");
        mvc.perform(patch("/api/articles/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(get("/api/articles/" + id)).andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void unlinkedDeletionReturns204() throws Exception {
        String id = createArticle("Title", "Content", "DRAFT");
        mvc.perform(delete("/api/articles/" + id)).andExpect(status().isNoContent());
    }

    @Test
    void linkedDeletionReturns409AndPreservesLinkAndArticle() throws Exception {
        String id = createArticle("Title", "Content", "DRAFT");
        jdbcTemplate.update("INSERT INTO ticket_kb_article (ticket_id,article_id) VALUES (1,?)",
                Long.parseLong(id));
        mvc.perform(delete("/api/articles/" + id)).andExpect(status().isConflict());
        mvc.perform(get("/api/articles/" + id)).andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertEquals(1,
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ticket_kb_article WHERE article_id=?", Integer.class,
                        Long.parseLong(id)));
    }

    @Test
    void nonexistentArticleReturns404() throws Exception {
        mvc.perform(get("/api/articles/999999")).andExpect(status().isNotFound());
    }

    @Test
    void nonexistentAuthorReturns409() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"authorId\":999,\"title\":\"Title\",\"content\":\"Content\",\"status\":\"DRAFT\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void blankTitleReturns400() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson("   ", "Content", "DRAFT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void titleOver200Returns400() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson("t".repeat(201), "Content", "DRAFT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankContentReturns400() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson("Title", "   ", "DRAFT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void contentOver16000Returns400() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson("Title", "c".repeat(16001), "DRAFT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidStatusReturns400() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"authorId\":1,\"title\":\"Title\",\"content\":\"Content\",\"status\":\"INVALID\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidArticleIdReturns400() throws Exception {
        mvc.perform(get("/api/articles/0")).andExpect(status().isBadRequest());
    }

    @Test
    void paginationReturnsContentAndMetadata() throws Exception {
        createArticle("A", "One", "DRAFT");
        createArticle("B", "Two", "DRAFT");
        mvc.perform(get("/api/articles?page=0&size=1&sort=id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void invalidPaginationParametersReturn400() throws Exception {
        mvc.perform(get("/api/articles?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/articles?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/articles?size=101")).andExpect(status().isBadRequest());
    }

    @Test
    void invalidSortingParametersReturn400() throws Exception {
        mvc.perform(get("/api/articles?sort=unknown,asc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/articles?sort=id,sideways")).andExpect(status().isBadRequest());
    }

    @Test
    void validationResponseContainsFieldSpecificMessages() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"authorId\":1,\"title\":\"\",\"content\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'content')]").exists());
    }

    @Test
    void timestampsRemainValidAcrossCreateAndUpdate() throws Exception {
        String id = createArticle("Timestamp", "Initial", "DRAFT");
        mvc.perform(get("/api/articles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
        mvc.perform(put("/api/articles/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Timestamp\",\"content\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
        mvc.perform(get("/api/articles/" + id)).andExpect(status().isOk());
    }

    private String createArticle(String title, String content, String status) throws Exception {
        MvcResult result = mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(articleJson(title, content, status)))
                .andExpect(status().isCreated())
                .andReturn();
        String location = result.getResponse().getHeader("Location");
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private String articleJson(String title, String content, String status) {
        return "{\"authorId\":1,\"title\":\"" + escape(title) + "\",\"content\":\"" + escape(content)
                + "\",\"status\":\"" + status + "\"}";
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
