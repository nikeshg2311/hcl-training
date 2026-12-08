-- Day 21: Views, Indexing and Constraints
-- Project: JFS-27 IT Helpdesk

USE jfs27_it_helpdesk;

-- View 1: Complete ticket details

CREATE OR REPLACE VIEW vw_ticket_details AS
SELECT
    t.ticket_id,
    t.title,
    u.name AS requester_name,
    c.category_name,
    sg.group_name AS support_group,
    sp.policy_name AS sla_policy,
    t.priority,
    t.status,
    t.created_at,
    t.closed_at
FROM ticket t
INNER JOIN app_user u
    ON t.requester_id = u.user_id
INNER JOIN category c
    ON t.category_id = c.category_id
INNER JOIN support_group sg
    ON t.group_id = sg.group_id
INNER JOIN sla_policy sp
    ON t.policy_id = sp.policy_id;


-- Display ticket details

SELECT *
FROM vw_ticket_details
ORDER BY ticket_id;


-- Validate view row count

SELECT
    (SELECT COUNT(*) FROM ticket) AS original_count,
    (SELECT COUNT(*) FROM vw_ticket_details) AS view_count,
    CASE
        WHEN (SELECT COUNT(*) FROM ticket) =
             (SELECT COUNT(*) FROM vw_ticket_details)
        THEN 'PASS'
        ELSE 'FAIL'
    END AS result;

-- View 2: Agent workload

CREATE OR REPLACE VIEW vw_agent_workload AS
SELECT
    u.user_id AS agent_id,
    u.name AS agent_name,

    COUNT(DISTINCT a.ticket_id) AS total_tickets,

    COUNT(DISTINCT CASE
        WHEN t.status IN ('RESOLVED', 'CLOSED')
        THEN t.ticket_id
    END) AS completed_tickets,

    COUNT(DISTINCT CASE
        WHEN a.unassigned_at IS NULL
        AND t.status IN ('OPEN', 'IN_PROGRESS')
        THEN t.ticket_id
    END) AS active_tickets

FROM app_user u

LEFT JOIN assignment a
    ON u.user_id = a.agent_id

LEFT JOIN ticket t
    ON a.ticket_id = t.ticket_id

WHERE u.role = 'AGENT'

GROUP BY u.user_id, u.name;


-- Display agent workload

SELECT *
FROM vw_agent_workload
ORDER BY agent_id;


-- Validate agent workload

SELECT
    COUNT(*) AS total_agents,
    SUM(total_tickets) AS total_handled,
    SUM(completed_tickets) AS total_completed,
    SUM(active_tickets) AS total_active
FROM vw_agent_workload;

-- View 3: SLA monitoring

CREATE OR REPLACE VIEW vw_sla_monitoring AS
SELECT
    g.group_id,
    g.group_name,

    COUNT(DISTINCT t.ticket_id) AS total_tickets,

    COUNT(s.event_id) AS total_sla_events,

    SUM(CASE
        WHEN s.occurred_at IS NOT NULL
        THEN 1 ELSE 0
    END) AS completed_events,

    SUM(CASE
        WHEN s.event_id IS NOT NULL
        AND s.occurred_at IS NULL
        THEN 1 ELSE 0
    END) AS pending_events,

    SUM(CASE
        WHEN s.breached = TRUE
        THEN 1 ELSE 0
    END) AS breached_events,

    ROUND(
        100.0 * SUM(CASE
            WHEN s.occurred_at IS NOT NULL
            AND s.breached = FALSE
            THEN 1 ELSE 0
        END)
        / NULLIF(SUM(CASE
            WHEN s.occurred_at IS NOT NULL
            THEN 1 ELSE 0
        END), 0),
        2
    ) AS compliance_percentage

FROM support_group g

LEFT JOIN ticket t
    ON g.group_id = t.group_id

LEFT JOIN sla_event s
    ON t.ticket_id = s.ticket_id

GROUP BY g.group_id, g.group_name;


-- Display SLA monitoring report

SELECT *
FROM vw_sla_monitoring
ORDER BY group_id;


-- Validate SLA monitoring view

SELECT
    COUNT(*) AS total_groups,
    SUM(total_tickets) AS total_tickets,
    SUM(total_sla_events) AS total_events,
    SUM(completed_events) AS completed,
    SUM(pending_events) AS pending,
    SUM(breached_events) AS breached
FROM vw_sla_monitoring;

-- Final project view validation

SELECT
    'Ticket Details' AS view_name,
    COUNT(*) AS actual_rows,
    40 AS expected_rows,
    CASE WHEN COUNT(*) = 40
        THEN 'PASS' ELSE 'FAIL'
    END AS result
FROM vw_ticket_details

UNION ALL

SELECT
    'Agent Workload',
    COUNT(*),
    20,
    CASE WHEN COUNT(*) = 20
        THEN 'PASS' ELSE 'FAIL'
    END
FROM vw_agent_workload

UNION ALL

SELECT
    'SLA Monitoring',
    COUNT(*),
    20,
    CASE WHEN COUNT(*) = 20
        THEN 'PASS' ELSE 'FAIL'
    END
FROM vw_sla_monitoring;