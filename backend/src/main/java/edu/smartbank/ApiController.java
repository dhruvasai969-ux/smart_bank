package edu.smartbank;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class ApiController {
    private final JdbcTemplate db;
    public ApiController(JdbcTemplate db) { this.db = db; }

    @GetMapping("/health") public Map<String,Object> health() {
        return Map.of("status", "ok", "database", db.queryForObject("SELECT DATABASE()", String.class));
    }

    @GetMapping("/customers") public List<Map<String,Object>> customers() {
        return db.queryForList("SELECT c.*, CONCAT(c.first_name,' ',c.last_name) name, COUNT(DISTINCT a.account_id) account_count FROM customer c LEFT JOIN account a ON a.customer_id=c.customer_id GROUP BY c.customer_id ORDER BY c.customer_id");
    }
    @PostMapping("/customers") public Map<String,Object> addCustomer(@RequestBody Map<String,Object> x) {
        db.update("INSERT INTO customer(employee_id,first_name,last_name,email,phone,city,state,created_at) VALUES(?,?,?,?,?,?,?,?)",
          nullableInt(x.get("employee_id")), required(x,"first_name"), required(x,"last_name"), required(x,"email"), required(x,"phone"), required(x,"city"), required(x,"state"), required(x,"created_at"));
        return Map.of("id", db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class), "message", "Customer created");
    }
    @PutMapping("/customers/{id}") public Map<String,String> updateCustomer(@PathVariable int id,@RequestBody Map<String,Object> x) {
        int changed=db.update("UPDATE customer SET first_name=?,last_name=?,email=?,phone=?,city=?,state=?,created_at=? WHERE customer_id=?",
          required(x,"first_name"),required(x,"last_name"),required(x,"email"),required(x,"phone"),required(x,"city"),required(x,"state"),required(x,"created_at"),id);
        if(changed==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"); return Map.of("message","Customer updated");
    }
    @DeleteMapping("/customers/{id}") public Map<String,String> deleteCustomer(@PathVariable int id) {
        try { db.update("DELETE FROM customer WHERE customer_id=?", id); return Map.of("message","Customer deleted"); }
        catch (org.springframework.dao.DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Customer has accounts or loans and cannot be deleted"); }
    }

    @GetMapping("/accounts") public List<Map<String,Object>> accounts() {
        return db.queryForList("SELECT a.*, CONCAT(c.first_name,' ',c.last_name) customer_name, b.branch_name FROM account a JOIN customer c ON c.customer_id=a.customer_id JOIN branch b ON b.branch_id=a.branch_id ORDER BY a.account_id");
    }
    @PostMapping("/accounts") public Map<String,Object> addAccount(@RequestBody Map<String,Object> x) {
        db.update("INSERT INTO account(customer_id,branch_id,account_number,account_type,balance,status,opened_on) VALUES(?,?,?,?,?,?,?)",
          requiredInt(x,"customer_id"), requiredInt(x,"branch_id"), required(x,"account_number"), required(x,"account_type"), new BigDecimal(x.get("balance").toString()), x.getOrDefault("status","ACTIVE"), required(x,"opened_on"));
        return Map.of("id", db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class), "message", "Account created");
    }
    @PutMapping("/accounts/{id}") public Map<String,String> updateAccount(@PathVariable int id,@RequestBody Map<String,Object> x) {
        int changed=db.update("UPDATE account SET customer_id=?,branch_id=?,account_number=?,account_type=?,balance=?,opened_on=? WHERE account_id=?",
          requiredInt(x,"customer_id"),requiredInt(x,"branch_id"),required(x,"account_number"),required(x,"account_type"),new BigDecimal(x.get("balance").toString()),required(x,"opened_on"),id);
        if(changed==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"); return Map.of("message","Account updated");
    }
    @DeleteMapping("/accounts/{id}") public Map<String,String> deleteAccount(@PathVariable int id) {
        try { if(db.update("DELETE FROM account WHERE account_id=?",id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"); return Map.of("message","Account deleted"); }
        catch(org.springframework.dao.DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Account has transaction records and cannot be deleted"); }
    }
    @PatchMapping("/accounts/{id}/status") public Map<String,String> setAccountStatus(@PathVariable int id,@RequestBody Map<String,String> x) {
        String status=x.getOrDefault("status",""); if (!Set.of("ACTIVE","INACTIVE","FROZEN").contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid account status");
        if (db.update("UPDATE account SET status=? WHERE account_id=?",status,id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found");
        return Map.of("message","Account status updated");
    }

    @GetMapping("/transactions") public List<Map<String,Object>> transactions() {
        return db.queryForList("SELECT t.*,a.account_number,CONCAT(c.first_name,' ',c.last_name) customer_name FROM bank_transaction t JOIN account a ON a.account_id=t.account_id JOIN customer c ON c.customer_id=a.customer_id ORDER BY t.occurred_at DESC,t.transaction_id DESC LIMIT 200");
    }
    @PostMapping("/transactions/deposit") @Transactional public Map<String,Object> deposit(@RequestBody Map<String,Object> x) {
        int id=requiredInt(x,"account_id"); BigDecimal amount=positiveAmount(x); Map<String,Object> a=lockAccount(id); requireActive(a);
        db.update("UPDATE account SET balance=balance+? WHERE account_id=?",amount,id);
        db.update("INSERT INTO bank_transaction(account_id,transaction_type,amount,description) VALUES(?,'DEPOSIT',?,?)",id,amount,x.getOrDefault("description","Counter deposit"));
        return Map.of("message","Deposit recorded", "balance", ((BigDecimal)a.get("balance")).add(amount));
    }
    @PostMapping("/transactions/withdraw") @Transactional public Map<String,Object> withdraw(@RequestBody Map<String,Object> x) {
        int id=requiredInt(x,"account_id"); BigDecimal amount=positiveAmount(x); Map<String,Object> a=lockAccount(id); requireActive(a);
        BigDecimal balance=(BigDecimal)a.get("balance"); if(balance.compareTo(amount)<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient funds");
        db.update("UPDATE account SET balance=balance-? WHERE account_id=?",amount,id);
        db.update("INSERT INTO bank_transaction(account_id,transaction_type,amount,description) VALUES(?,'WITHDRAWAL',?,?)",id,amount,x.getOrDefault("description","Counter withdrawal"));
        return Map.of("message","Withdrawal recorded", "balance", balance.subtract(amount));
    }
    @PostMapping("/transactions/transfer") @Transactional public Map<String,Object> transfer(@RequestBody Map<String,Object> x) {
        int from=requiredInt(x,"from_account_id"), to=requiredInt(x,"to_account_id"); if(from==to) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose two different accounts");
        BigDecimal amount=positiveAmount(x); int first=Math.min(from,to),second=Math.max(from,to); Map<Integer,Map<String,Object>> locked=new HashMap<>();
        locked.put(first,lockAccount(first)); locked.put(second,lockAccount(second)); Map<String,Object> debit=locked.get(from),credit=locked.get(to); requireActive(debit); requireActive(credit);
        BigDecimal balance=(BigDecimal)debit.get("balance"); if(balance.compareTo(amount)<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient funds");
        db.update("UPDATE account SET balance=balance-? WHERE account_id=?",amount,from); db.update("UPDATE account SET balance=balance+? WHERE account_id=?",amount,to);
        db.update("INSERT INTO bank_transaction(account_id,related_account_id,transaction_type,amount,description) VALUES(?,?,'TRANSFER_OUT',?,?)",from,to,amount,"Transfer to account "+to);
        db.update("INSERT INTO bank_transaction(account_id,related_account_id,transaction_type,amount,description) VALUES(?,?,'TRANSFER_IN',?,?)",to,from,amount,"Transfer from account "+from);
        return Map.of("message","Transfer completed", "amount",amount);
    }

    @GetMapping("/loans") public List<Map<String,Object>> loans() {
        return db.queryForList("SELECT l.*,CONCAT(c.first_name,' ',c.last_name) customer_name FROM loan l JOIN customer c ON c.customer_id=l.customer_id ORDER BY l.loan_id");
    }
    @PostMapping("/loans") public Map<String,Object> addLoan(@RequestBody Map<String,Object> x) {
        BigDecimal principal=new BigDecimal(x.get("principal_amount").toString()),outstanding=new BigDecimal(x.getOrDefault("outstanding_amount",principal).toString());
        db.update("INSERT INTO loan(customer_id,employee_id,loan_type,principal_amount,outstanding_amount,interest_rate,issued_on,status) VALUES(?,?,?,?,?,?,?,?)",
          requiredInt(x,"customer_id"),nullableInt(x.get("employee_id")),required(x,"loan_type"),principal,outstanding,new BigDecimal(x.get("interest_rate").toString()),required(x,"issued_on"),x.getOrDefault("status","ACTIVE"));
        return Map.of("id",db.queryForObject("SELECT LAST_INSERT_ID()",Integer.class),"message","Loan created");
    }
    @PutMapping("/loans/{id}") public Map<String,String> updateLoan(@PathVariable int id,@RequestBody Map<String,Object> x) {
        int changed=db.update("UPDATE loan SET customer_id=?,employee_id=?,loan_type=?,principal_amount=?,outstanding_amount=?,interest_rate=?,issued_on=?,status=? WHERE loan_id=?",
          requiredInt(x,"customer_id"),nullableInt(x.get("employee_id")),required(x,"loan_type"),new BigDecimal(x.get("principal_amount").toString()),new BigDecimal(x.get("outstanding_amount").toString()),new BigDecimal(x.get("interest_rate").toString()),required(x,"issued_on"),required(x,"status"),id);
        if(changed==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Loan not found"); return Map.of("message","Loan updated");
    }
    @DeleteMapping("/loans/{id}") public Map<String,String> deleteLoan(@PathVariable int id) {
        try { if(db.update("DELETE FROM loan WHERE loan_id=?",id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Loan not found"); return Map.of("message","Loan deleted"); }
        catch(org.springframework.dao.DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Loan has payment records and cannot be deleted"); }
    }
    @GetMapping("/employees") public List<Map<String,Object>> employees() { return db.queryForList("SELECT e.*,b.branch_name FROM employee e JOIN branch b ON b.branch_id=e.branch_id ORDER BY e.employee_id"); }
    @PostMapping("/employees") public Map<String,Object> addEmployee(@RequestBody Map<String,Object> x) {
        db.update("INSERT INTO employee(branch_id,first_name,last_name,email,role_name,hire_date) VALUES(?,?,?,?,?,?)",requiredInt(x,"branch_id"),required(x,"first_name"),required(x,"last_name"),required(x,"email"),required(x,"role_name"),required(x,"hire_date"));
        return Map.of("id",db.queryForObject("SELECT LAST_INSERT_ID()",Integer.class),"message","Employee created");
    }
    @PutMapping("/employees/{id}") public Map<String,String> updateEmployee(@PathVariable int id,@RequestBody Map<String,Object> x) {
        int changed=db.update("UPDATE employee SET branch_id=?,first_name=?,last_name=?,email=?,role_name=?,hire_date=? WHERE employee_id=?",requiredInt(x,"branch_id"),required(x,"first_name"),required(x,"last_name"),required(x,"email"),required(x,"role_name"),required(x,"hire_date"),id);
        if(changed==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found"); return Map.of("message","Employee updated");
    }
    @DeleteMapping("/employees/{id}") public Map<String,String> deleteEmployee(@PathVariable int id) {
        try { if(db.update("DELETE FROM employee WHERE employee_id=?",id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found"); return Map.of("message","Employee deleted"); }
        catch(org.springframework.dao.DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Employee is referenced by customers or loans and cannot be deleted"); }
    }

    @GetMapping("/analytics/overview") public Map<String,Object> overview() {
        return db.queryForMap("SELECT (SELECT COUNT(*) FROM customer) customers,(SELECT COUNT(*) FROM account) accounts,(SELECT COALESCE(SUM(amount),0) FROM bank_transaction WHERE transaction_type IN ('DEPOSIT','TRANSFER_IN')) deposits,(SELECT COALESCE(SUM(amount),0) FROM bank_transaction WHERE transaction_type IN ('WITHDRAWAL','TRANSFER_OUT')) withdrawals,(SELECT COALESCE(AVG(balance),0) FROM account) average_balance,(SELECT COALESCE(SUM(outstanding_amount),0) FROM loan WHERE status='ACTIVE') outstanding_loans,(SELECT COUNT(*) FROM account WHERE status='ACTIVE') active_accounts,(SELECT COUNT(*) FROM account WHERE status<>'ACTIVE') inactive_accounts,(SELECT COUNT(*) FROM bank_transaction) transaction_count");
    }
    @GetMapping("/analytics/monthly") public List<Map<String,Object>> monthly() { return db.queryForList("SELECT * FROM v_monthly_transaction_volume ORDER BY month"); }
    @GetMapping("/analytics/customer-growth") public List<Map<String,Object>> customerGrowth() { return db.queryForList("SELECT DATE_FORMAT(created_at,'%Y-%m') month,COUNT(*) customers FROM customer GROUP BY month ORDER BY month"); }
    @GetMapping("/analytics/daily") public List<Map<String,Object>> dailyActivity() { return db.queryForList("SELECT DATE(occurred_at) day,COUNT(*) transactions,SUM(amount) gross_volume FROM bank_transaction GROUP BY DATE(occurred_at) ORDER BY day DESC LIMIT 30"); }
    @GetMapping("/analytics/transaction-types") public List<Map<String,Object>> transactionTypes() { return db.queryForList("SELECT transaction_type name,COUNT(*) value,SUM(amount) volume FROM bank_transaction GROUP BY transaction_type ORDER BY value DESC"); }
    @GetMapping("/analytics/top-accounts") public List<Map<String,Object>> topAccounts() { return db.queryForList("SELECT a.account_number,CONCAT(c.first_name,' ',c.last_name) customer,COUNT(t.transaction_id) transactions,COALESCE(SUM(t.amount),0) volume FROM account a JOIN customer c ON c.customer_id=a.customer_id LEFT JOIN bank_transaction t ON t.account_id=a.account_id GROUP BY a.account_id,a.account_number,customer ORDER BY volume DESC LIMIT 10"); }
    @GetMapping("/analytics/account-types") public List<Map<String,Object>> accountTypes() { return db.queryForList("SELECT account_type name,COUNT(*) value,ROUND(AVG(balance),2) average_balance FROM account GROUP BY account_type ORDER BY value DESC"); }
    @GetMapping("/analytics/loan-types") public List<Map<String,Object>> loanTypes() { return db.queryForList("SELECT loan_type name,COUNT(*) value,SUM(outstanding_amount) outstanding FROM loan GROUP BY loan_type ORDER BY value DESC"); }
    @GetMapping("/analytics/insights") public Map<String,Object> insights() {
        return Map.of("multiple_accounts",db.queryForList("SELECT CONCAT(c.first_name,' ',c.last_name) customer,COUNT(*) accounts FROM customer c JOIN account a ON a.customer_id=c.customer_id GROUP BY c.customer_id,customer HAVING COUNT(*)>1 ORDER BY accounts DESC"),
          "inactive_accounts",db.queryForList("SELECT a.account_number,CONCAT(c.first_name,' ',c.last_name) customer,a.balance FROM account a JOIN customer c ON c.customer_id=a.customer_id WHERE a.status<>'ACTIVE'"),
          "monthly_peak",db.queryForList("SELECT month,transaction_count,incoming+outgoing gross_volume FROM v_monthly_transaction_volume ORDER BY transaction_count DESC LIMIT 1"),
          "loan_mix",db.queryForList("SELECT loan_type,COUNT(*) loans,ROUND(AVG(principal_amount),2) avg_principal FROM loan GROUP BY loan_type ORDER BY loans DESC"),
          "high_balance",db.queryForList("SELECT account_number,account_type,balance FROM account WHERE balance>(SELECT AVG(balance) FROM account) ORDER BY balance DESC LIMIT 5"));
    }

    private static final Map<String,String> LAB=Map.ofEntries(
      Map.entry("customer_accounts","SELECT c.customer_id,CONCAT(c.first_name,' ',c.last_name) customer,a.account_number,a.account_type,a.balance FROM customer c INNER JOIN account a ON a.customer_id=c.customer_id ORDER BY customer LIMIT 20"),
      Map.entry("multi_accounts","SELECT c.customer_id,CONCAT(c.first_name,' ',c.last_name) customer,COUNT(a.account_id) accounts FROM customer c JOIN account a ON a.customer_id=c.customer_id GROUP BY c.customer_id,customer HAVING COUNT(a.account_id)>1 ORDER BY accounts DESC"),
      Map.entry("balance_filter","SELECT account_number,account_type,balance FROM account WHERE balance BETWEEN 50000 AND 150000 ORDER BY balance DESC"),
      Map.entry("account_types","SELECT DISTINCT account_type FROM account ORDER BY account_type"),
      Map.entry("limit_accounts","SELECT account_number,balance FROM account ORDER BY balance DESC LIMIT 5"),
      Map.entry("deposit_total","SELECT SUM(amount) total_deposits,COUNT(*) deposit_count FROM bank_transaction WHERE transaction_type='DEPOSIT'"),
      Map.entry("balance_stats","SELECT AVG(balance) average_balance,MIN(balance) minimum_balance,MAX(balance) maximum_balance FROM account"),
      Map.entry("type_counts","SELECT account_type,COUNT(*) accounts,AVG(balance) average_balance FROM account GROUP BY account_type HAVING COUNT(*)>=1 ORDER BY accounts DESC"),
      Map.entry("branch_balances","SELECT b.branch_name,COUNT(a.account_id) accounts,COALESCE(SUM(a.balance),0) total_balance FROM branch b LEFT JOIN account a ON a.branch_id=b.branch_id GROUP BY b.branch_id,b.branch_name ORDER BY total_balance DESC"),
      Map.entry("customer_loans","SELECT CONCAT(c.first_name,' ',c.last_name) customer,l.loan_type,l.principal_amount,l.outstanding_amount,l.status FROM customer c JOIN loan l ON l.customer_id=c.customer_id ORDER BY l.principal_amount DESC LIMIT 20"),
      Map.entry("no_activity","SELECT a.account_number,a.balance FROM account a WHERE NOT EXISTS (SELECT 1 FROM bank_transaction t WHERE t.account_id=a.account_id)"),
      Map.entry("above_avg_loan","SELECT loan_id,loan_type,principal_amount FROM loan WHERE principal_amount>(SELECT AVG(principal_amount) FROM loan) ORDER BY principal_amount DESC"),
      Map.entry("monthly_volume","SELECT * FROM v_monthly_transaction_volume ORDER BY month"),
      Map.entry("transaction_types","SELECT transaction_type,COUNT(*) count,SUM(amount) volume FROM bank_transaction GROUP BY transaction_type ORDER BY volume DESC"),
      Map.entry("customer_activity","SELECT CONCAT(c.first_name,' ',c.last_name) customer,COUNT(t.transaction_id) activity FROM customer c JOIN account a ON a.customer_id=c.customer_id LEFT JOIN bank_transaction t ON t.account_id=a.account_id GROUP BY c.customer_id,customer ORDER BY activity DESC LIMIT 5"),
      Map.entry("loan_case","SELECT loan_type,principal_amount,CASE WHEN outstanding_amount=0 THEN 'PAID' WHEN outstanding_amount<principal_amount THEN 'IN REPAYMENT' ELSE 'NO REPAYMENT RECORDED' END repayment_state FROM loan ORDER BY loan_id"),
      Map.entry("customer_cities","SELECT city,state,COUNT(*) customers FROM customer GROUP BY city,state UNION SELECT 'All cities','-',COUNT(*) FROM customer"),
      Map.entry("search_customer","SELECT customer_id,first_name,last_name,email,city FROM customer WHERE email LIKE '%@example.test' ORDER BY last_name LIMIT 20")
    );
    @GetMapping("/sql-lab") public List<Map<String,Object>> labList() { return LAB.entrySet().stream().map(e->Map.<String,Object>of("id",e.getKey(),"sql",e.getValue())).toList(); }
    @GetMapping("/sql-lab/{id}") public Map<String,Object> runLab(@PathVariable String id) {
        String sql=LAB.get(id); if(sql==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unknown demonstration query");
        return Map.of("id",id,"sql",sql,"rows",db.queryForList(sql));
    }

    private Map<String,Object> lockAccount(int id) {
        List<Map<String,Object>> rows=db.queryForList("SELECT account_id,balance,status FROM account WHERE account_id=? FOR UPDATE",id);
        if(rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"); return rows.get(0);
    }
    private void requireActive(Map<String,Object> a) { if(!"ACTIVE".equals(a.get("status"))) throw new ResponseStatusException(HttpStatus.CONFLICT,"Account is not active"); }
    private BigDecimal positiveAmount(Map<String,Object> x) { try { BigDecimal n=new BigDecimal(x.get("amount").toString()); if(n.signum()<=0) throw new IllegalArgumentException(); return n; } catch(Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount must be greater than zero"); } }
    private static String required(Map<String,Object>x,String k) { Object v=x.get(k); if(v==null||v.toString().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,k+" is required"); return v.toString().trim(); }
    private static int requiredInt(Map<String,Object>x,String k) { try { return Integer.parseInt(required(x,k)); } catch(NumberFormatException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,k+" must be an integer"); } }
    private static Integer nullableInt(Object x) { return x==null||x.toString().isBlank()?null:Integer.valueOf(x.toString()); }
}
