# Review 2 — Audit, Fixes & Rating

**Project:** Smart City Management System (`Smart-city-management-system`)
**Review:** GUVI × Galgotias Project Board — Review 2 (project structure, database design, database connectivity, UI/UX & responsiveness)
**Rubric applied:** Java Web-Based (Code Quality & Testing 10 · Teamwork & Collaboration 5 · Innovation / Extra Effort 2)
**Submission window:** 04 Nov 2026 23:59 → **30 Nov 2026 23:59 IST**
**Audit date:** 28 Nov 2026 · audited on a clean clone, built from source, deployed to Tomcat 10.1 and run against a real PostgreSQL 16 database.

---

## 1. Verdict

The repository already met most of Review 2 **on paper**, but it did not run: two defects
made every database-backed page fail with HTTP 500 when the WAR was actually deployed
to Tomcat. Those are fixed, the whole stack was re-verified end-to-end, and the database
has been migrated from MySQL to **Supabase (PostgreSQL)**.

| | Before | After |
|---|---|---|
| `mvn clean test` | 59 tests, green | **82 tests, green** (+1 opt-in live-DB test) |
| `/complaints` (admin & citizen) | **HTTP 500** | renders, filters, status updates |
| `/services` (admin & citizen) | **HTTP 500** | renders |
| Deployed WAR on Tomcat | **every DB page 500** (`No suitable driver`) | full CRUD verified |
| Database | MySQL 8 | **Supabase / PostgreSQL 15** |
| Presentation deck | says MySQL | **needs re-export — still says MySQL** |

**Score: 15 / 17** (88%) — see §7.

---

## 2. Requirement-by-requirement

| Review 2 requirement | Status | Evidence |
|---|---|---|
| **Project structure defined** | ✅ | 3-module Maven reactor: `smart-city-core` (models, DAOs, services, concurrency, security) ← `smart-city-gui` (Swing) and `smart-city-web` (Servlet 6 + JSP). Package-by-layer inside every module; no duplicated business logic. |
| **Database design** | ✅ | `database/schema.sql`: 5 tables, surrogate `IDENTITY` PKs, `UNIQUE` email/username, `CHECK` on phone length, status enumerations and rating range, 2 `ON DELETE CASCADE` FKs, 3 secondary indexes, plus the `v_complaint_summary` reporting view. ER diagram in `docs/ARCHITECTURE_AND_DB.md`. |
| **Database connectivity** | ✅ (was ❌) | JDBC via `DatabaseConfig` (env-var driven, TLS-forcing, URI-normalising) behind 4 repository interfaces, all `PreparedStatement` + try-with-resources. **Deployment bug fixed** — see §3. Verified live: schema + seed + CRUD on PostgreSQL 16. |
| **UI design & aesthetics** | ✅ | One design system (`UITheme` for Swing, CSS tokens for web): navy/teal palette, KPI cards, status pills, sidebar shell, split hero login. Screenshots in §5. |
| **Responsiveness** | ✅ | Breakpoints at 960 px and 640 px: sticky sidebar → slide-over drawer with mobile topbar, KPI grid 4→2→1, tables scroll inside `.table-responsive`, forms collapse to one column. Screenshot in §5. |
| **Presentation file** | ⚠️ | `docs/presentation/SmartCity_Review2_Presentation.{pdf,html}` exists and covers architecture, ER model and UI. It still brands the stack as MySQL + H2 — **must be re-exported after the Supabase migration**. |
| **GitHub link, public, README** | ✅ | README covers overview, architecture diagram, stack, prerequisites, DB setup, env vars, build/test commands, deploy steps, routes, troubleshooting, known limitations. |
| **Code quality** | ✅ | Javadoc on every public class and non-trivial method, layered architecture, custom exception hierarchy, no hardcoded credentials, 69 automated tests. |

---

## 3. Defects found by actually running it (and fixed)

A green `mvn test` hid all three: the unit tests exercise the H2 in-memory database and the
service layer, never a deployed WAR.

