package com.hcl.jfs27.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
class Tokens {
    record Pair(String accessToken, String refreshToken, long expiresIn) {}
    private record Grant(String subject, String role, byte[] digest, Instant deadline) {}
    private final Map<String, Grant> grants = new ConcurrentHashMap<>();
    private final Map<String, Instant> revoked = new ConcurrentHashMap<>();
    private final JwtEncoder encoder;
    private final Clock clock;
    private final UserDetailsService users;

    Tokens(JwtEncoder encoder, Clock clock, UserDetailsService users) {
        this.encoder = encoder;
        this.clock = clock;
        this.users = users;
    }

    private static byte[] digest(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static BadCredentialsException invalid() {
        return new BadCredentialsException("Invalid credentials");
    }

    Pair login(String subject, String role) {
        Instant now = clock.instant();
        grants.values().removeIf(g -> !now.isBefore(g.deadline()));
        revoked.values().removeIf(end -> !now.isBefore(end));
        return issue(UUID.randomUUID().toString(), subject, role, now.plus(Duration.ofHours(8)), null);
    }

    private Pair issue(String sid, String name, String role, Instant deadline, Grant old) {
        Instant now = clock.instant();
        Instant expiry = now.plusSeconds(300);
        if (deadline.isBefore(expiry)) expiry = deadline;
        String refresh = sid + "." + UUID.randomUUID();
        var grant = new Grant(name, role, digest(refresh), deadline);
        var claims = JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER)
                .audience(List.of(SecurityConfig.AUDIENCE)).subject(name)
                .issuedAt(now).expiresAt(expiry).id(UUID.randomUUID().toString())
                .claim("sid", sid).claim("role", role).build();
        String access = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        if (old == null) grants.put(sid, grant);
        else if (!grants.replace(sid, old, grant)) throw invalid();
        return new Pair(access, refresh, expiry.getEpochSecond() - now.getEpochSecond());
    }

    Pair refresh(String token) {
        if (token == null || token.length() != 73 || token.charAt(36) != '.') throw invalid();
        String sid = token.substring(0, 36);
        Grant grant = grants.get(sid);
        if (grant == null || !clock.instant().isBefore(grant.deadline())
                || !MessageDigest.isEqual(grant.digest(), digest(token))) throw invalid();
        var user = users.loadUserByUsername(grant.subject());
        if (!user.isEnabled() || user.getAuthorities().stream().noneMatch(
                a -> a.getAuthority().equals("ROLE_" + grant.role()))) throw invalid();
        return issue(sid, grant.subject(), grant.role(), grant.deadline(), grant);
    }

    boolean active(Jwt jwt) {
        String sid = jwt.getClaimAsString("sid");
        return sid != null && !revoked.containsKey(sid) && jwt.getExpiresAt() != null
                && clock.instant().isBefore(jwt.getExpiresAt());
    }

    void logout(Jwt jwt) {
        String sid = jwt.getClaimAsString("sid");
        revoked.put(sid, clock.instant().plusSeconds(300));
        grants.remove(sid);
    }
}
