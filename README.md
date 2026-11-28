# Smart City Management System

A Maven multi-module Java project that delivers a Smart City Management System with **two independent front-ends** (a Java Swing desktop GUI and a Jakarta Servlet/JSP web app) backed by **one shared business layer** (smart-city-core).

By **Exorcisms** · B.Tech CSE · Galgotias University

The project demonstrates the full set of college-level CS fundamentals in one coherent codebase: OOP (inheritance + polymorphism + abstraction + interfaces + encapsulation), collections & generics, thread-safe concurrency with `AtomicInteger` + `ExecutorService`, JDBC with `PreparedStatement` + try-with-resources, BCrypt password hashing, CSRF-protected forms, session-based auth, JUnit 5 tests, and Maven multi-module packaging.

---

## 1. Project Overview & Objectives

The Smart City Management System is a centralised platform that lets **citizens** register complaints, browse city services and submit feedback, while **administrators** manage citizens, monitor complaints, update complaint status, and review citizen feedback.

The submission satisfies **both** college rubrics — the **Java GUI-Based rubric** (Swing + JDBC + OOP + collections + multithreading) **and** the **Java Web-Based rubric** (servlet design + JDBC + core Java + problem understanding) — from a single shared codebase. There is no duplication of business logic: the GUI and the Web modules both depend on `smart-city-core`, which owns the models, DAOs, services, security, and concurrency package.

---

## 2. Features

### Citizen-facing
- Self-register a new citizen account (`/register` in web app, with server-side validation and BCrypt hashing)
- Register a complaint (subject + description) — status starts as **Pending**
- View only your own complaints (with status filter chips and live search)
- Browse the city services catalog
- Submit a rating (1–5) + comment piece of feedback

### Admin-facing (admin login only)
- List, search, add, update, and delete citizens (deletion cascades to their complaints + feedback)
- View all complaints across all citizens (with citizen name denormalised, status filters, and KPI summary cards)
- Run concurrent **Batch Triage** on pending complaints via `ComplaintProcessingExecutor`
- Update any complaint's status (Pending → In Progress → Resolved)
- View all city services and citizen feedback (with average rating KPI)

### Cross-cutting
- Responsive web UI (`style.css` breakpoints at `960px` and `640px` with mobile slide-out drawer and scrollable tables)
- BCrypt-hashed passwords (cost 12)
- Session-based auth with session-fixation protection (`changeSessionId` on login)
- CSRF protection on every state-changing form
- Server-side input validation (email format, 10-digit phone, rating range 1–5, etc.)
- All JDBC ops use `PreparedStatement` + try-with-resources — no resource leaks, no SQL injection
- All long-running DB ops run off the Swing EDT via `SwingWorker`
- Database connectivity probe (`DatabaseConfig.testConnection()`) and shared thread-pool complaint triage (`ComplaintProcessingExecutor`)

---

## 3. Architecture Diagram