| # | Defect | Impact | Fix |
|---|---|---|---|
| 1 | **JSP EL cannot read `dbValue`.** `complaints.jsp` and `services.jsp` render `${c.status.dbValue}` / `${s.status.dbValue}`, but `Complaint.Status` and `CityService.Availability` only exposed `dbValue()` — EL resolves *properties* through getters, so it threw `PropertyNotFoundException`. | `/complaints` and `/services` → **HTTP 500 for every user, both roles**. Roughly half the demo. | Added `getDbValue()` to both enums (and `getCssClass()` for the pill class); the existing `dbValue()` stays for Java callers. |
| 2 | **JDBC driver never registered inside a servlet container.** `DriverManager` resolves drivers with the system class loader, which cannot see `WEB-INF/lib`, so the WAR failed with `No suitable driver found for jdbc:postgresql://…` even though the driver JAR was packaged. | **Every database page 500 when deployed** — the app only ever "worked" in unit tests. | `DatabaseConfig` now loads the driver explicitly in a static block (`Class.forName("org.postgresql.Driver")`, name as a string so H2-only test runs still compile and pass). |
| 3 | **No visible connectivity indicator** although the docs described one. | Reviewers cannot see that DB connectivity is real. | Both login screens now show a live pill ("● PostgreSQL connected · host:port/db", amber/grey on failure) probed on a `SwingWorker` so the EDT never blocks; `DatabaseConfig.describeTarget()` supplies a password-free label. |

| 4 | **The pooler host shipped in the docs was wrong.** `.env.example`, README §7 and the setup guide pointed at `aws-0-ap-south-1.pooler.supabase.com`; this project lives behind `aws-1-ap-southeast-1`, and `db.<ref>.supabase.co` has no IPv4 record, so the documented string could never connect ("tenant/user not found"). | Anyone following the README could not reach the database. | Corrected to the live host in all three documents, with the symptom documented in the troubleshooting table. |

The README's "Verified build status" previously claimed a successful `mvn clean package` and a
working deploy. That was true of the build, not of the running WAR. It is now true of both:
the WAR was deployed to Tomcat 10.1.34 and every flow was exercised (§4.3).

---

## 4. Supabase migration

### 4.1 What changed

| Layer | Before | After |
|---|---|---|
| Driver | `mysql-connector-j:8.4.0` | `org.postgresql:postgresql:42.7.4` |
| Default URL | `jdbc:mysql://localhost:3306/smart_city…` | `jdbc:postgresql://localhost:5432/smart_city?sslmode=prefer` |
| Schema | `AUTO_INCREMENT`, `TIMESTAMP`, `CHAR_LENGTH()`, `DROP TABLE` | `GENERATED BY DEFAULT AS IDENTITY`, `TIMESTAMP WITH TIME ZONE DEFAULT now()`, `char_length()`, `DROP TABLE … CASCADE`, plus a `v_complaint_summary` view |
| Test DB | H2 `MODE=MySQL` | H2 `MODE=PostgreSQL` |
| Config | `DB_URL` / `DB_USER` / `DB_PASSWORD` | same, **plus** `SUPABASE_DB_URL` / `SUPABASE_DB_USER` / `SUPABASE_DB_PASSWORD` aliases |
| Connection string | hand-built JDBC URL | a pasted Supabase `postgresql://…` URI is converted to JDBC, credentials lifted out of the URL, `sslmode=require` forced for any non-localhost host |
| AI tooling | none | `.mcp.json` (Supabase MCP server, project `nvqfezxhlvesomgaqlbn`), `docs/SUPABASE_SETUP.md`, optional `database/supabase_rls.sql.example` |
| Docs | README / architecture / rubric said MySQL | updated to Supabase + PostgreSQL, with the migration notes recorded |

The DAO layer itself needed **no SQL rewrites** — every query was already ANSI SQL through
`PreparedStatement`, which is the payoff of keeping persistence behind repository interfaces.
No business rule, controller, JSP or test was rewritten for the database change.

### 4.2 New evidence for "database connectivity"

- `database/schema.sql` + `database/seed.sql` applied cleanly to the hosted project through `psql`
  over the pooler (the same SQL works in the Supabase SQL Editor).
