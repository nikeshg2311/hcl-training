package com.hcl.campus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class CampusController {
    private static final int LIFETIME_SECONDS = 900;
    private final AuthenticationManager authentication;
    private final JwtEncoder encoder;

    CampusController(AuthenticationManager authentication, JwtEncoder encoder) {
        this.authentication = authentication;
        this.encoder = encoder;
    }

    record Login(String username, String password) {}
    record Token(String accessToken, String tokenType, int expiresIn) {}

    @PostMapping("/login")
    ResponseEntity<?> login(@RequestBody Login login) {
        if (login.username() == null || login.username().isBlank()
                || login.password() == null || login.password().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password required"));
        }
        try {
            var user = authentication.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(login.username(), login.password()));
            var roles = user.getAuthorities().stream()
                    .filter(a -> a.getAuthority().startsWith("ROLE_"))
                    .map(a -> a.getAuthority().substring("ROLE_".length())).toList();
            var now = Instant.now();
            var claims = JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER)
                    .audience(List.of(SecurityConfig.AUDIENCE)).subject(user.getName())
                    .issuedAt(now).expiresAt(now.plusSeconds(LIFETIME_SECONDS)).claim("roles", roles).build();
            var header = JwsHeader.with(MacAlgorithm.HS256).build();
            String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                    .body(new Token(token, "Bearer", LIFETIME_SECONDS));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    @GetMapping("/me")
    Map<String, Object> profile(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("username", jwt.getSubject(), "roles", jwt.getClaimAsStringList("roles"));
    }

    @GetMapping("/student/timetable")
    Map<String, String> timetable() {
        return Map.of("monday", "10:00 Java");
    }

    @GetMapping("/admin/report")
    Map<String, Integer> report() {
        return Map.of("registeredStudents", 1);
    }
}
