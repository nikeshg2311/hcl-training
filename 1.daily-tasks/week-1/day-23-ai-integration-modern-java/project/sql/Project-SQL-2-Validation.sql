-- DAY 23: AI Integration - Modern Java and SQL
-- JFS-27 IT Helpdesk
-- Project SQL 2: SLA Compliance Report Validation

-- Execute sections individually.
-- Run original and improved SLA reports where instructed.
-- Never COMMIT temporary test changes.
-- If any test fails, execute ROLLBACK immediately.

USE jfs27_it_helpdesk;


-- =============================================
-- SECTION 1: BASELINE DATA VALIDATION
-- =============================================

SELECT
    COUNT(*) AS total_sla_events,
    COUNT(DISTINCT ticket_id) AS unique_tickets,

    SUM(CASE WHEN occurred_at IS NOT NULL
        THEN 1 ELSE 0 END) AS completed_events,

    SUM(CASE WHEN occurred_at IS NULL
        THEN 1 ELSE 0 END) AS pending_events,

    SUM(CASE WHEN breached = 1
        THEN 1 ELSE 0 END) AS breached_events

FROM sla_event;

-- Expected:
-- Total events: 80
-- Unique tickets: 40
-- Completed events: 60
-- Pending events: 20
-- Breached events: 0


-- =============================================
-- SECTION 2: SCHEMA VALIDATION
-- =============================================

DESCRIBE support_group;
DESCRIBE ticket;
DESCRIBE sla_event;

SELECT TABLE_NAME, ENGINE
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'jfs27_it_helpdesk'
AND TABLE_NAME IN (
    'support_group',
    'ticket',
    'sla_event'
);

-- Expected storage engine: InnoDB


-- =============================================
-- SECTION 3: INDEPENDENT GROUP VALIDATION
-- =============================================

SELECT
    sg.group_id,
    sg.group_name,
    t.ticket_id,
    e.event_id,
    e.event_type,
    e.due_at,
    e.occurred_at,
    e.breached

FROM support_group AS sg

JOIN ticket AS t
    ON t.group_id = sg.group_id

JOIN sla_event AS e
    ON e.ticket_id = t.ticket_id

WHERE sg.group_id = 1
ORDER BY e.event_id;

-- Expected Network Support:
-- Tickets: 2
-- SLA events: 4
-- Completed: 3
-- Pending: 1
-- Breached: 0
-- Compliance: 100.00%


-- =============================================
-- SECTION 4: COMPLETED BREACH TEST
-- =============================================

START TRANSACTION;

UPDATE sla_event
SET breached = 1
WHERE event_id = 1;

SELECT event_id, ticket_id, occurred_at, breached
FROM sla_event
WHERE event_id = 1;

-- Execute original and improved SLA reports
-- before executing ROLLBACK.
--
-- Expected Network Support:
-- Completed events: 3
-- Pending events: 1
-- Breached events: 1
-- Compliance: 66.67%
--
-- Original AI query: PASS
-- Improved query: PASS

ROLLBACK;

SELECT event_id, breached
FROM sla_event
WHERE event_id = 1;

-- Expected breached: 0


-- =============================================
-- SECTION 5: PENDING BREACH TEST
-- =============================================

START TRANSACTION;

UPDATE sla_event
SET breached = 1
WHERE event_id = 65;

SELECT event_id, ticket_id, occurred_at, breached
FROM sla_event
WHERE event_id = 65;

-- Execute original and improved SLA reports
-- before executing ROLLBACK.
--
-- Expected Network Support:
-- Completed events: 3
-- Pending events: 1
-- Breached events: 1
-- Compliance: 100.00%
--
-- Pending breaches must not reduce
-- completed-event compliance.
--
-- Original AI query: PASS
-- Improved query: PASS

ROLLBACK;

SELECT event_id, occurred_at, breached
FROM sla_event
WHERE event_id = 65;

-- Expected occurred_at: NULL
-- Expected breached: 0


-- =============================================
-- SECTION 6: ZERO COMPLETED EVENTS TEST
-- =============================================

START TRANSACTION;

UPDATE sla_event
SET occurred_at = NULL
WHERE event_id IN (1, 2, 64);

SELECT event_id, ticket_id, occurred_at, breached
FROM sla_event
WHERE event_id IN (1, 2, 64, 65)
ORDER BY event_id;

-- Execute original and improved SLA reports
-- before executing ROLLBACK.
--
-- Expected Network Support:
-- Total events: 4
-- Completed events: 0
-- Pending events: 4
-- Breached events: 0
-- Compliance: NULL
--
-- Original AI query: PASS
-- Improved query: PASS

ROLLBACK;

SELECT event_id, ticket_id, occurred_at, breached
FROM sla_event
WHERE event_id IN (1, 2, 64, 65)
ORDER BY event_id;

-- Original completion timestamps restored.


-- =============================================
-- SECTION 7: FINAL CONSOLIDATED VALIDATION
-- =============================================

WITH sla_report AS (
    SELECT
        sg.group_id,

        COUNT(DISTINCT t.ticket_id)
            AS total_tickets,

        COUNT(e.event_id)
            AS total_sla_events,

        SUM(CASE WHEN e.occurred_at IS NOT NULL
            THEN 1 ELSE 0 END)
            AS completed_events,

        SUM(CASE WHEN e.event_id IS NOT NULL
            AND e.occurred_at IS NULL
            THEN 1 ELSE 0 END)
            AS pending_events,

        SUM(CASE WHEN e.breached = 1
            THEN 1 ELSE 0 END)
            AS breached_events,

        ROUND(
            100.0 * SUM(
                CASE WHEN e.occurred_at IS NOT NULL
                AND e.breached = 0
                THEN 1 ELSE 0 END
            ) / NULLIF(
                COUNT(e.occurred_at), 0
            ), 2
        ) AS compliance_percentage

    FROM support_group AS sg

    LEFT JOIN ticket AS t
        ON t.group_id = sg.group_id

    LEFT JOIN sla_event AS e
        ON e.ticket_id = t.ticket_id

    GROUP BY sg.group_id
)

SELECT
    COUNT(*) AS report_rows,
    COUNT(DISTINCT group_id) AS unique_groups,
    SUM(total_tickets) AS total_tickets,
    SUM(total_sla_events) AS total_sla_events,
    SUM(completed_events) AS completed_events,
    SUM(pending_events) AS pending_events,
    SUM(breached_events) AS breached_events,
    MIN(compliance_percentage) AS min_compliance,
    MAX(compliance_percentage) AS max_compliance,

    CASE
        WHEN COUNT(*) = 20
        AND COUNT(DISTINCT group_id) = 20
        AND SUM(total_tickets) = 40
        AND SUM(total_sla_events) = 80
        AND SUM(completed_events) = 60
        AND SUM(pending_events) = 20
        AND SUM(breached_events) = 0
        AND COUNT(compliance_percentage) = 20
        AND MIN(compliance_percentage) = 100
        AND MAX(compliance_percentage) = 100
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_result

FROM sla_report;


-- =============================================
-- FINAL OBSERVATIONS
-- =============================================

-- Original AI query passed all tested scenarios.
-- Improved query replaces the CASE-based division
-- guard with NULLIF() for better readability.
--
-- Improvement type: Code simplification.
-- No functional defect identified in original SQL.
--
-- All temporary test changes were rolled back.
-- Original SLA counts and metrics verified.
-- Final consolidated validation: PASS.
--
-- Compliance uses stored breach flags and completed
-- events, not live overdue or business-hour calculations.