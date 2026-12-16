USE smartbank;
-- Examples for manual Workbench demonstration. Use a fresh test account if you execute them.
START TRANSACTION;
UPDATE account SET balance=balance+250.00 WHERE account_id=1 AND status='ACTIVE';
INSERT INTO bank_transaction(account_id,transaction_type,amount,description)
SELECT 1,'DEPOSIT',250.00,'Manual SQL lab demonstration' WHERE ROW_COUNT() >= 0;
COMMIT;

-- Rollback demonstration: the balance change is intentionally discarded.
START TRANSACTION;
UPDATE account SET balance=balance-1.00 WHERE account_id=1 AND balance>=1.00;
ROLLBACK;

-- Safe illustrative statements; adapt identifiers and inspect affected rows first.
UPDATE account SET status='INACTIVE' WHERE account_id=25;
SELECT account_id,account_number,status FROM account WHERE account_id=25;
-- DELETE FROM customer WHERE customer_id=20; -- blocked by FK when related rows exist; intentionally commented.
