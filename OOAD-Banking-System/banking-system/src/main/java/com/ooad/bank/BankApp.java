package com.ooad.bank;
import com.ooad.bank.dao.*;import com.ooad.bank.controller.*;import com.ooad.bank.view.*;import javafx.application.Application;import javafx.stage.Stage;
public class BankApp extends Application {
 private Stage stage;private Database db;
 @Override public void start(Stage stage)throws Exception{this.stage=stage;db=new Database("bank.db");db.initialize();stage.setTitle("OOAD Banking System");showLogin();stage.show();}
 private void showLogin(){stage.setScene(new LoginView(new LoginController(new CustomerDAO(db)),customer->stage.setScene(new DashboardView(new AccountController(new AccountDAO(db),customer),customer,this::showLogin).scene())).scene());}
 public static void main(String[] args){launch(args);}
}
