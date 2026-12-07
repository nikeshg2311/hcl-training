-- Day 19: CRUD Operations
-- Project: JFS-27 IT Helpdesk
-- Project-Specific Queries

USE jfs27_it_helpdesk;

-- ============================================
-- PART 1: READING AND FILTERING RECORDS
-- ============================================

-- Q1. Display all tickets

SELECT *
FROM ticket;


-- Q2. Display unresolved tickets

SELECT ticket_id, title, priority, status
FROM ticket
WHERE status IN ('OPEN', 'IN_PROGRESS');


-- Q3. Display high-priority unresolved tickets

SELECT ticket_id, title, priority, status
FROM ticket
WHERE priority IN ('HIGH', 'CRITICAL')
AND status IN ('OPEN', 'IN_PROGRESS');


-- Q4. Display the latest 5 tickets

SELECT ticket_id, title, status, created_at
FROM ticket
ORDER BY created_at DESC, ticket_id DESC
LIMIT 5;


-- Q5. Search published knowledge-base articles

SELECT article_id, title, status
FROM kb_article
WHERE title LIKE '%Network%'
AND status = 'PUBLISHED';


-- Q6. Display active agent assignments

SELECT assignment_id, ticket_id, agent_id
FROM assignment
WHERE unassigned_at IS NULL;


-- Q7. Display recorded SLA breaches

SELECT event_id, ticket_id, event_type,
       due_at, occurred_at
FROM sla_event
WHERE breached = TRUE;


-- Q8. Display public comments for ticket 1

SELECT comment_id, ticket_id, content
FROM comment
WHERE ticket_id = 1
AND is_internal = FALSE;


-- Q9. Display positive customer feedback

SELECT ticket_id, rating, feedback
FROM csat
WHERE rating BETWEEN 4 AND 5
ORDER BY rating DESC;


-- Q10. Count tickets by status

SELECT status, COUNT(*) AS total_tickets
FROM ticket
GROUP BY status;


-- ============================================
-- PART 2: CREATE, UPDATE AND DELETE
-- ============================================

START TRANSACTION;


-- Q11. Create a temporary support ticket

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description,
 priority, status)
VALUES
(1001, 201, 1, 1, 1,
 'Test Wi-Fi Connectivity Issue',
 'Employee unable to connect to office Wi-Fi.',
 'HIGH', 'OPEN');

SELECT ticket_id, title, priority, status
FROM ticket
WHERE ticket_id = 1001;


-- Q12. Assign an agent to the ticket

INSERT INTO assignment
(assignment_id, ticket_id, agent_id)
VALUES
(1001, 1001, 101);

SELECT *
FROM assignment
WHERE ticket_id = 1001;


-- Q13. Update the ticket status

UPDATE ticket
SET status = 'IN_PROGRESS'
WHERE ticket_id = 1001;

SELECT ticket_id, title, status
FROM ticket
WHERE ticket_id = 1001;


-- Q14. Delete temporary assignment and ticket

DELETE FROM assignment
WHERE assignment_id = 1001;

DELETE FROM ticket
WHERE ticket_id = 1001;

SELECT *
FROM ticket
WHERE ticket_id = 1001;


-- Q15. Roll back all temporary operations

ROLLBACK;


-- ============================================
-- PART 3: SAFE UPDATE DEMONSTRATION
-- ============================================

START TRANSACTION;

-- Check original ticket priority

SELECT ticket_id, title, priority
FROM ticket
WHERE ticket_id = 21;

-- Temporarily change priority

UPDATE ticket
SET priority = 'CRITICAL'
WHERE ticket_id = 21;

-- Verify modified priority

SELECT ticket_id, title, priority
FROM ticket
WHERE ticket_id = 21;

-- Restore original priority

ROLLBACK;

-- Verify restored priority

SELECT ticket_id, title, priority
FROM ticket
WHERE ticket_id = 21;


-- ============================================
-- PART 4: FINAL VERIFICATION
-- ============================================

SELECT
    (SELECT COUNT(*) FROM ticket)
        AS total_tickets,

    (SELECT COUNT(*) FROM assignment)
        AS total_assignments,

    (SELECT COUNT(*) FROM ticket
     WHERE ticket_id = 1001)
        AS temporary_ticket_count;