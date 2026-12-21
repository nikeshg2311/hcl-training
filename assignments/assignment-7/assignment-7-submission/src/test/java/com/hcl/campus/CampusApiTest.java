package com.hcl.campus;

import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampusApiTest {
    @LocalServerPort int port;
    @Autowired JwtEncoder encoder;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private final StringBuilder evidence = new StringBuilder("""
            # Endpoint test evidence

            CampusApiTest started the application on a random loopback port and sent real HTTP requests.
            Login tokens are redacted. A dash means the response body was empty.

            | Case | Request | Expected | Actual | Response |
            |---|---|---:|---:|---|
            """);

    @AfterAll
    void saveResults() throws Exception {
        Files.writeString(Path.of("target", "endpoint-evidence.md"), evidence);
    }

    private String request(String label, String path, String token, String body, int expected) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        var request = builder.build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), label + " " + path);
        assertTrue(response.headers().allValues("Set-Cookie").isEmpty());
        String result = response.body();
        if (body != null && expected == 200) {
            assertTrue(response.headers().firstValue("Cache-Control").orElse("").contains("no-store"));
            var data = json.readTree(result);
            assertEquals(900, data.path("expiresIn").asInt());
            assertEquals("Bearer", data.path("tokenType").asString());
            result = result.replace(data.path("accessToken").asString(), "[redacted]");
        }
        evidence.append("| %s | %s %s | %d | %d | `%s` |%n".formatted(label, request.method(),
                path, expected, response.statusCode(), result.isEmpty() ? "-" : result));
        return response.body();
    }

    private String login(String name, String password) throws Exception {
        String body = json.writeValueAsString(java.util.Map.of("username", name, "password", password));
        return json.readTree(request(name, "/api/login", null, body, 200)).path("accessToken").asString();
    }

    @Test
    void loginErrors() throws Exception {
        request("Missing fields", "/api/login", null, "{}", 400);
        request("Wrong password", "/api/login", null,
                """
                {"username":"admin","password":"incorrect"}
                """, 401);
    }

    @Test
    void requiresBearerToken() throws Exception {
        for (String path : List.of("/api/me", "/api/admin/report", "/api/student/timetable")) {
            request("Anonymous", path, null, null, 401);
        }
    }

    @Test
    void studentAccess() throws Exception {
        String token = login("student", "Study!7Demo");
        var me = json.readTree(request("Student", "/api/me", token, null, 200));
        assertEquals("student", me.path("username").asString());
        assertEquals(json.readTree("[\"STUDENT\"]"), me.path("roles"));
        request("Student", "/api/student/timetable", token, null, 200);
        request("Student", "/api/admin/report", token, null, 403);
        request("Unlisted route", "/api/other", token, null, 403);
    }

    @Test
    void adminAccess() throws Exception {
        String token = login("admin", "Admin!7Demo");
        var me = json.readTree(request("Admin", "/api/me", token, null, 200));
        assertEquals(json.readTree("[\"ADMIN\"]"), me.path("roles"));
        request("Admin", "/api/admin/report", token, null, 200);
        request("Admin", "/api/student/timetable", token, null, 403);
    }

    @Test
    void invalidSignature() throws Exception {
        String token = login("student", "Study!7Demo");
        int start = token.lastIndexOf('.') + 1;
        String invalid = token.substring(0, start) + (token.charAt(start) == 'A' ? 'B' : 'A')
                + token.substring(start + 1);
        request("Invalid signature", "/api/me", invalid, null, 401);
    }

    @Test
    void invalidClaims() throws Exception {
        var now = Instant.now();
        checkRejected("Expired", SecurityConfig.ISSUER, SecurityConfig.AUDIENCE, now.minusSeconds(120));
        checkRejected("Missing expiry", SecurityConfig.ISSUER, SecurityConfig.AUDIENCE, null);
        checkRejected("Wrong issuer", "urn:other", SecurityConfig.AUDIENCE, now.plusSeconds(300));
        checkRejected("Wrong audience", SecurityConfig.ISSUER, "other-api", now.plusSeconds(300));
    }

    private void checkRejected(String label, String issuer, String audience, Instant expiry) throws Exception {
        var claims = JwtClaimsSet.builder().subject("student").claim("roles", List.of("STUDENT"))
                .issuer(issuer).audience(List.of(audience)).issuedAt(Instant.now().minusSeconds(300));
        if (expiry != null) claims.expiresAt(expiry);
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        request(label, "/api/me", token, null, 401);
    }
}
