# Deploying the web app to a public URL

## Vercel cannot run this project

Vercel hosts Node.js serverless functions, Python, and static assets on its Edge
network. It has **no JVM and no servlet container**, and this app is Jakarta
Servlet 6 + JSP compiled into a WAR that needs Tomcat 10.1+. There is no
configuration flag that changes that: a WAR cannot be served by Vercel, and
"vercel-izing" it would mean rewriting the servlets as Node functions — a
different project.

## What works: any Docker host

The repository ships a `Dockerfile` (multi-stage Maven build → Tomcat 10.1) and a
`render.yaml` blueprint. Apply the database schema first, then configure the
database connection and first-run administrator variables on the hosting platform.

### Render (free tier, what this repo is set up for)

1. <https://dashboard.render.com/blueprints> → **New Blueprint Instance** → pick
   `Mahfooz786-droid/Smart-city-management-system`.
2. Render reads `render.yaml` and asks for these environment variables:
   - `DB_URL` = `jdbc:postgresql://aws-1-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require`
   - `DB_USER` = `postgres.nvqfezxhlvesomgaqlbn`
   - `DB_PASSWORD` = the Supabase database password
   - `ADMIN_USERNAME` = the first administrator's login name (e.g. `root.admin`)
   - `ADMIN_INITIAL_PASSWORD` = ≥ 12 chars with upper case, lower case, digit and symbol. Used
     **only while the `admins` table is empty**; the app creates the account on first boot and the
     variable can be removed afterwards.
3. **Apply** → first build ≈ 3–4 minutes → you get
   `https://smart-city-<id>.onrender.com/login`.

### Railway

`railway.app` → **New Project → Deploy from GitHub repo** → it detects the
`Dockerfile`; add the same five variables under **Variables**.

### Fly.io / Koyeb / any VPS

```bash
docker build -t smart-city .
docker run -p 8080:8080 --env-file .env smart-city
```

## Notes

- For the Docker command, copy `.env.example` to `.env` and fill in the database
  and first-run administrator variables. Keep `.env` private.
- The image never contains credentials; they arrive as environment variables at
  runtime, and `DatabaseConfig` forces TLS for the Supabase host.
- The app applies no migrations on boot — run `database/schema.sql` and
  `database/seed.sql` once against the project (see `docs/SUPABASE_SETUP.md`).
- Free instances sleep after inactivity; the first request after a nap takes
  ~30 s to wake.
- The `PORT` variable a platform hands you is honoured by
  `docker/entrypoint.sh`.
