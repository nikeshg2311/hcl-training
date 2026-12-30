package com.hcl.grades;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

class LoggingTest {
    static class TestData {
        @Bean
        @Primary
        StudentRepository testRepository() {
            return id -> {
                if (id == 2) {
                    throw new IllegalStateException("password=private-marker");
                }
                return Optional.of(75);
            };
        }
    }

    @Test
    void correlatesRequestsWithoutLoggingSensitiveData() throws Exception {
        var output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try (var context = new SpringApplication(GradeApplication.class, TestData.class)
                .run("--server.address=127.0.0.1", "--server.port=0");
             var client = HttpClient.newHttpClient()) {
            String port = context.getEnvironment().getRequiredProperty("local.server.port");
            var ids = new HashSet<UUID>();
            assertTrue(output.toString().contains("INFO requestId=none GradeApplication - Grade API ready"));
            for (String student : new String[]{"1", "private-marker", "2"}) {
                var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port
                        + "/students/" + student + "/grade?token=private-marker"))
                        .header("Authorization", "Bearer private-marker")
                        .header("X-Request-ID", "private-marker").build();
                var response = client.send(request, HttpResponse.BodyHandlers.ofString());
                int status = student.equals("1") ? 200 : student.equals("2") ? 500 : 400;
                assertEquals(status, response.statusCode());
                String id = response.headers().firstValue("X-Request-ID").orElseThrow();
                assertTrue(ids.add(UUID.fromString(id)));
                String logs = output.toString();
                assertTrue(logs.contains("INFO requestId=" + id
                        + " RequestLogFilter - Request completed status=" + status));
                if (status == 400) {
                    assertTrue(logs.contains("WARN requestId=" + id + " GradeController - Grade lookup rejected"));
                } else if (status == 500) {
                    assertTrue(logs.contains("ERROR requestId=" + id + " GradeController - Grade lookup failed"));
                }
                assertFalse(logs.contains("private-marker"));
            }
        } finally {
            System.setOut(original);
        }
        original.print(output.toString(StandardCharsets.UTF_8));
    }
}
