USE smartbank;
CREATE OR REPLACE VIEW v_customer_account AS
SELECT c.customer_id, CONCAT(c.first_name,' ',c.last_name) AS customer_name,
       c.city, a.account_id, a.account_number, a.account_type, a.balance, a.status, b.branch_name
FROM customer c JOIN account a ON a.customer_id=c.customer_id JOIN branch b ON b.branch_id=a.branch_id;

CREATE OR REPLACE VIEW v_monthly_transaction_volume AS
SELECT DATE_FORMAT(occurred_at,'%Y-%m') AS month,
       SUM(CASE WHEN transaction_type IN ('DEPOSIT','TRANSFER_IN') THEN amount ELSE 0 END) AS incoming,
       SUM(CASE WHEN transaction_type IN ('WITHDRAWAL','TRANSFER_OUT') THEN amount ELSE 0 END) AS outgoing,
       COUNT(*) AS transaction_count
FROM bank_transaction GROUP BY DATE_FORMAT(occurred_at,'%Y-%m');
