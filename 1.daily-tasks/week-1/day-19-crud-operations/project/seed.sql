-- Day 19: CRUD Operations
-- Project: JFS-27 IT Helpdesk
-- Sample Data

USE jfs27_it_helpdesk;

START TRANSACTION;

-- ============================================
-- 1. CATEGORY - 20 RECORDS
-- ============================================

INSERT INTO category
(category_id, category_name, description)
VALUES
(1, 'Network', 'Network connectivity issues'),
(2, 'Hardware', 'Computer hardware problems'),
(3, 'Software', 'Software installation issues'),
(4, 'Email', 'Email access and delivery issues'),
(5, 'Password Reset', 'Password recovery requests'),
(6, 'VPN', 'Remote connectivity problems'),
(7, 'Printer', 'Printer and scanner issues'),
(8, 'Database', 'Database access problems'),
(9, 'Security', 'Information security incidents'),
(10, 'Operating System', 'Operating system problems'),
(11, 'Cloud Services', 'Cloud application issues'),
(12, 'Access Management', 'User access requests'),
(13, 'Mobile Devices', 'Mobile device support'),
(14, 'Storage', 'Storage capacity problems'),
(15, 'Backup', 'Backup and recovery issues'),
(16, 'Application', 'Business application errors'),
(17, 'Performance', 'System performance issues'),
(18, 'Video Conference', 'Meeting application issues'),
(19, 'Licensing', 'Software license requests'),
(20, 'IT Assets', 'IT asset management requests');


-- ============================================
-- 2. SUPPORT GROUP - 20 RECORDS
-- ============================================

INSERT INTO support_group
(group_id, group_name, description)
VALUES
(1, 'Network Support', 'Network troubleshooting'),
(2, 'Hardware Support', 'Hardware maintenance'),
(3, 'Software Support', 'Software troubleshooting'),
(4, 'Email Support', 'Email administration'),
(5, 'Identity Support', 'Password management'),
(6, 'VPN Support', 'Remote access support'),
(7, 'Printer Support', 'Printing services'),
(8, 'Database Support', 'Database administration'),
(9, 'Security Support', 'Security operations'),
(10, 'OS Support', 'Operating system maintenance'),
(11, 'Cloud Support', 'Cloud service management'),
(12, 'Access Support', 'Access administration'),
(13, 'Mobile Support', 'Mobile device management'),
(14, 'Storage Support', 'Storage administration'),
(15, 'Backup Support', 'Backup management'),
(16, 'Application Support', 'Application maintenance'),
(17, 'Performance Support', 'Performance optimization'),
(18, 'Conference Support', 'Meeting application support'),
(19, 'License Support', 'License management'),
(20, 'Asset Support', 'IT asset administration');


-- ============================================
-- 3. SLA POLICY - 20 RECORDS
-- ============================================

INSERT INTO sla_policy
(policy_id, policy_name, response_minutes,
 resolution_minutes)
VALUES
(1, 'Network SLA', 30, 240),
(2, 'Hardware SLA', 60, 480),
(3, 'Software SLA', 60, 360),
(4, 'Email SLA', 30, 180),
(5, 'Password SLA', 15, 60),
(6, 'VPN SLA', 30, 120),
(7, 'Printer SLA', 60, 240),
(8, 'Database SLA', 15, 120),
(9, 'Security SLA', 10, 60),
(10, 'OS SLA', 60, 480),
(11, 'Cloud SLA', 30, 240),
(12, 'Access SLA', 30, 120),
(13, 'Mobile SLA', 60, 360),
(14, 'Storage SLA', 30, 180),
(15, 'Backup SLA', 30, 240),
(16, 'Application SLA', 30, 240),
(17, 'Performance SLA', 60, 360),
(18, 'Conference SLA', 15, 120),
(19, 'License SLA', 120, 720),
(20, 'Asset SLA', 120, 1440);


-- ============================================
-- 4. APP USER - 42 RECORDS
-- ============================================

-- Administrator and Team Lead
-- Password values are non-functional test placeholders.

INSERT INTO app_user
(user_id, name, email, password_hash, role, active)
VALUES
(1, 'System Admin', 'admin@example.com',
 'DEMO_NOT_A_REAL_HASH', 'ADMIN', TRUE),

(2, 'Team Lead', 'lead@example.com',
 'DEMO_NOT_A_REAL_HASH', 'TEAM_LEAD', TRUE);


-- Generate 20 Agents: IDs 101 to 120

INSERT INTO app_user
(user_id, name, email, password_hash, role, active)

SELECT
    category_id + 100,
    CONCAT(category_name, ' Agent'),
    CONCAT('agent', category_id, '@example.com'),
    'DEMO_NOT_A_REAL_HASH',
    'AGENT',
    TRUE
FROM category;


-- Generate 20 Employees: IDs 201 to 220

INSERT INTO app_user
(user_id, name, email, password_hash, role, active)

SELECT
    category_id + 200,
    CONCAT('Employee ', category_id),
    CONCAT('employee', category_id, '@example.com'),
    'DEMO_NOT_A_REAL_HASH',
    'EMPLOYEE',
    TRUE
FROM category;


-- ============================================
-- 5. SUPPORT GROUP MEMBER - 20 RECORDS
-- ============================================

INSERT INTO support_group_member
(group_id, user_id, joined_at)

SELECT
    group_id,
    group_id + 100,
    '2026-12-01 09:00:00'
FROM support_group;


