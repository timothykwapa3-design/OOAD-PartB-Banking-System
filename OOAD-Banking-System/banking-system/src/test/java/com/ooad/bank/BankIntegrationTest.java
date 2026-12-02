package com.ooad.bank;
import com.ooad.bank.dao.*;import com.ooad.bank.model.*;import org.junit.jupiter.api.Test;import java.math.BigDecimal;import java.nio.file.*;import static org.junit.jupiter.api.Assertions.*;
class BankIntegrationTest {
 @Test void registrationDepositWithdrawalAndHistory()throws Exception{
  Path file=Files.createTempFile("ooad-test-",".db");try{
   Database db=new Database(file.toString());db.initialize();CustomerDAO customers=new CustomerDAO(db);AccountDAO accounts=new AccountDAO(db);
   Customer alice=customers.register("Alice","Molefe","Gaborone","alice","password123","Acme","Main Road");
   Customer bob=customers.register("Bob","Dube","Gaborone","bob","password456",""," ");
   assertNotNull(customers.authenticate("alice","password123"));assertNull(customers.authenticate("alice","wrong"));
   assertThrows(IllegalArgumentException.class,()->accounts.create(alice,"INVESTMENT","Main",new BigDecimal("499")));
   Account investment=accounts.create(alice,"INVESTMENT","Main",new BigDecimal("500.00"));
   accounts.transact(alice.id(),investment.getId(),"DEPOSIT",new BigDecimal("100.00"));
   accounts.transact(alice.id(),investment.getId(),"WITHDRAW",new BigDecimal("50.00"));
   assertEquals(new BigDecimal("550.00"),accounts.list(alice.id()).get(0).getBalance());
   assertEquals(3,accounts.history(alice.id(),investment.getId()).size());
   assertThrows(IllegalArgumentException.class,()->accounts.transact(bob.id(),investment.getId(),"DEPOSIT",new BigDecimal("1")));
   Account savings=accounts.create(alice,"SAVINGS","Main",BigDecimal.ZERO);
   assertThrows(IllegalArgumentException.class,()->accounts.transact(alice.id(),savings.getId(),"WITHDRAW",new BigDecimal("1")));
   assertEquals(2,accounts.applyMonthlyInterest("2026-11"));assertEquals(0,accounts.applyMonthlyInterest("2026-11"));
   assertEquals(new BigDecimal("577.50"),accounts.list(alice.id()).get(0).getBalance());
  }finally{Files.deleteIfExists(file);}
 }
}
