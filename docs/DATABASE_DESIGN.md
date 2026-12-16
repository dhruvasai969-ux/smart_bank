# Database design

## Scope and assumptions

The model supports a classroom demonstration of branches, employees, customers, accounts, transaction entries, loans, and repayments. People and balances are fictional. Each account has one owner. Joint ownership, currency conversion, interest accrual, overdrafts, authentication, and payment settlement are out of scope. Money uses `DECIMAL(14,2)`, never floating-point types.

## Relational schema

```text
BRANCH(branch_id PK, branch_name, city, state, created_at)
EMPLOYEE(employee_id PK, branch_id FK→BRANCH, first_name, last_name, email UQ, role_name, hire_date)
CUSTOMER(customer_id PK, employee_id FK→EMPLOYEE nullable, first_name, last_name, email UQ, phone UQ, city, state, created_at)
ACCOUNT(account_id PK, customer_id FK→CUSTOMER, branch_id FK→BRANCH, account_number UQ, account_type, balance, status, opened_on)
BANK_TRANSACTION(transaction_id PK, account_id FK→ACCOUNT, related_account_id FK→ACCOUNT nullable, transaction_type, amount, occurred_at, description)
LOAN(loan_id PK, customer_id FK→CUSTOMER, employee_id FK→EMPLOYEE nullable, loan_type, principal_amount, outstanding_amount, interest_rate, issued_on, status)
LOAN_PAYMENT(payment_id PK, loan_id FK→LOAN, amount, paid_on)
```

## Integrity rules

- Required identifying and descriptive values are `NOT NULL`; email, phone, branch-name/city, and account number uniqueness is enforced.
- Account and loan balances cannot be negative. A loan outstanding balance cannot exceed principal. Transaction and payment amounts must be positive. Loan rates cannot be negative.
- Foreign keys preserve ownership and ledger history. Delete endpoints report a conflict when dependent rows exist.
- Monetary precision is decimal. Useful indexes cover customer names/creation date, account owner/type/status, transaction account/date and type/date, loan customer/type/status, and payment loan/date.
- Financial API operations use parameterized JDBC. Browser-provided arbitrary SQL is never executed.

## Views and scripts

- `../database/schema.sql` creates the database and tables.
- `../database/views.sql` defines customer/account and monthly ledger views.
- `../database/sample_data.sql` seeds fictional records (20 customers, 25 accounts, 10 employees, 15 loans, 100 ledger rows, and 15 repayment samples).
- `../database/analytics_queries.sql` contains reusable analytical SELECT statements.
- `../database/demo_operations.sql` contains a commit and rollback illustration; read its comments and run only on a disposable demo database.
