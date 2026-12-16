# ER diagram and relationships

```mermaid
erDiagram
  BRANCH ||--o{ EMPLOYEE : employs
  BRANCH ||--o{ ACCOUNT : services
  EMPLOYEE o|--o{ CUSTOMER : assigned_to
  EMPLOYEE o|--o{ LOAN : handles
  CUSTOMER ||--o{ ACCOUNT : owns
  CUSTOMER ||--o{ LOAN : applies_for
  ACCOUNT ||--o{ BANK_TRANSACTION : has_ledger_entries
  ACCOUNT o|--o{ BANK_TRANSACTION : transfer_counterpart
  LOAN ||--o{ LOAN_PAYMENT : receives
  BRANCH {
    int branch_id PK
    varchar branch_name
    varchar city
    varchar state
  }
  EMPLOYEE {
    int employee_id PK
    int branch_id FK
    varchar email UK
    varchar role_name
  }
  CUSTOMER {
    int customer_id PK
    int employee_id FK
    varchar email UK
    varchar phone UK
  }
  ACCOUNT {
    int account_id PK
    int customer_id FK
    int branch_id FK
    char account_number UK
    decimal balance
  }
  BANK_TRANSACTION {
    bigint transaction_id PK
    int account_id FK
    int related_account_id FK
    decimal amount
    datetime occurred_at
  }
  LOAN {
    int loan_id PK
    int customer_id FK
    int employee_id FK
    decimal principal_amount
    decimal outstanding_amount
  }
  LOAN_PAYMENT {
    bigint payment_id PK
    int loan_id FK
    decimal amount
    date paid_on
  }
```

## Entity notes

- **Branch** stores a service location. It is referenced by staff and accounts.
- **Employee** has a branch, unique email, role, and hire date. Assignment to customers/loans is optional.
- **Customer** is a synthetic profile. A unique email and phone prevent duplicate contact identifiers.
- **Account** is owned by exactly one customer and serviced by one branch. One customer may own multiple accounts. `balance` is a nonnegative DECIMAL snapshot.
- **Bank transaction** is a ledger event for one account, with an optional related account for transfers. A transfer creates a debit-side row and a credit-side row in the same database transaction.
- **Loan** belongs to one customer and records principal, current outstanding amount, type, rate, issue date, and status.
- **Loan payment** records a repayment event. The demonstration seed provides a small illustrative set; it is not a complete amortization schedule.

All seven entities are strong entities with their own primary key. Foreign keys enforce the listed participation. `ON DELETE SET NULL` is used for optional employee references; customer/account/loan/payment history is protected by restrictive foreign keys.
