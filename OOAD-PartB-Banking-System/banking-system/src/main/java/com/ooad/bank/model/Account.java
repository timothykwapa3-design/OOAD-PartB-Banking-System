package com.ooad.bank.model;
import java.math.*;
public abstract class Account {
    private final long id, customerId;
    private final String branch;
    private BigDecimal balance;
    protected Account(long id,long customerId,String branch,BigDecimal balance){
        if(customerId<=0) throw new IllegalArgumentException("Customer required");
        this.id=id;this.customerId=customerId;this.branch=branch;
        if(balance==null||balance.signum()<0) throw new IllegalArgumentException("Invalid balance");
        this.balance=balance.setScale(2,RoundingMode.HALF_UP);
    }
    public long getId(){return id;} public long getCustomerId(){return customerId;}
    public String getBranch(){return branch;} public BigDecimal getBalance(){return balance;}
    public void deposit(BigDecimal amount){validate(amount);balance=balance.add(amount);}
    public void deposit(String amount){deposit(new BigDecimal(amount));} // overloading
    public void withdraw(BigDecimal amount){validate(amount);if(balance.compareTo(amount)<0)throw new IllegalArgumentException("Insufficient funds");balance=balance.subtract(amount);}
    protected static void validate(BigDecimal amount){if(amount==null||amount.signum()<=0||amount.scale()>2)throw new IllegalArgumentException("Amount must be positive with at most 2 decimal places");}
    public abstract String getType();
}
