package com.ooad.bank.view;
import com.ooad.bank.controller.AccountController;import com.ooad.bank.model.*;import javafx.collections.*;import javafx.geometry.Insets;import javafx.scene.*;import javafx.scene.control.*;import javafx.scene.layout.*;import javafx.beans.property.SimpleStringProperty;import java.util.*;
public class DashboardView {
 private final AccountController controller;private final Customer customer;private final Runnable logout;
 private final TableView<Account> table=new TableView<>();private final TextArea history=new TextArea();private final Label message=new Label();
 public DashboardView(AccountController controller,Customer customer,Runnable logout){this.controller=controller;this.customer=customer;this.logout=logout;}
 private TableColumn<Account,String> column(String title,java.util.function.Function<Account,String> getter){TableColumn<Account,String> col=new TableColumn<>(title);col.setCellValueFactory(d->new SimpleStringProperty(getter.apply(d.getValue())));col.setPrefWidth(140);return col;}
 public Scene scene(){
  table.getColumns().addAll(List.of(column("Account #",a->Long.toString(a.getId())),column("Type",Account::getType),column("Branch",Account::getBranch),column("Balance (BWP)",a->a.getBalance().toPlainString())));
  table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);history.setEditable(false);history.setPrefRowCount(7);
  Button open=new Button("Open account"),deposit=new Button("Deposit"),withdraw=new Button("Withdraw"),refresh=new Button("Refresh"),transactions=new Button("Transaction history"),exit=new Button("Logout");
  open.setOnAction(e->openDialog());deposit.setOnAction(e->moneyDialog(false));withdraw.setOnAction(e->moneyDialog(true));refresh.setOnAction(e->refresh());transactions.setOnAction(e->showHistory());exit.setOnAction(e->logout.run());
  HBox buttons=new HBox(8,open,deposit,withdraw,refresh,transactions,exit);VBox root=new VBox(12,new Label("Welcome, "+customer.fullName()),table,buttons,new Label("Transaction History"),history,message);root.setPadding(new Insets(20));refresh();return new Scene(root,920,540);
 }
 private Account selected(){Account a=table.getSelectionModel().getSelectedItem();if(a==null)throw new IllegalArgumentException("Select an account first");return a;}
 private void refresh(){try{Account previous=table.getSelectionModel().getSelectedItem();table.setItems(FXCollections.observableArrayList(controller.accounts()));if(previous!=null){for(Account item:table.getItems()){if(item.getId()==previous.getId()){table.getSelectionModel().select(item);break;}}}message.setText("Accounts loaded");}catch(Exception e){message.setText(e.getMessage());}}
 private void openDialog(){
  Dialog<ButtonType> d=new Dialog<>();d.setTitle("Open Bank Account");d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
  ComboBox<String> type=new ComboBox<>(FXCollections.observableArrayList("SAVINGS","INVESTMENT","CHEQUE"));type.getSelectionModel().selectFirst();TextField branch=new TextField("Gaborone"),amount=new TextField("0.00");
  VBox form=new VBox(8,new Label("Account type"),type,new Label("Branch"),branch,new Label("Opening deposit (BWP)"),amount);form.setPadding(new Insets(12));d.getDialogPane().setContent(form);
  d.showAndWait().ifPresent(b->{if(b==ButtonType.OK){try{controller.open(type.getValue(),branch.getText(),amount.getText());refresh();message.setText("Account created");}catch(Exception e){message.setText("Cannot open account: "+e.getMessage());}}});
 }
 private void moneyDialog(boolean withdrawal){try{Account a=selected();TextInputDialog d=new TextInputDialog("100.00");d.setTitle(withdrawal?"Withdraw":"Deposit");d.setHeaderText(a.getType()+" #"+a.getId());d.setContentText("Amount (BWP):");d.showAndWait().ifPresent(value->{try{if(withdrawal)controller.withdraw(a.getId(),value);else controller.deposit(a.getId(),value);refresh();message.setText("Transaction successful");showHistory(a.getId());}catch(Exception e){message.setText("Transaction rejected: "+e.getMessage());}});}catch(Exception e){message.setText(e.getMessage());}}
 private void showHistory(){try{showHistory(selected().getId());}catch(Exception e){message.setText(e.getMessage());}}
 private void showHistory(long id){try{StringBuilder b=new StringBuilder();for(Transaction t:controller.history(id))b.append(t.createdAt()).append(" | ").append(t.type()).append(" | BWP ").append(t.amount()).append("\n");history.setText(b.toString());}catch(Exception e){message.setText(e.getMessage());}}
}
