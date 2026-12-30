import json
from pathlib import Path
from playwright.sync_api import sync_playwright

base = "http://127.0.0.1:18336"
folder = Path("1.daily-tasks/week-1/day-36-sprint-3-review/evidence")
with sync_playwright() as pw:
    browser = pw.chromium.launch()
    page = browser.new_page(viewport={"width": 1320, "height": 940})
    page.set_default_timeout(7000)
    page.goto(base + "/swagger-ui/index.html")
    page.locator(".opblock").first.wait_for()
    assert page.request.get(base+"/api/tickets/summary").json()["totalTickets"] == 0, "Start with an empty demo database"
    ops = page.locator(".opblock").evaluate_all("els => els.map(e=>e.id)")
    print(ops)
    page.screenshot(path=str(folder/"swagger.png"),full_page=True)
    results = []
    def run(name, code=200, params=None, body=None, shot=None):
        op = page.locator('.opblock[id$="-'+name+'"]')
        if "is-open" not in op.get_attribute("class"):
            op.locator(".opblock-summary-control").click()
        if op.locator(".try-out__btn").first.inner_text().strip()=="Try it out":
            op.locator(".try-out__btn").click()
        for k,v in (params or {}).items():
            op.locator('tr[data-param-name="'+k+'"] input').fill(str(v))
        if body:
            op.locator("textarea.body-param__text").fill(json.dumps(body))
        with page.expect_response(lambda r: r.url.startswith(base+"/api/")) as resp:
            op.locator("button.execute").click()
        r=resp.value
        print(name,r.status,r.url,flush=True)
        assert r.status==code,r.text()
        data = r.json() if "json" in r.headers["content-type"] else r.text()
        results.append(dict(operation=name,method=r.request.method,path=r.url[len(base):],request=body,status=r.status,response=data))
        op.locator(".live-responses-table").wait_for()
        if shot:
            page.wait_for_timeout(400)
            op.locator(".responses-wrapper").evaluate("(e)=>e.scrollIntoView()")
            page.screenshot(path=str(folder/shot))
        op.locator(".opblock-summary-control").click()
        return data
    run("welcome")
    run("getConfiguration")
    def create(title):
        return run("createTicket",201,body=dict(title=title,description="Offline",category="Network",priority="HIGH",createdBy="Sam"))["ticketId"]
    a,b=create("Router"),create("Switch")
    run("getAllTickets",params=dict(priority="HIGH",size=2))
    run("getTicketById",params=dict(id=a))
    run("addComment",201,dict(id=a),dict(author="Sam",content="Power restored"))
    assert run("getComments",params=dict(id=a))[0]["content"]=="Power restored"
    assert run("updateTicket",params=dict(id=a,version=0),body=dict(status="IN_PROGRESS"))["version"]==1
    def batch(v):
        return {"changes":[dict(id=a,version=1,update=dict(status="RESOLVED")),dict(id=b,version=v,update=dict(priority="LOW"))]}
    run("updateBatch",409,body=batch(1),shot="conflict.png")
    assert run("getTicketById",params=dict(id=a))["status"]=="IN_PROGRESS"
    saved=run("updateBatch",body=batch(0),shot="retry.png")
    assert saved[0]["version"]==2 and saved[1]["priority"]=="LOW"
    summary=run("getTicketSummary",shot="summary.png")
    assert summary["totalTickets"]==2 and summary["ticketsByStatus"]=={"RESOLVED":1,"OPEN":1}
    assert len(set(r["operation"] for r in results if r["status"]<300))==len(ops)==10
    (folder/"swagger-results.json").write_text(json.dumps(results,indent=2)+"\n",encoding="utf-8")
    browser.close()
