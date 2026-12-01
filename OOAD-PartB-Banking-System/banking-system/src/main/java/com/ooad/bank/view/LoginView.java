package com.ooad.bank.view;
import com.ooad.bank.controller.LoginController;import com.ooad.bank.model.Customer;import javafx.geometry.Insets;import javafx.scene.*;import javafx.scene.control.*;import javafx.scene.layout.*;import java.util.function.Consumer;
public class LoginView {
 private final LoginController controller;private final Consumer<Customer> onLogin;
 public LoginView(LoginController controller,Consumer<Customer> onLogin){this.controller=controller;this.onLogin=onLogin;}
 public Scene scene(){
  TextField username=new TextField();username.setPromptText("Username");PasswordField password=new PasswordField();password.setPromptText("Password");
  Label status=new Label();Button login=new Button("Login");Button register=new Button("Register new customer");
  login.setMaxWidth(Double.MAX_VALUE);register.setMaxWidth(Double.MAX_VALUE);
  login.setOnAction(e->{try{onLogin.accept(controller.login(username.getText(),password.getText()));}catch(Exception ex){status.setText(ex.getMessage());}});
  register.setOnAction(e->registrationDialog(status));
  VBox box=new VBox(12,new Label("BANKING SYSTEM"),username,password,login,register,status);box.setPadding(new Insets(30));box.setPrefWidth(400);
  return new Scene(box,440,320);
 }
 private void registrationDialog(Label status){
  Dialog<ButtonType> dialog=new Dialog<>();dialog.setTitle("Customer Registration");dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
  TextField first=new TextField(),last=new TextField(),address=new TextField(),username=new TextField(),employer=new TextField(),employerAddress=new TextField();PasswordField password=new PasswordField();
  GridPane grid=new GridPane();grid.setHgap(10);grid.setVgap(10);grid.setPadding(new Insets(15));
  String[] labels={"First name","Surname","Address","Username","Password (8+ chars)","Employer (optional)","Employer address (optional)"};Control[] fields={first,last,address,username,password,employer,employerAddress};
  for(int i=0;i<labels.length;i++){grid.add(new Label(labels[i]),0,i);grid.add(fields[i],1,i);}dialog.getDialogPane().setContent(grid);
  dialog.showAndWait().ifPresent(result->{if(result==ButtonType.OK){try{controller.register(first.getText(),last.getText(),address.getText(),username.getText(),password.getText(),employer.getText(),employerAddress.getText());status.setText("Registered. You may now log in.");}catch(Exception ex){status.setText("Registration failed: "+ex.getMessage());}}});
 }
}
