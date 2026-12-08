-- Day 21: Views, Indexing and Constraints
-- Project: JFS-27 IT Helpdesk
-- Indexing and Query Optimization

USE jfs27_it_helpdesk;


-- SECTION 1: EXPLAIN before indexing

-- Query 1: Filter tickets by status and priority

EXPLAIN
SELECT *
FROM ticket
WHERE status = 'OPEN'
AND priority = 'CRITICAL'
ORDER BY created_at DESC;


-- Query 2: Support group dashboard

EXPLAIN
SELECT *
FROM ticket
WHERE group_id = 1
AND status = 'IN_PROGRESS'
ORDER BY created_at DESC;


-- Query 3: Active agent assignments

EXPLAIN
SELECT *
FROM assignment
WHERE agent_id = 101
AND unassigned_at IS NULL;


-- SECTION 2: Create composite indexes

CREATE INDEX idx_ticket_status_priority_date
ON ticket(status, priority, created_at);

CREATE INDEX idx_ticket_group_status_date
ON ticket(group_id, status, created_at);

CREATE INDEX idx_assignment_agent_active
ON assignment(agent_id, unassigned_at);


-- SECTION 3: EXPLAIN after indexing

-- Query 1

EXPLAIN
SELECT *
FROM ticket
WHERE status = 'OPEN'
AND priority = 'CRITICAL'
ORDER BY created_at DESC;


-- Query 2

EXPLAIN
SELECT *
FROM ticket
WHERE group_id = 1
AND status = 'IN_PROGRESS'
ORDER BY created_at DESC;


-- Query 3

EXPLAIN
SELECT *
FROM assignment
WHERE agent_id = 101
AND unassigned_at IS NULL;


-- SECTION 4: Verify indexes

SHOW INDEX FROM ticket;

SHOW INDEX FROM assignment;

-- Create composite indexes

CREATE INDEX idx_ticket_status_priority_date
ON ticket(status, priority, created_at);

CREATE INDEX idx_ticket_group_status_date
ON ticket(group_id, status, created_at);

CREATE INDEX idx_assignment_agent_active
ON assignment(agent_id, unassigned_at);

-- EXPLAIN after creating composite indexes

-- Query 1: Urgent open tickets

EXPLAIN
SELECT *
FROM ticket
WHERE status = 'OPEN'
AND priority = 'CRITICAL'
ORDER BY created_at DESC;


-- Query 2: Support group dashboard

EXPLAIN
SELECT *
FROM ticket
WHERE group_id = 1
AND status = 'IN_PROGRESS'
ORDER BY created_at DESC;


-- Query 3: Active agent assignments

EXPLAIN
SELECT *
FROM assignment
WHERE agent_id = 101
AND unassigned_at IS NULL;

-- Verify newly created composite indexes

SELECT
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX,
    INDEX_TYPE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'jfs27_it_helpdesk'
AND INDEX_NAME IN (
    'idx_ticket_status_priority_date',
    'idx_ticket_group_status_date',
    'idx_assignment_agent_active'
)
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;