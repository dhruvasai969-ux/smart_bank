# SmartBank DBMS Micro Project

## Problem definition

Banking information includes related customers, accounts, ledger events, staff, and loans. Duplicated or weakly constrained records can lead to inconsistent updates and make reporting difficult. SmartBank demonstrates a centralized relational design and transactional operations for a fictional bank dataset.

## Objectives and scope

Maintain synthetic customer and account records; record deposits, withdrawals, transfers, and loan data; enforce relational integrity; retrieve records with useful SQL; calculate database-driven analytics; and explain how normalized reporting supports responsible and inclusive service discussions. The application is for an academic local demonstration. It does not authenticate real users, execute real payments, calculate contractual interest, or meet production banking controls.

## Users and requirements

**Users:** student operator/evaluator using the local interface. **Functional:** register/edit customers, manage account profiles/status, add/edit loan and employee records, inspect lists/history, post deposit/withdrawal/transfer, run approved SQL queries, and view analytics. **Non-functional:** relational constraints, decimal money values, parameterized writes, atomic financial operations, clear errors, and responsive local UI. **Assumptions:** one owner per account, one local database, INR display, synthetic sample records.

## Architecture

```text
React + Vite interface  →  JSON REST API (Spring Boot / JDBC)  →  MySQL 8
       port 5173                     port 8080                    port 3306
```

Frontend records are fetched from API endpoints. Form submissions call corresponding REST write operations. The API uses parameterized JDBC and MySQL foreign keys/checks. Financial service methods lock rows and commit the balance changes and ledger writes together. Dashboard, query lab, and insights execute SQL against the configured DB at request time.

## Transaction behavior

Deposit: validate a positive amount and active account under a row lock; increment balance; insert a deposit event; commit. Withdrawal: perform the same validations plus sufficient funds; decrement balance and insert withdrawal event. Transfer: lock both accounts in stable ID order, validate both active and the source funded, debit/credit, insert paired ledger rows; commit once. An exception causes Spring's transaction interceptor to roll the operation back. This is a local academic model, not a settlement or payment network.

## Evaluation and demonstration

Use the sequence in `README.md` and the viva prompts in `VIVA.md`. Explain PK/FK and cardinality from `ER_DIAGRAM.md`, demonstrate 1NF–3NF from `NORMALIZATION.md`, select JOIN/aggregate/HAVING/subquery examples in the query lab, and explain the five live insight queries and evidence limitations. The query result table is populated by SQL results, not saved examples.

## Limitations and future work

No authentication/roles, audit actor, joint account, account currency, full opening ledger reconciliation, repayment schedule, interest accrual, bank reconciliation, deployment hardening, or population/environmental data. Future iterations could add authentication, role-based permissions, explicit transfer group IDs, auditable repayments, database migration tooling, pagination, integration tests, and properly sourced inclusion metrics.

## Conclusion

The project illustrates a normalized relational schema, integrity constraints, safe query catalogue, database-backed UI, and atomic financial write path. Runtime SQL verification must be performed with the local MySQL service and recorded in `TESTING_STATUS.md` before claiming end-to-end tests passed.
