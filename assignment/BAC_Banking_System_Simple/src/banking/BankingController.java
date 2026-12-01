package banking;

import java.math.BigDecimal;
import java.util.List;

/*
 * CONTROLLER LAYER
 * Receives requests from the GUI, checks rules, then calls the database.
 */
public class BankingController {
    private final BankingDatabase database = new BankingDatabase();

    public int register(String first, String surname, String address, String phone,
                        String email, boolean employed, String employer, String employerAddress,
                        String username, char[] password) throws Exception {
        if (first.isBlank() || surname.isBlank() || address.isBlank()
                || email.isBlank() || username.isBlank() || password.length < 8)
            throw new IllegalArgumentException("Fill in the required fields. Password must be at least 8 characters.");
        if (employed && (employer.isBlank() || employerAddress.isBlank()))
            throw new IllegalArgumentException("Enter your employer name and address.");
        Customer c = new Customer(0,first,surname,address,phone,email,employed,
                employed ? employer : null, employed ? employerAddress : null);
        return database.register(c,username,password);
    }

    public int login(String username, char[] password) throws Exception {
        int id = database.login(username,password);
        if (id < 0) throw new IllegalArgumentException("Username or password is incorrect.");
        return id;
    }

    public void openAccount(int customerId, String type, BigDecimal amount) throws Exception {
        Customer customer = database.getCustomer(customerId);
        if (customer == null) throw new IllegalArgumentException("Customer was not found.");
        if (amount.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Amount cannot be negative.");
        if (type.equals("INVESTMENT")) InvestmentAccount.checkOpeningAmount(amount);
        if (type.equals("CHEQUE")) ChequeAccount.checkCustomer(customer);
        database.createAccount(customerId,type,amount);
    }

    public List<Account> accounts(int customerId) throws Exception {
        return database.getAccounts(customerId);
    }

    public void deposit(Account account, BigDecimal amount) throws Exception {
        account.checkAmount(amount);
        database.saveTransaction(account,"DEPOSIT",amount);
    }

    public void withdraw(Account account, BigDecimal amount) throws Exception {
        account.withdraw(amount);
        database.saveTransaction(account,"WITHDRAWAL",amount);
    }

    public void applyInterest(Account account) throws Exception {
        BigDecimal interest = account.monthlyInterest();
        if (interest.compareTo(BigDecimal.ZERO) > 0)
            database.saveTransaction(account,"INTEREST",interest);
    }

    public List<String> history(Account account) throws Exception {
        return database.getHistory(account.id);
    }
}
