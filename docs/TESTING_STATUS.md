# Testing and verification status

## What is implemented

The UI is wired to a Spring Boot REST API, and the API uses JDBC statements against the configured MySQL database. The included schema, views, and seed script describe the exact database contract. Financial operations use `@Transactional`, row-level `SELECT ... FOR UPDATE` locks, positive-amount checks, active-account checks, insufficient-funds rejection, and parameterized writes. Expected errors return HTTP error responses and Spring rolls back runtime exceptions raised within a financial operation.

## Build verification

- Spring Boot Maven package completed successfully with tests skipped. This confirms Java source compilation and packaging; it does not exercise a database connection.
- Vite production build completed successfully. It emitted a bundle-size advisory because the charting and icon dependencies produce a 568 kB minified JavaScript chunk.

## Runtime verification completed

The checks below ran on 2026-12-10 against a fresh, isolated MySQL 8.0.46 data directory on `127.0.0.1:3307`. No existing database was used. The temporary MySQL server and Spring Boot process were stopped after verification.

- Applied `schema.sql`, `views.sql`, and `sample_data.sql` successfully. Direct SELECT counts returned 20 customers, 25 accounts, 10 employees, 15 loans, 100 transactions, and 15 loan payments.
- Built the Spring Boot API and confirmed `/api/health` reported database `smartbank`.
- Customer registration and profile update were followed by SELECT checks. Deleting an unreferenced customer succeeded; deleting a customer with an account was rejected and SELECT confirmed the customer remained.
- Account create, edit, status update, and delete were followed by SELECT checks.
- Loan and employee create, edit, and delete were followed by SELECT checks.
- Deposit of 125.00 changed the tested account from 1,000.00 to 1,125.00 and inserted one ledger row. Withdrawal of 25.00 changed it to 1,100.00 and inserted its ledger row. Transfer of 100.00 then left the source at 1,000.00, credited the destination by 100.00, and inserted matching transfer-out/transfer-in rows.
- An insufficient-funds withdrawal, transfer to an invalid account, and negative deposit were rejected. SELECT checks confirmed the tested balance and ledger count stayed unchanged for each failed operation.
- Executed all 18 SQL Lab statements through the backend against MySQL. All completed and returned row sets. Management reads, every analytics endpoint, and dashboard KPIs also returned successfully; KPI counts reflected the newly created records.
- Stopped and restarted Spring Boot while retaining the same MySQL data directory. A fresh API read and MySQL SELECT confirmed the updated customer and account balance persisted.
- The verification exercised the HTTP API and database directly; it did not automate browser clicks. The React production build completed, and the visible forms/buttons are connected to the endpoints described above.

## Recheck on another machine

1. Start MySQL and apply `database/schema.sql`, `database/views.sql`, and `database/sample_data.sql` (or start Compose on a fresh volume).
2. Start the API, open the UI, and confirm the database status indicator is live.
3. Post a transaction, then inspect `account.balance` and the matching row in `bank_transaction` with MySQL Workbench.
4. Refresh the UI or restart the API; confirm the saved record remains.

The test database used synthetic data only. Browser-level interaction testing is still a separate check for anyone presenting the project.
