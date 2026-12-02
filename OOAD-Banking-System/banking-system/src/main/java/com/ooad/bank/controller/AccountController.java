package com.ooad.bank.controller;
import com.ooad.bank.dao.AccountDAO;import com.ooad.bank.model.*;import java.math.BigDecimal;import java.sql.SQLException;import java.util.List;
public class AccountController {
 private final AccountDAO dao;private final Customer customer;
 public AccountController(AccountDAO dao,Customer customer){this.dao=dao;this.customer=customer;}
 public List<Account> accounts()throws SQLException{return dao.list(customer.id());}
 public Account open(String type,String branch,String opening)throws SQLException{return dao.create(customer,type,branch,new BigDecimal(opening.trim()));}
 public void deposit(long id,String amount)throws SQLException{dao.transact(customer.id(),id,"DEPOSIT",new BigDecimal(amount.trim()));}
 public void withdraw(long id,String amount)throws SQLException{dao.transact(customer.id(),id,"WITHDRAW",new BigDecimal(amount.trim()));}
 public List<Transaction> history(long id)throws SQLException{return dao.history(customer.id(),id);}
}
