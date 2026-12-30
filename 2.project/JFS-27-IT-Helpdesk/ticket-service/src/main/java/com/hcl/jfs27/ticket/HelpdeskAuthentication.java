package com.hcl.jfs27.ticket;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Component
class HelpdeskAuthentication implements AuthenticationProvider {
    private static final Set<String> ROLES = Set.of("EMPLOYEE", "AGENT", "TEAM_LEAD", "ADMIN");
    private final RestClient client;

    HelpdeskAuthentication() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(4));
        client = RestClient.builder().requestFactory(factory)
                .baseUrl("http://127.0.0.1:8082").build();
    }

    record Identity(String username, String role) {}

    @Override
    public Authentication authenticate(Authentication request) {
        Identity identity;
        try {
            identity = client.get().uri("/api/auth/me")
                    .headers(h -> h.setBasicAuth(request.getName(), request.getCredentials().toString()))
                    .retrieve().body(Identity.class);
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new BadCredentialsException("Invalid credentials");
        } catch (RestClientException ex) {
            throw new AuthenticationServiceException("Authentication unavailable", ex);
        }
        if (identity == null || !request.getName().equalsIgnoreCase(identity.username())
                || identity.role() == null || !ROLES.contains(identity.role())) {
            throw new BadCredentialsException("Invalid identity");
        }
        return UsernamePasswordAuthenticationToken.authenticated(identity.username(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + identity.role())));
    }

    @Override
    public boolean supports(Class<?> type) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(type);
    }
}
