-- ============================================================
--  Crowdfunding Platform - database schema (MySQL)
-- ------------------------------------------------------------
--  Run this ONCE to create the database and tables:
--      mysql -u root -p < sql/schema.sql
--
--  The default admin account and settings are created automatically
--  by the application on first start (with a HASHED password).
--
--  See docs/DATABASE_DESIGN.md for the entity-relationship diagram
--  and a description of every table.
-- ============================================================

CREATE DATABASE IF NOT EXISTS crowdfund;
USE crowdfund;

-- Drop in the right order (children before parents).
DROP TABLE IF EXISTS campaign_updates;
DROP TABLE IF EXISTS contributions;
DROP TABLE IF EXISTS campaigns;
DROP TABLE IF EXISTS activity_log;
DROP TABLE IF EXISTS settings;
DROP TABLE IF EXISTS users;

-- ------------------------------------------------------------
-- users: one row per account. Email is unique and is the login.
-- ------------------------------------------------------------
CREATE TABLE users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,          -- PBKDF2 hash, never plain text
    role     VARCHAR(20)  NOT NULL           -- Admin / Creator / Contributor
);

-- ------------------------------------------------------------
-- campaigns: a fundraising campaign created by a Creator.
-- Money uses DECIMAL(12,2) - exact, unlike a floating point type.
-- ------------------------------------------------------------
CREATE TABLE campaigns (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(150)  NOT NULL,
    description   VARCHAR(500)  NOT NULL,
    goal_amount   DECIMAL(12,2) NOT NULL,
    raised_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    creator_email VARCHAR(150)  NOT NULL,
    status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING'   -- PENDING / APPROVED / REJECTED
);

-- ------------------------------------------------------------
-- contributions: one row per payment made to a campaign.
-- campaign_id is a FOREIGN KEY, so a contribution can never point
-- at a campaign that does not exist.
-- ------------------------------------------------------------
CREATE TABLE contributions (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    campaign_id       INT           NOT NULL,
    contributor_email VARCHAR(150)  NOT NULL,
    amount            DECIMAL(12,2) NOT NULL,
    contrib_date      VARCHAR(20)   NOT NULL,
    CONSTRAINT fk_contribution_campaign
        FOREIGN KEY (campaign_id) REFERENCES campaigns(id)
);

-- ------------------------------------------------------------
-- campaign_updates: progress messages a Creator posts.
-- ------------------------------------------------------------
CREATE TABLE campaign_updates (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    campaign_id INT          NOT NULL,
    message     VARCHAR(500) NOT NULL,
    CONSTRAINT fk_update_campaign
        FOREIGN KEY (campaign_id) REFERENCES campaigns(id)
);

-- ------------------------------------------------------------
-- settings: simple key/value system settings.
-- ------------------------------------------------------------
CREATE TABLE settings (
    setting_key   VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(200)
);

-- ------------------------------------------------------------
-- activity_log: an audit trail of what happened on the platform.
-- ------------------------------------------------------------
CREATE TABLE activity_log (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(300) NOT NULL
);

-- ------------------------------------------------------------
-- Indexes on the columns that are filtered or joined most often.
-- ------------------------------------------------------------
CREATE INDEX idx_campaigns_creator          ON campaigns (creator_email);
CREATE INDEX idx_campaigns_status           ON campaigns (status);
CREATE INDEX idx_contributions_campaign     ON contributions (campaign_id);
CREATE INDEX idx_contributions_contributor  ON contributions (contributor_email);
