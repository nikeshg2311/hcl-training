# Security review checklist

The following fictional sample is for review only. It assumes a campus API with the same access rules as the assignment. The sample decoder checks a signature using a fixed shared secret but has no issuer or audience rules.

```java
http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/login", "/api/admin/**").permitAll()
        .requestMatchers("/api/student/**").authenticated()
        .anyRequest().permitAll())
    .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
```

| Check | Risk in the sample | Correction in the submitted API |
|---|---|---|
| Admin authorization | Anyone can read registration counts. | Require ADMIN for GET /api/admin/report. |
| Student authorization | Any authenticated user can read the timetable. | Require STUDENT for GET /api/student/timetable. |
| Default access | New routes become public automatically. | End with denyAll and test an unlisted route. |
| HTTP methods | The login exception covers any future method on that path. | Permit only POST /api/login publicly. |
| Session policy | The configuration leaves session behavior implicit. | Select STATELESS and test that responses set no cookies. |
| Issuer | Tokens from another issuer using the same key could be accepted. | Validate the expected issuer and test a mismatch. |
| Audience | A token for another service could be accepted. | Require campus-api in the audience and test a mismatch. |
| Key handling | A fixed secret copied with the sample could let others issue tokens. | Generate a fresh key at startup for this single-instance demo. |

## Before deployment

- [ ] Replace the published test accounts with a managed identity store.
- [ ] Use HTTPS beyond loopback and manage signing keys outside source control.
- [ ] Rate-limit login attempts and monitor failures without recording credentials or bearer tokens.
- [ ] Define a revocation policy for account suspension and role changes. Existing tokens can retain old roles until expiry.
