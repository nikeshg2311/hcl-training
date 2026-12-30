# Day 37 - Authentication and Authorization

Week 7 / Sprint 4 / Module 7

The [Books API](daily-hands-on/BooksAPI) builds on Day 33. The [auth service](../../../2.project/JFS-27-IT-Helpdesk/auth-service) verifies helpdesk credentials for the [ticket service](../../../2.project/JFS-27-IT-Helpdesk/ticket-service). The ticket service is the first domain service demonstrated on Day 36. The knowledge base and report services are outside this exercise.

## Run the tests

From the repository root in PowerShell with Java 21, Maven, Node.js and npm installed, run the following. The launcher uses loopback ports 8080, 8081 and 8082. Leave these ports free.

```powershell
$day = '1.daily-tasks/week-1/day-37-authentication-authorization'
$project = '2.project/JFS-27-IT-Helpdesk'
mvn -f "$day/daily-hands-on/BooksAPI/pom.xml" package
mvn -f "$project/pom.xml" package
npm.cmd install --prefix "$project/ticket-service/target/day37-tools" newman@6 --ignore-scripts --no-audit --no-fund
& "$day/run-demo.ps1"
```

The launcher creates temporary passwords, starts three demo instances with isolated H2 databases, runs the [Postman collection](day37.postman_collection.json) in Newman and stops the processes. Run the npm step again if Maven clean removes the tools directory. The [Newman evidence](evidence/newman.txt) records the executed role, route and status without passwords or token values. [Maven results](evidence/maven.txt) cover the security and regression suites.

## Access decisions

The course specifies role names and leaves the detailed permissions open. The following policy is used for this exercise.

| Books API on 8080 | USER | ADMIN |
| --- | --- | --- |
| List books, read by ID, find books by author | Yes | Yes |
| Borrow under the signed-in username | Yes | Yes |
| Borrow under a different name | No | No |
| Create, replace, patch or delete a book | No | Yes |

| Ticket API on 8081 | EMPLOYEE | AGENT | TEAM_LEAD | ADMIN |
| --- | --- | --- | --- | --- |
| Read welcome and submit a ticket | Yes | Yes | Yes | Yes |
| Read tickets, read or add comments, patch one ticket | No | Yes | Yes | Yes |
| Apply a batch or read the summary | No | No | Yes | Yes |
| Read service configuration | No | No | No | Yes |

Employees can submit requests. The existing ticket API exposes a shared queue, so employee access to reads is closed until there is an owner-specific view. Created-by and comment author fields remain required for the previous DTO contract. The controller replaces their values with the verified username.

## How authentication works

1. Each protected request uses HTTP Basic. The Books API and auth service load enabled accounts using a parameterized JDBC query and UserDetailsService. BCrypt compares the supplied password with the stored hash.
2. The ticket service asks GET /api/auth/me on port 8082 for the authenticated name and role. Its provider checks the returned identity and role against the project roles. It denies access when verification fails. It does not accept a role from the client.
3. SecurityFilterChain restricts methods and URLs. Unmatched routes are denied. Spring maps the ADMIN role to the ROLE_ADMIN authority. Books also uses @PreAuthorize on deletion and to check the borrower against the authenticated name.
4. Missing or invalid credentials on a protected read return JSON 401. A valid account without permission gets JSON 403. A missing or invalid CSRF token on a write can cause 403 before authentication. To isolate a role check, include a valid token.
5. The client fetches GET /api/csrf immediately before each protected write and sends X-CSRF-TOKEN with the matching session cookie on writes. Authentication uses credentials on each call. The CSRF sessions have distinct cookie names. No cross-origin browser access is enabled. Swagger resources and the token endpoint are public on Books and Tickets.

## Run interactively in Postman

Set DAY37_USER_PASSWORD, DAY37_ADMIN_PASSWORD, DAY37_EMPLOYEE_PASSWORD, DAY37_AGENT_PASSWORD and DAY37_TEAM_LEAD_PASSWORD to nonempty local test values in your process environment. Use the same values in a private Postman environment. Start each command in a separate terminal inheriting these values from the repository root.

```powershell
java -jar 1.daily-tasks/week-1/day-37-authentication-authorization/daily-hands-on/BooksAPI/target/books-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
java -jar 2.project/JFS-27-IT-Helpdesk/auth-service/target/auth-service-1.0-SNAPSHOT.jar --spring.profiles.active=demo
java -jar 2.project/JFS-27-IT-Helpdesk/ticket-service/target/ticket-service-1.0-SNAPSHOT-boot.jar --spring.profiles.active=demo
```

Import the collection, enable the cookie jar and run in order on fresh demo databases. The borrowing tests use the first two seeded books. Restart before repeating. Avoid exporting credentials, cookies or tokens.

The loopback HTTP setup is for local practice. Deployment requires TLS on both hops and provisioned accounts. The demo seed runs only on in-memory H2. The auth service uses a separate helpdesk_account table so historical ticket contacts cannot authenticate.

Further reading includes [Spring Security CSRF protection](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) and [method security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html).
