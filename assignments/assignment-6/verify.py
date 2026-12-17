"""Capture real HTTP exchanges against a fresh local copy of the packaged application."""
import json
import subprocess
import time
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

root = Path(__file__).resolve().parent
base = "http://127.0.0.1:8086"
api = "/api/students"
report = ["# Student API endpoint evidence", "", "Base URL " + base, ""]


def check(method, path, expected, body=None):
    payload = json.dumps(body).encode() if body is not None else None
    request = Request(base + path, data=payload, method=method,
                      headers={"Content-Type": "application/json"})
    try:
        response = urlopen(request, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        data = response.read().decode()
        assert response.status == expected, (path, response.status, data)
        report.extend([f"## {method} {path}", "", "```http", f"{method} {path} HTTP/1.1"])
        if payload:
            report.extend(["Content-Type: application/json", "", payload.decode()])
        report.extend(["", f"HTTP/1.1 {response.status} {response.reason}"])
        for key in ("Location", "Content-Type"):
            if key in response.headers:
                report.append(f"{key}: {response.headers[key]}")
        if data:
            report.extend(["", json.dumps(json.loads(data), indent=2)])
        report.extend(["```", ""])
        return json.loads(data) if data else None


def capture():
    with urlopen(base + "/swagger-ui/index.html", timeout=10) as page:
        assert b"Swagger UI" in page.read()
    with urlopen(base + "/v3/api-docs", timeout=15) as response:
        spec = json.load(response)
    assert spec["info"]["title"] == "Student Records API"
    assert set(spec["paths"][api]) == {"get", "post"}
    assert set(spec["paths"][api + "/{id}"]) == {"get", "put", "patch", "delete"}
    student = dict(name="Asha Rao", email="asha@example.org", course="Java")
    created = check("POST", api, 201, student)
    path = api + "/" + str(created["id"])
    assert check("GET", api, 200) == [created]
    assert check("GET", path, 200) == created
    check("POST", api, 409, student)
    check("POST", api, 400, dict(name="", email="bad"))
    updated = check("PUT", path, 200, dict(student, name="Asha R", course="SQL"))
    assert check("PATCH", path, 200, dict(course="Spring Boot")) == dict(updated, course="Spring Boot")
    check("PATCH", path, 400, dict(course=" "))
    check("DELETE", path, 204)
    check("GET", path, 404)
    (root / "openapi.json").write_text(json.dumps(spec, indent=2) + "\n", encoding="utf-8")
    (root / "endpoint-evidence.md").write_text("\n".join(report), encoding="utf-8")
    print("Swagger UI, OpenAPI and 10 HTTP exchanges verified.")


if __name__ == "__main__":
    import socket
    with socket.socket() as probe:
        probe.bind(("127.0.0.1", 8086))
    with (root / "target/verification.log").open("w") as log:
        process = subprocess.Popen(["java", "-jar", "target/student-api-1.0.0.jar"],
                                   cwd=root, stdout=log, stderr=subprocess.STDOUT)
        try:
            for attempt in range(120):
                if process.poll() is not None:
                    raise RuntimeError("Startup failed. See target/verification.log")
                try:
                    with urlopen(base + api, timeout=5):
                        break
                except URLError:
                    time.sleep(0.5)
            else:
                raise TimeoutError("Server did not become ready")
            capture()
        finally:
            process.terminate()
            process.wait(timeout=15)
