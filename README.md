# Online Crowdfunding Platform — Swing GUI + Servlet Web Portal

A hybrid Java application for the crowdfunding platform. It keeps the original
**Swing desktop GUI** and adds a **servlet web portal**, both running from one
program and sharing one database.

| Criterion | Marks |
|---|---|
| Servlet Implementation | 10 |
| Code Quality & Execution | 5 |
| Innovation / Extra Effort | 2 |

It also covers **Review 2** (project structure, database design, database
connectivity, and UI/UX: aesthetics and responsiveness) and every comment from
the previous review.

## What this version adds

**Servlets alongside the GUI**
- The desktop app is unchanged as the main interface; the servlet layer runs on
  an **embedded Tomcat** started by `Main`, at http://localhost:8080/.
- 7 servlets, a role-checking **Filter**, a `ServletContextListener`, JSP views
  and a JSON API — all sharing the same DAOs as the Swing app.

**Reviewer feedback from the previous submission**

| Comment | How it was addressed |
|---|---|
| JDBC transaction management for contributions | `ContributionService` runs the insert and the total update in **one transaction** (`setAutoCommit(false)` → `commit` / `rollback`) — used by **both** the Swing and web layers |
| BigDecimal instead of double | `Campaign` and `Contribution` use **`BigDecimal`**; the database uses **`DECIMAL(12,2)`** |
| Stronger password security | **PBKDF2 + random salt** (`PasswordUtil`); the Swing login and the web login both verify hashes |
| Input validation | A central **`Validator`** used by both front ends |
| Automated testing | **`TestRunner`** (19 checks) |
| Exception handling / config / packaging / docs | Custom exceptions, error pages, system-property DB config, embedded server, this documentation |

**Review 2 focus**
- **UI/UX — aesthetics:** the web portal uses a consistent design system; the
  Swing app uses the system look-and-feel with a uniform font.
- **UI/UX — responsiveness:** the web portal adapts at **720px** and **480px**
  (columns stack, tables scroll, buttons go full width).
- **Project structure:** see `docs/PROJECT_STRUCTURE.md`.
- **Database design:** keys, foreign keys, indexes and an ER diagram in
  `docs/DATABASE_DESIGN.md`.
- **Database connectivity:** one `DBConnection`, schema created on start-up.

## Documentation

- `docs/PROJECT_STRUCTURE.md` — the hybrid architecture and both front ends.
- `docs/DATABASE_DESIGN.md` — ER diagram, every table, relationships, indexes.

## Requirements

- **Java JDK 17 or newer**
- No Tomcat install needed (embedded).
- A database: the built-in **H2** (no setup) or **MySQL**.

## Running it

Run **`com.crowdfund.Main`** (in IntelliJ: open the project, mark `src` as a
Sources Root, add the `lib` folder as a library, then run `Main`).

That opens:

- the **Swing desktop window** (log in with `admin@crowd.com` / `admin123`), and
- the **web portal** at **http://localhost:8080/** (same login).

### Choosing the database (VM options)

- **No setup (embedded H2):**
  `-Ddb.url=jdbc:h2:file:./crowdfund-db;MODE=MySQL -Ddb.user=sa -Ddb.password=`
- **MySQL:**
  `-Ddb.user=root -Ddb.password=YOURPASSWORD`
  (after creating the database with `sql/schema.sql`)

### Web-only mode

To run just the servlet portal (no Swing window):

```bash
java -cp "out:lib/*" com.crowdfund.web.WebApp
```

## Running from a terminal

```bash
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" -Ddb.url="jdbc:h2:file:./crowdfund-db;MODE=MySQL" -Ddb.user=sa -Ddb.password= com.crowdfund.Main
```

## Packaging (building a runnable jar)

```bash
./build.sh        # Windows: build.bat
java -jar CrowdFund.jar
```

`build.sh` / `build.bat` compile the sources and package them into
`CrowdFund.jar`, using `manifest.mf` (which sets `Main-Class` to
`com.crowdfund.Main` and lists the jars in `lib/`). Run the jar from the project
folder so it can find the `webapp/` pages.

## Running the automated tests

```bash
java -cp "out:lib/*" -Ddb.url="jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1" -Ddb.user=sa -Ddb.password= com.crowdfund.tests.TestRunner
```

Covers password hashing, input validation, BigDecimal handling, and transaction
rollback.

## What each role can do

- **Admin** - manage users, approve/reject campaigns, edit settings, view activity.
- **Campaign Creator** - create campaigns, post progress updates, view analytics.
- **Contributor** - browse approved campaigns, contribute, track contributions,
  read updates, edit their profile.

Both the desktop app and the web portal offer these features.

## Innovation / extra effort

- A **hybrid** app: Swing GUI **and** servlet web portal over one shared core.
- A **JSON API** (`/api/campaigns`) and a contributor page that refreshes
  progress bars with JavaScript `fetch` every 5 seconds.
- **Transactional integrity** for contributions.
- **PBKDF2 password hashing**.
- An **automated test suite**.
- Runs with **zero database setup** using the embedded H2 database.

## Folder structure

```
CrowdfundingPlatform/
├── src/com/crowdfund/
│   ├── Main.java    (starts the Swing GUI + the web server)
│   ├── model/       (User + subclasses, Campaign, Contribution - BigDecimal)
│   ├── db/          (DBConnection, DAO<T>, DAOs, DatabaseInitializer)
│   ├── service/     (PasswordUtil, Validator, ContributionService, UserFactory,
│   │                 ActivityLogger, CampaignMonitor)
│   ├── exception/   (DataAccessException, ValidationException)
│   ├── ui/          (Swing screens)
│   ├── web/         (servlets, AuthFilter, StartupListener, WebApp)
│   └── tests/       (TestRunner)
├── webapp/          (JSP pages, css, WEB-INF/web.xml, error page)
├── lib/             (Tomcat embed, JSP, JDBC drivers)
├── sql/schema.sql
├── old-versions/    (earlier console and static-web versions, kept for history)
├── docs/            (PROJECT_STRUCTURE.md, DATABASE_DESIGN.md)
└── README.md
```

## A note on the Servlet version

This uses **Jakarta Servlet 6.0** (Tomcat 10.1), so imports read
`jakarta.servlet.*`. On an older Tomcat (9 or below) they would be
`javax.servlet.*`; everything else stays the same.
