package com.hcl.jfs27.kb;

import com.hcl.jfs27.client.JwtFilter;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.http.HttpMethod.GET;

@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return JwtFilter.configure(http).authorizeHttpRequests(a -> a
                .requestMatchers(GET, "/api/articles").hasAnyRole("TEAM_LEAD", "ADMIN")
                .requestMatchers("/api/articles", "/api/articles/**").hasAnyRole("AGENT", "TEAM_LEAD", "ADMIN")
                .anyRequest().denyAll()).build();
    }
}
