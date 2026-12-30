# Production monitoring checklist

Use these thresholds as starting points. Adjust them after measuring normal traffic and agreeing on service targets.

## Availability
- [ ] Probe GET /students/1/grade every minute using a dedicated synthetic record. Verify HTTP 200 and the expected grade. Replace the demo ID with a provisioned test record before deployment.
- [ ] Alert after three consecutive failures. Check instance health, restarts and network connectivity.

## Latency
- [ ] Track median, p95 and p99 response times by route using gateway metrics. Compare with durationMs in application logs.
- [ ] Investigate p95 above 500 ms for five minutes. Check slow dependencies and thread saturation.

## Errors
- [ ] Track 4xx and 5xx rates separately. Investigate spikes in invalid_student_id warnings after client releases.
- [ ] Alert if 5xx responses exceed 1% over five minutes with at least 100 requests. Review individual failures at lower volumes.
- [ ] Match the response X-Request-ID to requestId in ERROR and completion lines. Check recent deployments and repository health.

## Resource use
- [ ] Collect CPU, JVM heap after garbage collection, GC pause time, disk space and busy worker threads from host and JVM monitoring.
- [ ] Investigate CPU or post-GC heap above 85% for ten minutes, or disk space below 15%. Check capacity and log rotation.

## Operational review
- [ ] Route alerts to the on-call team and test delivery before release. Confirm recovery after mitigation.
- [ ] Restrict log access, enforce retention and review samples for credentials, tokens and personal data after logging changes.
