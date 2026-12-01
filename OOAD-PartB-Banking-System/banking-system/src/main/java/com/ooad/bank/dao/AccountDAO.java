package com.ooad.bank.dao;
import com.ooad.bank.model.*;import java.sql.*;import java.math.*;import java.util.*;
public class AccountDAO {
    private final Database db;public AccountDAO(Database db){this.db=db;}
    public Account create(Customer owner,String type,String branch,BigDecimal opening) throws SQLException {
        if(owner==null)throw new IllegalArgumentException("Login required");
        if(branch==null||branch.isBlank())throw new IllegalArgumentException("Branch required");
        if(opening==null||opening.signum()<0||opening.scale()>2)throw new IllegalArgumentException("Invalid opening deposit");
        if(type.equals("INVESTMENT")&&opening.compareTo(new BigDecimal("500"))<0)throw new IllegalArgumentException("Investment opening deposit must be at least BWP 500");
        if(type.equals("CHEQUE")&&(owner.employer()==null||owner.employer().isBlank()||owner.employerAddress()==null||owner.employerAddress().isBlank()))throw new IllegalArgumentException("Employer and employer address required for cheque account");
        if(!List.of("SAVINGS","INVESTMENT","CHEQUE").contains(type))throw new IllegalArgumentException("Unknown account type");
        try(Connection c=db.connect()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO accounts(customer_id,type,branch,balance) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                p.setLong(1,owner.id());p.setString(2,type);p.setString(3,branch);p.setString(4,opening.toPlainString());p.executeUpdate();
                long id;try(ResultSet keys=p.getGeneratedKeys()){keys.next();id=keys.getLong(1);}
                if(opening.signum()>0)record(c,id,"OPENING",opening);
                c.commit();return map(id,owner.id(),type,branch,opening);
            }catch(Exception e){c.rollback();if(e instanceof SQLException se)throw se;throw new IllegalStateException(e);}finally{c.setAutoCommit(true);}
        }
    }
    private Account map(long id,long owner,String type,String branch,BigDecimal balance){return switch(type){case "SAVINGS"->new SavingsAccount(id,owner,branch,balance);case "INVESTMENT"->new InvestmentAccount(id,owner,branch,balance);case "CHEQUE"->new ChequeAccount(id,owner,branch,balance);default->throw new IllegalArgumentException("Unknown type");};}
    public List<Account> list(long owner) throws SQLException {List<Account> result=new ArrayList<>();try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("SELECT * FROM accounts WHERE customer_id=? ORDER BY id")){p.setLong(1,owner);try(ResultSet r=p.executeQuery()){while(r.next())result.add(map(r.getLong("id"),owner,r.getString("type"),r.getString("branch"),new BigDecimal(r.getString("balance"))));}}return result;}
    private static void record(Connection c,long id,String type,BigDecimal amount)throws SQLException{try(PreparedStatement p=c.prepareStatement("INSERT INTO transactions(account_id,type,amount) VALUES(?,?,?)")){p.setLong(1,id);p.setString(2,type);p.setString(3,amount.toPlainString());p.executeUpdate();}}
    public void transact(long owner,long id,String operation,BigDecimal amount)throws SQLException{
        try(Connection c=db.connect()){
            c.setAutoCommit(false);
            try{
                Account a=null;try(PreparedStatement p=c.prepareStatement("SELECT * FROM accounts WHERE id=? AND customer_id=?")){p.setLong(1,id);p.setLong(2,owner);try(ResultSet r=p.executeQuery()){if(r.next())a=map(id,owner,r.getString("type"),r.getString("branch"),new BigDecimal(r.getString("balance")));}}
                if(a==null)throw new IllegalArgumentException("Account not found or not owned by you");
                if(operation.equals("DEPOSIT"))a.deposit(amount);else if(operation.equals("WITHDRAW"))a.withdraw(amount);else throw new IllegalArgumentException("Unknown operation");
                try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=? WHERE id=? AND customer_id=?")){p.setString(1,a.getBalance().toPlainString());p.setLong(2,id);p.setLong(3,owner);p.executeUpdate();}
                record(c,id,operation,amount);c.commit();
            }catch(Exception e){c.rollback();if(e instanceof SQLException se)throw se;if(e instanceof RuntimeException re)throw re;throw new IllegalStateException(e);}finally{c.setAutoCommit(true);}
        }
    }
    public List<Transaction> history(long owner,long id)throws SQLException{
        List<Transaction> out=new ArrayList<>();try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("SELECT t.* FROM transactions t JOIN accounts a ON a.id=t.account_id WHERE a.customer_id=? AND a.id=? ORDER BY t.id DESC")){p.setLong(1,owner);p.setLong(2,id);try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Transaction(r.getLong("id"),id,r.getString("type"),new BigDecimal(r.getString("amount")),r.getString("created_at")));}}return out;
    }
    public int applyMonthlyInterest(String month)throws SQLException{
        if(!month.matches("\\d{4}-\\d{2}"))throw new IllegalArgumentException("Month must be YYYY-MM");
        int count=0;try(Connection c=db.connect()){
            c.setAutoCommit(false);
            try(PreparedStatement q=c.prepareStatement("SELECT * FROM accounts WHERE type IN ('SAVINGS','INVESTMENT') AND (last_interest_month IS NULL OR last_interest_month < ?)")){
                q.setString(1,month);List<Account> accounts=new ArrayList<>();try(ResultSet r=q.executeQuery()){while(r.next())accounts.add(map(r.getLong("id"),r.getLong("customer_id"),r.getString("type"),r.getString("branch"),new BigDecimal(r.getString("balance"))));}
                for(Account a:accounts){BigDecimal interest=((InterestBearing)a).monthlyInterest();try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=?,last_interest_month=? WHERE id=?")){p.setString(1,a.getBalance().add(interest).toPlainString());p.setString(2,month);p.setLong(3,a.getId());p.executeUpdate();}if(interest.signum()>0)record(c,a.getId(),"INTEREST",interest);count++;}
                c.commit();
            }catch(Exception e){c.rollback();if(e instanceof SQLException se)throw se;throw new IllegalStateException(e);}finally{c.setAutoCommit(true);}
        }return count;
    }
}
