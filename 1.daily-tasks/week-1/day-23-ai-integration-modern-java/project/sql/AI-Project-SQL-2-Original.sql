WITH ticket_counts AS (
    SELECT
        t.group_id,
        COUNT(t.ticket_id) AS total_tickets
    FROM jfs27_it_helpdesk.ticket AS t
    GROUP BY t.group_id
),
sla_counts AS (
    SELECT
        t.group_id,
        COUNT(e.event_id) AS total_sla_events,
        SUM(CASE WHEN e.occurred_at IS NOT NULL THEN 1 ELSE 0 END) AS completed_events,
        SUM(CASE WHEN e.occurred_at IS NULL THEN 1 ELSE 0 END) AS pending_events,
        SUM(CASE WHEN e.breached = 1 THEN 1 ELSE 0 END) AS breached_events,
        SUM(CASE WHEN e.occurred_at IS NOT NULL AND e.breached = 0 THEN 1 ELSE 0 END)
            AS completed_non_breached_events
    FROM jfs27_it_helpdesk.ticket AS t
    JOIN jfs27_it_helpdesk.sla_event AS e
        ON e.ticket_id = t.ticket_id
    GROUP BY t.group_id
)
SELECT
    sg.group_id,
    sg.group_name,
    COALESCE(tc.total_tickets, 0) AS total_tickets,
    COALESCE(sc.total_sla_events, 0) AS total_sla_events,
    COALESCE(sc.completed_events, 0) AS completed_events,
    COALESCE(sc.pending_events, 0) AS pending_events,
    COALESCE(sc.breached_events, 0) AS breached_events,
    CASE
        WHEN COALESCE(sc.completed_events, 0) = 0 THEN NULL
        ELSE ROUND(
            100.0 * sc.completed_non_breached_events / sc.completed_events,
            2
        )
    END AS sla_compliance_percentage
FROM jfs27_it_helpdesk.support_group AS sg
LEFT JOIN ticket_counts AS tc
    ON tc.group_id = sg.group_id
LEFT JOIN sla_counts AS sc
    ON sc.group_id = sg.group_id
ORDER BY sg.group_id ASC;