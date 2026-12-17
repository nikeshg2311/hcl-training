"""Verify durable writes against the two packaged Day 32 apps on dedicated demo ports."""
import json
import os
import socket
import subprocess
import time
import uuid
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import URLError

day = Path(__file__).resolve().parent
root = day.parents[2]
logs = day / "target"
apps = {
    8090: day / "daily-hands-on/BooksAPI/target/books-api-0.0.1-SNAPSHOT.jar",
    8091: root / "2.project/JFS-27-IT-Helpdesk/ticket-service/target/ticket-service-1.0-SNAPSHOT-boot.jar"
}
processes = {}
books = "http://127.0.0.1:8090/api/v1/books"
tickets = "http://127.0.0.1:8091/api/v1/tickets"


def call(url, method="GET", body=None):
    payload = json.dumps(body).encode() if body is not None else None
    request = Request(url, data=payload, method=method,
                      headers={"Content-Type": "application/json", "Accept": "application/json"})
    with urlopen(request, timeout=15) as response:
        return json.load(response)


def start(round_number):
    for port, jar in apps.items():
        with socket.socket() as sock:
            sock.bind(("127.0.0.1", port))
        with (logs / f"app-{port}-{round_number}.log").open("w") as log:
            processes[port] = subprocess.Popen(
                ["java", "-jar", str(jar), f"--server.port={port}"],
                stdout=log, stderr=subprocess.STDOUT)
    for port, proc in processes.items():
        for _ in range(180):
            if proc.poll() is not None:
                raise RuntimeError(f"Startup failed. Inspect target/app-{port}-{round_number}.log")
            try:
                if call(f"http://127.0.0.1:{port}/actuator/health")["status"] == "UP":
                    break
            except (URLError, TimeoutError):
                pass
            time.sleep(0.5)
        else:
            raise TimeoutError(f"Health check failed on {port}")
    return [p.pid for p in processes.values()]


def stop():
    for proc in processes.values():
        if proc.poll() is None:
            proc.terminate()
        proc.wait(timeout=20)
    processes.clear()


def verify():
    logs.mkdir(exist_ok=True)
    if not all(os.environ.get(key) for key in ("DAY32_USER", "DAY32_PASSWORD")):
        raise RuntimeError("Supply the Day 32 database environment variables")
    if not all(jar.exists() for jar in apps.values()):
        raise RuntimeError("Package both applications first")
    tag = uuid.uuid4().hex[:8]
    before = start(1)
    book = call(books, "POST", dict(title="Java " + tag, author="Day32 " + tag, price=250))
    ticket = call(tickets, "POST", dict(title="WiFi " + tag, description="Offline",
                  category="Network", priority="HIGH", createdBy="Sam"))
    book_url = books + "/" + str(book["id"])
    ticket_url = tickets + "/" + str(ticket["ticketId"])
    ticket = call(ticket_url, "PATCH", dict(status="IN_PROGRESS"))
    comment = call(ticket_url + "/comments", "POST", dict(author="Sam", content="Checking " + tag))
    stop()
    after = start(2)
    assert call(book_url) == book
    assert book in call(books + "?author=" + tag.upper())
    assert call(ticket_url) == ticket
    assert comment in call(ticket_url + "/comments")
    assert call("http://127.0.0.1:8091/api/tickets/summary")["storageType"] == "JPA"
    print("Day 32 | MySQL + Flyway | application restart verification")
    print("Books API      8090   PID", before[0], "->", after[0])
    print("Ticket service 8091   PID", before[1], "->", after[1])
    print("PASS  Book", book["id"], book["title"], "and case-insensitive author query")
    print("PASS  Ticket", ticket["ticketId"], ticket["title"], ticket["status"])
    print("PASS  Public comment", comment["commentId"], comment["content"])
    print("PASS  Same IDs and contents retrieved after both JVMs restarted")


if __name__ == "__main__":
    try:
        verify()
    finally:
        stop()
