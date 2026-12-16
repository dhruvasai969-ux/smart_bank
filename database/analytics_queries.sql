USE smartbank;
-- Dashboard KPIs
SELECT (SELECT COUNT(*) FROM customer) AS customers,
       (SELECT COUNT(*) FROM account) AS accounts,
       (SELECT COALESCE(SUM(amount),0) FROM bank_transaction WHERE transaction_type IN ('DEPOSIT','TRANSFER_IN')) AS deposits,
       (SELECT COALESCE(SUM(amount),0) FROM bank_transaction WHERE transaction_type IN ('WITHDRAWAL','TRANSFER_OUT')) AS withdrawals,
       (SELECT COALESCE(AVG(balance),0) FROM account) AS avg_balance,
       (SELECT COALESCE(SUM(outstanding_amount),0) FROM loan WHERE status='ACTIVE') AS outstanding_loans;
-- Customer growth by month
SELECT DATE_FORMAT(created_at,'%Y-%m') month, COUNT(*) customers FROM customer GROUP BY month ORDER BY month;
-- Account type and average balance
SELECT account_type,COUNT(*) accounts,AVG(balance) average_balance FROM account GROUP BY account_type ORDER BY accounts DESC;
-- Monthly incoming and outgoing activity
SELECT * FROM v_monthly_transaction_volume ORDER BY month;
-- Top customers by ledger activity
SELECT c.customer_id,CONCAT(c.first_name,' ',c.last_name) customer,COUNT(t.transaction_id) activity,
       COALESCE(SUM(t.amount),0) gross_volume
FROM customer c JOIN account a ON a.customer_id=c.customer_id LEFT JOIN bank_transaction t ON t.account_id=a.account_id
GROUP BY c.customer_id,customer ORDER BY activity DESC LIMIT 10;
-- Customers with multiple accounts
SELECT c.customer_id,CONCAT(c.first_name,' ',c.last_name) customer,COUNT(a.account_id) account_count
FROM customer c JOIN account a ON a.customer_id=c.customer_id GROUP BY c.customer_id,customer HAVING COUNT(a.account_id)>1;
-- Accounts without ledger activity
SELECT a.account_id,a.account_number,a.balance,c.first_name,c.last_name FROM account a
JOIN customer c ON c.customer_id=a.customer_id LEFT JOIN bank_transaction t ON t.account_id=a.account_id
WHERE t.transaction_id IS NULL;
-- Loans above the average principal
SELECT l.loan_id,l.loan_type,l.principal_amount,c.first_name,c.last_name FROM loan l
JOIN customer c ON c.customer_id=l.customer_id WHERE l.principal_amount>(SELECT AVG(principal_amount) FROM loan);
-- Branch-wise account balances
SELECT b.branch_name,COUNT(a.account_id) accounts,SUM(a.balance) total_balance FROM branch b
LEFT JOIN account a ON a.branch_id=b.branch_id GROUP BY b.branch_id,b.branch_name ORDER BY total_balance DESC;