-- ============================================
-- 6. TICKET - 40 RECORDS
-- ============================================

-- First 20 tickets: CLOSED

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description,
 priority, status, created_at,
 updated_at, closed_at)

SELECT
    category_id,
    category_id + 200,
    category_id,
    category_id,
    category_id,
    CONCAT(category_name, ' issue'),
    CONCAT('Employee reported a ',
           category_name, ' problem'),
    CASE
        WHEN MOD(category_id, 4) = 0 THEN 'CRITICAL'
        WHEN MOD(category_id, 4) = 1 THEN 'HIGH'
        WHEN MOD(category_id, 4) = 2 THEN 'MEDIUM'
        ELSE 'LOW'
    END,
    'CLOSED',
    '2026-12-02 09:00:00',
    '2026-12-02 10:00:00',
    '2026-12-02 10:00:00'
FROM category;


-- Next 20 tickets: OPEN or IN_PROGRESS

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description,
 priority, status, created_at, updated_at)

SELECT
    category_id + 20,
    category_id + 200,
    category_id,
    category_id,
    category_id,
    CONCAT(category_name, ' support request'),
    CONCAT('Employee requires assistance with ',
           category_name),
    CASE
        WHEN MOD(category_id, 4) = 0 THEN 'CRITICAL'
        WHEN MOD(category_id, 4) = 1 THEN 'HIGH'
        WHEN MOD(category_id, 4) = 2 THEN 'MEDIUM'
        ELSE 'LOW'
    END,
    CASE
        WHEN MOD(category_id, 2) = 0 THEN 'OPEN'
        ELSE 'IN_PROGRESS'
    END,
    '2026-12-07 09:00:00',
    '2026-12-07 09:00:00'
FROM category;


-- ============================================
-- 7. ASSIGNMENT - 40 RECORDS
-- ============================================

INSERT INTO assignment
(assignment_id, ticket_id, agent_id,
 assigned_at, unassigned_at)

SELECT
    ticket_id,
    ticket_id,
    group_id + 100,
    created_at,
    closed_at
FROM ticket;


-- ============================================
-- 8. COMMENT - 40 RECORDS
-- ============================================

INSERT INTO comment
(comment_id, ticket_id, author_id,
 content, is_internal, created_at)

SELECT
    ticket_id,
    ticket_id,
    group_id + 100,
    CASE
        WHEN status = 'CLOSED'
        THEN 'Issue resolved successfully.'
        ELSE 'Ticket assigned for investigation.'
    END,
    CASE
        WHEN MOD(ticket_id, 3) = 0 THEN TRUE
        ELSE FALSE
    END,
    DATE_ADD(created_at, INTERVAL 5 MINUTE)
FROM ticket;


-- ============================================
-- 9. SLA EVENT - 80 RECORDS
-- ============================================

-- Response events: 40 records

INSERT INTO sla_event
(ticket_id, event_type, due_at,
 occurred_at, breached)

SELECT
    t.ticket_id,
    'RESPONSE',
    DATE_ADD(t.created_at,
             INTERVAL p.response_minutes MINUTE),
    DATE_ADD(t.created_at, INTERVAL 5 MINUTE),
    FALSE
FROM ticket t
JOIN sla_policy p
ON t.policy_id = p.policy_id;


-- Resolution events: 40 records

INSERT INTO sla_event
(ticket_id, event_type, due_at,
 occurred_at, breached)

SELECT
    t.ticket_id,
    'RESOLUTION',
    DATE_ADD(t.created_at,
             INTERVAL p.resolution_minutes MINUTE),
    t.closed_at,
    CASE
        WHEN t.closed_at IS NOT NULL
        AND t.closed_at >
            DATE_ADD(t.created_at,
                     INTERVAL p.resolution_minutes MINUTE)
        THEN TRUE
        ELSE FALSE
    END
FROM ticket t
JOIN sla_policy p
ON t.policy_id = p.policy_id;


-- ============================================
-- 10. KB ARTICLE - 20 RECORDS
-- ============================================

INSERT INTO kb_article
(article_id, author_id, title,
 content, status, created_at, updated_at)

SELECT
    category_id,
    category_id + 100,
    CONCAT(category_name, ' Troubleshooting Guide'),
    CONCAT('Identify the issue, verify settings, ',
           'review logs and troubleshoot ',
           category_name, ' problems.'),
    'PUBLISHED',
    '2026-12-01 10:00:00',
    '2026-12-01 10:00:00'
FROM category;


-- ============================================
-- 11. TICKET KB ARTICLE - 40 RECORDS
-- ============================================

INSERT INTO ticket_kb_article
(ticket_id, article_id, linked_at)

SELECT
    ticket_id,
    category_id,
    DATE_ADD(created_at, INTERVAL 5 MINUTE)
FROM ticket;


-- ============================================
-- 12. CSAT - 20 RECORDS
-- ============================================

INSERT INTO csat
(csat_id, ticket_id, rating,
 feedback, submitted_at)

SELECT
    ticket_id,
    ticket_id,
    3 + MOD(ticket_id, 3),
    CASE
        WHEN MOD(ticket_id, 3) = 0
        THEN 'Satisfactory service.'
        WHEN MOD(ticket_id, 3) = 1
        THEN 'Good technical support.'
        ELSE 'Excellent support experience.'
    END,
    DATE_ADD(closed_at, INTERVAL 30 MINUTE)
FROM ticket
WHERE status = 'CLOSED';

COMMIT;