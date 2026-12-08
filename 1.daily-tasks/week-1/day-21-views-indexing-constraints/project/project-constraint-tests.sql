-- Day 21: JFS-27 Project Constraint Testing
-- Execute each negative test individually.
-- Expected error code: 3819

USE jfs27_it_helpdesk;


-- Test 1: Blank user name

INSERT INTO app_user
(user_id, name, email, password_hash, role)
VALUES
(9001, '', 'test9001@example.com',
 'DEMO_HASH', 'EMPLOYEE');


-- Test 2: Invalid email format

INSERT INTO app_user
(user_id, name, email, password_hash, role)
VALUES
(9002, 'Test User', 'invalid-email',
 'DEMO_HASH', 'EMPLOYEE');


-- Test 3: Blank ticket title

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description)
VALUES
(9001, 201, 1, 1, 1, '',
 'Test ticket description');


-- Test 4: Blank ticket description

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description)
VALUES
(9002, 201, 1, 1, 1,
 'Test Ticket', '');


-- Test 5: Invalid ticket closure time

INSERT INTO ticket
(ticket_id, requester_id, category_id,
 group_id, policy_id, title, description,
 created_at, closed_at, status)
VALUES
(9003, 201, 1, 1, 1,
 'Test Ticket', 'Test description',
 '2026-12-08 10:00:00',
 '2026-12-08 09:00:00', 'CLOSED');


-- Test 6: Blank category name

INSERT INTO category
(category_id, category_name)
VALUES
(9001, '');


-- Test 7: Blank support group name

INSERT INTO support_group
(group_id, group_name)
VALUES
(9001, '');


-- Test 8: Blank knowledge base article title

INSERT INTO kb_article
(article_id, author_id, title, content)
VALUES
(9001, 101, '', 'Test article content');


-- Test 9: Blank comment

INSERT INTO comment
(comment_id, ticket_id, author_id, content)
VALUES
(9001, 1, 101, '');