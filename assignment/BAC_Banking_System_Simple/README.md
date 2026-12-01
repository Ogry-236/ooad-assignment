# BAC CSE202 Banking System (Simple Student Version)

A small Java + JavaFX + JDBC + MySQL project for the BAC OOAD-Java assignment.
It does not use Maven or Gradle.

## Files and what they do

| File | Purpose |
|---|---|
| `BankingApp.java` | Boundary: screens and user input (JavaFX) |
| `BankingController.java` | Controller: checks requests and applies banking rules |
| `BankingModels.java` | Core model: Customer, Account and account types |
| `BankingDatabase.java` | DAO/database layer: JDBC and SQL operations |
| `database.sql` | Creates the MySQL database and tables |

The design is deliberately small so it is easier to understand and present. The GUI calls the controller; the controller uses the model and database layer.

## Requirements

- JDK 17 or newer
- JavaFX SDK
- MySQL Server
- MySQL Connector/J `.jar`

Your Codespace previously showed Java 25. You still need JavaFX and the MySQL JDBC driver. Put the MySQL Connector/J jar in a folder named `lib`.

## 1. Create the database

Run `database.sql` in MySQL Workbench or the MySQL command line.

## 2. Set the connection details

Set these environment variables before running:

- `BANK_DB_URL` (default: `jdbc:mysql://localhost:3306/banking_system`)
- `BANK_DB_USER` (default: `root`)
- `BANK_DB_PASSWORD` (your MySQL password)

Do not put your real password into a source file or upload it to GitHub.

## 3. Compile and run in Codespaces / Linux

Set `PATH_TO_FX` to the `lib` folder inside the JavaFX SDK:

```bash
export PATH_TO_FX="/path/to/javafx-sdk/lib"
export BANK_DB_URL="jdbc:mysql://localhost:3306/banking_system"
export BANK_DB_USER="root"
export BANK_DB_PASSWORD="your_password"

mkdir -p out
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls -cp "lib/*" -d out src/banking/*.java
java --module-path "$PATH_TO_FX" --add-modules javafx.controls -cp "out:lib/*" banking.BankingApp
```

## Main functions

1. Register a customer and login.
2. Open Savings, Investment or Cheque accounts.
3. Deposit money.
4. Withdraw from Investment and Cheque accounts only.
5. View account balances and transaction history.
6. Apply monthly interest using the dashboard button.

## Rules taken from the assignment scenario

- One customer may have multiple accounts.
- Savings: deposits allowed, withdrawals not allowed, monthly interest 0.05%.
- Investment: opening deposit must be at least BWP 500.00; deposits and withdrawals allowed; monthly interest 5%.
- Cheque: only employed customers may open one; employer name and address are required; deposits and withdrawals allowed.

## How to explain the design in your presentation

- **Model:** represents customers, accounts and account-specific rules.
- **View / Boundary:** displays the screens and collects input.
- **Controller:** receives requests from the screens and applies the rules.
- **Database / DAO:** saves and retrieves customers, accounts and transactions using JDBC.

This is an educational project. Test it with your own lecturer's requirements and make sure you can explain the code before submission.
