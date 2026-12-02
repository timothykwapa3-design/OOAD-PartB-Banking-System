package com.ooad.bank.model;
import java.math.*;
public class ChequeAccount extends Account {
    public ChequeAccount(long id,long customerId,String branch,BigDecimal balance){super(id,customerId,branch,balance);}
    @Override public String getType(){return "CHEQUE";}
}
