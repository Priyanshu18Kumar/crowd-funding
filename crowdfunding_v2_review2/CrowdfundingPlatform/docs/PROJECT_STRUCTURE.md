# Project Structure

CrowdFund is a **hybrid** application: a Swing desktop GUI and a servlet web
portal, both running from one program and sharing one database.

## The big picture

```
                    ┌──────────────────────────┐
                    │   Shared model + db +    │
                    │   service (JDBC, DAOs)   │
                    └───────────┬──────────────┘
                                │
              ┌─────────────────┴─────────────────┐
              │                                   │
      ┌───────▼────────┐                 ┌────────▼─────────┐
      │  Swing desktop │                 │  Servlet web     │
      │  GUI (ui/)     │                 │  portal (web/)   │
      └────────────────┘                 └──────────────────┘
```

Both front ends call the same `service` and `db` classes, so a campaign created
in the desktop app is instantly visible in the web portal, and the other way
round.

## How it starts

`com.crowdfund.Main` does four things:

1. `DatabaseInitializer.ensureSchema()` — creates the tables and the default
   admin if they are missing.
2. Starts the background `ActivityLogger` thread.
3. Starts the **embedded Tomcat** web server on a daemon thread
   (`WebApp.start(port)`), serving the servlets at http://localhost:8080/.
4. Opens the **Swing** login window on the event-dispatch thread.

## Packages

| Package | Responsibility |
|---|---|
| `com.crowdfund.model` | Data classes: `User` (abstract) + `Admin`, `Creator`, `Contributor`, plus `Campaign` and `Contribution` (money as `BigDecimal`). |
| `com.crowdfund.db` | Database layer: `DBConnection`, generic `DAO<T>`, `UserDAO`, `CampaignDAO`, `ContributionDAO`, `SettingsDAO`, `ActivityLogDAO`, `DatabaseInitializer`. |
| `com.crowdfund.service` | Business logic: `PasswordUtil` (PBKDF2 hashing), `Validator`, `ContributionService` (transaction), `UserFactory`, `ActivityLogger`, `CampaignMonitor` (Swing live totals). |
| `com.crowdfund.exception` | `DataAccessException`, `ValidationException`. |
| `com.crowdfund.ui` | The **Swing** front end: `LoginFrame`, `RegisterDialog`, `AdminFrame`, `CreatorFrame`, `ContributorFrame`, `UiUtil`. |
| `com.crowdfund.web` | The **web** front end: servlets, `AuthFilter`, `StartupListener`, `WebApp`. |
| `com.crowdfund.tests` | `TestRunner`, the automated test suite. |

## The Swing layer

| Class | Role |
|---|---|
| `LoginFrame` | Login window; opens the right dashboard for the role. |
| `RegisterDialog` | Creates a Creator/Contributor account (hashed password). |
| `AdminFrame` | Tabs: users, campaigns, settings, activity. |
| `CreatorFrame` | Tabs: create campaign, my campaigns, post update, analytics. |
| `ContributorFrame` | Tabs: browse, contribute, history, updates, profile. |
| `UiUtil` | Shared dialogs and input parsing. |

A `CampaignMonitor` background thread refreshes the platform totals in each
window's status bar every few seconds.

## The web layer

| Class | Role |
|---|---|
| `WebApp` | Starts embedded Tomcat and registers every servlet, the filter and the listener. |
| `LoginServlet` / `RegisterServlet` / `LogoutServlet` | Web login and registration. |
| `AdminServlet` / `CreatorServlet` / `ContributorServlet` | The three web dashboards. |
| `CampaignApiServlet` | `GET /api/campaigns` returns JSON for the live progress bars. |
| `AuthFilter` | Checks the session and role before the dashboards. |
| `StartupListener` | Prepares the database and starts the logger on web start-up. |

The web pages are JSPs in `webapp/`, styled by a responsive `css/style.css`.

## A request, end to end (web)

1. The browser posts to `/contributor` with `action=contribute`.
2. `AuthFilter` confirms the user is logged in and is a Contributor.
3. `ContributorServlet` validates the amount with `Validator`.
4. `ContributionService` opens one connection, starts a transaction, inserts the
   contribution and adds to the campaign total, then commits (or rolls back).
5. The servlet redirects back to `/contributor`, which loads fresh data and
   forwards to `contributor.jsp`.

## Design choices worth pointing out

- **Two front ends, one core.** Swing and servlets share the model/db/service
  layers, so there is no duplicated business logic.
- **Interfaces and generics.** `DAO<T>` is a generic interface implemented by
  three DAOs.
- **Inheritance and polymorphism.** `User` is abstract; its subclasses override
  `getRole()` and `getDashboardTitle()`.
- **Transactions.** Contributions are written atomically.
- **Hashed passwords.** PBKDF2 with a random salt.

## Folder layout

```
CrowdfundingPlatform/
├── src/com/crowdfund/
│   ├── Main.java    (starts Swing + web)
│   ├── model/ db/ service/ exception/
│   ├── ui/          (Swing screens)
│   ├── web/         (servlets, filter, listener, launcher)
│   └── tests/       (TestRunner)
├── webapp/          (JSP pages, css, WEB-INF/web.xml)
├── lib/             (Tomcat embed, JSP, JDBC drivers)
├── sql/schema.sql
├── docs/            (this file + DATABASE_DESIGN.md)
└── README.md
```