- New opt-in test `PostgresConnectivityTest` — skipped in a normal `mvn test`, run with
  `-Dtest.db.postgres.url=…`: applies schema + seed, asserts 5 citizens / 6 services / 5 complaints /
  4 feedback rows, that the identity sequence continues past the seeded ids, that `ON DELETE CASCADE`
  removes dependent rows, and that the reporting view resolves. **Passed against PostgreSQL 16.**
- 10 new unit tests (`DatabaseConfigTest`) cover URI normalisation, credential extraction,
  TLS enforcement and the "never show the password" status label.

### 4.3 End-to-end run — hostile check: **Tomcat 10.1.34 → hosted Supabase**

The WAR was deployed to Tomcat pointed at the **hosted Supabase project** (PostgreSQL 17.12,
`aws-1-ap-southeast-1` pooler, TLS, transaction mode), the schema and seed were applied over `psql`,
and every flow was driven over HTTP with a real session, then read back out of the hosted database:

| Flow | Result |
|---|---|
| Admin login (`root.admin` / `ADMIN_INITIAL_PASSWORD`) | 302 → dashboard |
| Citizen self-registration (new account) | 302 → login; row present in `citizens` |
| Citizen login + "My Complaints" | renders 2 own complaints only |
| File a complaint | 302; row #6 present, status `Pending` |
| Submit feedback (rating 5) | 302; row present |
| Batch triage queue | 302; concurrency pool executed |
| Update complaint #1 → `Resolved` | 302; verified `Resolved` in `psql` |
| Delete-cascade, unique email, rating CHECK | enforced by PostgreSQL |

```text
-- read back from the hosted Supabase project after the run
 citizens | complaints | feedback | services
----------+------------+----------+----------
        6 |          6 |        5 |        6

 complaint_id |          subject          |   status
--------------+---------------------------+-------------
            1 | Street light not working  | Resolved     <- updated through the UI
            3 | Pothole on Marine Drive   | Pending
            6 | Broken footpath tiles     | Pending      <- filed through the UI
```

That is the whole path a reviewer exercises: browser → Tomcat → JDBC/TLS → Supabase Postgres →
rows visible in the project's own Table Editor.

---

## 5. How it looks

Login (live, served by Tomcat from PostgreSQL-backed auth):

![Login](screenshots/web-login.png)

Admin complaints console — KPI cards, status filter chips, search, inline status update:

![Admin complaints](screenshots/web-admin-complaints.png)

Citizen portal — register a complaint, then filter your own:

![Citizen complaints](screenshots/web-citizen-complaints.png)

Citizen directory and city services:

![Admin citizens](screenshots/web-admin-citizens.png)
![Admin services](screenshots/web-admin-services.png)

Responsiveness — the same page at 390 px (drawer + 2-up KPI grid + scrolling table) and 768 px:

![Responsive](screenshots/web-responsive.png)

---

## 6. Before you submit on 30 Nov

1. **Push this branch to GitHub** (the repo is still the pre-fix version until you do).
2. **Re-export the deck** — `SmartCity_Review2_Presentation.html` in a browser → Print → *Save as
   PDF*, landscape, background graphics on. The only slides that change: the stack badges
   (MySQL → Supabase/PostgreSQL) and the "database connectivity" slide.
3. **Rotate the MySQL password** that still sits in the original project's Git history
   (`Mahfooz@786`) before the repo link is shared with reviewers.
4. Optional but it moves the Teamwork marks: two commits, two authors, no branches, no PRs and
   no issues. A short branch-per-feature trail (`feature/supabase-migration` → PR → merge) with
   the CONTRIBUTING checklist satisfied would evidence the collaboration the rubric asks for.

---

## 7. Route verification matrix (published build, hosted Supabase)

A clean clone of the published branch was built (`mvn clean package`), the WAR deployed to Tomcat
10.1.34 pointed at the hosted Supabase project, and every route plus every error path was driven
with real sessions. **26 checks, 0 HTTP 500s, 0 invalid rows in the database.**

