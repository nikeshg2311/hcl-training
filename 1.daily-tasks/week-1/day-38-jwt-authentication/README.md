# Day 38 - JWT authentication

Week 7 / Sprint 4 / Module 7

The hands-on and project exercise share the Day 37 helpdesk accounts. The [auth service](../../../2.project/JFS-27-IT-Helpdesk/auth-service) issues five-minute access JWTs. The [shared filter](../../../2.project/JFS-27-IT-Helpdesk/auth-client/src/main/java/com/hcl/jfs27/client/JwtFilter.java) checks them with the issuer on each ticket and knowledge-base request.

## Deliverables

- [Login, refresh and logout sequence diagram](auth-flow.md)
- [Postman collection](day38.postman_collection.json) and [Newman results](evidence/newman.txt)
- [Five-minute expiry check](evidence/expiry.txt) and [Maven results](evidence/maven.txt)

## Run from the repository root

Use Java 21, Maven, PowerShell and Node.js with npm. Keep ports 8081, 8082, 8083 and 18382 free. The scripts launch isolated loopback servers with H2, generate temporary passwords and stop the processes on exit.

```powershell
$project = '2.project/JFS-27-IT-Helpdesk'
$day = '1.daily-tasks/week-1/day-38-jwt-authentication'
mvn -f "$project/pom.xml" package
npm.cmd install --prefix "$project/ticket-service/target/day37-tools" newman@6 --ignore-scripts --no-audit --no-fund
& "$day/run-demo.ps1"
& "$day/check-expiry.ps1"
```

The expiry script waits 302 seconds. The Maven tests also advance a test clock to 299 and 300 seconds so the exact boundary can be checked without waiting.

## API

| Service | Request | Expected result |
| --- | --- | --- |
| Auth, 8082 | POST /auth/login with username and password | 200 with accessToken, refreshToken and expiresIn |
| Auth, 8082 | POST /auth/refresh with refreshToken | 200 with a rotated pair. Reusing the old refresh token returns 401. |
| Auth, 8082 | GET /api/auth/me with bearer | 200 with username and role |
| Auth, 8082 | POST /auth/logout with bearer | 204. All tokens from that login are revoked. |
| Tickets, 8081 | GET /api/v1/tickets/{id} | Employees can read and comment on their own tickets. Other employees get 403. |
| Knowledge base, 8083 | GET /api/articles/{id} | Agents can access their own articles. Another agent gets 403. |

The ticket service stores the verified account name separately from display names. Rows created before V4 have no verified owner. Employees cannot list the queue or edit ticket status. Agents, leads and administrators can work the queue. Batch updates and summaries require lead or administrator privileges. Configuration requires an administrator.

The knowledge base is an editorial API. Agents can create only for their mapped author ID and read, edit, change status or delete their own articles. Leads and administrators can manage all articles. Employees cannot access editorial routes. For MySQL, apply the ticket service V4 migration first and provision kb_author_account with verified username-to-author mappings. The demo uses agent and agent2 mapped to author IDs 1 and 2. The knowledge base moved from 8082 to 8083 to free 8082 for authentication.

## Postman

For interactive use, set local environment variables DAY37_EMPLOYEE_PASSWORD, DAY37_EMPLOYEE2_PASSWORD, DAY37_AGENT_PASSWORD, DAY37_AGENT2_PASSWORD, DAY37_TEAM_LEAD_PASSWORD and DAY37_ADMIN_PASSWORD. Use different nonempty values and supply them to each demo process and to a private Postman environment. Start each JAR below in a separate terminal with the demo profile. Import the collection and run it in order with the Collection Runner. Tokens are scoped to the run.

```powershell
java -jar 2.project/JFS-27-IT-Helpdesk/auth-service/target/auth-service-1.0-SNAPSHOT.jar --spring.profiles.active=demo
java -jar 2.project/JFS-27-IT-Helpdesk/ticket-service/target/ticket-service-1.0-SNAPSHOT-boot.jar --spring.profiles.active=demo
java -jar 2.project/JFS-27-IT-Helpdesk/kb-service/target/kb-service-1.0-SNAPSHOT-boot.jar --spring.profiles.active=demo
```

## Scope

This exercise replaces Basic authentication on the helpdesk branch. Run the Day 37 collection on its original branch. Use TLS outside the local demo. The signing key, refresh grants and revocation list live in one auth process. Restarting it invalidates all tokens. A deployment with multiple replicas needs managed keys and shared, atomic grant and revocation storage. Role and account changes are checked at refresh. Existing access tokens can retain their role until expiry or logout.

References include [Spring Security JWT validation](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) and [OWASP authorization guidance](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).
