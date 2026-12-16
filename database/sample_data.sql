USE smartbank;
INSERT INTO branch(branch_name,city,state) VALUES
('Central','Pune','Maharashtra'),('Riverside','Mumbai','Maharashtra'),('Green Park','Delhi','Delhi'),('Lake View','Bengaluru','Karnataka');
INSERT INTO employee(branch_id,first_name,last_name,email,role_name,hire_date) VALUES
(1,'Aarav','Mehta','aarav.mehta@smartbank.demo','Branch Manager','2019-04-12'),(1,'Diya','Nair','diya.nair@smartbank.demo','Account Officer','2021-08-01'),
(1,'Kabir','Shah','kabir.shah@smartbank.demo','Loan Officer','2020-02-15'),(2,'Anaya','Rao','anaya.rao@smartbank.demo','Branch Manager','2018-11-20'),
(2,'Vivaan','Das','vivaan.das@smartbank.demo','Account Officer','2022-01-10'),(2,'Ishita','Kapoor','ishita.kapoor@smartbank.demo','Loan Officer','2020-06-05'),
(3,'Arjun','Iyer','arjun.iyer@smartbank.demo','Branch Manager','2017-03-18'),(3,'Sara','Khan','sara.khan@smartbank.demo','Account Officer','2023-07-11'),
(4,'Neel','Patel','neel.patel@smartbank.demo','Branch Manager','2019-09-09'),(4,'Mira','Joshi','mira.joshi@smartbank.demo','Account Officer','2022-12-02');
INSERT INTO customer(employee_id,first_name,last_name,email,phone,city,state,created_at) VALUES
(2,'Aditi','Sharma','aditi.sharma@example.test','9000000001','Pune','Maharashtra','2024-01-12'),(2,'Rohan','Verma','rohan.verma@example.test','9000000002','Pune','Maharashtra','2024-02-09'),
(2,'Meera','Iyer','meera.iyer@example.test','9000000003','Pune','Maharashtra','2024-02-21'),(3,'Ishaan','Gupta','ishaan.gupta@example.test','9000000004','Pune','Maharashtra','2024-03-14'),
(3,'Tara','Reddy','tara.reddy@example.test','9000000005','Pune','Maharashtra','2024-04-04'),(3,'Dev','Malhotra','dev.malhotra@example.test','9000000006','Pune','Maharashtra','2024-05-19'),
(5,'Nisha','Bose','nisha.bose@example.test','9000000007','Mumbai','Maharashtra','2024-01-25'),(5,'Advik','Kulkarni','advik.kulkarni@example.test','9000000008','Mumbai','Maharashtra','2024-03-02'),
(5,'Myra','Sen','myra.sen@example.test','9000000009','Mumbai','Maharashtra','2024-04-17'),(6,'Reyansh','Jain','reyansh.jain@example.test','9000000010','Mumbai','Maharashtra','2024-06-03'),
(6,'Zoya','Ali','zoya.ali@example.test','9000000011','Mumbai','Maharashtra','2024-07-28'),(6,'Aarush','Desai','aarush.desai@example.test','9000000012','Mumbai','Maharashtra','2024-08-16'),
(8,'Kiara','Menon','kiara.menon@example.test','9000000013','Delhi','Delhi','2024-02-13'),(8,'Vihaan','Saxena','vihaan.saxena@example.test','9000000014','Delhi','Delhi','2024-03-25'),
(8,'Anika','Pillai','anika.pillai@example.test','9000000015','Delhi','Delhi','2024-05-06'),(7,'Dhruv','Bhat','dhruv.bhat@example.test','9000000016','Delhi','Delhi','2024-06-22'),
(10,'Saanvi','Chopra','saanvi.chopra@example.test','9000000017','Bengaluru','Karnataka','2024-01-31'),(10,'Kian','Mishra','kian.mishra@example.test','9000000018','Bengaluru','Karnataka','2024-04-09'),
(10,'Riya','Thomas','riya.thomas@example.test','9000000019','Bengaluru','Karnataka','2024-07-12'),(9,'Atharv','Pawar','atharv.pawar@example.test','9000000020','Bengaluru','Karnataka','2024-09-01');
INSERT INTO account(customer_id,branch_id,account_number,account_type,balance,status,opened_on) VALUES
(1,1,'SB0000000001','SAVINGS',85000,'ACTIVE','2024-01-12'),(1,1,'SB0000000002','FIXED_DEPOSIT',125000,'ACTIVE','2024-02-01'),(2,1,'SB0000000003','SAVINGS',42500,'ACTIVE','2024-02-09'),
(3,1,'SB0000000004','CURRENT',97000,'ACTIVE','2024-02-21'),(4,1,'SB0000000005','SAVINGS',18200,'ACTIVE','2024-03-14'),(5,1,'SB0000000006','SAVINGS',63300,'ACTIVE','2024-04-04'),
(6,1,'SB0000000007','CURRENT',121000,'ACTIVE','2024-05-19'),(7,2,'SB0000000008','SAVINGS',56000,'ACTIVE','2024-01-25'),(7,2,'SB0000000009','FIXED_DEPOSIT',200000,'ACTIVE','2024-02-02'),
(8,2,'SB0000000010','CURRENT',73500,'ACTIVE','2024-03-02'),(9,2,'SB0000000011','SAVINGS',39200,'ACTIVE','2024-04-17'),(10,2,'SB0000000012','SAVINGS',118000,'ACTIVE','2024-06-03'),
(11,2,'SB0000000013','CURRENT',28400,'ACTIVE','2024-07-28'),(12,2,'SB0000000014','SAVINGS',91200,'ACTIVE','2024-08-16'),(13,3,'SB0000000015','SAVINGS',67200,'ACTIVE','2024-02-13'),
(14,3,'SB0000000016','CURRENT',157000,'ACTIVE','2024-03-25'),(15,3,'SB0000000017','SAVINGS',34100,'INACTIVE','2024-05-06'),(16,3,'SB0000000018','SAVINGS',80800,'ACTIVE','2024-06-22'),
(17,4,'SB0000000019','SAVINGS',132000,'ACTIVE','2024-01-31'),(17,4,'SB0000000020','FIXED_DEPOSIT',250000,'ACTIVE','2024-02-12'),(18,4,'SB0000000021','CURRENT',47500,'ACTIVE','2024-04-09'),
(19,4,'SB0000000022','SAVINGS',22400,'ACTIVE','2024-07-12'),(20,4,'SB0000000023','SAVINGS',69500,'ACTIVE','2024-09-01'),(2,1,'SB0000000024','CURRENT',34900,'ACTIVE','2024-10-05'),
(8,2,'SB0000000025','SAVINGS',52800,'FROZEN','2024-10-17');
INSERT INTO loan(customer_id,employee_id,loan_type,principal_amount,outstanding_amount,interest_rate,issued_on,status) VALUES
(1,3,'HOME',1200000,890000,7.50,'2024-02-10','ACTIVE'),(2,3,'EDUCATION',350000,220000,6.25,'2024-03-15','ACTIVE'),(3,6,'PERSONAL',180000,90000,10.50,'2024-04-01','ACTIVE'),
(4,3,'VEHICLE',650000,410000,8.00,'2024-05-14','ACTIVE'),(5,6,'EDUCATION',240000,120000,6.50,'2024-06-20','ACTIVE'),(6,3,'BUSINESS',900000,700000,9.25,'2024-07-08','ACTIVE'),
(7,6,'HOME',1500000,1100000,7.25,'2024-08-19','ACTIVE'),(8,6,'PERSONAL',125000,0,11.00,'2024-02-11','PAID'),(9,3,'VEHICLE',520000,260000,8.25,'2024-09-03','ACTIVE'),
(10,6,'EDUCATION',400000,300000,6.00,'2024-10-16','ACTIVE'),(11,3,'PERSONAL',95000,95000,11.50,'2024-11-05','ACTIVE'),(12,6,'BUSINESS',750000,525000,9.00,'2024-12-01','ACTIVE'),
(13,8,'HOME',1800000,1420000,7.10,'2024-03-02','ACTIVE'),(14,8,'EDUCATION',280000,180000,6.40,'2024-05-12','ACTIVE'),(17,10,'VEHICLE',600000,0,8.10,'2024-07-04','PAID');
INSERT INTO loan_payment(loan_id,amount,paid_on) VALUES
(1,25000,'2024-03-10'),(1,25000,'2024-04-10'),(2,10000,'2024-04-15'),(3,15000,'2024-05-01'),(4,20000,'2024-06-14'),
(5,10000,'2024-07-20'),(6,25000,'2024-08-08'),(7,30000,'2024-09-19'),(8,125000,'2024-12-11'),(9,20000,'2024-10-03'),
(10,10000,'2024-11-16'),(12,25000,'2025-01-01'),(13,30000,'2024-04-02'),(14,10000,'2024-06-12'),(15,600000,'2025-01-04');

-- 100 reproducible ledger rows; balances above represent current snapshots.
INSERT INTO bank_transaction(account_id,related_account_id,transaction_type,amount,occurred_at,description)
SELECT 1+MOD(1+units.d+10*tens.d-1,25),NULL,
       IF(MOD(1+units.d+10*tens.d,3)=0,'WITHDRAWAL','DEPOSIT'),
       CAST(500+MOD((1+units.d+10*tens.d)*137,9500) AS DECIMAL(14,2)),
       DATE_ADD('2025-01-01 09:00:00',INTERVAL (1+units.d+10*tens.d)*3 DAY),
       CONCAT('Synthetic demo activity ',1+units.d+10*tens.d)
FROM (SELECT 0 d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
      UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) units
CROSS JOIN (SELECT 0 d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
      UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) tens;
