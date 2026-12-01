# OOAD Banking System — Part B Learning Project

A Java 21 + JavaFX + SQLite/JDBC project based on the uploaded banking assignment and Part A requirements.

## Requirements
- JDK 21
- Apache Maven 3.9+
- Desktop environment with a graphical display for JavaFX (local computer recommended)

## Run
```bash
mvn clean test
mvn javafx:run
```
The first run creates `bank.db` in the project working directory.

## How to use
1. Select **Register new customer**, fill in your details, and choose a password of 8+ characters.
2. Login with your username and password.
3. Open a savings, investment, or cheque account. Cheque requires employer and employer address at registration; investment requires BWP 500 opening deposit.
4. Select an account row, then deposit, withdraw, or view transaction history.
5. Use Refresh to load balances from SQLite.

## Project structure
- `model`: core OOP entities, inheritance, polymorphism, interest interface.
- `dao`: JDBC database setup, CRUD-like persistence operations and transactions.
- `controller`: GUI-to-domain coordination.
- `view`: JavaFX-only boundary classes.
- `BankApp`: application startup and screen navigation.
- `src/test`: integration test.

## Important assignment gaps / extensions
This is an educational starter, **not production banking software**. It does not implement account closure, organizations/shareholders/payslip verification, downloadable statements/date filters, teller/admin roles, full CRUD, scheduled month-end interest, password reset, comprehensive concurrency/security controls, or a 100-user load test. Interest is available via `AccountDAO.applyMonthlyInterest("YYYY-MM")`, not automatically scheduled. It records one interest application per month but does not backfill missed months. Add these if required by your lecturer and Part A model. For the requested 10 sample records, create test accounts through the GUI or a controlled seed script (avoid real customer data).

## GitHub Codespaces
Codespaces can build and run tests in a terminal, but displaying a JavaFX desktop GUI generally requires a graphical desktop/X11 or remote desktop setup. The easiest approach is to use Codespaces for Git, code and tests and run the JavaFX GUI locally in VS Code or IntelliJ with JDK 21 and Maven. Push commits to GitHub for assessment.
