package com.ooad.bank.model;
import java.math.*;
public class SavingsAccount extends Account implements InterestBearing {
    public SavingsAccount(long id,long customerId,String branch,BigDecimal balance){super(id,customerId,branch,balance);}
    @Override public void withdraw(BigDecimal amount){throw new IllegalArgumentException("Savings withdrawals are not permitted");}
    @Override public BigDecimal monthlyInterest(){return getBalance().multiply(new BigDecimal("0.0005")).setScale(2,RoundingMode.HALF_UP);}
    @Override public String getType(){return "SAVINGS";}
}