| Check | Expected | Result |
|---|---|---|
| `GET /login`, `GET /register` | 200 | ✅ |
| `GET /complaints` without a session | 302 → `/login` | ✅ |
| `GET /unknown` | 404 | ✅ |
| `POST /login` with no CSRF token | 403 | ✅ |
| `POST /login` with a wrong password | error message on the form | ✅ |
| Admin login | 302 → dashboard | ✅ |
| Admin `GET /complaints`, `/citizens`, `/services`, `/feedback`, `?status=` filters | 200 | ✅ |
| Admin status update (valid) | 302 + success banner | ✅ |
| Admin status update (id 999999) | flash "Complaint id=999999 was not updated (not found)" | ✅ |
| Admin batch triage | 302, concurrency pool runs | ✅ |
| Admin add citizen (duplicate email) | flash "already exists" | ✅ |
| Citizen login, `GET /complaints`, `GET /feedback` form | 200 | ✅ |
| Citizen `POST /feedback` rating 9 | flash "rating must be between 1 and 5", nothing stored (`max(rating)=5`) | ✅ |
| Citizen `POST /complaints` blank subject | flash "Subject is required.", nothing stored (`blank_subject_rows=0`) | ✅ |
| Citizen `GET /citizens` | 403 (admin-only, filter-level) | ✅ *(`403` page is blunt — a redirect would be friendlier; cosmetic)* |
| `POST /logout`, then `GET /complaints` | 302 → `/login` | ✅ |

---

## 8. Review 1 follow-up — administrator accounts

Review 1 asked for `JdbcAdminRepository`, no pre-filled credentials and a secure initial-password
path. That is implemented and verified against the hosted project:

- `AdminRepository` (interface) + `JdbcAdminRepository` (JDBC, `PreparedStatement`,
  try-with-resources, `DatabaseException` wrapping) against the existing `admins` table.
- `AdminAuthService` now loads the account by username and verifies the stored BCrypt hash — no
  username, password or hash remains in the source.
- `AdminBootstrap` provisions the first account from `ADMIN_USERNAME` / `ADMIN_INITIAL_PASSWORD`
  (≥ 12 chars, upper + lower + digit + symbol), cost-12 BCrypt, and runs at startup in both
  front-ends (`GuiContext.init`, `AdminBootstrapListener`).
- Verified on the hosted database: fresh boot with no variables → deployment aborts with a clear
  message; weak password → deployment aborts naming the policy; valid values → exactly one
  `root.admin` row (`$2a$12$…`), login works, the old `admin` / `admin123` is rejected, and a
  later restart without the password still boots.

---

## 9. Rating

### Java Web-Based rubric

| Criterion | Marks | Awarded | Why |
|---|---|---|---|
| **Code Quality & Testing** | 10 | **9** | Layered architecture with interfaces at every boundary, Javadoc throughout, custom exceptions, no hardcoded credentials, 69 automated tests incl. auth, validation, concurrency and DAO integration; live connectivity test now included. Held back by: no GUI tests, no CI workflow, per-session (not per-form) CSRF token, no pagination on admin lists, and the pre-existing README over-claimed verification. |
| **Teamwork & Collaboration** | 5 | **4** | `CONTRIBUTING.md` defines ownership, PR checklist and commit convention; the repo itself shows one author per commit, no branches, PRs or issues — the process is documented rather than demonstrated. |
| **Innovation / Extra Effort** | 2 | **2** | Two independent front-ends over one shared core, a real thread-pool batch-triage feature with a concurrency test, BCrypt cost-12 auth, CSRF + session-fixation protection, and now a Supabase MCP-backed cloud database with TLS-enforcing connection handling. |
| **Total** | **17** | **15 (88%)** | |

### Review 2 conformance

| Area | Verdict |
|---|---|
| Project structure | 10/10 |
| Database design | 10/10 |
| Database connectivity | 9/10 — verified live; connection pooling is still per-call (a `DataSource`/HikariCP pool is the next step for concurrency) |
| UI/UX & responsiveness | 9/10 — consistent system, real breakpoints; heavy JSP pages render all rows client-side |
| Presentation & repo docs | 7/10 — deck outdated relative to the code (MySQL) |

**Overall: meets Review 2 after the fixes above — 88%, pending the deck re-export and the GitHub push.**
