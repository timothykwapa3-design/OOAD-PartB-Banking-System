package com.ooad.bank.model;
import java.math.*;
public class InvestmentAccount extends Account implements InterestBearing {
    public InvestmentAccount(long id,long customerId,String branch,BigDecimal balance){super(id,customerId,branch,balance);}
    @Override public BigDecimal monthlyInterest(){return getBalance().multiply(new BigDecimal("0.05")).setScale(2,RoundingMode.HALF_UP);}
    @Override public String getType(){return "INVESTMENT";}
}
