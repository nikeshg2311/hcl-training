# Assignment 7 — Spring Security and JWT

This campus API uses Java 21, Spring Boot 4.2.1 and Spring Security. A student can read the timetable. An administrator can read the registration report. Both can see their own profile.

## 1. Login and protected request flow

```text
 Client                      Spring Security                 Campus API
   |                               |                             |
   | POST /api/login + JSON        |                             |
   |------------------------------>| permit public login ------->|
   |                               |<--- authenticate user ------|
   |                               | check BCrypt password       |
   |<------------ 401 if invalid --|                             |
   |                               |---- verified user + roles ->|
   |                               |                       issue HS256 JWT
   |<----------------------- 200 + access token -----------------|
   |                               |                             |
   | GET /api/admin/report         |                             |
   | Authorization: Bearer <JWT>   |                             |
   |------------------------------>|                             |
   |                               | verify signature and claims |
   |<--- 401 missing/invalid JWT --|                             |
   |                               | map roles and check ADMIN   |
   |<--- 403 valid STUDENT token --|                             |
   |                               |---- authorized ADMIN ------>|
   |<----------------------- 200 + report -----------------------|
```

The client submits credentials once. The login controller takes roles from the authenticated account, so the client cannot choose its own role. The client sends the returned token on each protected request. Spring verifies it and builds an authentication object for that request. No server session is needed. A 401 means authentication failed or is missing. A 403 means the authenticated user lacks permission.

## 2–3. Configuration and role rules

[SecurityConfig.java](src/main/java/com/hcl/campus/SecurityConfig.java) defines the filter chain, accounts and JWT validation. [CampusController.java](src/main/java/com/hcl/campus/CampusController.java) creates tokens and serves the sample data.

| Method and path | Anonymous | STUDENT | ADMIN |
|---|---|---|---|
| POST /api/login | Public, credentials required | Public | Public |
| GET /api/me | 401 | 200 | 200 |
| GET /api/student/timetable | 401 | 200 | 403 |
| GET /api/admin/report | 401 | 403 | 200 |

The roles are independent. Spring maps the signed `roles` array to authorities such as `ROLE_ADMIN`. Unlisted requests are denied. CSRF protection is disabled for this stateless API because clients supply a bearer header explicitly. Reassess CSRF protection if browser-managed credentials such as cookies are introduced.

## 4. Token security

- **Expiry.** The server sets `exp` 900 seconds after issue. The decoder requires an expiry and checks timestamps with zero clock tolerance. After expiry the client must log in again. A stolen bearer token can be replayed during its remaining lifetime. Removing it from a client does not revoke copies.
- **Signature.** The decoder accepts only HS256. It verifies the authentication code over the encoded header and payload with a random 256-bit secret before trusting the roles. The issuer must be `urn:campus:login` and the audience must include `campus-api`. Signing leaves claims readable, so passwords stay out of the token. Each restart creates a new key and invalidates existing tokens. A deployment with multiple instances would need managed keys and rotation. See [RFC 8725, section 3](https://www.rfc-editor.org/rfc/rfc8725#section-3).
- **Refresh tokens.** This demo issues access tokens only. A stolen refresh token could let someone keep obtaining access after the first JWT expires. If added, protect refresh tokens in secure storage, transmit them over TLS, expire inactive grants and revoke them on logout. Rotate on every use and revoke the token family if a spent token is reused. See [RFC 9700, section 4.14](https://www.rfc-editor.org/rfc/rfc9700#section-4.14).

## 5. Review and evidence

See the [security review checklist](security-review.md), [HTTP evidence](endpoint-evidence.md), [test summary](test-results.txt) and [integration tests](src/test/java/com/hcl/campus/CampusApiTest.java).

## Run locally

From this folder with JDK 21 and Maven installed, run `mvn clean package` and then `java -jar target/campus-security-1.0.0.jar`. The tests run on a random port and regenerate `target/endpoint-evidence.md`. The standalone app listens on 127.0.0.1 port 8087.

Use only the fictional test accounts `student` / `Study!7Demo` and `admin` / `Admin!7Demo`. In a second PowerShell window, try the student account.

```powershell
$api = 'http://127.0.0.1:8087/api'
$body = @{ username = 'student'; password = 'Study!7Demo' } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri "$api/login" -ContentType 'application/json' -Body $body
$headers = @{ Authorization = "Bearer $($login.accessToken)" }
Invoke-RestMethod -Uri "$api/me" -Headers $headers
Invoke-RestMethod -Uri "$api/student/timetable" -Headers $headers
Invoke-RestMethod -Uri "$api/admin/report" -Headers $headers  # Expected 403
```
