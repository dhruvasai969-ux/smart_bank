# Demonstration and viva preparation

## Demonstration order

1. State the problem: related banking records need consistent storage and useful retrieval.
2. Open the dashboard and explain that KPIs are API responses from SQL queries.
3. Register a fictional customer and inspect the customer row in MySQL.
4. Add an account and explain customer/branch foreign keys.
5. Post a deposit, withdrawal, and transfer; inspect updated balances and ledger entries.
6. Demonstrate insufficient-funds rejection and explain rollback.
7. Show customer/account/loan/employee CRUD and FK-protected deletion.
8. Use the SQL lab for a join, aggregate, `GROUP BY/HAVING`, and subquery. Compare output with Workbench.
9. Explain ER relationships, keys, and 3NF decomposition.
10. Show analytics and distinguish supported sample observations from claims the schema cannot support.

## Short viva answers

- **What is a DBMS?** Software that defines, stores, retrieves, and manages data with controlled access and integrity.
- **What is a primary key?** A non-null unique identifier for each row.
- **What is a foreign key?** A constraint requiring a reference to an existing key in another table (or null when permitted).
- **Why normalize?** To reduce duplicated facts and insertion, update, and deletion anomalies.
- **What is 1NF?** Each row/column intersection holds one atomic value; no repeating groups.
- **What is 2NF?** 1NF plus every non-key attribute depends on the whole candidate key. These relations use single-column primary keys.
- **What is 3NF?** 2NF plus non-key attributes depend only on keys, not on other non-key attributes.
- **INNER JOIN vs LEFT JOIN?** INNER JOIN retains matches; LEFT JOIN retains every left row and fills missing right values with NULL.
- **What does GROUP BY do?** Groups rows so aggregate functions calculate one result per group.
- **What does HAVING do?** Filters groups after aggregation; WHERE filters rows before grouping.
- **What is a subquery?** A query nested inside another query, such as comparing a loan with the average principal.
- **What are ACID properties?** Atomicity, consistency, isolation, durability; they describe reliable transaction behavior.
- **Why `DECIMAL` for money?** It represents fixed precision, avoiding binary floating-point rounding artifacts.
- **How does a transfer remain consistent?** Both account rows are locked in stable order and both balance updates plus ledger inserts share one transaction; a thrown error rolls them all back.
- **Why does the query lab use predefined statements?** It demonstrates SQL while preventing arbitrary destructive SQL from the browser.
- **Are seed amounts real?** No. They are synthetic educational records; the ledger seed is not a complete account-balance reconciliation.
- **Is this a real banking system?** No. It has no real payment rail, production authentication/authorization, or regulatory controls.
- **What societal result does the sample prove?** None about real communities. It demonstrates the kinds of SQL summaries that could inform further analysis if valid external context were available.