```
                          ┌──────────────────────────────────────────┐
                          │             smart-city-core               │
                          │      (shared business layer, JAR)         │
                          ├──────────────────────────────────────────┤
                          │  model/   Person (abstract)               │
                          │           ├── Citizen                     │
                          │           └── Administrator              │
                          │  interfaces/  CitizenRepository           │
                          │                ComplaintRepository       │
                          │                ServiceRepository         │
                          │                FeedbackRepository        │
                          │  dao/      JdbcCitizenRepository         │
                          │            JdbcComplaintRepository        │
                          │            JdbcServiceRepository        │
                          │            JdbcFeedbackRepository       │
                          │            DatabaseInitializer           │
                          │  service/  CitizenService               │
                          │            ComplaintService             │
                          │            CityServiceService            │
                          │            FeedbackService               │
                          │            CitizenAuthService           │
                          │            AdminAuthService              │
                          │            ServiceFactory                │
                          │  exception/  SmartCityException          │
                          │              AuthenticationException     │
                          │              ValidationException         │
                          │              NotFoundException           │
                          │              AuthorizationException       │
                          │              DatabaseException            │
                          │  concurrency/ ComplaintProcessing       │
                          │                ComplaintProcessingExecutor│
                          │  security/  PasswordHasher (BCrypt)     │
                          │  config/    DatabaseConfig (env vars)   │
                          │  util/      SessionUser                  │
                          └────────────┬──────────────────────────────┘
                                       │ depends on
                ┌──────────────────────┴──────────────────────┐
                │                                              │
   ┌────────────▼────────────────┐              ┌──────────────▼───────────────┐
   │       smart-city-gui        │              │       smart-city-web         │
   │  (Java Swing desktop, JAR)  │              │  (Jakarta Servlet 6, WAR)    │
   ├─────────────────────────────┤              ├──────────────────────────────┤
   │ ui/  Main (launcher)        │              │ controller/  8 Servlets     │
   │       LoginFrame (admin)    │              │ filter/      AuthFilter     │
   │       CitizenLoginFrame     │              │              CSRFFilter     │
   │       DashboardFrame        │              │ util/        SessionUtil      │
   │       CitizenDashboardFrame │              │              CSRFUtil        │
   │       UITheme (design sys)  │              │              WebContext      │
   │       GuiContext (wiring)   │              │ webapp/WEB-INF/             │
   │                             │              │   jsp/ (8 JSPs with c:out)   │
   │                             │              │   web.xml (servlets+filters) │
   │                             │              │   css/style.css              │
   └─────────────────────────────┘              └──────────────────────────────┘
                              │
                              ▼
                          ┌────────────┐
                          │  Supabase  │  (production: managed PostgreSQL)
                          └────────────┘
                          ┌────────────┐
                          │     H2     │  (test only, PostgreSQL compat mode)
                          └────────────┘
```

---

## 4. Technology Stack

| Layer              | Technology | Version |
|--------------------|------------|---------|
| JDK                | Java       | 21 (LTS) |
| Build              | Apache Maven | 3.9.x |
| Build output (GUI) | maven-shade-plugin | executable JAR |
| Build output (Web) | maven-war-plugin | WAR |
| Desktop UI         | Java Swing + FlatLaf | 3.5.2 |
| Web framework      | Jakarta Servlet | 6.1 |
| JSP                | Jakarta Server Pages | 3.1 |
| JSTL               | jakarta.servlet.jsp.jstl | 3.0.1 |
| Target runtime     | Apache Tomcat | 10.1+ |
| Database           | Supabase (managed PostgreSQL) | 15 |
| JDBC driver        | postgresql (org.postgresql) | 42.7.4 |
| Test DB            | H2 (in PostgreSQL compatibility mode) | 2.3.232 |
| AI tooling         | Supabase MCP server + Agent Skills | — |
| Password hashing   | BCrypt (at.favre.lib:bcrypt) | 0.10.2 |
| Tests              | JUnit 5 + AssertJ + Mockito | 5.11 / 3.26 / 5.14 |

---

## 5. Requirements & Prerequisites

- **JDK 21 or newer** — required to compile and run.
- **Apache Maven 3.8+** — required to build.
- **A Supabase project (or any PostgreSQL 14+ server)** — required for production runtime. NOT required to run the tests (they use H2 in PostgreSQL mode), and not required for the GUI/web build.
- **Apache Tomcat 10.1+** — required to deploy the WAR. Earlier Tomcat versions are incompatible because they target the older `javax.servlet` namespace, not `jakarta.servlet`.
- **FlatLaf** is bundled inside the GUI JAR — no separate install.

---

## 6. Database Creation & Initialization (Supabase)

**Production database: Supabase — managed PostgreSQL 15.** The schema is plain
PostgreSQL, so the same scripts also run on a local `postgres` instance.

```bash
# 1. Supabase Dashboard -> SQL Editor -> paste database/schema.sql -> Run
#    (or, with psql:)
psql "$SUPABASE_DB_URL" -f database/schema.sql

# 2. Seed the demo data
psql "$SUPABASE_DB_URL" -f database/seed.sql
```

Project URL: `https://nvqfezxhlvesomgaqlbn.supabase.co` · Project ref: `nvqfezxhlvesomgaqlbn`.

