package com.hcl.jfs27.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }

    public record Identity(String username, String role) {}

    @GetMapping("/api/auth/me")
    public Identity me(Authentication user) {
        String authority = user.getAuthorities().stream().map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_")).findFirst().orElseThrow();
        return new Identity(user.getName(), authority.substring(5));
    }
}
