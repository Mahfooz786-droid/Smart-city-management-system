# Supabase Setup Guide

The Smart City Management System stores everything in **Supabase** (managed
PostgreSQL 15). This guide covers the three things a reviewer or teammate needs:
provisioning the database, connecting the app, and connecting your AI coding
tool through the Supabase MCP server.

- **Project ref:** `nvqfezxhlvesomgaqlbn`
- **Project URL:** `https://nvqfezxhlvesomgaqlbn.supabase.co`

---

## 1. Provision the database (5 minutes)

1. Open the Supabase Dashboard → **SQL Editor** → **New query**.
2. Paste the whole of [`database/schema.sql`](../database/schema.sql) → **Run**.
   You should get `Success. No rows returned`.
3. Paste the whole of [`database/seed.sql`](../database/seed.sql) → **Run**.
4. Verify in **Table Editor**: `citizens` 5 rows, `complaints` 5, `feedback` 4,
   `services` 6.

Or from a terminal with `psql` installed:

```bash
export SUPABASE_DB_URL="postgresql://postgres.nvqfezxhlvesomgaqlbn:YOUR-PASSWORD@aws-1-ap-southeast-1.pooler.supabase.com:5432/postgres"
psql "$SUPABASE_DB_URL" -f database/schema.sql
psql "$SUPABASE_DB_URL" -f database/seed.sql
```

> Use port **5432** (direct/session) for schema work and port **6543**
> (transaction pooler) for the running application — see step 3.

---

## 2. Get the connection strings

Supabase Dashboard → **Project Settings → Database → Connection string**:

| Mode | Host / port | Use it for |
|------|-------------|------------|
| Direct connection | `db.nvqfezxhlvesomgaqlbn.supabase.co:5432` | IPv6 networks only — this hostname has **no A record** on IPv4-only networks (verified from a plain IPv4 host: NXDOMAIN) |
| Session pooler | `aws-1-ap-southeast-1.pooler.supabase.com:5432` | IPv4-only networks; migrations that need one session |
| Transaction pooler | `aws-1-ap-southeast-1.pooler.supabase.com:6543` | The GUI JAR and the Tomcat WAR (what this project uses) |

> The project is hosted in **ap-southeast-1** behind the **aws-1** pooler. Older Supabase docs
> show `aws-0-<region>` — that host resolves *"tenant/user not found"* for this project. Always
> copy the exact host from **Settings → Database → Connection pooling**.

The database password is the one you chose when the project was created; it is
**not** your dashboard password. Reset it in *Project Settings → Database →
Reset database password* if it is lost.

---

## 3. Connect the app

The app reads environment variables and never stores credentials in source.

```bash
# .env is git-ignored; .env.example shows every variable
export DB_URL="jdbc:postgresql://aws-1-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require"
export DB_USER="postgres.nvqfezxhlvesomgaqlbn"
export DB_PASSWORD="your-supabase-db-password"

# First-run administrator (only while the admins table is empty)
export ADMIN_USERNAME="root.admin"
export ADMIN_INITIAL_PASSWORD="at-least-12-chars-with-Upper-lower-digit-and-symbol"
```

Conveniences built into `DatabaseConfig`:

- `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD` are accepted as
  aliases of the `DB_*` variables.
- A pasted `postgresql://user:pass@host:port/postgres` URI is converted to a
  JDBC URL automatically and the credentials are moved out of the URL.
- `sslmode=require` is added automatically for any non-localhost host, so a
  misconfigured URL cannot silently fall back to plaintext.

Run it:

```bash
java -jar smart-city-gui/target/smart-city-gui.jar          # desktop
# or deploy the WAR to Tomcat 10.1+
cp smart-city-web/target/smart-city-web.war $CATALINA_BASE/webapps/
```

For Tomcat, put the three `export` lines in `$CATALINA_BASE/bin/setenv.sh` so the
JVM sees them.

---

## 4. Verify connectivity

- **In the app:** the login screen shows a database status pill; a green
  "Connected" pill means `DatabaseConfig.testConnection()` succeeded.