The `seed.sql` file creates 5 demo citizens (with BCrypt-hashed passwords), 5 complaints, 4 feedback entries and 6 city services. Schema details, the ER diagram and the RLS notes are in [`docs/ARCHITECTURE_AND_DB.md`](docs/ARCHITECTURE_AND_DB.md); step-by-step Supabase setup (MCP server, connection strings, troubleshooting) is in [`docs/SUPABASE_SETUP.md`](docs/SUPABASE_SETUP.md).

### Accounts: first admin + citizen self-registration

There are **no demo credentials in this repository** — no admin row is seeded and no seeded citizen
has a published password.

- **Administrator** — created once at startup from `ADMIN_USERNAME` and `ADMIN_INITIAL_PASSWORD`
  (see §7). Pick the values yourself; the password is BCrypt-hashed at cost 12 and the account row
  is the only copy. The two variables are ignored on every later start.
- **Citizens** — self-register at `/register` (web) or *Citizen → Register* (desktop). Registration
  enforces the strength policy below, so no account can be created with a guessable password.
- **Demo citizens in `seed.sql`** carry random, per-deployment passwords that are intentionally not
  written down anywhere. Use self-registration for a demo account instead of hunting for one.

Password policy (citizens 10+, administrators 12+): an uppercase letter, a lowercase letter, a
digit, a symbol, and no well-known word or sequence — `PasswordPolicy` rejects defaults and their
numbered variants, so browser breach warnings have nothing to match.

---

## 7. Environment Variable Configuration

The `DatabaseConfig` class reads from environment variables. **No credentials are hardcoded** (the original `Mahfooz@786` MySQL password in the legacy `DatabaseConnection.java` must be rotated — see "Known Limitations").

| Variable | Required? | Example |
|----------|-----------|---------|
| `DB_URL` / `SUPABASE_DB_URL` | recommended (falls back to `jdbc:postgresql://localhost:5432/smart_city?sslmode=prefer`) | `jdbc:postgresql://aws-1-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require` |
| `DB_USER` / `SUPABASE_DB_USER` | recommended (falls back to `postgres`) | `postgres.nvqfezxhlvesomgaqlbn` |
| `DB_PASSWORD` / `SUPABASE_DB_PASSWORD` | recommended (falls back to empty) | the Supabase database password |
| `ADMIN_USERNAME` | **first run only** (ignored once an administrator exists) | `root.admin` |
| `ADMIN_INITIAL_PASSWORD` | **first run only** — must be ≥ 12 chars with upper case, lower case, digit and symbol | a passphrase you keep in your password manager |

Two conveniences are built in:

- A **pasted Supabase URI** (`postgresql://user:pass@host:5432/postgres`) is accepted as-is: the class converts it to a JDBC URL, lifts the user/password out of it, and never leaves the password in the URL it logs or displays.
- `sslmode=require` is **added automatically** for any non-localhost PostgreSQL host, so a pasted URL can never fall back to plaintext. Supabase rejects unencrypted connections.

Copy `.env.example` to `.env` and fill it in, or export the variables directly.

### First-run administrator setup

`AdminBootstrap` runs at startup in **both** front-ends (gui: `GuiContext.init`, web:
`AdminBootstrapListener`). It never stores a plaintext password and never logs one.

1. `admins` is empty → `ADMIN_USERNAME` + `ADMIN_INITIAL_PASSWORD` are read, the password is checked
   against the policy, BCrypt-hashed at cost 12 and inserted.
2. `admins` already has a row → nothing happens; the two variables are not needed any more.
3. Missing variable or weak password → **startup fails** with a message such as
   `ADMIN_INITIAL_PASSWORD is too weak: it must be at least 12 characters with an uppercase letter,
   a lowercase letter, a digit and a symbol.` (The web app refuses to deploy; the GUI shows the same
   text in a dialog and exits.)

```bash
export ADMIN_USERNAME="root.admin"
export ADMIN_INITIAL_PASSWORD="$(openssl rand -base64 18)"
```

For Tomcat, set these in `$CATALINA_BASE/bin/setenv.sh`:

```bash
export DB_URL="jdbc:postgresql://aws-1-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require"
export DB_USER="postgres.nvqfezxhlvesomgaqlbn"
export DB_PASSWORD="your-supabase-db-password"
export ADMIN_USERNAME="root.admin"
export ADMIN_INITIAL_PASSWORD="your-strong-initial-password"
```

