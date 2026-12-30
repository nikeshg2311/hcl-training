# Assignment 9 - Logging and Monitoring

This standalone Spring Boot project reuses the in-memory grade API from Assignment 8.

## Submission

- [Sanitized log extract](assignment-9-submission/sanitized-log-extract.txt)
- [Production monitoring checklist](assignment-9-submission/monitoring-checklist.md)

## Run with Java 21 and Maven

From the repository root in PowerShell, run

```powershell
Set-Location assignments/assignment-9
mvn clean package
java -jar target/grade-logging-1.0.0.jar
```

In another terminal, try a successful lookup and a validation failure.

```powershell
curl.exe -i http://localhost:8080/students/1/grade
curl.exe -i http://localhost:8080/students/0/grade
```

Match the X-Request-ID response header to requestId in the console. The filter generates a UUID for each request and clears the SLF4J MDC entry when the request finishes.

| Level | Event | Logged details |
| --- | --- | --- |
| INFO | Application ready | No HTTP request exists yet, so requestId is none. |
| INFO | Request completed | HTTP status and elapsed milliseconds |
| WARN | Invalid student ID | Fixed reason code for HTTP 400 |
| ERROR | Service failure | Exception type for HTTP 500 |

The integration test starts a local server and supplies a test repository that throws on the second student record. This reproduces the 500 in the extract. The regular application serves all three demo records normally.

The application omits raw URLs, student IDs, grades, headers, bodies and exception messages. The test sends synthetic sensitive values and checks the console output for leaks. The monitoring checklist proposes deployment checks and alert thresholds for an operator to configure.
