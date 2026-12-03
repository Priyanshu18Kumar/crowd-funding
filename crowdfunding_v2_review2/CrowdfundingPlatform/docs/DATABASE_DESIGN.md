# Database Design

This document describes the database used by CrowdFund: the tables, their
columns, the relationships between them, and the design decisions.

The schema lives in `sql/schema.sql` (for MySQL). The application also creates
the same tables automatically at start-up (`DatabaseInitializer`), so it runs
with the embedded H2 database without any manual setup.

## Entity-Relationship diagram

```mermaid
erDiagram
    USERS ||--o{ CAMPAIGNS : "creates (by email)"
    USERS ||--o{ CONTRIBUTIONS : "makes (by email)"
    CAMPAIGNS ||--o{ CONTRIBUTIONS : "receives"
    CAMPAIGNS ||--o{ CAMPAIGN_UPDATES : "has"

    USERS {
        int id PK
        varchar name
        varchar email UK
        varchar password
        varchar role
    }
    CAMPAIGNS {
        int id PK
        varchar title
        varchar description
        decimal goal_amount
        decimal raised_amount
        varchar creator_email FK
        varchar status
    }
    CONTRIBUTIONS {
        int id PK
        int campaign_id FK
        varchar contributor_email FK
        decimal amount
        varchar contrib_date
    }
    CAMPAIGN_UPDATES {
        int id PK
        int campaign_id FK
        varchar message
    }
    SETTINGS {
        varchar setting_key PK
        varchar setting_value
    }
    ACTIVITY_LOG {
        int id PK
        varchar message
    }
```

A text version, in case the diagram above does not render:

```
USERS (id PK, name, email UNIQUE, password, role)
   │ 1
   │        creates by email
   │ N
CAMPAIGNS (id PK, title, description, goal_amount, raised_amount,
           creator_email, status)
   │ 1                         │ 1
   │                           │
   │ N receives                │ N has
   │                           │
CONTRIBUTIONS (id PK,        CAMPAIGN_UPDATES (id PK,
  campaign_id FK,              campaign_id FK,
  contributor_email,           message)
  amount, contrib_date)

SETTINGS (setting_key PK, setting_value)
ACTIVITY_LOG (id PK, message)
```

## Tables

### `users`
One row per account. `email` is unique and is used to log in.

| Column | Type | Constraints | Notes |
|---|---|---|---|
| id | INT | PK, auto-increment | |
| name | VARCHAR(100) | NOT NULL | |
| email | VARCHAR(150) | NOT NULL, UNIQUE | login id |
| password | VARCHAR(200) | NOT NULL | **PBKDF2 hash**, never plain text |
| role | VARCHAR(20) | NOT NULL | Admin / Creator / Contributor |

### `campaigns`
A fundraising campaign created by a Creator.

| Column | Type | Constraints | Notes |
|---|---|---|---|
| id | INT | PK, auto-increment | |
| title | VARCHAR(150) | NOT NULL | |
| description | VARCHAR(500) | NOT NULL | |
| goal_amount | DECIMAL(12,2) | NOT NULL | target amount |
| raised_amount | DECIMAL(12,2) | NOT NULL, default 0 | updated on each contribution |
| creator_email | VARCHAR(150) | NOT NULL | the Creator's email |
| status | VARCHAR(20) | NOT NULL, default 'PENDING' | PENDING / APPROVED / REJECTED |

### `contributions`
One row per payment made to a campaign.

| Column | Type | Constraints | Notes |
|---|---|---|---|
| id | INT | PK, auto-increment | |
| campaign_id | INT | NOT NULL, **FK → campaigns(id)** | |
| contributor_email | VARCHAR(150) | NOT NULL | the Contributor's email |
| amount | DECIMAL(12,2) | NOT NULL | |
| contrib_date | VARCHAR(20) | NOT NULL | ISO date |

### `campaign_updates`
Progress messages a Creator posts.

| Column | Type | Constraints |
|---|---|---|
| id | INT | PK, auto-increment |
| campaign_id | INT | NOT NULL, **FK → campaigns(id)** |
| message | VARCHAR(500) | NOT NULL |

### `settings`
Simple key/value system settings.

| Column | Type | Constraints |
|---|---|---|
| setting_key | VARCHAR(100) | PK |
| setting_value | VARCHAR(200) | |

### `activity_log`
An audit trail of what happened on the platform.

| Column | Type | Constraints |
|---|---|---|
| id | INT | PK, auto-increment |
| message | VARCHAR(300) | NOT NULL |

## Relationships

- **users → campaigns** (1 to many): a Creator owns many campaigns. Linked by
  `campaigns.creator_email` = `users.email`.
- **campaigns → contributions** (1 to many): a campaign receives many
  contributions. Enforced with a real foreign key on `contributions.campaign_id`.
- **campaigns → campaign_updates** (1 to many): a campaign has many updates.
  Enforced with a foreign key.
- **users → contributions** (1 to many): a Contributor makes many contributions.
  Linked by `contributions.contributor_email` = `users.email`.

## Indexes

| Index | Table | Column(s) | Why |
|---|---|---|---|
| idx_campaigns_creator | campaigns | creator_email | "my campaigns" queries |
| idx_campaigns_status | campaigns | status | listing approved campaigns |
| idx_contributions_campaign | contributions | campaign_id | totals per campaign |
| idx_contributions_contributor | contributions | contributor_email | a user's history |

## Design decisions

- **Money is `DECIMAL(12,2)`, and `BigDecimal` in Java.** Floating point
  (`DOUBLE`) can produce rounding errors like 0.1 + 0.2 = 0.30000000000000004.
  Decimal types are exact, which is essential for money.
- **Passwords are hashed, not stored.** The `password` column holds a PBKDF2
  hash with a random salt, so even someone reading the table cannot see the
  real password.
- **Foreign keys protect consistency.** A contribution cannot reference a
  campaign that does not exist.
- **Transactions keep totals correct.** Adding a contribution and increasing
  `campaigns.raised_amount` happen in one transaction (see
  `ContributionService`), so the two numbers can never disagree.
- **Normalisation.** Each fact is stored once: a campaign's title lives only in
  `campaigns`, and contributions point to it by `campaign_id` rather than
  copying the title. (The model also keeps a copy of the title for display, but
  the database itself is normalised.)
- **Portability.** The DDL avoids database-specific features so the same design
  runs on both MySQL and the embedded H2 database.
