-- Day 20: Joins and Aggregations
-- JFS-27 IT Helpdesk Business Reports

USE jfs27_it_helpdesk;


-- R1: Ticket distribution by support group

SELECT
    sg.group_id,
    sg.group_name,
    COUNT(t.ticket_id) AS total_tickets,

    SUM(
        CASE
            WHEN t.status = 'OPEN'
            THEN 1 ELSE 0
        END
    ) AS open_tickets,

    SUM(
        CASE
            WHEN t.status = 'IN_PROGRESS'
            THEN 1 ELSE 0
        END
    ) AS in_progress_tickets,

    SUM(
        CASE
            WHEN t.status = 'RESOLVED'
            THEN 1 ELSE 0
        END
    ) AS resolved_tickets,

    SUM(
        CASE
            WHEN t.status = 'CLOSED'
            THEN 1 ELSE 0
        END
    ) AS closed_tickets

FROM support_group sg
LEFT JOIN ticket t
    ON sg.group_id = t.group_id
GROUP BY
    sg.group_id,
    sg.group_name
ORDER BY total_tickets DESC, sg.group_id;

-- R2: Agent performance report

SELECT
    u.user_id AS agent_id,
    u.name AS agent_name,

    COUNT(DISTINCT a.ticket_id)
        AS total_tickets_handled,

    COUNT(
        DISTINCT CASE
            WHEN t.status IN ('RESOLVED', 'CLOSED')
            THEN t.ticket_id
        END
    ) AS completed_tickets,

    COUNT(
        DISTINCT CASE
            WHEN a.unassigned_at IS NULL
                 AND t.status IN ('OPEN', 'IN_PROGRESS')
            THEN t.ticket_id
        END
    ) AS active_tickets

FROM app_user u
LEFT JOIN assignment a
    ON u.user_id = a.agent_id
LEFT JOIN ticket t
    ON a.ticket_id = t.ticket_id
WHERE u.role = 'AGENT'
GROUP BY
    u.user_id,
    u.name
ORDER BY completed_tickets DESC, u.user_id;

-- R3: SLA compliance report by support group

SELECT
    sg.group_id,
    sg.group_name,

    COUNT(DISTINCT t.ticket_id)
        AS total_tickets,

    COUNT(se.event_id)
        AS total_sla_events,

    SUM(
        CASE
            WHEN se.occurred_at IS NOT NULL
            THEN 1 ELSE 0
        END
    ) AS completed_events,

    SUM(
        CASE
            WHEN se.event_id IS NOT NULL
                 AND se.occurred_at IS NULL
            THEN 1 ELSE 0
        END
    ) AS pending_events,

    SUM(
        CASE
            WHEN se.breached = TRUE
            THEN 1 ELSE 0
        END
    ) AS breached_events,

    ROUND(
        100.0 * SUM(
            CASE
                WHEN se.occurred_at IS NOT NULL
                     AND se.breached = FALSE
                THEN 1 ELSE 0
            END
        ) /
        NULLIF(COUNT(se.occurred_at), 0),
        2
    ) AS compliance_percentage

FROM support_group sg
LEFT JOIN ticket t
    ON sg.group_id = t.group_id
LEFT JOIN sla_event se
    ON t.ticket_id = se.ticket_id
GROUP BY
    sg.group_id,
    sg.group_name
ORDER BY compliance_percentage ASC, sg.group_id;

-- R4: Customer satisfaction report
-- Display groups with average rating >= 4

SELECT
    sg.group_id,
    sg.group_name,

    COUNT(c.csat_id)
        AS total_feedback,

    ROUND(AVG(c.rating), 2)
        AS average_rating,

    MIN(c.rating)
        AS minimum_rating,

    MAX(c.rating)
        AS maximum_rating

FROM support_group sg
INNER JOIN ticket t
    ON sg.group_id = t.group_id
INNER JOIN csat c
    ON t.ticket_id = c.ticket_id
GROUP BY
    sg.group_id,
    sg.group_name
HAVING AVG(c.rating) >= 4
ORDER BY average_rating DESC, sg.group_id;

-- R5: High-priority unresolved tickets by group

SELECT
    sg.group_id,
    sg.group_name,

    COUNT(t.ticket_id)
        AS urgent_tickets,

    SUM(
        CASE
            WHEN t.priority = 'HIGH'
            THEN 1 ELSE 0
        END
    ) AS high_priority_tickets,

    SUM(
        CASE
            WHEN t.priority = 'CRITICAL'
            THEN 1 ELSE 0
        END
    ) AS critical_priority_tickets

