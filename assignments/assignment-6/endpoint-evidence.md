# Student API endpoint evidence

Base URL http://127.0.0.1:8086

## POST /api/students

```http
POST /api/students HTTP/1.1
Content-Type: application/json

{"name": "Asha Rao", "email": "asha@example.org", "course": "Java"}

HTTP/1.1 201 
Location: /api/students/1
Content-Type: application/json

{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.org",
  "course": "Java"
}
```

## GET /api/students

```http
GET /api/students HTTP/1.1

HTTP/1.1 200 
Content-Type: application/json

[
  {
    "id": 1,
    "name": "Asha Rao",
    "email": "asha@example.org",
    "course": "Java"
  }
]
```

## GET /api/students/1

```http
GET /api/students/1 HTTP/1.1

HTTP/1.1 200 
Content-Type: application/json

{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.org",
  "course": "Java"
}
```

## POST /api/students

```http
POST /api/students HTTP/1.1
Content-Type: application/json

{"name": "Asha Rao", "email": "asha@example.org", "course": "Java"}

HTTP/1.1 409 
Content-Type: application/json

{
  "status": 409,
  "message": "Email already registered",
  "errors": {
    "email": "Use a unique email address"
  }
}
```

## POST /api/students

```http
POST /api/students HTTP/1.1
Content-Type: application/json

{"name": "", "email": "bad"}

HTTP/1.1 400 
Content-Type: application/json

{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "course": "must not be blank",
    "email": "must be a well-formed email address",
    "name": "must not be blank"
  }
}
```

## PUT /api/students/1

```http
PUT /api/students/1 HTTP/1.1
Content-Type: application/json

{"name": "Asha R", "email": "asha@example.org", "course": "SQL"}

HTTP/1.1 200 
Content-Type: application/json

{
  "id": 1,
  "name": "Asha R",
  "email": "asha@example.org",
  "course": "SQL"
}
```

## PATCH /api/students/1

```http
PATCH /api/students/1 HTTP/1.1
Content-Type: application/json

{"course": "Spring Boot"}

HTTP/1.1 200 
Content-Type: application/json

{
  "id": 1,
  "name": "Asha R",
  "email": "asha@example.org",
  "course": "Spring Boot"
}
```

## PATCH /api/students/1

```http
PATCH /api/students/1 HTTP/1.1
Content-Type: application/json

{"course": " "}

HTTP/1.1 400 
Content-Type: application/json

{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "course": "must not be blank"
  }
}
```

## DELETE /api/students/1

```http
DELETE /api/students/1 HTTP/1.1

HTTP/1.1 204 
```

## GET /api/students/1

```http
GET /api/students/1 HTTP/1.1

HTTP/1.1 404 
Content-Type: application/json

{
  "status": 404,
  "message": "Student 1 was not found",
  "errors": {}
}
```
