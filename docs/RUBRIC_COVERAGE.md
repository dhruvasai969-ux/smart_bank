# Rubric coverage checklist (25 marks)

The attached college rubric scores seven criteria. This maps each criterion to project evidence. A check indicates an artifact or implemented capability exists; it does not claim a database-backed runtime verification that has not been performed.

| Criterion | Marks | Evidence in this folder |
|---|---:|---|
| Problem definition and requirements analysis | 2 | `PROJECT_DOCUMENTATION.md`: problem, objectives, scope, users, functional and non-functional requirements, assumptions, limits. |
| ER model and database design | 4 | `ER_DIAGRAM.md`, `DATABASE_DESIGN.md`, MySQL DDL in `../database/schema.sql`. |
| Normalization and relational schema | 3 | `NORMALIZATION.md`: dependencies and decomposition through 3NF; schema tables documented. |
| Database implementation | 3 | `../database/schema.sql`, `views.sql`, `sample_data.sql`: keys, referential constraints, checks, indexes, and synthetic data. Seed counts are 20 customers, 25 accounts, 10 employees, 15 loans and 100 transactions. |
| SQL query implementation | 4 | 18 read-only, database-executed SQL Lab statements in `backend/src/main/java/edu/smartbank/ApiController.java`; explanations and concepts in `SQL_QUERIES.md`. |
| Data analytics and insights | 7 | `../database/analytics_queries.sql`, API analytics endpoints, Analytics page and `ANALYTICS_AND_INSIGHTS.md`; five SQL-derived insights and evidence-limited societal/sustainability interpretation. |
| Demonstration and viva | 2 | `VIVA.md` and the demonstration order in `PROJECT_DOCUMENTATION.md`. |

## Integration status

- Frontend reads lists, transaction history, dashboard KPIs, chart series, loan summaries, and insight results from Spring Boot endpoints.
- Customer registration/update/delete, account create/update/status/delete, loan create/update/delete, and employee create/update/delete use API writes to MySQL. Foreign-key restrictions return errors rather than silently discarding related financial history.
- Deposit, withdrawal, and transfer update account balances and insert ledger rows inside Spring transactions. Transfer locks accounts in stable ID order and records both sides atomically.
- SQL Lab runs a fixed set of 18 SELECT statements. It does not accept SQL submitted by a browser.
- Runtime verification against an actual MySQL server is a separate status. See `TESTING_STATUS.md`; do not present expected sample values as observed live results.
