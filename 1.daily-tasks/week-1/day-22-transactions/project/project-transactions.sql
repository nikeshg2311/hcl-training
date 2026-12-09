-- Day 22: Transactions
-- JFS-27 IT Helpdesk
-- Ticket reassignment transaction demonstration

USE jfs27_it_helpdesk;

-- ==========================================
-- SECTION 1: Baseline verification
-- ==========================================

SELECT
    t.ticket_id,
    t.status,
    t.group_id,
    a.assignment_id,
    a.agent_id,
    a.assigned_at,
    a.unassigned_at
FROM ticket t
JOIN assignment a
    ON t.ticket_id = a.ticket_id
WHERE t.ticket_id = 21;

-- Verify replacement agent eligibility

SELECT user_id, name, role, active
FROM app_user
WHERE user_id = 102;

-- Verify existing group memberships

SELECT *
FROM support_group_member
WHERE group_id = 1;

-- Verify baseline counts

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS total_tickets,
    (SELECT COUNT(*) FROM assignment)
        AS total_assignments,
    (SELECT COUNT(*) FROM assignment
     WHERE unassigned_at IS NULL)
        AS active_assignments,
    (SELECT COUNT(*) FROM support_group_member)
        AS total_group_members;

-- ==========================================
-- SECTION 2: Temporary test data preparation
-- ==========================================

START TRANSACTION;

-- Temporarily add Agent 102 to Group 1

INSERT INTO support_group_member
    (group_id, user_id, joined_at)
VALUES
    (1, 102, NOW());

COMMIT;

-- Verify eligible agents in Group 1

SELECT
    m.group_id,
    u.user_id AS agent_id,
    u.name AS agent_name,
    u.role,
    u.active
FROM support_group_member m
JOIN app_user u
    ON m.user_id = u.user_id
WHERE m.group_id = 1
    AND u.role = 'AGENT'
    AND u.active = TRUE
ORDER BY u.user_id;

-- Verify temporary membership count

SELECT COUNT(*) AS total_group_members
FROM support_group_member;

-- ==========================================
-- SECTION 3: Successful ticket reassignment
-- ==========================================

START TRANSACTION;

-- Lock the ticket to prevent concurrent reassignment

SELECT ticket_id, status, group_id
FROM ticket
WHERE ticket_id = 21
FOR UPDATE;

-- Lock and verify the current active assignment

SELECT assignment_id, agent_id, assigned_at
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL
FOR UPDATE;

-- Verify replacement agent eligibility

SELECT u.user_id, u.name, u.role, u.active
FROM app_user u
JOIN support_group_member m
    ON u.user_id = m.user_id
WHERE u.user_id = 102
    AND m.group_id = 1
    AND u.role = 'AGENT'
    AND u.active = TRUE
FOR UPDATE;

-- Use the same timestamp for both operations

SET @reassignment_time = NOW();

-- Close the existing assignment

UPDATE assignment
SET unassigned_at = @reassignment_time
WHERE assignment_id = 21
    AND ticket_id = 21
    AND agent_id = 101
    AND unassigned_at IS NULL;

SELECT ROW_COUNT() AS closed_assignments;

-- Create a new active assignment

INSERT INTO assignment
    (ticket_id, agent_id, assigned_at, unassigned_at)
VALUES
    (21, 102, @reassignment_time, NULL);

-- Store the new assignment ID for later cleanup

SET @new_assignment_id = LAST_INSERT_ID();

SELECT @new_assignment_id AS new_assignment_id;

-- Verify assignment history before committing

SELECT
    assignment_id,
    ticket_id,
    agent_id,
    assigned_at,
    unassigned_at,
    CASE
        WHEN unassigned_at IS NULL THEN 'ACTIVE'
        ELSE 'INACTIVE'
    END AS assignment_status
FROM assignment
WHERE ticket_id = 21
ORDER BY assignment_id;

-- Verify that exactly one active assignment exists

SELECT
    COUNT(*) AS active_assignments,
    MAX(agent_id) AS active_agent_id,
    CASE
        WHEN COUNT(*) = 1
             AND MAX(agent_id) = 102
        THEN 'PASS'
        ELSE 'FAIL'
    END AS reassignment_status
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL;

-- Execute COMMIT only after verification returns PASS

COMMIT;


-- Verify committed assignment history

SELECT
    assignment_id,
    ticket_id,
    agent_id,
    assigned_at,
    unassigned_at,
    CASE
        WHEN unassigned_at IS NULL THEN 'ACTIVE'
        ELSE 'INACTIVE'
    END AS assignment_status
FROM assignment
WHERE ticket_id = 21
ORDER BY assignment_id;

