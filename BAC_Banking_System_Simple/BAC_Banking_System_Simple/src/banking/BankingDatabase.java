package banking;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/*
 * DATABASE / DAO LAYER
 * All JDBC and SQL statements are kept in this class.
 */
public class BankingDatabase {
    private final String url = System.getenv().getOrDefault(
            "BANK_DB_URL", "jdbc:mysql://localhost:3306/banking_system");
    private final String user = System.getenv().getOrDefault("BANK_DB_USER", "root");
    private final String password = System.getenv().getOrDefault("BANK_DB_PASSWORD", "");

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public int register(Customer c, String username, char[] passwordText) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hash = saltText + ":" + makeHash(passwordText, salt);
        String insertCustomer = "INSERT INTO customers(first_name,surname,address,phone,email,employed,employer_name,employer_address) VALUES(?,?,?,?,?,?,?,?)";
        String insertUser = "INSERT INTO users(customer_id,username,password_hash) VALUES(?,?,?)";

        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                int customerId;
                try (PreparedStatement ps = con.prepareStatement(insertCustomer, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1,c.firstName); ps.setString(2,c.surname); ps.setString(3,c.address);
                    ps.setString(4,c.phone); ps.setString(5,c.email); ps.setBoolean(6,c.employed);
                    ps.setString(7,c.employerName); ps.setString(8,c.employerAddress);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Customer could not be saved.");
                        customerId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(insertUser)) {
                    ps.setInt(1,customerId); ps.setString(2,username); ps.setString(3,hash);
                    ps.executeUpdate();
                }
                con.commit();
                return customerId;
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        } finally {
            java.util.Arrays.fill(passwordText, '\0');
        }
    }

    public int login(String username, char[] passwordText) throws Exception {
        String sql = "SELECT u.customer_id,u.password_hash,c.first_name,c.surname,c.address,c.phone,c.email,c.employed,c.employer_name,c.employer_address FROM users u JOIN customers c ON u.customer_id=c.customer_id WHERE u.username=?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return -1;
                // For this simple student version, password hash includes its random salt prefix.
                String stored = rs.getString("password_hash");
                String[] parts = stored.split(":", 2);
                byte[] salt = Base64.getDecoder().decode(parts[0]);
                String actual = makeHash(passwordText, salt);
                if (MessageDigest.isEqual(actual.getBytes(), parts[1].getBytes()))
                    return rs.getInt("customer_id");
                return -1;
            }
        } finally {
            java.util.Arrays.fill(passwordText, '\0');
        }
    }

    private String makeHash(char[] text, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(text, salt, 100000, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } finally { spec.clearPassword(); }
    }

    public void createAccount(int customerId, String type, BigDecimal openingAmount) throws SQLException {
        String sql = "INSERT INTO accounts(customer_id,account_number,account_type,balance) VALUES(?,?,?,?)";
        String number = type.substring(0,3) + System.currentTimeMillis();
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,customerId); ps.setString(2,number); ps.setString(3,type);
            ps.setBigDecimal(4,openingAmount); ps.executeUpdate();
        }
    }

    public Customer getCustomer(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id=?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Customer(rs.getInt("customer_id"),rs.getString("first_name"),
                        rs.getString("surname"),rs.getString("address"),rs.getString("phone"),
                        rs.getString("email"),rs.getBoolean("employed"),
                        rs.getString("employer_name"),rs.getString("employer_address"));
            }
        }
    }

    public List<Account> getAccounts(int customerId) throws SQLException {
        List<Account> result = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id=? ORDER BY account_id";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("account_type");
                    int id = rs.getInt("account_id");
                    String number = rs.getString("account_number");
                    BigDecimal balance = rs.getBigDecimal("balance");
                    if (type.equals("SAVINGS")) result.add(new SavingsAccount(id,customerId,number,balance));
                    else if (type.equals("INVESTMENT")) result.add(new InvestmentAccount(id,customerId,number,balance));
                    else result.add(new ChequeAccount(id,customerId,number,balance));
                }
            }
        }
        return result;
    }

    public void saveTransaction(Account account, String type, BigDecimal amount) throws SQLException {
        String update = type.equals("WITHDRAWAL")
                ? "UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?"
                : "UPDATE accounts SET balance=balance+? WHERE account_id=?";
        String insert = "INSERT INTO transactions(account_id,transaction_type,amount) VALUES(?,?,?)";
        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setBigDecimal(1,amount); ps.setInt(2,account.id);
                    if (type.equals("WITHDRAWAL")) ps.setBigDecimal(3,amount);
                    if (ps.executeUpdate() != 1) throw new SQLException("The account balance could not be updated.");
                }
                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1,account.id); ps.setString(2,type); ps.setBigDecimal(3,amount);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public List<String> getHistory(int accountId) throws SQLException {
        List<String> history = new ArrayList<>();
        String sql = "SELECT transaction_type,amount,transaction_date FROM transactions WHERE account_id=? ORDER BY transaction_date DESC";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) history.add(rs.getTimestamp("transaction_date") + " | "
                        + rs.getString("transaction_type") + " | BWP " + rs.getBigDecimal("amount"));
            }
        }
        return history;
    }
}
