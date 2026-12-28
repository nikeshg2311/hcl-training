# Assignment 8 — Backend Testing and Code Quality

The student grade API uses integer marks. This assignment assumes 0–49 is FAIL, 50–74 is PASS and 75–100 is DISTINCTION. The calculator rejects marks outside 0–100.

## Reproduce the submission

With JDK 21 and Maven installed, run these commands from the repository root in PowerShell.

```powershell
Set-Location assignments/assignment-8
mvn clean verify spotbugs:check
```

Maven writes fresh results to `target/surefire-reports`, `target/site/jacoco/index.html` and `target/spotbugsXml.xml`. The [submitted reports](reports/) stay available after a clean build. See the [quality summary](quality-summary.md) for the results and limitations.

## Test design

| Test source | What it checks |
| --- | --- |
| [GradeTest](src/test/java/com/hcl/grades/GradeTest.java) | JUnit 5 runs one case per boundary at 0, 49, 50, 74, 75 and 100. Two more cases check rejection of −1 and 101. |
| [StudentServiceTest](src/test/java/com/hcl/grades/StudentServiceTest.java) | Mockito supplies stored marks or an empty lookup. Each test verifies one call with the requested ID and no additional calls. |
| [GradeControllerTest](src/test/java/com/hcl/grades/GradeControllerTest.java) | Standalone MockMvc exercises routing, conversion and JSON output with the real service and in-memory repository. |

## Try the endpoint

Run `mvn spring-boot:run` from this directory. The sample repository holds 75, 50 and 49 marks for students 1, 2 and 3 respectively.

| GET request | Expected response |
| --- | --- |
| `/students/1/grade` | 200 with JSON string `"DISTINCTION"` |
| `/students/99/grade` | 404 for a missing student |
| `/students/abc/grade` | 400 for a malformed ID |