FROM support_group sg
INNER JOIN ticket t
    ON sg.group_id = t.group_id
WHERE t.status IN ('OPEN', 'IN_PROGRESS')
    AND t.priority IN ('HIGH', 'CRITICAL')
GROUP BY
    sg.group_id,
    sg.group_name
HAVING COUNT(t.ticket_id) >= 1
ORDER BY
    critical_priority_tickets DESC,
    urgent_tickets DESC,
    sg.group_id;

-- ==========================================
-- Validation: JFS-27 Business Reports
-- ==========================================


-- V1: Verify support group ticket counts

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS original_ticket_count,

    SUM(total_tickets)
        AS reported_ticket_count,

    CASE
        WHEN SUM(total_tickets) =
             (SELECT COUNT(*) FROM ticket)
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM (
    SELECT
        sg.group_id,
        COUNT(t.ticket_id) AS total_tickets
    FROM support_group sg
    LEFT JOIN ticket t
        ON sg.group_id = t.group_id
    GROUP BY sg.group_id
) AS group_totals;


-- V2: Verify agent assignment counts

SELECT
    COUNT(a.assignment_id)
        AS total_assignments,

    COUNT(DISTINCT a.agent_id)
        AS unique_agents,

    COUNT(DISTINCT a.ticket_id)
        AS unique_assigned_tickets,

    COUNT(
        DISTINCT a.agent_id, a.ticket_id
    ) AS unique_agent_ticket_pairs,

    SUM(
        CASE
            WHEN a.unassigned_at IS NULL
                 AND t.status IN ('OPEN', 'IN_PROGRESS')
            THEN 1 ELSE 0
        END
    ) AS active_assignments

FROM assignment a
INNER JOIN app_user u
    ON a.agent_id = u.user_id
INNER JOIN ticket t
    ON a.ticket_id = t.ticket_id
WHERE u.role = 'AGENT';


-- V3: Verify SLA JOIN row multiplication

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS original_tickets,

    COUNT(t.ticket_id)
        AS joined_ticket_rows,

    COUNT(DISTINCT t.ticket_id)
        AS unique_tickets,

    COUNT(se.event_id)
        AS total_sla_events,

    COUNT(se.occurred_at)
        AS completed_events,

    SUM(
        CASE
            WHEN se.event_id IS NOT NULL
                 AND se.occurred_at IS NULL
            THEN 1 ELSE 0
        END
    ) AS pending_events,

    SUM(
        CASE
            WHEN se.breached = TRUE
            THEN 1 ELSE 0
        END
    ) AS breached_events

FROM ticket t
LEFT JOIN sla_event se
    ON t.ticket_id = se.ticket_id;


-- V4: Verify customer satisfaction records

SELECT
    COUNT(c.csat_id)
        AS total_feedback,

    COUNT(DISTINCT c.ticket_id)
        AS unique_feedback_tickets,

    ROUND(AVG(c.rating), 2)
        AS overall_average_rating,

    SUM(
        CASE
            WHEN c.rating >= 4
            THEN 1 ELSE 0
        END
    ) AS positive_feedback

FROM csat c
INNER JOIN ticket t
    ON c.ticket_id = t.ticket_id;


-- V5: Verify urgent ticket report totals

SELECT
    (
        SELECT COUNT(*)
        FROM ticket
        WHERE status IN ('OPEN', 'IN_PROGRESS')
          AND priority IN ('HIGH', 'CRITICAL')
    ) AS original_urgent_tickets,

    SUM(urgent_tickets)
        AS reported_urgent_tickets,

    CASE
        WHEN SUM(urgent_tickets) = (
            SELECT COUNT(*)
            FROM ticket
            WHERE status IN ('OPEN', 'IN_PROGRESS')
              AND priority IN ('HIGH', 'CRITICAL')
        )
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM (
    SELECT
        sg.group_id,
        COUNT(t.ticket_id) AS urgent_tickets
    FROM support_group sg
    INNER JOIN ticket t
        ON sg.group_id = t.group_id
    WHERE t.status IN ('OPEN', 'IN_PROGRESS')
      AND t.priority IN ('HIGH', 'CRITICAL')
    GROUP BY sg.group_id
) AS urgent_group_totals;