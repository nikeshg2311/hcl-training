# Day 36 - Sprint 3 review and Swagger demo

Week 6 / Sprint 3 / Module 6 / JFS-27 IT Helpdesk

**10 of 10 operations succeeded** in Chromium using Swagger UI against the Day 35 ticket service. The 13 calls included 12 successful responses and one intentional HTTP 409. A separate read confirmed rollback before the successful retry.

| Deliverable | Contents |
| --- | --- |
| [Five-minute demo and two questions](daily-hands-on/demo.md) | Speaking order, payloads and expected responses |
| [Retrospective](daily-hands-on/retro.md) | Observations and actions |
| [Updated backlog and Sprint 4 plan](project/sprint-4.md) | Priorities, dependencies and acceptance checks |
| [Request and response evidence](evidence/swagger-results.json) | All 13 Swagger executions, in order |

[Swagger operations](evidence/swagger.png) / [Version conflict](evidence/conflict.png) / [Successful retry](evidence/retry.png) / [Final counts](evidence/summary.png)

## Run the demo

From the repository root in PowerShell with Java 21 and Maven, start a fresh loopback-only H2 instance. The launcher runs Day35Tests to obtain the test classpath including H2. Leave this terminal open.

```powershell
./1.daily-tasks/week-1/day-36-sprint-3-review/daily-hands-on/start-demo.ps1
```

Open [Swagger UI](http://127.0.0.1:18336/swagger-ui/index.html) and follow the demo notes. Ctrl+C stops the service and discards the demo database. Restart before repeating the exercise.

For an automated rehearsal, use a second terminal at the repository root with Python, Playwright 1.58 and Chromium installed. Run this on a fresh demo instance before adding any tickets. It writes new screenshots and responses to the evidence directory.

```powershell
python 1.daily-tasks/week-1/day-36-sprint-3-review/daily-hands-on/swagger_demo.py
```

The evidence records a browser rehearsal using synthetic data. The live class presentation and audience questions remain with the presenter.