For the GUI, set them in the shell before launching the JAR:

```bash
export DB_URL="..."
export DB_USER="..."
export DB_PASSWORD="..."
java -jar smart-city-gui.jar
```

---

## 8. Maven Build & Test Commands

From the project root:

```bash
# Build all 4 modules + run all tests
mvn clean test

# Build the production artifacts without re-running tests
mvn package -DskipTests

# Build artifacts AND run tests (default)
mvn clean package

# Build a single module
mvn -pl smart-city-gui -am package

# Run only one test class
mvn -pl smart-city-core test -Dtest=ComplaintProcessingConcurrencyTest
```

**Verified build status (Review 2 submission):**
- `mvn clean test` → `BUILD SUCCESS`, **87 tests executed** (74 in `smart-city-core` + 13 in `smart-city-web`), 0 failures, 0 errors. One further test — `PostgresConnectivityTest` — is opt-in and reported as skipped unless a real database URL is supplied.
- `mvn -pl smart-city-core test -Dtest=PostgresConnectivityTest -Dtest.db.postgres.url=...` → `BUILD SUCCESS` against a live PostgreSQL 16 instance: schema + seed apply, identity columns continue past the seeded ids, `ON DELETE CASCADE` removes dependent rows, and `v_complaint_summary` resolves.
- **End-to-end web run verified** against PostgreSQL 16 with Tomcat 10.1.34: login (admin + citizen), self-registration, complaint filing, feedback submission, batch triage and status update all wrote to the database (verified with `psql`).
- `mvn clean package` → `BUILD SUCCESS`, artifacts produced:
  - `smart-city-core/target/smart-city-core-1.0.0.jar`
  - `smart-city-gui/target/smart-city-gui.jar` (executable shaded JAR)
  - `smart-city-web/target/smart-city-web.war` (deployable to Tomcat 10.1+)

---

## 9. Launching the Java GUI

After `mvn package`:

```bash
java -jar smart-city-gui/target/smart-city-gui.jar
```

Or, from your IDE, run `com.smartcity.ui.Main` (the `smart-city-gui` module).

The launcher window shows two tiles — click **Administrator** or **Citizen** to reach the appropriate login screen. Long-running DB ops run on `SwingWorker` background threads so the UI never freezes.

---

## 9b. Deploying to a public URL (Docker / Render)

A `Dockerfile` and a `render.yaml` blueprint are included, so the WAR can be hosted on any
Docker platform with three environment variables. **Vercel cannot host this project** — it has
no JVM or servlet container (see [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md)).

```bash
docker build -t smart-city .
docker run -p 8080:8080 -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... smart-city
```

---

## 10. Deploying the Java Web Application to Tomcat

```bash
# 1. Install Tomcat 10.1+
#    e.g. on Linux: tar -xzf apache-tomcat-10.1.x.tar.gz

# 2. Set the DB env vars on the Tomcat JVM (see section 7)

# 3. Copy the WAR
cp smart-city-web/target/smart-city-web.war $CATALINA_BASE/webapps/

# 4. Start Tomcat
$CATALINA_BASE/bin/startup.sh

# 5. Open the app
xdg-open http://localhost:8080/smart-city-web/login
```

Tomcat auto-deploys the WAR on startup. The application's `welcome-file` is `login`, so visiting `/smart-city-web/` will redirect to the login page.

---

## 11. Example Routes

### Public
| Method | Path                  | Behaviour |
|--------|-----------------------|-----------|
| GET    | `/login`              | Renders the role-aware login form (issues a CSRF token) |
| POST   | `/login`              | Authenticates admin OR citizen, rotates session ID, redirects |
| GET    | `/register`           | Renders the citizen self-registration form |
| POST   | `/register`           | Creates a new citizen account with BCrypt hash and redirects to `/login` |
| POST   | `/logout`             | Invalidates the session, redirects to `/login` |

### Authenticated (any role)
| Method | Path                  | Behaviour |
|--------|-----------------------|-----------|
| GET    | `/complaints`         | Admin: all complaints (supports `?status=`). Citizen: only their own |
| POST   | `/complaints`         | Citizen: register complaint. Admin (`action=triage`): run batch triage pool |
| GET    | `/services`           | Lists all city services (adapts sidebar to Admin or Citizen) |
| GET    | `/feedback`           | Admin: list all feedback + avg rating. Citizen: render the submission form |
| POST   | `/feedback`           | Citizen-only: submit a new piece of feedback |