- **From the build:** run the opt-in live test against your real database —

```bash
mvn -pl smart-city-core test -Dtest=PostgresConnectivityTest \
  -Dtest.db.postgres.url="jdbc:postgresql://<host>:6543/postgres" \
  -Dtest.db.postgres.user="postgres.nvqfezxhlvesomgaqlbn" \
  -Dtest.db.postgres.password="<password>"
```

It re-applies the schema + seed and asserts the cascade delete, the identity
column and the reporting view — i.e. real proof of database connectivity.
Without `-Dtest.db.postgres.url` the test is skipped, so `mvn test` stays
offline-safe.

---

## 5. Supabase MCP server (for AI coding tools)

The repository ships a project-scoped MCP config (`.mcp.json`) that points Claude
Code / any MCP-capable tool at the Supabase MCP server for this project:

```json
{
  "mcpServers": {
    "supabase": {
      "type": "http",
      "url": "https://mcp.supabase.com/mcp?project_ref=nvqfezxhlvesomgaqlbn&features=docs%2Caccount%2Cdatabase%2Cdebugging%2Cdevelopment%2Cfunctions%2Cbranching%2Cfeedback%2Cnotebooks"
    }
  }
}
```

To add it from the command line instead:

```bash
claude mcp add --scope project --transport http supabase \
  "https://mcp.supabase.com/mcp?project_ref=nvqfezxhlvesomgaqlbn&features=docs%2Caccount%2Cdatabase%2Cdebugging%2Cdevelopment%2Cfunctions%2Cbranching%2Cfeedback%2Cnotebooks"
```

Then authenticate — **in a regular terminal, not an IDE extension**:

```bash
claude /mcp          # select "supabase" -> Authenticate, then finish the browser flow
```

Optional — install Supabase Agent Skills (ready-made instructions/scripts for
schema design, RLS and edge functions):

```bash
npx skills add supabase/agent-skills
```

With that in place an AI assistant can list tables, inspect the schema, run SQL
and read logs directly against this project instead of guessing.

---

## 6. Security posture

- **RLS**: the app connects as the `postgres` role over JDBC, which bypasses RLS.
  If you later expose these tables through the Supabase REST/JS client, enable
  RLS and add policies first (`database/supabase_rls.sql.example` shows the
  starting point for citizen-scoped rows).
- **Service-role key**: never put `service_role` keys in the web app, the GUI or
  this repository. The Java app does not use the Supabase REST API at all.
- **Password rotation**: rotate the database password in the dashboard and
  update `DB_PASSWORD` in the deployment environment; nothing is hardcoded.
- **Network**: the pooler URL + `sslmode=require` means traffic is TLS-encrypted
  and IPv4-friendly.

---

## 7. Troubleshooting

| Symptom | Cause / fix |
|---------|-------------|
| `FATAL: password authentication failed` | Dashboard password ≠ database password. Reset it under *Project Settings → Database*. |
| `The connection attempt failed` / timeout | Project paused (free tier pauses after inactivity) — restore it in the dashboard. |
| `FATAL: tenant/user "postgres.<ref>" not found` | Wrong pooler **region/prefix** (e.g. `aws-0-ap-south-1` for a project that lives in `aws-1-ap-southeast-1`). Copy the host from the dashboard. |
| `could not translate host name db.<ref>.supabase.co` | Direct connections are IPv6-only on newer projects; use the pooler host instead. |
| `No suitable driver found for jdbc:postgresql` | The `postgresql` dependency was not shaded into the JAR/WAR — rebuild with `mvn clean package`. |
| `SSL required` | The URL lost `sslmode=require` (e.g. an odd query string) — add it back explicitly. |
| `relation "citizens" does not exist` | `schema.sql` was never applied to that project, or you are pointed at a different database/branch. |
| Tests fail with `MODE=PostgreSQL` errors | You edited `schema.sql` with MySQL-specific syntax; H2's PostgreSQL mode rejects it. |
