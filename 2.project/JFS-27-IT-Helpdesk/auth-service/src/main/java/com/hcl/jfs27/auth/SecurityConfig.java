package com.hcl.jfs27.auth;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.*;
import static org.springframework.http.HttpMethod.*;

@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint login = (req, res, ex) -> {
            res.setHeader("WWW-Authenticate", "Basic realm=\"Helpdesk\"");
            problem(res, 401, "Unauthorized");
        };
        return http
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .httpBasic(b -> b.authenticationEntryPoint(login))
                .exceptionHandling(e -> e.authenticationEntryPoint(login)
                        .accessDeniedHandler((req, res, ex) -> problem(res, 403, "Forbidden")))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(GET, "/api/auth/me").hasAnyRole("EMPLOYEE", "AGENT", "TEAM_LEAD", "ADMIN")
                        .anyRequest().denyAll())
                .build();
    }

    private static void problem(HttpServletResponse response, int code, String title) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json");
        response.getWriter().printf("{\"status\":%d,\"error\":\"%s\"}", code, title);
    }
}