### Admin-only
| Method | Path                          | Behaviour |
|--------|-------------------------------|-----------|
| GET    | `/citizens`                   | Lists all citizens with KPIs and search |
| POST   | `/citizens`                   | Add (`action=add`), update (`action=update`), or delete (`action=delete`) citizen |
| POST   | `/complaints/status`          | Updates a complaint's status (Pending/In Progress/Resolved) |

---

## 12. Review 2 Presentation, Architecture & Collaboration Docs

- **Presentation Deck (PDF & HTML):** [`docs/presentation/SmartCity_Review2_Presentation.pdf`](docs/presentation/SmartCity_Review2_Presentation.pdf) ([HTML source](docs/presentation/SmartCity_Review2_Presentation.html)) — *re-export the PDF from the HTML source: the deck still labels the database as MySQL.*
- **Architecture, ER Diagram & UI/UX Spec:** [`docs/ARCHITECTURE_AND_DB.md`](docs/ARCHITECTURE_AND_DB.md)
- **Teamwork & Collaboration Guide:** [`CONTRIBUTING.md`](CONTRIBUTING.md)
- **Rubric Compliance Mapping:** [`RUBRIC.md`](RUBRIC.md)
- **Review 2 Audit (scorecard, defects fixed, Supabase migration evidence):** [`docs/REVIEW2_AUDIT.md`](docs/REVIEW2_AUDIT.md)
- **Screenshots (web UI, desktop/mobile):** [`docs/screenshots/`](docs/screenshots)

---

## 13. Troubleshooting

| Symptom | Fix |
|---------|-----|
| `mvn clean test` fails to download dependencies | Check your `~/.m2/settings.xml` mirrors; ensure outbound HTTPS to `repo.maven.apache.org` is allowed. |
| Tests fail with `No suitable driver found for jdbc:h2:...` | The H2 jar is bundled under `smart-city-core` test scope. Make sure you're building from the root POM (`mvn -pl smart-city-core -am test`). |
| GUI launches but `Database Connection Failed!` | Set `DB_URL` / `DB_USER` / `DB_PASSWORD` env vars (section 7) and check the Supabase project is not paused. Supabase requires SSL — leave `sslmode=require` in the URL. |
| `FATAL: password authentication failed for user "postgres"` | Supabase's DB password is separate from your dashboard login. Reset it in *Project Settings → Database → Reset database password*, then update `DB_PASSWORD`. |
| WAR deploys but every page shows 403 | You hit the CSRF filter without a token. Always navigate via the rendered forms (the JSPs embed the CSRF token in a hidden field). |
| Tomcat throws `java.lang.NoClassDefFoundError: jakarta/servlet/...` | You're on Tomcat 9 or older. Upgrade to Tomcat 10.1+. |
| `mvn package` produces `original-smart-city-gui.jar` | That's the unshaded intermediate JAR. Use `smart-city-gui.jar` (the shaded, executable one). |

---

## 14. Known Limitations

1. ~~**Admin credentials are hardcoded in `AdminAuthService.java`.**~~ **RESOLVED (Review 1 feedback).**
   Administrators now live in the `admins` table: `AdminRepository` + `JdbcAdminRepository` load the
   account, `AdminAuthService` verifies the BCrypt hash, and `AdminBootstrap` creates the first
   account once from `ADMIN_USERNAME` / `ADMIN_INITIAL_PASSWORD`. No username, password or hash is
   compiled into the source any more, and there is no demo admin row in the seed data.
