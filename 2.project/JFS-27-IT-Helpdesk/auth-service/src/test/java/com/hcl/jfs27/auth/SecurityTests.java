package com.hcl.jfs27.auth;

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
    private static final String API = "/api/auth/me";
    private final String password = UUID.randomUUID().toString();
    private MockMvc mvc;
    @Autowired JdbcTemplate db;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired FilterChainProxy filters,
               @Autowired PasswordEncoder encoder) {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
        String hash = encoder.encode(password);
        assertTrue(hash.startsWith("$2"));
        db.update("insert into helpdesk_account (username,password_hash,role) values (?,?,?)",
                "employee", hash, "EMPLOYEE");
    }

    private String basic(String secret) {
        return "Basic " + HttpHeaders.encodeBasicAuth("employee", secret, null);
    }

    @Test
    void rejectsAnonymousInvalidAndDisabledUsers() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        mvc.perform(get(API).header("Authorization", basic("incorrect")))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Unauthorized"));
        db.update("update helpdesk_account set enabled=false where username='employee'");
        mvc.perform(get(API).header("Authorization", basic(password))).andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsDatabaseCredentials() throws Exception {
        mvc.perform(get(API).header("Authorization", basic(password))).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

}
