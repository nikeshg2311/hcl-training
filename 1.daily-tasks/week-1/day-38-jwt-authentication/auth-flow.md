# Day 38 authentication sequence

```mermaid
sequenceDiagram
    actor Client
    participant Auth as Auth service (8082)
    participant DB as Accounts
    participant Store as Refresh grants and revocations
    participant API as Ticket (8081) or KB (8083)
    Client->>Auth: POST /auth/login with username and password
    Auth->>DB: Load enabled account and verify BCrypt password
    alt Bad credentials
        Auth-->>Client: 401
    else Login succeeds
        Auth->>Store: Save refresh digest and eight-hour deadline
        Auth-->>Client: Signed JWT (300 s) and opaque refresh token
    end
    Client->>API: Authorization Bearer JWT
    API->>Auth: GET /api/auth/me with same bearer
    Auth->>Auth: Verify signature, issuer, audience and expiry
    Auth->>Store: Check session ID against revocations
    alt Invalid, expired or revoked
        Auth-->>API: 401
        API-->>Client: 401
    else Verified
        Auth-->>API: Subject and role
        API->>API: Enforce role and record ownership
        API-->>Client: Result or 403
    end
    Client->>Auth: POST /auth/refresh with current refresh token
    Auth->>DB: Recheck account and role
    Auth->>Store: Atomically replace matching unexpired grant
    Auth-->>Client: New pair or 401 on replay
    Client->>Auth: POST /auth/logout with active bearer
    Auth->>Store: Revoke session ID and remove refresh grant
    Auth-->>Client: 204
    Client->>API: Retry with logged-out bearer
    API->>Auth: GET /api/auth/me
    Auth-->>API: 401
    API-->>Client: 401
```

## Token lifecycle

The JWT header identifies HS256. The signed payload includes the issuer, audience, subject, role, issued-at time, expiry, token ID and login session ID. The payload is readable, so it contains no passwords or refresh credentials. The signing key is generated at auth-service startup and stays inside that service.

Spring Security validates the JWT in its bearer filter. The shared JwtFilter runs once per domain request and asks the issuer for the verified identity. An unavailable issuer fails closed with HTTP 503. Authentication uses no HTTP session or cookies. The issuer retains refresh and revocation state to support single-use rotation and immediate logout.

Each login creates a separate session ID. Refresh rotates the opaque credential and preserves the original eight-hour limit. Access lasts at most 300 seconds, with no expiry grace period. Logout revokes every access token in that login for the remaining maximum access lifetime. It leaves other logins intact. An expired bearer cannot authorize logout. Refresh first if the grant is still valid.