2. **The original `Smart-city-management-system` project is preserved on the `main` branch as `legacy-project/`, and it contains a hardcoded MySQL password (`Mahfooz@786`) in `src/com/smartcity/dao/DatabaseConnection.java`.** This credential is exposed in that branch's Git history. **You MUST rotate this MySQL password immediately** (or delete the `main` branch). The Maven project on this branch contains no such credential — it reads everything from environment variables.
3. **No HTTPS enforcement in the web module.** The `web.xml` sets `<secure>false</secure>` on the session cookie. Set this to `true` once Tomcat is fronted by HTTPS (or use Tomcat's `RemoteIpValve` + a reverse proxy).
4. **No pagination on admin list views.** The current `/citizens` and `/feedback` JSPs render every row in one page. For datasets beyond a few thousand rows this would need pagination + server-side sorting.
5. **No password reset flow.** Citizens cannot currently reset their own password. The `CitizenService.changePassword` method exists, but there is no UI for it yet.
6. **No email verification on registration.** Citizens can register with any syntactically-valid email; there's no verification step.
7. **CSRF tokens are per-session, not per-form.** A single CSRF token is issued per session and reused across all forms in that session. This is the OWASP-recommended approach but means a stolen session can still submit forms.
8. **Seeded citizen accounts have unknown passwords by design.** `seed.sql` ships BCrypt hashes of
   random per-deployment strings so no working credential exists in the repository. Create a demo
   citizen through `/register` (or rotate a hash) when you need to sign in as one.
9. **The web module's tests use Mockito mocks** for the Servlet API. End-to-end testing with a real embedded Tomcat (e.g. `tomcat-embed-core`) would catch more integration bugs but adds dependency weight.
10. **The GUI module has no automated tests** — Swing UI testing requires either FEST-Swing or UiTestFramework, which would significantly increase the build complexity. All GUI business logic is exercised via the shared core's tests.

---

## Rubric Compliance

See [RUBRIC.md](RUBRIC.md) for the full mapping of every rubric requirement to source files, methods, and test evidence.

---

## Final Folder Structure

```
Smart-city-management-system/
├── pom.xml                            (root parent POM, dependencyManagement)
├── README.md                          (setup, architecture, routes, build guide)
├── RUBRIC.md                          (rubric compliance table)
├── CONTRIBUTING.md                    (teamwork, branching, PR & code quality checklist)
├── .gitignore
├── docs/
│   ├── ARCHITECTURE_AND_DB.md         (Mermaid architecture + ER diagrams + UI/UX spec)
│   └── presentation/
│       ├── SmartCity_Review2_Presentation.html
│       └── SmartCity_Review2_Presentation.pdf
├── database/
│   ├── schema.sql                     (FKs, constraints, indexes)
│   └── seed.sql                       (BCrypt-hashed demo passwords)
├── smart-city-core/                   (shared business layer, JAR)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/smartcity/
│       │   ├── model/      Person, Citizen, Administrator, Complaint, CityService, Feedback, UserOperations
│       │   ├── interfaces/ 4 repository contracts
│       │   ├── dao/        4 JDBC repositories + DatabaseInitializer
│       │   ├── service/    6 service classes + Validator
│       │   ├── exception/  6 custom exceptions
│       │   ├── concurrency/ ComplaintProcessing, ComplaintProcessingExecutor
│       │   ├── security/   PasswordHasher
│       │   ├── config/     DatabaseConfig (env vars + testConnection)
│       │   └── util/       SessionUser
│       ├── main/resources/com/smartcity/schema.sql
│       └── test/
│           ├── java/com/smartcity/   (9 JUnit 5 test classes, 46 tests)
│           └── resources/com/smartcity/seed.sql
├── smart-city-gui/                    (Java Swing desktop, executable JAR)
│   ├── pom.xml
│   └── src/main/java/com/smartcity/ui/ (Main + 4 frames + UITheme + GuiContext)
└── smart-city-web/                    (Jakarta Servlet 6 + JSP, WAR)
    ├── pom.xml
    └── src/
        ├── main/java/com/smartcity/web/
        │   ├── controller/ 8 Servlets (incl. RegisterServlet)
        │   ├── filter/     AuthFilter, CSRFFilter
        │   └── util/       SessionUtil, CSRFUtil, WebContext
        ├── main/webapp/
        │   ├── WEB-INF/web.xml
        │   ├── WEB-INF/jsp/ (8 JSPs + shared fragments/sidebar.jspf)
        │   └── css/style.css (responsive breakpoints <=960px, <=640px)
        └── test/java/com/smartcity/web/  (3 test classes, 13 tests)
```
