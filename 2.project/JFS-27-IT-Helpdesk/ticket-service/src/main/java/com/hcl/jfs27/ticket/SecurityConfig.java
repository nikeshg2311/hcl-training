package com.hcl.jfs27.ticket;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpMethod.*;

@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    SecurityFilterChain api(HttpSecurity http, HelpdeskAuthentication provider) throws Exception {
        AuthenticationEntryPoint login = (req, res, ex) -> {
            res.setHeader("WWW-Authenticate", "Basic realm=\"Tickets\"");
            problem(res, 401, "Unauthorized");
        };
        return http
                .authenticationProvider(provider)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .httpBasic(b -> b.authenticationEntryPoint(login))
                .exceptionHandling(e -> e.authenticationEntryPoint(login)
                        .accessDeniedHandler((req, res, ex) -> problem(res, 403, "Forbidden")))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(GET, "/api/csrf", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers(GET, "/api/tickets/welcome").authenticated()
                        .requestMatchers(GET, "/api/tickets/config").hasRole("ADMIN")
                        .requestMatchers(GET, "/api/tickets/summary").hasAnyRole("TEAM_LEAD", "ADMIN")
                        .requestMatchers(POST, "/api/v1/tickets").authenticated()
                        .requestMatchers(POST, "/api/v1/tickets/batch").hasAnyRole("TEAM_LEAD", "ADMIN")
                        .requestMatchers(GET, "/api/v1/tickets", "/api/v1/tickets/**").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                        .requestMatchers(POST, "/api/v1/tickets/*/comments").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                        .requestMatchers(PATCH, "/api/v1/tickets/*").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                        .anyRequest().denyAll())
                .build();
    }

    private static void problem(HttpServletResponse response, int code, String title) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json");
        response.getWriter().printf("{\"status\":%d,\"error\":\"%s\"}", code, title);
    }
}

@RestController
class CsrfController {
    @GetMapping("/api/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }
}
