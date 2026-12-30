package com.hcl.jfs27.client;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.*;
import org.springframework.web.filter.OncePerRequestFilter;

/** Resolve each bearer through the issuer so logout takes effect across services. */
public final class JwtFilter extends OncePerRequestFilter {
    private static final Set<String> ROLES = Set.of("EMPLOYEE", "AGENT", "TEAM_LEAD", "ADMIN");
    private final RestClient client;

    private JwtFilter() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(4));
        client = RestClient.builder().requestFactory(factory)
                .baseUrl("http://127.0.0.1:8082").build();
    }

    public static HttpSecurity configure(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .exceptionHandling(e -> e.authenticationEntryPoint((q, r, ex) -> problem(r, 401))
                        .accessDeniedHandler((q, r, ex) -> problem(r, 403)))
                .addFilterBefore(new JwtFilter(), UsernamePasswordAuthenticationFilter.class);
    }

    record Identity(String username, String role) {}

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Identity identity;
            try {
                identity = client.get().uri("/api/auth/me")
                        .header("Authorization", header).retrieve().body(Identity.class);
            } catch (HttpClientErrorException.Unauthorized ex) {
                problem(response, 401);
                return;
            } catch (RestClientException ex) {
                problem(response, 503);
                return;
            }
            if (identity == null || identity.username() == null || identity.role() == null
                    || !ROLES.contains(identity.role())) {
                problem(response, 401);
                return;
            }
            var auth = UsernamePasswordAuthenticationToken.authenticated(identity.username(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + identity.role())));
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
        }
        chain.doFilter(request, response);
    }

    private static void problem(HttpServletResponse response, int status) throws IOException {
        if (status == 401) response.setHeader("WWW-Authenticate", "Bearer");
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().printf("{\"status\":%d,\"error\":\"%s\"}", status,
                org.springframework.http.HttpStatus.valueOf(status).getReasonPhrase());
    }
}
