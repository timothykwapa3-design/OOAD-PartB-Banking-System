# OOAD Banking System

This is a Java 21 + JavaFX + SQLite/JDBC project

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
This is an educational starter, **not production banking software**. It does not implement account closure, organizations/shareholders/payslip verification, downloadable statements/date filters, teller/admin roles, full CRUD, scheduled month-end interest, password reset, comprehensive concurrency/security controls, or a 100-user load test. Interest is available via `AccountDAO.applyMonthlyInterest("YYYY-MM")`, not automatically scheduled. It records one interest application per month but does not backfill missed months. Add these if required by your lecturer and Part A model. For the requested 10 sample records, create test accounts through the GUI.

## GitHub Codespaces
Codespaces can build and run tests in a terminal, but displaying a JavaFX desktop GUI generally requires a graphical desktop/X11 or remote desktop setup. The easiest approach is to use Codespaces for Git, code and tests and run the JavaFX GUI locally in VS Code or IntelliJ with JDK 21 and Maven. Push commits to GitHub for assessment.

## Repair edition: Windows VS Code
Open the banking-system folder itself (the folder containing pom.xml). Install JDK 21, Maven 3.9+, and VS Code Extension Pack for Java. In a new terminal run `java -version`, `mvn -version`, then `mvn -U clean test`. Maven must report Java 21. If offline, check `%USERPROFILE%\.m2\settings.xml` for `<offline>true</offline>` and remove any `-o` from Maven arguments or `.mvn/maven.config`. Ensure Maven Central is reachable. If resolution still fails, inspect the first error (proxy, certificate, mirror or DNS). Do not disable TLS verification. Use Java: Clean Java Language Server Workspace after a successful build. Run Terminal > Run Task > Bank: Launch GUI, or double-click LaunchBank.bat. This uses Maven rather than the generic Java debugger. Existing dependency versions are retained; missing artifacts alone do not prove invalid versions.

## Repair edition: Codespaces
Place the contents of this folder at the repository root, including hidden .devcontainer and .vscode directories. Commit and push, then create/rebuild the Codespace (Codespaces: Rebuild Container). The desktop-lite feature supplies a remote graphical display; it cannot display directly on Windows without a display bridge. Keep port 6080 private and open its forwarded browser URL from Ports. Run `mvn -U clean test`, then `bash run-codespaces.sh`. If the display check fails, inspect `echo $DISPLAY` and container creation logs. The desktop feature and image require network access during setup. Local and remote bank.db files are separate. Back up any existing database before replacing project files.

## Verification limits
Dashboard refresh now preserves account selection and transaction history uses the original account ID. The repair configuration has not been tested on Windows or Codespaces. Maven and external dependency downloads were unavailable in the repair environment. No assignment features beyond the launch and dashboard fixes were added.
