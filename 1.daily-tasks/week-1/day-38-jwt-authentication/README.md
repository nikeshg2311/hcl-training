# Day 38 – JWT Authentication

The [full Day 38 submission](https://github.com/nikeshg2311/hcl-training/tree/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication) is on the `day-38-jwt-authentication` branch. Use that branch to run the helpdesk services and tests.

The implementation adds login, refresh and logout, limits access tokens to five minutes, and checks ticket and knowledge-base ownership.

## Review materials

- [Setup instructions and access rules](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/README.md)
- [Authentication sequence diagram](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/auth-flow.md)
- [Source changes in commit f48d8b4](https://github.com/nikeshg2311/hcl-training/commit/f48d8b42d011a16efb919bda5a71c921014efb1a)
- [Postman collection](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/day38.postman_collection.json) and [Newman results](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/evidence/newman.txt)
- [Maven test results](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/evidence/maven.txt)

The [live expiry check](https://github.com/nikeshg2311/hcl-training/blob/day-38-jwt-authentication/1.daily-tasks/week-1/day-38-jwt-authentication/evidence/expiry.txt) recorded HTTP 200 before expiry, HTTP 401 after 302 seconds and HTTP 200 with the refreshed token.
