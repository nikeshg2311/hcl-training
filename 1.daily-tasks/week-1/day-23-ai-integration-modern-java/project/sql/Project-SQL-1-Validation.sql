WITH workload_report AS (
    SELECT
        sg.group_id,
        sg.group_name,
        COUNT(t.ticket_id) AS total_tickets,

        SUM(CASE WHEN t.status = 'OPEN'
            THEN 1 ELSE 0 END) AS open_tickets,

        SUM(CASE WHEN t.status = 'IN_PROGRESS'
            THEN 1 ELSE 0 END) AS in_progress_tickets,

        SUM(CASE WHEN t.status = 'RESOLVED'
            THEN 1 ELSE 0 END) AS resolved_tickets,

        SUM(CASE WHEN t.status = 'CLOSED'
            THEN 1 ELSE 0 END) AS closed_tickets,

        SUM(CASE WHEN t.status IN ('OPEN', 'IN_PROGRESS')
            THEN 1 ELSE 0 END) AS active_tickets

    FROM jfs27_it_helpdesk.support_group AS sg
    LEFT JOIN jfs27_it_helpdesk.ticket AS t
        ON t.group_id = sg.group_id

    GROUP BY sg.group_id, sg.group_name
)

SELECT
    COUNT(*) AS report_rows,
    COUNT(DISTINCT group_id) AS unique_groups,
    SUM(total_tickets) AS total_tickets,
    SUM(open_tickets) AS open_tickets,
    SUM(in_progress_tickets) AS in_progress_tickets,
    SUM(resolved_tickets) AS resolved_tickets,
    SUM(closed_tickets) AS closed_tickets,
    SUM(active_tickets) AS active_tickets,

    CASE
        WHEN COUNT(*) = 20
        AND COUNT(DISTINCT group_id) = 20
        AND SUM(total_tickets) = 40
        AND SUM(open_tickets) = 10
        AND SUM(in_progress_tickets) = 10
        AND SUM(resolved_tickets) = 0
        AND SUM(closed_tickets) = 20
        AND SUM(active_tickets) = 20
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_result

FROM workload_report;