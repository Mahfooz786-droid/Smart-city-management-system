# Teamwork & Collaboration Guide

## Repository Workflow

This project follows a structured feature-branch workflow for the GUVI - Galgotias Project Board:

1. **Branching Strategy**
   - `smart-city-maven` — primary integration branch for the multi-module Maven codebase.
   - `feature/<module>-<short-name>` — branch off `smart-city-maven` for isolated work (e.g., `feature/web-responsive-ui`, `feature/core-tests`).
2. **Module Ownership & Collaboration**
   - **`smart-city-core`** — Domain models, JDBC DAOs, service validation, BCrypt security, and concurrent complaint processor.
   - **`smart-city-gui`** — Java Swing + FlatLaf desktop UI (`SwingWorker` async tasks, `UITheme` design system).
   - **`smart-city-web`** — Jakarta Servlet 6 controllers, Auth/CSRF filters, responsive JSP views, and Mockito servlet tests.
   - **`database/` & `docs/`** — Canonical PostgreSQL (Supabase) schema, seed data, architecture diagrams, and Review 2 presentation deck.
3. **Pull Request & Code Quality Checklist**
   - All `PreparedStatement` queries use `?` placeholders and `try-with-resources`.
   - Web forms include `${csrfToken}` and render untrusted values via `<c:out value="${...}"/>`.
   - New or modified logic includes JUnit 5 tests in `src/test/java/`.
   - Run `mvn clean test` locally before pushing and confirm `BUILD SUCCESS` with 0 failures.
4. **Commit Message Convention**
   - `feat(web): ...`, `fix(gui): ...`, `test(core): ...`, `docs: ...`
