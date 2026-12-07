-- Day 19: CRUD Operations
-- Project: JFS-27 IT Helpdesk
-- Database Schema

CREATE DATABASE IF NOT EXISTS jfs27_it_helpdesk;

USE jfs27_it_helpdesk;


-- ============================================
-- 1. APP USER
-- ============================================

CREATE TABLE IF NOT EXISTS app_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_user_role
        CHECK (role IN ('ADMIN', 'AGENT', 'TEAM_LEAD', 'EMPLOYEE'))
);


-- ============================================
-- 2. CATEGORY
-- ============================================

CREATE TABLE IF NOT EXISTS category (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);


-- ============================================
-- 3. SUPPORT GROUP
-- ============================================

CREATE TABLE IF NOT EXISTS support_group (
    group_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    group_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);


-- ============================================
-- 4. SLA POLICY
-- ============================================

CREATE TABLE IF NOT EXISTS sla_policy (
    policy_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    policy_name VARCHAR(100) NOT NULL UNIQUE,
    response_minutes INT NOT NULL,
    resolution_minutes INT NOT NULL,

    CONSTRAINT chk_sla_minutes
        CHECK (
            response_minutes > 0
            AND resolution_minutes >= response_minutes
        )
);


-- ============================================
-- 5. SUPPORT GROUP MEMBER
-- ============================================

CREATE TABLE IF NOT EXISTS support_group_member (
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (group_id, user_id),

    CONSTRAINT fk_member_group
        FOREIGN KEY (group_id)
        REFERENCES support_group(group_id),

    CONSTRAINT fk_member_user
        FOREIGN KEY (user_id)
        REFERENCES app_user(user_id)
);


-- ============================================
-- 6. TICKET
-- ============================================

CREATE TABLE IF NOT EXISTS ticket (
    ticket_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    requester_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    policy_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    closed_at DATETIME,

    CONSTRAINT chk_ticket_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),

    CONSTRAINT chk_ticket_status
        CHECK (status IN (
            'OPEN',
            'IN_PROGRESS',
            'RESOLVED',
            'CLOSED'
        )),

    CONSTRAINT fk_ticket_requester
        FOREIGN KEY (requester_id)
        REFERENCES app_user(user_id),

    CONSTRAINT fk_ticket_category
        FOREIGN KEY (category_id)
        REFERENCES category(category_id),

    CONSTRAINT fk_ticket_group
        FOREIGN KEY (group_id)
        REFERENCES support_group(group_id),

    CONSTRAINT fk_ticket_policy
        FOREIGN KEY (policy_id)
        REFERENCES sla_policy(policy_id)
);


-- ============================================
-- 7. ASSIGNMENT
-- ============================================

CREATE TABLE IF NOT EXISTS assignment (
    assignment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    unassigned_at DATETIME,

    CONSTRAINT fk_assignment_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(ticket_id),

    CONSTRAINT fk_assignment_agent
        FOREIGN KEY (agent_id)
        REFERENCES app_user(user_id),

    CONSTRAINT chk_assignment_time
        CHECK (
            unassigned_at IS NULL
            OR unassigned_at >= assigned_at
        )
);


-- ============================================
-- 8. COMMENT
-- ============================================

CREATE TABLE IF NOT EXISTS comment (
    comment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comment_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(ticket_id),

    CONSTRAINT fk_comment_author
        FOREIGN KEY (author_id)
        REFERENCES app_user(user_id)
);


-- ============================================
-- 9. SLA EVENT
-- ============================================

CREATE TABLE IF NOT EXISTS sla_event (
    event_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    event_type VARCHAR(20) NOT NULL,
    due_at DATETIME NOT NULL,
    occurred_at DATETIME,
    breached BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT chk_sla_event_type
        CHECK (event_type IN ('RESPONSE', 'RESOLUTION')),

    CONSTRAINT fk_sla_event_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(ticket_id)
);


-- ============================================
-- 10. KB ARTICLE
-- ============================================

CREATE TABLE IF NOT EXISTS kb_article (
    article_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    author_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_article_status
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),

    CONSTRAINT fk_article_author
        FOREIGN KEY (author_id)
        REFERENCES app_user(user_id)
);


-- ============================================
-- 11. TICKET KB ARTICLE
-- ============================================

CREATE TABLE IF NOT EXISTS ticket_kb_article (
    ticket_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    linked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (ticket_id, article_id),

    CONSTRAINT fk_ticket_kb_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(ticket_id),

    CONSTRAINT fk_ticket_kb_article
        FOREIGN KEY (article_id)
        REFERENCES kb_article(article_id)
);


-- ============================================
-- 12. CSAT
-- ============================================

CREATE TABLE IF NOT EXISTS csat (
    csat_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL UNIQUE,
    rating INT NOT NULL,
    feedback TEXT,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_csat_rating
        CHECK (rating BETWEEN 1 AND 5),

    CONSTRAINT fk_csat_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket(ticket_id)
);