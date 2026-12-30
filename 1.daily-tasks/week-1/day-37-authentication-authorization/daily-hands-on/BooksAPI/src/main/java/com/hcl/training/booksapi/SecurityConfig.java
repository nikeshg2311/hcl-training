package com.hcl.training.booksapi;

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
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint login = (req, res, ex) -> {
            res.setHeader("WWW-Authenticate", "Basic realm=\"Books\"");
            problem(res, 401, "Unauthorized");
        };
        return http
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .httpBasic(b -> b.authenticationEntryPoint(login))
                .exceptionHandling(e -> e.authenticationEntryPoint(login)
                        .accessDeniedHandler((req, res, ex) -> problem(res, 403, "Forbidden")))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(GET, "/api/csrf", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers(GET, "/api/v1/books", "/api/v1/books/*", "/api/v1/authors/*/books").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(POST, "/api/v1/books/borrow").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(POST, "/api/v1/books").hasRole("ADMIN")
                        .requestMatchers(PUT, "/api/v1/books/*").hasRole("ADMIN")
                        .requestMatchers(PATCH, "/api/v1/books/*").hasRole("ADMIN")
                        .requestMatchers(DELETE, "/api/v1/books/*").hasRole("ADMIN")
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
