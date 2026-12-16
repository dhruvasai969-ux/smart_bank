# SmartBank — DBMS Micro Project

SmartBank is a standalone academic banking database application. It has its own MySQL database, Spring Boot REST API, and React/Vite interface. It is not connected to or dependent on any other Java project. All people and financial records are fictional; this is not a real banking or payment system.

## Contents

```text
SmartBank/
├── backend/                 Spring Boot API (Java 17, Maven)
├── frontend/                React + Vite dashboard
├── database/                MySQL schema, seed data, views, analytics, SQL lab
├── docs/                    Rubric-aligned design and viva documentation
├── docker-compose.yml       Optional local MySQL 8 service
└── README.md
```

## Start locally (Windows)

Requirements: Java 17+, Maven, Node.js 20+, npm, and MySQL 8. Set private `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD` environment variables for your local installation. MySQL can be provided by Docker Desktop:

```powershell
docker compose up -d db
```

Or create a MySQL database named `smartbank` and run, in order, `database/schema.sql`, `database/views.sql`, and `database/sample_data.sql` in MySQL Workbench. Compose creates a local user named `smartbank`. Set `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD` in your shell before running Compose; the backend reads `DB_USERNAME` (defaults to `smartbank`) and `DB_PASSWORD` from the environment. The project contains no database password.

Backend (from `backend/`):

```powershell
$env:DB_USERNAME = "smartbank"
$env:DB_PASSWORD = "<your local MySQL password>"
mvn spring-boot:run
```

Frontend (from `frontend/`, in another terminal):

```powershell
npm install
npm run dev
```

Open the Vite URL printed in the terminal (normally `http://localhost:5173`). API base URL defaults to `http://localhost:8080/api`; override with `VITE_API_URL` if needed. The database connection is configured by environment variables; no secrets are committed. CORS permits the local Vite origin for the classroom setup.

## Features

- Customer, account, loan, employee, and transaction listings with database-backed CRUD for the supported records.
- Deposits, withdrawals, and transfers run in database transactions, lock affected account rows, validate positive amounts/status/balance, and record ledger entries.
- Dashboard KPIs and chart data are computed by SQL from the database.
- SQL Query Lab executes a fixed, read-only catalogue of 18 parameterized or pre-authored queries; it does not accept arbitrary SQL from the browser.
- ER model, schema, 1NF–3NF explanation, analytics interpretation, societal impact, demo plan, and viva answer bank are in `docs/`.

## Demonstration path

Start the database, API, and UI; open Dashboard; visit Customers and Accounts; perform a small deposit and transfer; inspect Transactions; select a query in SQL Lab; then explain the ER diagram, normalization, and analytics from the Docs section. Re-run the seed script only on a fresh database: it creates a reproducible, synthetic demonstration dataset.

## Academic limitations

This is a local DBMS demonstration, not production banking software. It has no authentication, authorization, real payment rail, regulatory controls, or real customer information. Disable destructive CRUD and keep the database local during evaluation. Exact analytics depend on the currently seeded or entered database rows.

## Rubric coverage

See `docs/RUBRIC_COVERAGE.md` for the 25-mark rubric mapping and evidence location. The rubric is the grading source; the longer development brief is implementation context.
