# Defect and quality summary

All 13 JUnit 5 tests passed with zero failures, errors or skips. The [Surefire reports](reports/tests/) cover eight grading cases, two service cases and three HTTP cases. No functional defects surfaced in these scenarios.

## Coverage

| JaCoCo metric | Covered | Total | Percentage |
| --- | ---: | ---: | ---: |
| Lines | 18 | 20 | 90% |
| Branches | 8 | 8 | 100% |
| Instructions | 95 | 100 | 95% |

The [JaCoCo report](reports/coverage/index.html) shows which production code ran during the tests. The two uncovered lines belong to the application entry point. Standalone MockMvc builds the controller directly, so these tests never start the Spring Boot server.

Every grade decision took both outcomes during testing. Coverage alone cannot establish whether the thresholds match a school's grading policy or whether assertions catch every incorrect result. The tests also leave application startup, live network requests and persistent storage unverified.

## Static analysis and residual risk

[SpotBugs 4.9.3](reports/spotbugs.xml) scanned five compiled types, including the repository interface, with the threshold set to Low. It reported zero analysis errors and zero missing classes.

| Finding severity | Count |
| --- | ---: |
| High | 0 |
| Medium | 0 |
| Low | 0 |

**Low priority maintenance issue.** Mockito loaded its Java agent dynamically on JDK 21. The JVM warned that a future release may disable this by default. Configure the Mockito agent at startup before moving to a JDK that restricts dynamic loading. This warning came from the test runtime and is separate from the SpotBugs results.
