package com.hcl.training.booksapi;

import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:security;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=COMMENT;DB_CLOSE_DELAY=-1")
@Transactional
class SecurityTests {
    private static final String API = "/api/v1/books";
    private final String password = UUID.randomUUID().toString();
    private MockMvc mvc;
    @Autowired JdbcTemplate db;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired FilterChainProxy filters,
               @Autowired PasswordEncoder encoder) {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
        String hash = encoder.encode(password);
        assertTrue(hash.startsWith("$2"));
        db.update("insert into book_account (username,password_hash,role) values (?,?,?)",
                "user", hash, "USER");
    }

    private String basic(String secret) {
        return "Basic " + HttpHeaders.encodeBasicAuth("user", secret, null);
    }

    @Test
    void rejectsAnonymousInvalidAndDisabledUsers() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        mvc.perform(get(API).header("Authorization", basic("incorrect")))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Unauthorized"));
        db.update("update book_account set enabled=false where username='user'");
        mvc.perform(get(API).header("Authorization", basic(password))).andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsDatabaseCredentials() throws Exception {
        mvc.perform(get(API).header("Authorization", basic(password))).andExpect(status().isOk());
    }

    @Test
    void rejectsWritesWithoutCsrf() throws Exception {
        mvc.perform(delete(API + "/1").header("Authorization", basic(password)))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }
}
