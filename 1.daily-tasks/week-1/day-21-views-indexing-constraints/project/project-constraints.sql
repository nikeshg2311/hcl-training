-- Day 21: Views, Indexing and Constraints
-- Project: JFS-27 IT Helpdesk
-- Prerequisite: Day 19 project schema and seed data
-- Execute this migration only once.

USE jfs27_it_helpdesk;

-- 1. User validation

ALTER TABLE app_user
ADD CONSTRAINT chk_user_name_not_blank
CHECK (TRIM(name) <> ''),
ADD CONSTRAINT chk_user_email_format
CHECK (email LIKE '%_@_%._%');


-- 2. Ticket validation

ALTER TABLE ticket
ADD CONSTRAINT chk_ticket_title_not_blank
CHECK (TRIM(title) <> ''),
ADD CONSTRAINT chk_ticket_description_not_blank
CHECK (TRIM(description) <> ''),
ADD CONSTRAINT chk_ticket_closure_time
CHECK (closed_at IS NULL OR closed_at >= created_at);


-- 3. Category validation

ALTER TABLE category
ADD CONSTRAINT chk_category_name_not_blank
CHECK (TRIM(category_name) <> '');


-- 4. Support group validation

ALTER TABLE support_group
ADD CONSTRAINT chk_group_name_not_blank
CHECK (TRIM(group_name) <> '');


-- 5. Knowledge base validation

ALTER TABLE kb_article
ADD CONSTRAINT chk_article_title_not_blank
CHECK (TRIM(title) <> '');


-- 6. Comment validation

ALTER TABLE comment
ADD CONSTRAINT chk_comment_content_not_blank
CHECK (TRIM(content) <> '');


-- 7. Verify CHECK constraints

SELECT
    tc.TABLE_NAME,
    tc.CONSTRAINT_NAME,
    cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
JOIN information_schema.CHECK_CONSTRAINTS cc
    ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA
    AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME
WHERE tc.TABLE_SCHEMA = 'jfs27_it_helpdesk'
    AND tc.CONSTRAINT_TYPE = 'CHECK'
ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME;


-- 8. Verify total constraints

SELECT
    CONSTRAINT_TYPE,
    COUNT(*) AS total_constraints
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'jfs27_it_helpdesk'
GROUP BY CONSTRAINT_TYPE;