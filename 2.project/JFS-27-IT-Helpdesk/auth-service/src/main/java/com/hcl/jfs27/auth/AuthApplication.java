package com.hcl.jfs27.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}

@RestController
class AuthController {
    record Login(String username, String password) {}
    record Refresh(String refreshToken) {}
    record Identity(String username, String role) {}
    record Failure(int status, String error) {}
    private final AuthenticationManager manager;
    private final Tokens tokens;

    AuthController(AuthenticationManager manager, Tokens tokens) {
        this.manager = manager;
        this.tokens = tokens;
    }

    @PostMapping("/auth/login")
    Tokens.Pair login(@RequestBody Login request) {
        if (request.username() == null || request.password() == null) {
            throw new BadCredentialsException("Missing credentials");
        }
        var user = manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(), request.password()));
        String role = user.getAuthorities().stream().map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_")).findFirst().orElseThrow().substring(5);
        return tokens.login(user.getName(), role);
    }

    @PostMapping("/auth/refresh")
    Tokens.Pair refresh(@RequestBody Refresh request) {
        return tokens.refresh(request.refreshToken());
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@AuthenticationPrincipal Jwt jwt) {
        tokens.logout(jwt);
    }

    @GetMapping("/api/auth/me")
    Identity me(@AuthenticationPrincipal Jwt jwt) {
        return new Identity(jwt.getSubject(), jwt.getClaimAsString("role"));
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    Failure unauthorized() { return new Failure(401, "Unauthorized"); }
}
