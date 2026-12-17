-- 1. User validation

ALTER TABLE app_user
ADD CONSTRAINT chk_user_name_not_blank
CHECK (TRIM(name) <> '');
ALTER TABLE app_user ADD CONSTRAINT chk_user_email_format
CHECK (email LIKE '%_@_%._%');


-- 2. Ticket validation

ALTER TABLE ticket
ADD CONSTRAINT chk_ticket_title_not_blank
CHECK (TRIM(title) <> '');
ALTER TABLE ticket ADD CONSTRAINT chk_ticket_description_not_blank
CHECK (TRIM(description) <> '');
ALTER TABLE ticket ADD CONSTRAINT chk_ticket_closure_time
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

ALTER TABLE `comment`
ADD CONSTRAINT chk_comment_content_not_blank
CHECK (TRIM(content) <> '');


CREATE INDEX idx_ticket_status_priority_date
ON ticket(status, priority, created_at);

CREATE INDEX idx_ticket_group_status_date
ON ticket(group_id, status, created_at);

CREATE INDEX idx_assignment_agent_active
ON assignment(agent_id, unassigned_at);
INSERT INTO support_group(group_name) VALUES ('Service Desk');
INSERT INTO sla_policy(policy_name, response_minutes, resolution_minutes)
VALUES ('Standard', 60, 240);
