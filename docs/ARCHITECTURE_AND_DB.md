# Architecture, Database Design & UI/UX Specification

## 1. Multi-Module Project Structure

The Smart City Management System uses a clean three-module Maven architecture so desktop (Swing) and web (Jakarta Servlet 6 + JSP) front-ends share one business and persistence layer (`smart-city-core`) with zero duplicated logic.

```mermaid
flowchart TB
    subgraph Presentation["Presentation Layer"]
        GUI["smart-city-gui\n(Java Swing + FlatLaf 3.5.2)"]
        WEB["smart-city-web\n(Jakarta Servlet 6.1 + JSP 3.1 + Responsive CSS)"]
    end

    subgraph Core["Shared Business Layer (smart-city-core)"]
        SVC["Services & Validation\n(CitizenService, ComplaintService,\nCityServiceService, FeedbackService,\nCitizenAuthService, AdminAuthService)"]
        SEC["Security & Concurrency\n(PasswordHasher BCrypt-12,\nComplaintProcessingExecutor)"]
        REPO["Repository Interfaces\n(CitizenRepository, ComplaintRepository,\nServiceRepository, FeedbackRepository)"]
        DAO["JDBC DAOs\n(PreparedStatement + try-with-resources,\nDatabaseConfig, DatabaseInitializer)"]
    end

    subgraph DB["Relational Database"]
        MYSQL[("MySQL 8.0+\n(Production)")]
        H2[("H2 MySQL Mode\n(Automated Tests)")]
    end

    GUI --> SVC
    WEB --> SVC
    SVC --> SEC
    SVC --> REPO
    DAO -.implements.-> REPO
    DAO --> MYSQL
    DAO --> H2
```

---

## 2. Database Design (ER Diagram)

All tables are defined in [schema.sql](../database/schema.sql) with primary keys, unique constraints, `CHECK` constraints, `ON DELETE CASCADE` foreign keys, and secondary indexes on high-frequency lookup columns.

```mermaid
erDiagram
    CITIZENS ||--o{ COMPLAINTS : "files"
    CITIZENS ||--o{ FEEDBACK : "submits"

    CITIZENS {
        INT citizen_id PK "AUTO_INCREMENT"
        VARCHAR(100) name "NOT NULL"
        VARCHAR(150) email UK "UNIQUE, NOT NULL"
        VARCHAR(20) phone "CHECK CHAR_LENGTH >= 10"
        VARCHAR(100) password_hash "BCrypt cost 12"
        VARCHAR(255) address "NOT NULL"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    COMPLAINTS {
        INT complaint_id PK "AUTO_INCREMENT"
        INT citizen_id FK "ON DELETE CASCADE"
        VARCHAR(200) subject "NOT NULL"
        TEXT description "NOT NULL"
        VARCHAR(20) status "CHECK Pending | In Progress | Resolved"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    FEEDBACK {
        INT feedback_id PK "AUTO_INCREMENT"
        INT citizen_id FK "ON DELETE CASCADE"
        INT rating "CHECK rating BETWEEN 1 AND 5"
        TEXT comment "NOT NULL"
        TIMESTAMP feedback_date "DEFAULT CURRENT_TIMESTAMP"
    }

    SERVICES {
        INT service_id PK "AUTO_INCREMENT"
        VARCHAR(100) service_name "NOT NULL"
        TEXT description "NOT NULL"
        VARCHAR(100) department "NOT NULL"
        VARCHAR(20) status "CHECK Active | Maintenance | Deprecated"
    }

    ADMINS {
        INT admin_id PK "AUTO_INCREMENT"
        VARCHAR(50) username UK "UNIQUE, NOT NULL"
        VARCHAR(100) name "NOT NULL"
        VARCHAR(150) email "NOT NULL"
        VARCHAR(100) password_hash "BCrypt"
        VARCHAR(20) role "DEFAULT ADMIN"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
    }
```

### Key Connectivity & Security Decisions
- **Zero hardcoded database credentials**: `DatabaseConfig` reads `DB_URL`, `DB_USER`, and `DB_PASSWORD` from environment variables and provides `testConnection()` (`Connection.isValid(2)`) for connectivity probing.
- **SQL Injection Immunity**: Every JDBC repository uses `PreparedStatement` with positional `?` placeholders.
- **Resource Safety**: Every `Connection`, `PreparedStatement`, and `ResultSet` is wrapped in `try-with-resources`.
- **Cascading Integrity**: Deleting a citizen removes their dependent complaints and feedback atomically via `ON DELETE CASCADE`.

---

## 3. UI/UX Design System & Responsiveness

Both front-ends share one cohesive visual design language:

| Token | Hex | Usage |
|---|---|---|
| Navy Dark | `#0F1B2D` | Sidebar & hero gradient start |
| Navy Mid | `#182742` | Sidebar & hero gradient end |
| Teal Accent | `#14B8A6` | Primary CTAs, active nav bar, Admin badge |
| Coral Accent | `#FF6B6B` | Citizen portal badge, danger actions, error highlights |
| Amber | `#F59E0B` | Pending status & rating pills |
| Canvas Background | `#F4F6F9` | Dashboard surface background |
| Card Surface | `#FFFFFF` | Elevated cards, forms, and tables (`1px solid #E2E8F0`) |

### Web Responsiveness Breakpoints (`style.css`)
- **Desktop (`> 960px`)**: Persistent 248px sticky sidebar, split auth hero + form panel, multi-column KPI grid & forms.
- **Tablet (`<= 960px`)**: Auth split stacks vertically; sidebar collapses into a slide-over drawer triggered by a sticky mobile topbar (`☰ Menu`).
- **Mobile (`<= 640px`)**: 2-column forms collapse to single-column; search inputs span full width; tables scroll horizontally inside `.table-responsive` without clipping.
