import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.math.BigDecimal;
import java.util.Scanner;

import com.banking.model.Customer;
import java.util.UUID;
import com.banking.model.Account;

import com.banking.operations.BankingOperations;


import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import java.sql.SQLException;

public class BankingOperationsTest {

    private Connection conn;
    private BankingOperations operations;

    @BeforeEach
    public void setUp() throws SQLException {

        conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/BankingManagementTest",
                System.getenv("BANKING_DB_USERNAME"),
                System.getenv("BANKING_DB_PASSWORD")
        );

        operations = new BankingOperations();
    }

    /**
     * Removes test records and closes the database connection.
     */
    @AfterEach
    public void tearDown() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            try {
                // Ensure cleanup runs only on the dedicated test database
                if (!"BankingManagementTest".equals(conn.getCatalog())) {
                    throw new SQLException("Unsafe database cleanup prevented");
                }
                // Roll back any unfinished transaction
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
                // Delete test records in foreign key dependency order
                try (java.sql.Statement statement = conn.createStatement()) {
                    statement.executeUpdate("DELETE FROM transactions");
                    statement.executeUpdate("DELETE FROM accounts");
                    statement.executeUpdate("DELETE FROM customers");
                }
            } finally {
                conn.close();
            }
        }
    }

    @Test
    public void testDatabaseConnection() throws SQLException {

        assertNotNull(conn);
        assertFalse(conn.isClosed());
        assertEquals("BankingManagementTest", conn.getCatalog());
    }
    
    /*
     * - Actual execution of createCustomer().
		- Customer input validation.
		- Customer object creation.
		- JDBC insertion into MySQL.
		- Verification of the stored customer details.
     * 
     * 
     * */
    @Test
    public void testCreateCustomer() throws SQLException {

        String email = UUID.randomUUID() + "@example.com";

        Scanner sc = new Scanner(
                "John Doe\n" + email + "\n9876543210\n"
        );

        Customer customer = operations.createCustomer(sc, conn);

        assertNotNull(customer);
        assertEquals("John Doe", customer.getCustomer_name());
        assertEquals(email, customer.getEmail());
        assertEquals("9876543210", customer.getPhone());

        // Verify that the customer was inserted into MySQL
        String sql = "SELECT * FROM customers WHERE email = ?";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet rs = statement.executeQuery()) {

                assertTrue(rs.next());
             // Verify that the returned customer ID matches the database ID
                assertEquals(rs.getInt("customer_id"), customer.getCustomerId());
                assertEquals("John Doe", rs.getString("customer_name"));
                assertEquals(email, rs.getString("email"));
                assertEquals("9876543210", rs.getString("phone"));
            }
        }

        sc.close();
    }
    
    //helper method creates a customer and returns the generated 
    //customer ID. Can be reused for upcoming banking tests.
    private int createTestCustomer() throws SQLException {

        String email = UUID.randomUUID() + "@example.com";

        String sql = "INSERT INTO customers "+ "(customer_name, email, phone) VALUES (?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, "Test Customer");
            statement.setString(2, email);
            statement.setString(3, "9876543210");

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {
                assertTrue(rs.next());
                return rs.getInt(1);
            }
        }
    }
    
    /**
     * Tests savings account creation with a valid initial deposit
     * and an automatically generated account number.
     */
    @Test
    public void testCreateSavingsAccount() throws SQLException {

        int customerId = createTestCustomer();

        Scanner sc = new Scanner(
                customerId + "\nSavings\n500.00\n"
        );

        Account account = operations.createBankAccount(sc, conn);

        assertNotNull(account);
        assertEquals(customerId, account.getCustomerId());
        assertEquals("Savings", account.getAccountType());
        assertEquals(new BigDecimal("500.00"), account.getBalance());
        assertTrue(account.getAccountNumber() > 0);

        sc.close();
    }
    
    
    /**
     * Verifies that account creation saves the account balance
     * and records the initial deposit in the database.
     */
    @Test
    public void testInitialDepositTransaction() throws SQLException {
        // Arrange: Create a test customer
        int customerId = createTestCustomer();
        try (Scanner sc = new Scanner(customerId + "\nSavings\n500.00\n")) {           
            Account account = operations.createBankAccount(sc, conn);
            assertNotNull(account);
            // Assert: Verify the account balance in MySQL
            String sql = "SELECT balance FROM accounts "
                    + "WHERE account_number = ?";

            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setLong(1, account.getAccountNumber());
                try (ResultSet rs = statement.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(new BigDecimal("500.00"),
                            rs.getBigDecimal("balance"));
                }
            }
            // Verify that the initial deposit transaction was recorded
            String sql2 = "SELECT * FROM transactions "
                    + "WHERE account_number = ?";
            try (PreparedStatement statement = conn.prepareStatement(sql2)) {
                statement.setLong(1, account.getAccountNumber());
                try (ResultSet rs = statement.executeQuery()) {
                	assertTrue(rs.next());
                    assertEquals("DEPOSIT",rs.getString("transaction_type"));
                    assertEquals(new BigDecimal("500.00"),rs.getBigDecimal("amount"));
                    // Ensure only one transaction was recorded
                    assertFalse(rs.next());
                }
            }
        }
    }
    
    /**
     * Tests current account creation with zero initial balance.
     */
    @Test
    public void testCreateCurrentAccount() throws SQLException {
        // Arrange
        int customerId = createTestCustomer();

        try (Scanner sc = new Scanner(customerId + "\nCurrent\n0\n")) {
            // Act
            Account account = operations.createBankAccount(sc, conn);

            // Assert
            assertNotNull(account);
            assertEquals(customerId, account.getCustomerId());
            assertEquals("Current", account.getAccountType());
            assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
            assertTrue(account.getAccountNumber() > 0);
        }
    }
    
    /**
     * Verifies that a savings account rejects an initial
     * deposit below the minimum balance requirement.
     */
    @Test
    public void testInvalidInitialDeposit() throws SQLException {
        // Arrange: Enter $50 first, followed by a valid $100
        int customerId = createTestCustomer();
        try (Scanner sc = new Scanner(
                customerId + "\nSavings\n50\n100\n")) {
            // Act
            Account account = operations.createBankAccount(sc, conn);
            // Assert: Only the valid deposit is accepted
            assertNotNull(account);
            assertEquals(0, new BigDecimal("100.00")
                    .compareTo(account.getBalance()));
            assertEquals("Savings", account.getAccountType());
        }
    }
    
    /**
     * Creates a savings account with the specified initial balance.
     */
    private long createTestAccount(String balance) throws SQLException {
        int customerId = createTestCustomer();
        try (Scanner sc = new Scanner(
                customerId + "\nSavings\n" + balance + "\n")) {
            Account account = operations.createBankAccount(sc, conn);
            assertNotNull(account);
            return account.getAccountNumber();
        }
    }
    
    
    /**
     * Retrieves the current account balance from the test database.
     */
    private BigDecimal getAccountBalance(long accountNumber) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, accountNumber);
            try (ResultSet rs = statement.executeQuery()) {
                assertTrue(rs.next());
                return rs.getBigDecimal("balance");
            }
        }
    }
    
    
    //deposit test
    /**
     * Verifies that a valid deposit increases the account balance.
     */
    @Test
    public void testSuccessfulDeposit() throws SQLException {
        // Arrange: Create an account with $500
        long accountNumber = createTestAccount("500.00");

        try (Scanner sc = new Scanner(accountNumber + "\n200.00\n")) {
            // Act: Deposit $200
            boolean result = operations.depositMoney(sc, conn);

            // Assert: Verify success and updated database balance
            assertTrue(result);
            assertEquals(new BigDecimal("700.00"),
                    getAccountBalance(accountNumber));
        }
    }
    
    
    /**
     * Verifies that invalid deposit amounts are rejected
     * before accepting a valid amount.
     */
    @Test
    public void testInvalidDepositAmount() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");

        try (Scanner sc = new Scanner(
                accountNumber + "\n-100\n0\n10.555\n200.00\n")) {
            // Act
            boolean result = operations.depositMoney(sc, conn);

            // Assert: Only the valid deposit is accepted
            assertTrue(result);
            assertEquals(new BigDecimal("700.00"),
                    getAccountBalance(accountNumber));
        }
    }
    
    /**
     * Verifies that deposits into nonexistent accounts fail.
     */
    @Test
    public void testDepositInvalidAccount() throws SQLException {
        // Arrange: Use a presumed nonexistent account number
        try (Scanner sc = new Scanner("999999999999\n200.00\n")) {
            // Act
            boolean result = operations.depositMoney(sc, conn);

            // Assert: Deposit must fail and auto-commit must be restored
            assertFalse(result);
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //withdraw
    /**
     * Verifies that a valid withdrawal reduces the account balance.
     */
    @Test
    public void testSuccessfulWithdrawal() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n200.00\n")) {
            // Act
            boolean result = operations.withdrawMoney(sc, conn);
            // Assert
            assertTrue(result);
            assertEquals(new BigDecimal("300.00"),
                    getAccountBalance(accountNumber));
        }
    }
    
    //insufficient balance
    /**
     * Verifies that a withdrawal exceeding the available balance fails.
     */
    @Test
    public void testInsufficientBalance() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n600.00\n")) {
            // Act
            boolean result = operations.withdrawMoney(sc, conn);
            // Assert: Balance remains unchanged after rollback
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"),
                    getAccountBalance(accountNumber));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //minimum balance violation
    /**
     * Verifies that a savings account maintains its $100 minimum balance.
     */
    @Test
    public void testMinimumBalanceViolation() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n450.00\n")) {
            // Act
            boolean result = operations.withdrawMoney(sc, conn);
            // Assert: Withdrawal fails because $50 is below the minimum
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"),
                    getAccountBalance(accountNumber));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //invalid withdrawal amount
    /**
     * Verifies that invalid withdrawal amounts are rejected
     * before accepting a valid amount.
     */
    @Test
    public void testInvalidWithdrawalAmount() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(
                accountNumber + "\n-100\n0\n10.555\n200.00\n")) {
            // Act
            boolean result = operations.withdrawMoney(sc, conn);
            // Assert: Only the valid withdrawal is processed
            assertTrue(result);
            assertEquals(new BigDecimal("300.00"),
                    getAccountBalance(accountNumber));
        }
    }
    
    
    //Withdrawal from a nonexistent account
    /**
     * Verifies that withdrawals from nonexistent accounts fail.
     */
    @Test
    public void testWithdrawalInvalidAccount() throws SQLException {
        // Arrange: Use a presumed nonexistent account number
        try (Scanner sc = new Scanner("999999999999\n200.00\n")) {
            // Act
            boolean result = operations.withdrawMoney(sc, conn);
            // Assert: Verify failure and restored auto-commit
            assertFalse(result);
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //TEST TRANSFER MONEY
    
    //Successful transfer
    /**
     * Verifies that a transfer updates both account balances correctly.
     */
    @Test
    public void testSuccessfulTransfer() throws SQLException {
        // Arrange: Create sender and receiver accounts
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n200.00\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Verify both updated balances
            assertTrue(result);
            assertEquals(new BigDecimal("300.00"),
                    getAccountBalance(sender));
            assertEquals(new BigDecimal("500.00"),
                    getAccountBalance(receiver));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //Transfer to same account 
    /**
     * Verifies that transfers to the same account are rejected.
     */
    @Test
    public void testTransferSameAccount() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(
                accountNumber + "\n" + accountNumber + "\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Transfer fails and balance remains unchanged
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"),
                    getAccountBalance(accountNumber));
        }
    }
    
    //Invalid transfers
    //insufficient balance
    
    /**
     * Verifies that a transfer exceeding the available balance fails.
     */
    @Test
    public void testTransferInsufficientBalance() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n600.00\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Both balances remain unchanged
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"), getAccountBalance(sender));
            assertEquals(new BigDecimal("300.00"), getAccountBalance(receiver));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //minimum balance violation
    /**
     * Verifies that a transfer maintains the minimum savings balance.
     */
    @Test
    public void testTransferMinimumBalance() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n450.00\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Transfer fails because $50 is below the minimum
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"), getAccountBalance(sender));
            assertEquals(new BigDecimal("300.00"), getAccountBalance(receiver));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    //invalid transfer amount
    /**
     * Verifies that invalid transfer amounts are rejected
     * before accepting a valid amount.
     */
    @Test
    public void testInvalidTransferAmount() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n-100\n0\n10.555\n200.00\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Only the valid transfer is processed
            assertTrue(result);
            assertEquals(new BigDecimal("300.00"), getAccountBalance(sender));
            assertEquals(new BigDecimal("500.00"), getAccountBalance(receiver));
        }
    }
    
    //Test invalid transfer accounts and transaction records
    //Transfer to a nonexistent account
    /**
     * Verifies that a transfer to a nonexistent account fails.
     */
    @Test
    public void testTransferInvalidAccount() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = 999999999999L;
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n200.00\n")) {
            // Act
            boolean result = operations.transferMoney(sc, conn);
            // Assert: Sender balance remains unchanged
            assertFalse(result);
            assertEquals(new BigDecimal("500.00"), getAccountBalance(sender));
            assertTrue(conn.getAutoCommit());
        }
    }
    
    
    
    //Verify both transfer transaction records
    /**
     * Verifies that a transfer creates two transaction records
     * with opposite amounts and the same transaction reference.
     */
    @Test
    public void testTransferTransactionRecords() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n200.00\n")) {
            // Act
            assertTrue(operations.transferMoney(sc, conn));
        }

        // Retrieve both transfer records from MySQL
        String sql = "SELECT * FROM transactions "
                + "WHERE account_number IN (?, ?) "
                + "AND transaction_type = 'TRANSFER' "
                + "ORDER BY amount ASC";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, sender);
            statement.setLong(2, receiver);
            try (ResultSet rs = statement.executeQuery()) {
                // Assert: Sender transaction
                assertTrue(rs.next());
                assertEquals(sender, rs.getLong("account_number"));
                assertEquals(new BigDecimal("-200.00"),
                        rs.getBigDecimal("amount"));
                String reference = rs.getString("transaction_reference");
                assertNotNull(reference);

                // Assert: Receiver transaction
                assertTrue(rs.next());
                assertEquals(receiver, rs.getLong("account_number"));
                assertEquals(new BigDecimal("200.00"),
                        rs.getBigDecimal("amount"));
                assertEquals(reference, rs.getString("transaction_reference"));

                // Verify exactly two transfer records exist
                assertFalse(rs.next());
            }
        }
    }
    
    
    //Test checkAccountBalance()
    
    //Test successful balance inquiry
    
    /**
     * Verifies that the correct account balance is displayed.
     */
    @Test
    public void testCheckAccountBalance() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(accountNumber + "\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.checkAccountBalance(sc, conn);
            // Assert: Verify the displayed account details
            assertTrue(output.toString().contains("Account Number: " + accountNumber));
            assertTrue(output.toString().contains("Available Balance: $500.00"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    //Test balance inquiry for a nonexistent account
    /**
     * Verifies that an invalid account displays an appropriate error.
     */
    @Test
    public void testCheckBalanceInvalidAccount() {
        // Arrange
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner("999999999999\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.checkAccountBalance(sc, conn);
            // Assert
            assertTrue(output.toString().contains("Account not found"));
            assertTrue(output.toString().contains("Unable to retrieve account balance"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    //TEST VIEWCUSTOMERDETAILS()
    
    //Customer with a bank account
    /**
     * Verifies that customer details and account information are displayed.
     */
    @Test
    public void testViewCustomerDetails() throws SQLException {
        // Arrange
        String email = UUID.randomUUID() + "@example.com";
        Customer customer;
        try (Scanner sc = new Scanner("John Doe\n" + email + "\n9876543210\n")) {
            customer = operations.createCustomer(sc, conn);
            assertNotNull(customer);
        }
        int customerId;
        String sql = "SELECT customer_id FROM customers WHERE email = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                assertTrue(rs.next());
                customerId = rs.getInt("customer_id");
            }
        }
        try (Scanner sc = new Scanner(customerId + "\nSavings\n500.00\n")) {
            assertNotNull(operations.createBankAccount(sc, conn));
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(email + "\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.viewCustomerDetails(sc, conn);
            // Assert
            assertTrue(output.toString().contains("John Doe"));
            assertTrue(output.toString().contains(email));
            assertTrue(output.toString().contains("Savings"));
            assertTrue(output.toString().contains("Total Accounts: 1"));
            assertTrue(output.toString().contains("Total Balance: $500.00"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    //Customer without a bank account
    /**
     * Verifies the message displayed when a customer has no accounts.
     */
    @Test
    public void testCustomerWithoutAccounts() {
        // Arrange
        String email = UUID.randomUUID() + "@example.com";
        try (Scanner sc = new Scanner("John Doe\n" + email + "\n9876543210\n")) {
            assertNotNull(operations.createCustomer(sc, conn));
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(email + "\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.viewCustomerDetails(sc, conn);
            // Assert
            assertTrue(output.toString().contains("No bank accounts found."));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    //Nonexistent customer
    /**
     * Verifies that an unknown email displays a customer not found message.
     */
    @Test
    public void testCustomerNotFound() {
        // Arrange
        String email = UUID.randomUUID() + "@example.com";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(email + "\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.viewCustomerDetails(sc, conn);
            // Assert
            assertTrue(output.toString().contains("Customer not found"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    //TEST VIEWTRANSACTIONHISTORY()
    /**
     * Verifies that transaction history displays deposits and withdrawals.
     */
    @Test
    public void testViewTransactionHistory() throws SQLException {
        // Arrange: Create an account and perform a withdrawal
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n200.00\n")) {
            assertTrue(operations.withdrawMoney(sc, conn));
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(accountNumber + "\n1\n")) {
            System.setOut(new PrintStream(output));
            // Act: Display all transactions
            operations.viewTransactionHistory(sc, conn);
            // Assert
            String result = output.toString();
            assertTrue(result.contains("TRANSACTION HISTORY"));
            assertTrue(result.contains("DEPOSIT"));
            assertTrue(result.contains("WITHDRAWAL"));
            assertTrue(result.contains("Total Transactions : 2"));
            assertTrue(result.contains("Total Deposits     : $500.00"));
            assertTrue(result.contains("Total Withdrawals  : $200.00"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    //no transaction history 
    /**
     * Verifies the message displayed when no transactions exist.
     */
    @Test
    public void testNoTransactionHistory() {
        // Arrange: Use a presumed nonexistent account
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner("999999999999\n")) {
            System.setOut(new PrintStream(output));
            // Act
            operations.viewTransactionHistory(sc, conn);
            // Assert
            assertTrue(output.toString().contains("No transactions found"));
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    /**
     * Captures transaction history output for a selected filter.
     */
    private String getTransactionHistory(long accountNumber, String choice) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (Scanner sc = new Scanner(accountNumber + "\n" + choice + "\n");
             PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            operations.viewTransactionHistory(sc, conn);
            return output.toString();
        } finally {
            System.setOut(originalOut);
        }
    }
    
    
    
    /**
     * Verifies that the deposit filter displays only deposits.
     */
    @Test
    public void testDepositFilter() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n200.00\n")) {
            assertTrue(operations.withdrawMoney(sc, conn));
        }
        // Act
        String result = getTransactionHistory(accountNumber, "2");
        // Assert
        assertTrue(result.contains("DEPOSIT"));
        assertFalse(result.contains("WITHDRAWAL"));
    }
    
    
    //test withdrawal filtering
    /**
     * Verifies that the withdrawal filter displays only withdrawals.
     */
    @Test
    public void testWithdrawalFilter() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        try (Scanner sc = new Scanner(accountNumber + "\n200.00\n")) {
            assertTrue(operations.withdrawMoney(sc, conn));
        }
        // Act
        String result = getTransactionHistory(accountNumber, "3");
        // Assert
        assertTrue(result.contains("WITHDRAWAL"));
        assertFalse(result.contains("DEPOSIT"));
    }
    
    
    //test transfer filtering
    /**
     * Verifies that the transfer filter displays transfer records.
     */
    @Test
    public void testTransferFilter() throws SQLException {
        // Arrange
        long sender = createTestAccount("500.00");
        long receiver = createTestAccount("300.00");
        try (Scanner sc = new Scanner(
                sender + "\n" + receiver + "\n200.00\n")) {
            assertTrue(operations.transferMoney(sc, conn));
        }
        // Act
        String result = getTransactionHistory(sender, "4");
        // Assert
        assertTrue(result.contains("TRANSFER"));
        assertFalse(result.contains("DEPOSIT"));
        assertTrue(result.contains("Total Transfer Out : $200.00"));
    }
    
    //test invalid filter selection and empty results
    /**
     * Verifies invalid filter handling and empty filtered results.
     */
    @Test
    public void testInvalidTransactionFilter() throws SQLException {
        // Arrange
        long accountNumber = createTestAccount("500.00");
        // Act: Enter invalid choices before selecting withdrawals
        String result = getTransactionHistory(accountNumber, "0\n5\n3");
        // Assert
        assertTrue(result.contains("Invalid choice"));
        assertTrue(result.contains(
                "No transactions found for the selected type."));
    }
    
    
    //test duplicate customer email
    @Test
    public void testCreateCustomerDuplicateEmail() {
        String email = "duplicate" + java.util.UUID.randomUUID()+ "@gmail.com";
        String input = "Mary Smith\n" + email + "\n1234567890\n";
        Customer firstCustomer = operations.createCustomer(new Scanner(input), conn);
        assertNotNull(firstCustomer);
        Customer duplicateCustomer = operations.createCustomer(new Scanner(input), conn);
        assertNull(duplicateCustomer);
    }
    
    //account created with invalid customer id
    @Test
    public void testCreateBankAccountInvalidCustomer() throws Exception {
        Scanner sc = new Scanner("2147483647\nSavings\n500\n");
        Account account = operations.createBankAccount(sc, conn);
        assertNull(account);
        assertTrue(conn.getAutoCommit());
    }
    
    
    //Invalid account type
    @Test
    public void testCreateBankAccountInvalidAccountType() throws Exception {
        int customerId = createTestCustomer();
        Scanner sc = new Scanner(customerId + "\nChecking\nSavings\n500\n");
        Account account = operations.createBankAccount(sc, conn);
        assertNotNull(account);
        assertEquals("Savings", account.getAccountType());
    }
    
    
    //account creation during active transaction
    @Test
    public void testCreateBankAccountActiveTransaction() throws Exception {
        int customerId = createTestCustomer();
        conn.setAutoCommit(false);
        try {
            Scanner sc = new Scanner(customerId + "\nSavings\n500\n");
            Account account = operations.createBankAccount(sc, conn);
            assertNull(account);
        } finally {
            conn.rollback();
            conn.setAutoCommit(true);
        }
    }
    
    //Test deposit during an active transaction
    @Test
    public void testDepositMoneyActiveTransaction() throws Exception {
        long accountNumber = createTestAccount("500");
        conn.setAutoCommit(false);
        try {
            Scanner sc = new Scanner(accountNumber + "\n100\n");
            boolean result = operations.depositMoney(sc, conn);
            assertFalse(result);
        } finally {
            conn.rollback();
            conn.setAutoCommit(true);
        }
    }
    
    
    //Test withdrawal during an active transaction
    @Test
    public void testWithdrawMoneyActiveTransaction() throws Exception {
        long accountNumber = createTestAccount("500");
        conn.setAutoCommit(false);
        try {
            Scanner sc = new Scanner(accountNumber + "\n100\n");
            boolean result = operations.withdrawMoney(sc, conn);
            assertFalse(result);
        } finally {
            conn.rollback();
            conn.setAutoCommit(true);
        }
    }
    
    
    //Test transfer during an active transaction
    @Test
    public void testTransferMoneyActiveTransaction() throws Exception {
        long senderAccount = createTestAccount("500");
        long receiverAccount = createTestAccount("200");
        conn.setAutoCommit(false);
        try {
            Scanner sc = new Scanner(
                    senderAccount + "\n" +
                    receiverAccount + "\n100\n");
            boolean result = operations.transferMoney(sc, conn);
            assertFalse(result);
        } finally {
            conn.rollback();
            conn.setAutoCommit(true);
        }
    }
    
    //Test deposit with a closed database connection
    @Test
    public void testDepositMoneyClosedConnection() throws Exception {
        try (Connection closedConn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/BankingManagementTest",
                System.getenv("BANKING_DB_USERNAME"),
                System.getenv("BANKING_DB_PASSWORD"))) {
            closedConn.close();
            Scanner sc = new Scanner("123456789012\n100\n");
            boolean result = operations.depositMoney(sc, closedConn);
            assertFalse(result);
        }
    }
    
    //Test withdrawal with a closed database connection
    @Test
    public void testWithdrawMoneyClosedConnection() throws Exception {
        try (Connection closedConn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/BankingManagementTest",
                System.getenv("BANKING_DB_USERNAME"),
                System.getenv("BANKING_DB_PASSWORD"))) {
            closedConn.close();
            Scanner sc = new Scanner("123456789012\n100\n");
            boolean result = operations.withdrawMoney(sc, closedConn);
            assertFalse(result);
        }
    }
    
    //Test transfer with a closed connection
    @Test
    public void testTransferMoneyClosedConnection() throws Exception {
        try (Connection closedConn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/BankingManagementTest",
                System.getenv("BANKING_DB_USERNAME"),
                System.getenv("BANKING_DB_PASSWORD"))) {
            closedConn.close();
            Scanner sc = new Scanner("123456789012\n123456789013\n100\n");
            boolean result = operations.transferMoney(sc, closedConn);
            assertFalse(result);
        }
    }
    
    //Test account creation with a closed connection
    @Test
    public void testCreateBankAccountClosedConnection() throws Exception {
        try (Connection closedConn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/BankingManagementTest",
                System.getenv("BANKING_DB_USERNAME"),
                System.getenv("BANKING_DB_PASSWORD"))) {
            closedConn.close();
            Scanner sc = new Scanner("1\nSavings\n500\n");
            Account account = operations.createBankAccount(sc, closedConn);
            assertNull(account);
        }
    }
    
    //Incoming transfer history
    @Test
    public void testIncomingTransferHistory() throws Exception {
        long senderAccount = createTestAccount("500");
        long receiverAccount = createTestAccount("200");
        Scanner sc = new Scanner(
                senderAccount + "\n" +
                receiverAccount + "\n100\n");

        assertTrue(operations.transferMoney(sc, conn));
        String history = getTransactionHistory(receiverAccount, "1");
        assertTrue(history.contains("TRANSFER"));
        assertTrue(history.contains("Total Transfer In  : $100.00"));
    }
    
    
    
}//end the class