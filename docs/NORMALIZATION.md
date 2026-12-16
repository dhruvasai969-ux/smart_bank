# Normalization to Third Normal Form

## Initial unnormalized idea

A single spreadsheet-like `BANK_RECORD` could contain customer name/contact, employee and branch details, account type/balance, many transaction columns, loan fields, and repeated repayment fields. It causes repeating groups, duplicated facts, and update anomalies. A customer with two accounts repeats the profile; a transaction list cannot fit naturally into one atomic row.

## Functional dependencies

```text
branch_id → branch_name, city, state, created_at
employee_id → branch_id, first_name, last_name, email, role_name, hire_date
customer_id → employee_id, first_name, last_name, email, phone, city, state, created_at
account_id → customer_id, branch_id, account_number, account_type, balance, status, opened_on
transaction_id → account_id, related_account_id, transaction_type, amount, occurred_at, description
loan_id → customer_id, employee_id, loan_type, principal_amount, outstanding_amount, interest_rate, issued_on, status
payment_id → loan_id, amount, paid_on
```

Unique email, phone, branch-name/city, and account number constraints provide alternate candidate identifiers where appropriate.

## 1NF

Split repeating account, transaction, and payment groups into individual rows. Every attribute contains one value, and each row has a primary key. No list of transactions is stored inside a customer cell.

## 2NF

The final tables use single-column primary keys. Therefore no non-key attribute can depend on only part of a composite key. Customer facts depend on `customer_id`; account facts depend on `account_id`; each event has its own event ID.

## 3NF

Remove transitive facts from the initial record: branch city/name is stored once under `branch_id`; employee details under `employee_id`; customer contact facts under `customer_id`; loan payments in their own table. An account stores branch/customer keys rather than repeating their names. Transaction rows store account references rather than customer/branch labels. Each non-key attribute depends on its table key, the whole key, and nothing but the key.

## Final decomposition and trade-offs

The resulting relations are `BRANCH`, `EMPLOYEE`, `CUSTOMER`, `ACCOUNT`, `BANK_TRANSACTION`, `LOAN`, and `LOAN_PAYMENT`, as detailed in `DATABASE_DESIGN.md`. The account balance is intentionally maintained as a current snapshot for quick display. Deposits, withdrawals, and transfers update that snapshot and append corresponding ledger events atomically. The seed's initial ledger is a synthetic activity sample rather than a complete reconstruction of seeded opening balances; do not interpret its sum as a reconciliation statement.
