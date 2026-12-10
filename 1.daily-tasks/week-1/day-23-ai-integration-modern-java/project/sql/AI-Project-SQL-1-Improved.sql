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
ORDER BY active_tickets DESC, sg.group_id ASC;