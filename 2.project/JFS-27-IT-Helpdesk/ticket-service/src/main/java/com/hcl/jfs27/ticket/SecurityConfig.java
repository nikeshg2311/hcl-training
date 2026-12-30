package com.hcl.jfs27.ticket;

import com.hcl.jfs27.client.JwtFilter;
import com.hcl.jfs27.ticket.repository.TicketRecordRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.authorization.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import static org.springframework.http.HttpMethod.*;

@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain api(HttpSecurity http, TicketRecordRepository tickets) throws Exception {
        AuthorizationManager<RequestAuthorizationContext> conversation = (auth, ctx) -> {
            var user = auth.get();
            boolean staff = user.getAuthorities().stream().anyMatch(a -> switch (a.getAuthority()) {
                case "ROLE_AGENT", "ROLE_TEAM_LEAD", "ROLE_ADMIN" -> true;
                default -> false;
            });
            if (staff) return new AuthorizationDecision(true);
            if (user.getAuthorities().stream().noneMatch(a -> "ROLE_EMPLOYEE".equals(a.getAuthority())))
                return new AuthorizationDecision(false);
            try {
                long id = Long.parseLong(ctx.getVariables().get("id"));
                return new AuthorizationDecision(tickets.existsByIdAndOwnerUsername(id, user.getName()));
            } catch (NumberFormatException invalid) {
                return new AuthorizationDecision(false);
            }
        };
        return JwtFilter.configure(http).authorizeHttpRequests(a -> a
                .requestMatchers(GET, "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(GET, "/api/tickets/welcome").authenticated()
                .requestMatchers(GET, "/api/tickets/config").hasRole("ADMIN")
                .requestMatchers(GET, "/api/tickets/summary").hasAnyRole("TEAM_LEAD", "ADMIN")
                .requestMatchers(POST, "/api/v1/tickets").authenticated()
                .requestMatchers(POST, "/api/v1/tickets/batch").hasAnyRole("TEAM_LEAD", "ADMIN")
                .requestMatchers(GET, "/api/v1/tickets").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                .requestMatchers(GET, "/api/v1/tickets/{id}", "/api/v1/tickets/{id}/comments").access(conversation)
                .requestMatchers(POST, "/api/v1/tickets/{id}/comments").access(conversation)
                .requestMatchers(PATCH, "/api/v1/tickets/{id}").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                .anyRequest().denyAll()).build();
    }
}
