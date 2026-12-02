package com.ooad.bank.controller;
import com.ooad.bank.dao.CustomerDAO;import com.ooad.bank.model.Customer;import java.sql.SQLException;
public class LoginController {
 private final CustomerDAO dao;public LoginController(CustomerDAO dao){this.dao=dao;}
 public Customer login(String username,String password)throws SQLException{if(username==null||password==null||username.isBlank()||password.isBlank())throw new IllegalArgumentException("Enter username and password");Customer c=dao.authenticate(username,password);if(c==null)throw new IllegalArgumentException("Invalid username or password");return c;}
 public Customer register(String first,String last,String address,String username,String password,String employer,String employerAddress)throws SQLException{return dao.register(first,last,address,username,password,employer,employerAddress);}
}
