# Endpoint test evidence

CampusApiTest started the application on a random loopback port and sent real HTTP requests.
Login tokens are redacted. A dash means the response body was empty.

| Case | Request | Expected | Actual | Response |
|---|---|---:|---:|---|
| Expired | GET /api/me | 401 | 401 | `-` |
| Missing expiry | GET /api/me | 401 | 401 | `-` |
| Wrong issuer | GET /api/me | 401 | 401 | `-` |
| Wrong audience | GET /api/me | 401 | 401 | `-` |
| student | POST /api/login | 200 | 200 | `{"accessToken":"[redacted]","tokenType":"Bearer","expiresIn":900}` |
| Student | GET /api/me | 200 | 200 | `{"username":"student","roles":["STUDENT"]}` |
| Student | GET /api/student/timetable | 200 | 200 | `{"monday":"10:00 Java"}` |
| Student | GET /api/admin/report | 403 | 403 | `-` |
| Unlisted route | GET /api/other | 403 | 403 | `-` |
| Anonymous | GET /api/me | 401 | 401 | `-` |
| Anonymous | GET /api/admin/report | 401 | 401 | `-` |
| Anonymous | GET /api/student/timetable | 401 | 401 | `-` |
| admin | POST /api/login | 200 | 200 | `{"accessToken":"[redacted]","tokenType":"Bearer","expiresIn":900}` |
| Admin | GET /api/me | 200 | 200 | `{"username":"admin","roles":["ADMIN"]}` |
| Admin | GET /api/admin/report | 200 | 200 | `{"registeredStudents":1}` |
| Admin | GET /api/student/timetable | 403 | 403 | `-` |
| student | POST /api/login | 200 | 200 | `{"accessToken":"[redacted]","tokenType":"Bearer","expiresIn":900}` |
| Invalid signature | GET /api/me | 401 | 401 | `-` |
| Missing fields | POST /api/login | 400 | 400 | `{"error":"Username and password required"}` |
| Wrong password | POST /api/login | 401 | 401 | `{"error":"Invalid credentials"}` |
