# SQL Query Lab catalogue

The API exposes 18 fixed read-only SELECT statements. The browser selects a query ID; the backend chooses the SQL from an allowlist and returns rows fetched from MySQL. No SQL text supplied by a browser is executed. All displayed result tables are generated from the returned rows, not a fixture.

| # | Query | Main concepts | Purpose |
|---:|---|---|---|
| 1 | `customer_accounts` | INNER JOIN, ORDER BY, LIMIT | Relate customer profiles to owned accounts. |
| 2 | `multi_accounts` | JOIN, COUNT, GROUP BY, HAVING | Find customers with more than one account. |
| 3 | `balance_filter` | WHERE, BETWEEN, ORDER BY | Inspect accounts within a balance band. |
| 4 | `account_types` | DISTINCT | Show account products present in data. |
| 5 | `limit_accounts` | ORDER BY, LIMIT | Rank the five largest balances. |
| 6 | `deposit_total` | SUM, COUNT, WHERE | Sum posted deposit ledger events. |
| 7 | `balance_stats` | AVG, MIN, MAX | Describe the account balance snapshot distribution. |
| 8 | `type_counts` | GROUP BY, HAVING, AVG | Compare account types and average balances. |
| 9 | `branch_balances` | LEFT JOIN, COUNT, SUM | Include branches with no accounts in a branch summary. |
| 10 | `customer_loans` | Multi-table INNER JOIN | Link customers with their loan records. |
| 11 | `no_activity` | Correlated NOT EXISTS | Find accounts without ledger rows. |
| 12 | `above_avg_loan` | Scalar subquery, AVG | Compare each loan with the portfolio mean. |
| 13 | `monthly_volume` | View, GROUP BY, date aggregation | Inspect monthly incoming/outgoing totals. |
| 14 | `transaction_types` | GROUP BY, COUNT, SUM | Compare event counts and gross amounts by type. |
| 15 | `customer_activity` | LEFT JOIN, aggregate, ORDER BY | Rank customer activity while retaining zero-activity customers. |
| 16 | `loan_case` | CASE | Label repayment state from outstanding and principal values. |
| 17 | `customer_cities` | UNION, GROUP BY | Summarize city counts and add a total row. |
| 18 | `search_customer` | LIKE, ORDER BY, LIMIT | Demonstrate controlled pattern matching against synthetic emails. |

### Concepts not exposed through the browser

DDL, UPDATE, DELETE, transaction control, COMMIT, and ROLLBACK are kept out of the query runner by design. The backend financial endpoints demonstrate ACID transactions. `../database/demo_operations.sql` provides commented manual examples for a disposable Workbench database. The dashboard results may vary as the user changes database rows.
