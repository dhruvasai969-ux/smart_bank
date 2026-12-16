CREATE DATABASE IF NOT EXISTS smartbank
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE smartbank;

CREATE TABLE IF NOT EXISTS branch (
  branch_id INT AUTO_INCREMENT PRIMARY KEY,
  branch_name VARCHAR(100) NOT NULL,
  city VARCHAR(80) NOT NULL,
  state VARCHAR(80) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_branch_name_city (branch_name, city)
);

CREATE TABLE IF NOT EXISTS employee (
  employee_id INT AUTO_INCREMENT PRIMARY KEY,
  branch_id INT NOT NULL,
  first_name VARCHAR(60) NOT NULL,
  last_name VARCHAR(60) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  role_name VARCHAR(60) NOT NULL,
  hire_date DATE NOT NULL,
  CONSTRAINT fk_sb_employee_branch
    FOREIGN KEY (branch_id) REFERENCES branch(branch_id)
);

CREATE TABLE IF NOT EXISTS customer (
  customer_id INT AUTO_INCREMENT PRIMARY KEY,
  employee_id INT NULL,
  first_name VARCHAR(60) NOT NULL,
  last_name VARCHAR(60) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL UNIQUE,
  city VARCHAR(80) NOT NULL,
  state VARCHAR(80) NOT NULL,
  created_at DATE NOT NULL,
  CONSTRAINT fk_sb_customer_employee
    FOREIGN KEY (employee_id) REFERENCES employee(employee_id)
    ON DELETE SET NULL,
  INDEX idx_customer_name (last_name, first_name),
  INDEX idx_customer_created (created_at)
);

CREATE TABLE IF NOT EXISTS account (
  account_id INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  branch_id INT NOT NULL,
  account_number CHAR(12) NOT NULL UNIQUE,
  account_type ENUM('SAVINGS', 'CURRENT', 'FIXED_DEPOSIT') NOT NULL,
  balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
  status ENUM('ACTIVE', 'INACTIVE', 'FROZEN') NOT NULL DEFAULT 'ACTIVE',
  opened_on DATE NOT NULL,
  CONSTRAINT chk_sb_account_balance CHECK (balance >= 0),
  CONSTRAINT fk_sb_account_customer
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
  CONSTRAINT fk_sb_account_branch
    FOREIGN KEY (branch_id) REFERENCES branch(branch_id),
  INDEX idx_account_customer (customer_id),
  INDEX idx_account_type_status (account_type, status)
);

CREATE TABLE IF NOT EXISTS bank_transaction (
  transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  related_account_id INT NULL,
  transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT') NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  occurred_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  description VARCHAR(180) NOT NULL DEFAULT '',
  CONSTRAINT chk_sb_transaction_amount CHECK (amount > 0),
  CONSTRAINT fk_sb_tx_account
    FOREIGN KEY (account_id) REFERENCES account(account_id),
  CONSTRAINT fk_sb_tx_related_account
    FOREIGN KEY (related_account_id) REFERENCES account(account_id),
  INDEX idx_tx_account_date (account_id, occurred_at),
  INDEX idx_tx_type_date (transaction_type, occurred_at)
);

CREATE TABLE IF NOT EXISTS loan (
  loan_id INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  employee_id INT NULL,
  loan_type ENUM('HOME', 'PERSONAL', 'EDUCATION', 'VEHICLE', 'BUSINESS') NOT NULL,
  principal_amount DECIMAL(14,2) NOT NULL,
  outstanding_amount DECIMAL(14,2) NOT NULL,
  interest_rate DECIMAL(5,2) NOT NULL,
  issued_on DATE NOT NULL,
  status ENUM('ACTIVE', 'PAID', 'DEFAULTED', 'PENDING') NOT NULL DEFAULT 'ACTIVE',
  CONSTRAINT chk_sb_loan_amounts
    CHECK (
      principal_amount > 0
      AND outstanding_amount >= 0
      AND outstanding_amount <= principal_amount
    ),
  CONSTRAINT chk_sb_loan_rate CHECK (interest_rate >= 0),
  CONSTRAINT fk_sb_loan_customer
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
  CONSTRAINT fk_sb_loan_employee
    FOREIGN KEY (employee_id) REFERENCES employee(employee_id)
    ON DELETE SET NULL,
  INDEX idx_loan_customer (customer_id),
  INDEX idx_loan_type_status (loan_type, status)
);

CREATE TABLE IF NOT EXISTS loan_payment (
  payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  loan_id INT NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  paid_on DATE NOT NULL,
  CONSTRAINT chk_sb_payment_amount CHECK (amount > 0),
  CONSTRAINT fk_sb_payment_loan
    FOREIGN KEY (loan_id) REFERENCES loan(loan_id),
  INDEX idx_payment_loan_date (loan_id, paid_on)
);
select * from customer;