SELECT
    COUNT(*) AS active_assignments,
    MAX(agent_id) AS active_agent_id,
    CASE
        WHEN COUNT(*) = 1
             AND MAX(agent_id) = 102
        THEN 'PASS'
        ELSE 'FAIL'
    END AS reassignment_status
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL;
    
-- ==========================================
-- SECTION 4: Forced failure and rollback
-- ==========================================

-- Verify that the invalid agent does not exist

SELECT COUNT(*) AS invalid_agent_exists
FROM app_user
WHERE user_id = 99999;

-- Start the reassignment transaction

START TRANSACTION;

-- Lock the ticket

SELECT ticket_id, status, group_id
FROM ticket
WHERE ticket_id = 21
FOR UPDATE;

-- Lock the current active assignment

SELECT assignment_id, agent_id, assigned_at
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL
FOR UPDATE;

-- Temporarily close the current assignment

UPDATE assignment
SET unassigned_at = NOW()
WHERE assignment_id = @new_assignment_id
    AND ticket_id = 21
    AND agent_id = 102
    AND unassigned_at IS NULL;

SELECT ROW_COUNT() AS closed_assignments;

-- Verify temporary state

SELECT COUNT(*) AS active_assignments
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL;

-- Intentionally insert an invalid agent

INSERT INTO assignment
    (ticket_id, agent_id, assigned_at, unassigned_at)
VALUES
    (21, 99999, NOW(), NULL);

-- Undo the incomplete reassignment

ROLLBACK;

-- Verify that the original assignment is restored

SELECT
    assignment_id,
    ticket_id,
    agent_id,
    unassigned_at
FROM assignment
WHERE ticket_id = 21
ORDER BY assignment_id;

-- Validate rollback consistency

SELECT
    COUNT(*) AS active_assignments,
    MAX(agent_id) AS active_agent_id,
    MAX(assignment_id) AS active_assignment_id,
    CASE
        WHEN COUNT(*) = 1
            AND MAX(agent_id) = 102
            AND MAX(assignment_id) = @new_assignment_id
        THEN 'PASS'
        ELSE 'FAIL'
    END AS rollback_status
FROM assignment
WHERE ticket_id = 21
    AND unassigned_at IS NULL;
    
-- ==========================================
-- SECTION 5: Restore original database state
-- ==========================================

START TRANSACTION;

-- Lock the ticket before restoring

SELECT ticket_id, status, group_id
FROM ticket
WHERE ticket_id = 21
FOR UPDATE;

-- Remove the temporary assignment

DELETE FROM assignment
WHERE assignment_id = @new_assignment_id
    AND ticket_id = 21
    AND agent_id = 102;

SELECT ROW_COUNT() AS deleted_assignments;

-- Restore the original assignment

UPDATE assignment
SET unassigned_at = NULL
WHERE assignment_id = 21
    AND ticket_id = 21
    AND agent_id = 101;

SELECT ROW_COUNT() AS restored_assignments;

-- Remove the temporary group membership

DELETE FROM support_group_member
WHERE group_id = 1
    AND user_id = 102;

SELECT ROW_COUNT() AS deleted_memberships;

-- Verify the restored database

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS total_tickets,

    (SELECT COUNT(*) FROM assignment)
        AS total_assignments,

    (SELECT COUNT(*) FROM assignment
     WHERE unassigned_at IS NULL)
        AS active_assignments,

    (SELECT COUNT(*) FROM support_group_member)
        AS total_group_members;

-- Verify original ticket assignment

SELECT assignment_id, ticket_id,
       agent_id, unassigned_at
FROM assignment
WHERE ticket_id = 21;

-- Permanently save the restored database state

COMMIT;


-- Final project database integrity verification

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS total_tickets,

    (SELECT COUNT(*) FROM assignment)
        AS total_assignments,

    (SELECT COUNT(*) FROM assignment
     WHERE unassigned_at IS NULL)
        AS active_assignments,

    (SELECT COUNT(*) FROM support_group_member)
        AS total_group_members,

    CASE
        WHEN (SELECT COUNT(*) FROM ticket) = 40
        AND (SELECT COUNT(*) FROM assignment) = 40
        AND (SELECT COUNT(*) FROM assignment
             WHERE unassigned_at IS NULL) = 20
        AND (SELECT COUNT(*) FROM support_group_member) = 20
        AND (SELECT COUNT(*) FROM assignment
             WHERE ticket_id = 21) = 1
        AND (SELECT COUNT(*) FROM assignment
             WHERE assignment_id = 21
             AND ticket_id = 21
             AND agent_id = 101
             AND unassigned_at IS NULL) = 1
        AND (SELECT COUNT(*) FROM support_group_member
             WHERE group_id = 1 AND user_id = 102) = 0
        THEN 'PASS'
        ELSE 'FAIL'
    END AS integrity_status;