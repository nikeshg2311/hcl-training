"""Read the Day 33 checks from Maven Surefire after packaging both applications."""
from pathlib import Path
from xml.etree import ElementTree

day = Path(__file__).resolve().parent
project = day.parents[2] / "2.project/JFS-27-IT-Helpdesk/ticket-service"
apps = [day / "daily-hands-on/BooksAPI", project]


def report(folder):
    reports = folder / "target/surefire-reports"
    path, = reports.glob("TEST-*.Day33Tests.xml")
    suite = ElementTree.parse(path).getroot()
    checks = {case.get("name") for case in suite.findall("testcase")}
    if len(checks) != 3 or any(int(suite.get(k)) for k in ("errors", "failures", "skipped")):
        raise SystemExit(f"Check failed or incomplete. See {path}")
    lines = [line for output in suite.iter("system-out") for line in (output.text or "").splitlines()
             if line.startswith(("Books |", "Tickets |"))]
    if len(lines) != 4:
        raise SystemExit(f"Missing SQL or transaction output in {path}")
    return sorted(lines, key=lambda line: "rows=" not in line)


results = [report(folder) for folder in apps]
print("Day 33 | Spring Data JPA | Hibernate statistics and transactions (H2)")
for lines in results:
    for line in lines:
        print("PASS", line)
