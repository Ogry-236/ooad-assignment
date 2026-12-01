package banking;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * CORE MODEL
 * These classes represent the main things in the banking system.
 */

class Customer {
    int id;
    String firstName, surname, address, phone, email;
    boolean employed;
    String employerName, employerAddress;

    Customer(int id, String firstName, String surname, String address, String phone,
             String email, boolean employed, String employerName, String employerAddress) {
        this.id = id;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.employed = employed;
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    String fullName() { return firstName + " " + surname; }
}

/*
 * Account is abstract because we create specific account types from it.
 * The subclasses override withdraw() and monthlyInterest().
 */
abstract class Account {
    int id;
    int customerId;
    String number;
    BigDecimal balance;

    Account(int id, int customerId, String number, BigDecimal balance) {
        this.id = id;
        this.customerId = customerId;
        this.number = number;
        this.balance = balance;
    }

    abstract String type();
    abstract void withdraw(BigDecimal amount);
    abstract BigDecimal monthlyInterest();

    void deposit(BigDecimal amount) {
        checkAmount(amount);
        balance = balance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    void checkAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    void takeMoney(BigDecimal amount) {
        checkAmount(amount);
        if (balance.compareTo(amount) < 0)
            throw new IllegalArgumentException("Not enough money in this account.");
        balance = balance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return type() + " | " + number + " | BWP " + balance;
    }
}

class SavingsAccount extends Account {
    SavingsAccount(int id, int customerId, String number, BigDecimal balance) {
        super(id, customerId, number, balance);
    }

    @Override String type() { return "SAVINGS"; }

    @Override void withdraw(BigDecimal amount) {
        throw new IllegalArgumentException("Savings accounts do not allow withdrawals.");
    }

    @Override BigDecimal monthlyInterest() {
        return balance.multiply(new BigDecimal("0.0005")).setScale(2, RoundingMode.HALF_UP);
    }
}

class InvestmentAccount extends Account {
    static final BigDecimal MINIMUM = new BigDecimal("500.00");

    InvestmentAccount(int id, int customerId, String number, BigDecimal balance) {
        super(id, customerId, number, balance);
    }

    static void checkOpeningAmount(BigDecimal amount) {
        if (amount.compareTo(MINIMUM) < 0)
            throw new IllegalArgumentException("Investment accounts need at least BWP 500.00 to open.");
    }

    @Override String type() { return "INVESTMENT"; }
    @Override void withdraw(BigDecimal amount) { takeMoney(amount); }

    @Override BigDecimal monthlyInterest() {
        return balance.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
    }
}

class ChequeAccount extends Account {
    ChequeAccount(int id, int customerId, String number, BigDecimal balance) {
        super(id, customerId, number, balance);
    }

    static void checkCustomer(Customer customer) {
        if (!customer.employed || customer.employerName == null || customer.employerName.isBlank()
                || customer.employerAddress == null || customer.employerAddress.isBlank())
            throw new IllegalArgumentException("Cheque accounts are only for employed customers. Employer details are required.");
    }

    @Override String type() { return "CHEQUE"; }
    @Override void withdraw(BigDecimal amount) { takeMoney(amount); }
    @Override BigDecimal monthlyInterest() { return BigDecimal.ZERO; }
}
