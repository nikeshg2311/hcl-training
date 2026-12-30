package com.hcl.jfs27.auth;

import java.time.*;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class SecurityTests {
    static class TestClock extends Clock {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        public Instant instant() { return now; }
    }

    @TestConfiguration
    static class Time {
        @Bean @Primary TestClock testClock() { return new TestClock(); }
    }

    @Autowired TestClock clock;
    @Autowired JdbcTemplate db;
    private final String password = UUID.randomUUID().toString();
    private final JsonMapper mapper = JsonMapper.builder().build();
    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired FilterChainProxy chain,
               @Autowired PasswordEncoder encoder) {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(chain).build();
        String hash = encoder.encode(password);
        assertTrue(hash.startsWith("$2"));
        db.update("insert into helpdesk_account(username,password_hash,role) values ('employee',?,'EMPLOYEE')", hash);
    }

    private Tokens.Pair pair(String path, Object body) throws Exception {
        var response = mvc.perform(post(path).contentType("application/json").content(mapper.writeValueAsBytes(body)))
                .andExpect(status().isOk()).andReturn().getResponse();
        return mapper.readValue(response.getContentAsByteArray(), Tokens.Pair.class);
    }

    private Tokens.Pair login() throws Exception {
        return pair("/auth/login", new AuthController.Login("employee", password));
    }

    private ResultActions me(String token) throws Exception {
        return mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token));
    }

    private void rejectedRefresh(String refresh) throws Exception {
        mvc.perform(post("/auth/refresh").contentType("application/json")
                .content(mapper.writeValueAsBytes(new AuthController.Refresh(refresh))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyOneConcurrentRefreshCanWin(
            @Autowired org.springframework.security.oauth2.jwt.JwtEncoder encoder) throws Exception {
        // Both calls must pass the digest check before either tries to replace the grant.
        var ready = new java.util.concurrent.CyclicBarrier(2);
        var service = new Tokens(encoder, clock, name -> {
            try {
                ready.await(10, java.util.concurrent.TimeUnit.SECONDS);
            } catch (Exception ex) {
                throw new AssertionError(ex);
            }
            return org.springframework.security.core.userdetails.User.withUsername(name)
                    .password("unused").roles("EMPLOYEE").build();
        });
        String token = service.login("employee", "EMPLOYEE").refreshToken();
        java.util.concurrent.Callable<Boolean> attempt = () -> {
            try {
                service.refresh(token);
                return true;
            } catch (org.springframework.security.authentication.BadCredentialsException rejected) {
                return false;
            }
        };
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var first = pool.submit(attempt);
            var second = pool.submit(attempt);
            assertNotEquals(first.get(), second.get());
        }
    }

    @Test
    void expiryAndRotation() throws Exception {
        var original = login();
        assertEquals(300, original.expiresIn());
        clock.now = clock.now.plusSeconds(299);
        me(original.accessToken()).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("EMPLOYEE"));
        clock.now = clock.now.plusSeconds(1);
        me(original.accessToken()).andExpect(status().isUnauthorized());
        var rotated = pair("/auth/refresh", new AuthController.Refresh(original.refreshToken()));
        me(rotated.accessToken()).andExpect(status().isOk());
        rejectedRefresh(original.refreshToken());
        clock.now = clock.now.plus(Duration.ofHours(8));
        rejectedRefresh(rotated.refreshToken());
    }

    @Test
    void logoutRevokesOnlyThisLoginIncludingEarlierAccessTokens() throws Exception {
        var first = login();
        var other = login();
        var rotated = pair("/auth/refresh", new AuthController.Refresh(first.refreshToken()));
        mvc.perform(post("/auth/logout").header("Authorization", "Bearer " + rotated.accessToken()))
                .andExpect(status().isNoContent());
        me(first.accessToken()).andExpect(status().isUnauthorized());
        me(rotated.accessToken()).andExpect(status().isUnauthorized());
        rejectedRefresh(rotated.refreshToken());
        me(other.accessToken()).andExpect(status().isOk());
    }

    @Test
    void rejectsInvalidTokensAndDisabledAccounts() throws Exception {
        var original = login();
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        me(original.accessToken() + "x").andExpect(status().isUnauthorized());
        me(original.refreshToken()).andExpect(status().isUnauthorized());
        rejectedRefresh(original.accessToken());
        db.update("update helpdesk_account set enabled=false");
        rejectedRefresh(original.refreshToken());
        mvc.perform(post("/auth/login").contentType("application/json")
                .content(mapper.writeValueAsBytes(new AuthController.Login("employee", password))))
                .andExpect(status().isUnauthorized());
    }
}
