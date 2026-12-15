package com.banking.operations;
import com.banking.BankOperations;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

import com.banking.utility.InputUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Implements core banking operations, including customer management,
 * account creation, deposits, withdrawals, balance inquiries,
 * fund transfers, and transaction history.
 *
 * Uses JDBC to interact with the MySQL database and SLF4J
 * to log banking activities and errors.
 */
public class BankingOperations extends BankOperations {
	
	private static final Logger logger = LoggerFactory.getLogger(BankingOperations.class);
	
	
	/**
	 * Creates a new customer using the provided name, email,
	 * and phone number and stores the details in the database.
	 *
	 * @param sc Scanner used to read customer input
	 * @param conn Database connection
	 * @return Created Customer object, or null if creation fails
	 */
	@Override
	public Customer createCustomer(Scanner sc, Connection conn) {
	    logger.info("Customer creation started");

	    System.out.println("Please enter your name: ");
	    String name = InputUtility.readName(sc);

	    System.out.println("Please enter your email: ");
	    String email = InputUtility.readEmail(sc);

	    System.out.println("Please enter your phone number: ");
	    String phoneNumber = InputUtility.readPhoneNumber(sc);

	    Customer c = new Customer(name, email, phoneNumber);

	    String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";

	    // Insert the customer into the database
	    try (PreparedStatement statement = conn.prepareStatement(
	            sql, Statement.RETURN_GENERATED_KEYS)) {

	        statement.setString(1, c.getCustomer_name());
	        statement.setString(2, c.getEmail());
	        statement.setString(3, c.getPhone());
	        // Verify that exactly one customer was inserted
	        if (statement.executeUpdate() != 1) {
	            throw new SQLException("Customer insert did not affect one row");
	        }
	        // Retrieve and assign the database-generated customer ID
	        try (ResultSet rs = statement.getGeneratedKeys()) {
	            if (!rs.next()) {
	                throw new SQLException("Customer ID was not generated");
	            }
	            int customerId = rs.getInt(1);
	            c.setCustomerId(customerId);
	            System.out.println("Your customer ID is: " + customerId);
	        }
	    } catch (SQLException e) {
	        logger.error("Customer creation failed", e);
	        System.out.println(e.getMessage());
	        System.out.println("Could not add customer to database");
	        return null;
	    }

	    logger.info("Customer created successfully");
	    System.out.println("Customer created Successfully");
	    return c;
	}
	
	
	/**
	 * Creates a savings or current account for a customer.
	 * Validates the minimum balance, retrieves the generated
	 * account number, and records the initial deposit if applicable.
	 *
	 * @param sc Scanner used to read account details
	 * @param conn Database connection
	 * @return Created Account object, or null if creation fails
	 */
	@Override
	public Account createBankAccount(Scanner sc, Connection conn) {	
		logger.info("Bank account creation started");
		System.out.println("Please enter your customer_id: ");
		int customerId = InputUtility.readInt(sc);
		
		System.out.println("Please select account type(Savings/Current): ");
		String accountType = sc.nextLine().trim();
		
		while (!accountType.toLowerCase().equals("savings") && !accountType.toLowerCase().equals("current")) {		
			System.out.println("Account selected should be savings or current");
			System.out.println("Please select account type(Savings/Current): ");
			accountType = sc.nextLine().trim();	
		}
		
		LocalDate today = LocalDate.now();
		Account account;		
		if (accountType.equalsIgnoreCase("Savings")) {
		    account = new SavingsAccount(customerId, BigDecimal.ZERO,
		                          today.toString());
		} else {
		    account = new CurrentAccount(customerId, BigDecimal.ZERO,
		                          today.toString());
		}
		//runtime Polymorphism
		BigDecimal minimumBalance = account.getMinimumBalance();
		System.out.println("Minimum balance required: $" + minimumBalance);
		
		//accept and validate the initial deposit 
		System.out.println("Please enter your initial deposit:");
		BigDecimal initialBalance = InputUtility.readBigDecimal(sc);

		while (initialBalance.compareTo(minimumBalance) < 0 || initialBalance.stripTrailingZeros().scale() > 2) {
		    System.out.println("Invalid initial deposit.");
		    System.out.println("Please enter at least $" 
		                       + minimumBalance 
		                       + " with no more than two decimal places:");

		    initialBalance = InputUtility.readBigDecimal(sc);
		}

		account.setBalance(initialBalance);
		
		String sql = "INSERT INTO accounts "
		        + "(customer_id, account_type, balance, create_date) "
		        + "VALUES (?, ?, ?, ?)";

		try {
		    if (!conn.getAutoCommit()) {
		        System.out.println("Another transaction is already active");
		        return null;
		    }
		    conn.setAutoCommit(false);
		    try {

		        // Step 1: Insert the account
		        try (PreparedStatement statement = conn.prepareStatement(
		                sql, Statement.RETURN_GENERATED_KEYS)) {

		            statement.setInt(1, account.getCustomerId());
		            statement.setString(2, account.getAccountType());
		            statement.setBigDecimal(3, account.getBalance());
		            statement.setString(4, account.getDate());

		            if (statement.executeUpdate() != 1) {
		                throw new SQLException("Account creation failed");
		            }

		            // Retrieve the generated account number
		            try (ResultSet rs = statement.getGeneratedKeys()) {

		                if (rs.next()) {
		                    long accountNumber = rs.getLong(1);
		                    account.setAccountNumber(accountNumber);
		                } else {
		                    throw new SQLException("Account number not generated");
		                }
		            }
		        }

		        // Step 2: Record the initial deposit
		        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {

		            String sql2 = "INSERT INTO transactions "
		                    + "(account_number, transaction_type, amount, "
		                    + "transaction_reference, transaction_date) "
		                    + "VALUES (?, ?, ?, ?, ?)";

		            try (PreparedStatement statement2 =conn.prepareStatement(sql2)) {
		                statement2.setLong(1, account.getAccountNumber());
		                statement2.setString(2, "DEPOSIT");
		                statement2.setBigDecimal(3, initialBalance);
		                statement2.setString(4, UUID.randomUUID().toString());
		                statement2.setTimestamp(5,
		                        Timestamp.valueOf(LocalDateTime.now()));

		                if (statement2.executeUpdate() != 1) {
		                    throw new SQLException("Initial deposit failed");
		                }
		            }
		        }

		        // Step 3: Save both operations
		        conn.commit();
		        logger.info("Bank account created successfully");

		        System.out.println("Account created successfully!");
		        System.out.println("Account Number: " + account.getAccountNumber());
		        System.out.println("Account Type: " + account.getAccountType());
		        System.out.println("Initial Balance: $" + account.getBalance());

		    } catch (SQLException e) {

		        conn.rollback();
		        logger.error("Account creation failed", e);

		        System.out.println(e.getMessage());
		        System.out.println("Account creation failed");

		        conn.setAutoCommit(true);
		        return null;
		    }

		    conn.setAutoCommit(true);
		    return account;

		} catch (SQLException e) {
			logger.error("Database transaction or connection error", e);
			System.out.println(e.getMessage());
		    System.out.println("Database transaction or connection error");
		    System.out.println("Verify account creation status before retrying");

		    try {
		        conn.close();
		    } catch (SQLException ex) {
		        System.out.println("Unable to close database connection");
		    }

		    return null;
		}
	}// Closes the createBankAccount() method
	
	
	/**
	 * Retrieves and displays customer details using the email address.
	 * Displays associated bank accounts, total number of accounts,
	 * and combined account balance.
	 *
	 * @param sc Scanner used to read the customer's email
	 * @param conn Database connection
	 */
	@Override
	public void viewCustomerDetails(Scanner sc, Connection conn) {
		logger.info("Customer details retrieval started");
		System.out.println("Please enter your email: ");
		String getUserEmail = sc.nextLine();
		
		String sql = "SELECT c.*, a.account_number, a.account_type, "
		        + "a.balance, a.create_date "
		        + "FROM customers c "
		        + "LEFT JOIN accounts a "
		        + "ON c.customer_id = a.customer_id "
		        + "WHERE c.email = ?";
		try{
			PreparedStatement statement = conn.prepareStatement(sql);

			statement.setString(1, getUserEmail);
			
			ResultSet rs = statement.executeQuery();
			List<Account> accounts = new ArrayList<>();
			
			if(rs.next()) {
				logger.info("Customer found successfully");
				int id = rs.getInt("customer_id");
				String name = rs.getString("customer_name");
				String email = rs.getString("email");
				String phone = rs.getString("phone");
				
				System.out.println("Customer ID: "+ id + "|" + " Customer Name: "+name+"|" + "Email: "+email + "|" + 
				"Phone Number: "+ phone);
				do {
				    long accountNumber = rs.getLong("account_number");

				    if (!rs.wasNull()) {
				        String accountType = rs.getString("account_type");
				        BigDecimal balance = rs.getBigDecimal("balance");
				        String createdDate = rs.getString("create_date");

				        Account account;

				        if (accountType.equalsIgnoreCase("Savings")) {
				            account = new SavingsAccount(id, balance, createdDate);
				        } else {
				            account = new CurrentAccount(id, balance, createdDate);
				        }

				        account.setAccountNumber(accountNumber);
				        accounts.add(account);
				    }

				} while (rs.next());
						
				if (accounts.isEmpty()) {
				    System.out.println("No bank accounts found.");
				} else {
				    System.out.println("\n========== CUSTOMER ACCOUNTS ==========");

				    System.out.printf("%-18s %-15s %12s%n",
				        "Account Number", "Account Type", "Balance");

				    accounts.forEach(account -> System.out.printf(
				        "%-18d %-15s $%11.2f%n",
				        account.getAccountNumber(),
				        account.getAccountType(),
				        account.getBalance()
				    ));
				    
				    BigDecimal totalBalance = accounts.stream()
				            .map(account -> account.getBalance())
				            .reduce(BigDecimal.ZERO, BigDecimal::add);

				       	long totalAccounts = accounts.stream().count();

				        System.out.println("---------------------------------------------");
				        System.out.println("Total Accounts: " + totalAccounts);
				        System.out.printf("Total Balance: $%.2f%n", totalBalance);
				}
			}else {
				logger.warn("Customer not found");
				System.out.println("Customer not found");
			}
			rs.close();
			statement.close();		
		}catch(SQLException e) {
			logger.error("Unable to retrieve customer details. SQLState: {}",
		            e.getSQLState());
			System.out.println(e.getMessage());
		}		
	}
	
	/**
	 * Deposits money into an existing bank account.
	 * Validates the deposit amount, updates the account balance,
	 * and records the deposit transaction.
	 *
	 * @param sc Scanner used to read account number and deposit amount
	 * @param conn Database connection
	 * @return true if the operation succeeds, otherwise false
	 */
	@Override
	public boolean depositMoney(Scanner sc, Connection conn) {
		logger.info("Deposit operation started");
	    System.out.println("Please enter your account number: ");
	    long account_number = InputUtility.readLong(sc);

	    System.out.println("Please enter the deposit amount: ");
	    BigDecimal deposit_amount = InputUtility.readBigDecimal(sc);

	    while (deposit_amount.compareTo(BigDecimal.ZERO) <= 0
	            || deposit_amount.stripTrailingZeros().scale() > 2) {
	    	logger.warn("Invalid deposit amount entered");

	        System.out.println("Please enter a valid deposit amount:");
	        deposit_amount = InputUtility.readBigDecimal(sc);
	    }
	    String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";
	    try {
	        if (!conn.getAutoCommit()) {
	            System.out.println("Another transaction is already active");
	            return false;
	        }

	        // Disable auto-commit
	        conn.setAutoCommit(false);

	        try {
	        	BigDecimal existingBalance;
	            // Retrieve the account balance
	            try (PreparedStatement statement = conn.prepareStatement(sql)) {
	                statement.setLong(1, account_number);
	                try (ResultSet rs = statement.executeQuery()) {
	                    if (rs.next()) {
	                        existingBalance = rs.getBigDecimal("balance");
	                    } else {
	                        throw new InvalidAccountException("Account not found");
	                    }
	                }
	            }

	            // Calculate the updated balance
	            existingBalance = existingBalance.add(deposit_amount);

	            // Update the account balance
	            String sql2 = "UPDATE accounts SET balance = ? WHERE account_number = ?";

	            try (PreparedStatement statement1 = conn.prepareStatement(sql2)) {

	                statement1.setBigDecimal(1, existingBalance);
	                statement1.setLong(2, account_number);

	                int rowsUpdate = statement1.executeUpdate();

	                if (rowsUpdate != 1) {
	                    throw new SQLException("Unable to update balance");
	                }
	            }

	            // Record the deposit transaction
	            String sql3 = "INSERT INTO transactions "
	                    + "(account_number, transaction_type, amount, "
	                    + "transaction_reference, transaction_date) "
	                    + "VALUES (?, ?, ?, ?, ?)";

	            try (PreparedStatement statement3 = conn.prepareStatement(sql3)) {

	                statement3.setLong(1, account_number);
	                statement3.setString(2, "DEPOSIT");
	                statement3.setBigDecimal(3, deposit_amount);
	                statement3.setString(4, UUID.randomUUID().toString());
	                statement3.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

	                int rows_inserted = statement3.executeUpdate();

	                if (rows_inserted != 1) {
	                    throw new SQLException("Unable to report transaction");
	                }
	            }

	            // Commit both database operations
	            conn.commit();
	            logger.info("Deposit completed successfully");

	            System.out.println("Successfully reported transaction!");
	            System.out.println("Deposit successful!");
	            System.out.println("Updated Balance: " + existingBalance);

	        } catch (SQLException | InvalidAccountException e) {

	            // Undo the database changes
	            conn.rollback();
	            logger.warn("Deposit failed. Transaction rolled back");

	            System.out.println(e.getMessage());
	            System.out.println("Deposit failed");

	            conn.setAutoCommit(true);

	            return false;
	        }

	        // Restore auto-commit
	        conn.setAutoCommit(true);

	        return true;

	    } catch (SQLException e) {
	    	logger.error("Deposit database error. SQLState: {}",e.getSQLState());
	        System.out.println(e.getMessage());
	        System.out.println("Database transaction or connection error");
	        System.out.println("Verify the deposit status before retrying");

	        try {
	            conn.close();
	        } catch (SQLException ex) {
	            System.out.println("Unable to close database connection");
	        }

	        return false;
	    }
	}
	
	
	/**
	 * Withdraws money from an existing bank account.
	 * Checks available funds and minimum balance requirements,
	 * updates the account balance, and records the withdrawal.
	 *
	 * @param sc Scanner used to read account number and withdrawal amount
	 * @param conn Database connection
	 * @return true if the operation succeeds, otherwise false
	 */	
	@Override
	public boolean withdrawMoney(Scanner sc, Connection conn) {
		logger.info("Withdrawal operation started");
	    System.out.println("Please enter your account number: ");
	    long account_number = InputUtility.readLong(sc);

	    System.out.println("Please enter the withdrawal amount: ");
	    BigDecimal withdrawal_amount = InputUtility.readBigDecimal(sc);

	    while (withdrawal_amount.compareTo(BigDecimal.ZERO) <= 0 || withdrawal_amount.stripTrailingZeros().scale() > 2) {
	        logger.warn("Invalid withdrawal amount entered");
	        System.out.println("Please enter a valid withdrawal amount:");
	        withdrawal_amount = InputUtility.readBigDecimal(sc);
	    }

	    String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";

	    try {

	        if (!conn.getAutoCommit()) {
	            System.out.println("Another transaction is already active");
	            return false;
	        }

	        // Disable auto-commit
	        conn.setAutoCommit(false);

	        try {
	            BigDecimal existingBalance;
	            String accountType;
	            int customerId;
	            String createdDate;

	            // Retrieve the account balance
	            try (PreparedStatement statement = conn.prepareStatement(sql)) {

	                statement.setLong(1, account_number);

	                try (ResultSet rs = statement.executeQuery()) {

	                    if (rs.next()) {
	                        existingBalance = rs.getBigDecimal("balance");
	                        accountType = rs.getString("account_type");
	                        customerId = rs.getInt("customer_id");
	                        createdDate = rs.getString("create_date");
	                    } else {
	                        throw new InvalidAccountException("Account not found");
	                    }
	                }
	            }

	            // Check sufficient balance
	            if (withdrawal_amount.compareTo(existingBalance) > 0) {
	                System.out.println("Available Balance: " + existingBalance);
	                throw new InsufficientBalanceException("Insufficient balance");
	            }

	            // Subtract the withdrawal amount
	            existingBalance = existingBalance.subtract(withdrawal_amount);
	            Account account;

	            if (accountType.equalsIgnoreCase("Savings")) {
	                account = new SavingsAccount(
	                    customerId, existingBalance, createdDate);
	            } else if (accountType.equalsIgnoreCase("Current")) {
	                account = new CurrentAccount(
	                    customerId, existingBalance, createdDate);
	            } else {
	                throw new InvalidAccountException("Invalid account type");
	            }

	            account.setAccountNumber(account_number);
	            BigDecimal minimumBalance = account.getMinimumBalance();
	            
	            if (existingBalance.compareTo(minimumBalance) < 0) {
	                throw new InsufficientBalanceException(
	                    "Minimum balance of $" + minimumBalance
	                    + " must be maintained"
	                );
	            }
	            
	            // Update the account balance
	            String sql2 = "UPDATE accounts SET balance = ? WHERE account_number = ?";

	            try (PreparedStatement statement1 = conn.prepareStatement(sql2)) {

	                statement1.setBigDecimal(1, existingBalance);
	                statement1.setLong(2, account_number);

	                int rowsUpdate = statement1.executeUpdate();

	                if (rowsUpdate != 1) {
	                    throw new SQLException("Unable to update balance");
	                }
	            }

	            // Record the withdrawal transaction
	            String sql3 = "INSERT INTO transactions "
	                    + "(account_number, transaction_type, amount, "
	                    + "transaction_reference, transaction_date) "
	                    + "VALUES (?, ?, ?, ?, ?)";

	            try (PreparedStatement statement3 = conn.prepareStatement(sql3)) {

	                statement3.setLong(1, account_number);
	                statement3.setString(2, "WITHDRAWAL");
	                statement3.setBigDecimal(3, withdrawal_amount);
	                statement3.setString(4, UUID.randomUUID().toString());
	                statement3.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

	                int rows_inserted = statement3.executeUpdate();

	                if (rows_inserted != 1) {
	                    throw new SQLException("Unable to report transaction");
	                }
	            }

	            // Commit both database operations
	            conn.commit();
	            logger.info("Withdrawal completed successfully");

	            System.out.println("Successfully reported transaction!");
	            System.out.println("Withdrawal successful!");
	            System.out.println("Updated Balance: " + existingBalance);

	        } catch (SQLException | InvalidAccountException | InsufficientBalanceException e) {

	            // Undo the database changes
	            conn.rollback();
	            logger.warn("Withdrawal failed. Transaction rolled back");

	            System.out.println(e.getMessage());
	            System.out.println("Withdrawal failed");

	            conn.setAutoCommit(true);

	            return false;
	        }

	        // Restore auto-commit
	        conn.setAutoCommit(true);

	        return true;

	    } catch (SQLException e) {
	    	logger.error("Withdrawal database error. SQLState: {}",e.getSQLState());
	        System.out.println(e.getMessage());
	        System.out.println("Database transaction or connection error");
	        System.out.println("Verify the withdrawal status before retrying");

	        try {
	            conn.close();
	        } catch (SQLException ex) {
	            System.out.println("Unable to close database connection");
	        }

	        return false;
	    }
	}
	
	/**
	 * Retrieves and displays the available balance of a bank account
	 * using the provided account number.
	 *
	 * @param sc Scanner used to read the account number
	 * @param conn Database connection
	 */
	@Override
	public void checkAccountBalance(Scanner sc, Connection conn) {
		logger.info("Balance inquiry started");
	    System.out.println("Please enter your account number: ");
	    long account_number = InputUtility.readLong(sc);
	    String sql = "SELECT balance FROM accounts WHERE account_number = ?";

	    try {
	        PreparedStatement statement = conn.prepareStatement(sql);
	        statement.setLong(1, account_number);

	        ResultSet rs = statement.executeQuery();

	        if (rs.next()) {
	            logger.info("Account balance retrieved successfully");

	            BigDecimal balance = rs.getBigDecimal("balance");
	            System.out.println("Account Number: " + account_number);
	            System.out.println("Available Balance: $" + balance);

	        } else {
	            throw new InvalidAccountException("Account not found");
	        }

	        rs.close();
	        statement.close();

	    } catch (SQLException | InvalidAccountException e) {
	    	logger.warn("Unable to retrieve account balance");
	        System.out.println(e.getMessage());
	        System.out.println("Unable to retrieve account balance");
	    }
	}
	
	/**
	 * Transfers money between two different bank accounts.
	 * Validates the accounts, transfer amount, and minimum balance.
	 * Updates both account balances and records both transactions
	 * using a common transaction reference within a database transaction.
	 *
	 * @param sc Scanner used to read account numbers and transfer amount
	 * @param conn Database connection
	 * @return true if the operation succeeds, otherwise false
	 */
	@Override
	public boolean transferMoney(Scanner sc, Connection conn) {
		logger.info("Transfer operation started");
	    // Step 1: Accept account numbers
	    System.out.println("Please enter sender account number:");
	    long sender_account = InputUtility.readLong(sc);

	    System.out.println("Please enter receiver account number:");
	    long receiver_account = InputUtility.readLong(sc);

	    if (sender_account == receiver_account) {
	    	logger.warn("Transfer rejected: Same sender and receiver");
	        System.out.println("Accounts cannot be the same");
	        return false;
	    }

	    // Establish consistent locking order to prevent deadlocks
	    long firstAccount = Math.min(sender_account, receiver_account);
	    long secondAccount = Math.max(sender_account, receiver_account);

	    // Step 2: Accept and validate transfer amount
	    System.out.println("Please enter the transfer amount:");
	    BigDecimal transfer_amount = InputUtility.readBigDecimal(sc);

	    while (transfer_amount.compareTo(BigDecimal.ZERO) <= 0 || transfer_amount.stripTrailingZeros().scale() > 2) {
	    	logger.warn("Invalid transfer amount entered");
	        System.out.println("Please enter a valid transfer amount:");
	        transfer_amount = InputUtility.readBigDecimal(sc);
	    }
	    // Step 3: Retrieve accounts
	    String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";
	    try {
	        // Start a JDBC transaction
	        if (!conn.getAutoCommit()) {
	            System.out.println("Another transaction is already active");
	            return false;
	        }
	        conn.setAutoCommit(false);
	        try {
	            BigDecimal senderBalance = null;
	            BigDecimal receiverBalance = null;
	            String senderAccountType = null;
	            int senderCustomerId = 0;
	            String senderCreatedDate = null;
	            // Retrieve and lock accounts in ascending order
	            try (PreparedStatement statement = conn.prepareStatement(sql)) {
	                for (long accountNumber : new long[]{firstAccount, secondAccount}) {
	                    statement.setLong(1, accountNumber);
	                    try (ResultSet rs = statement.executeQuery()) {
	                        if (!rs.next()) {
	                            throw new InvalidAccountException("Account not found");
	                        }
	                        // Identify whether this is the sender or receiver
	                        if (accountNumber == sender_account) {
	                            senderBalance = rs.getBigDecimal("balance");
	                            senderAccountType = rs.getString("account_type");
	                            senderCustomerId = rs.getInt("customer_id");
	                            senderCreatedDate = rs.getString("create_date");
	                        } else {
	                            receiverBalance = rs.getBigDecimal("balance");
	                        }
	                    }
	                }
	            }

	            // Step 4: Check sufficient balance
	            if (transfer_amount.compareTo(senderBalance) > 0) {
	                throw new InsufficientBalanceException("Insufficient balance");
	            }
	            // Step 5: Calculate new balances
	            senderBalance = senderBalance.subtract(transfer_amount);
	            receiverBalance = receiverBalance.add(transfer_amount);
	            // Create the appropriate account object
	            Account senderAccount;
	            if (senderAccountType.equalsIgnoreCase("Savings")) {
	            	senderAccount = new SavingsAccount(senderCustomerId, senderBalance, senderCreatedDate);
	            } else if (senderAccountType.equalsIgnoreCase("Current")) {
	                senderAccount = new CurrentAccount(senderCustomerId, senderBalance, senderCreatedDate);
	            } else {
	                throw new InvalidAccountException("Invalid account type");
	            }

	            senderAccount.setAccountNumber(sender_account);

	            // Check minimum balance using runtime polymorphism
	            BigDecimal minimumBalance = senderAccount.getMinimumBalance();

	            if (senderBalance.compareTo(minimumBalance) < 0) {

	                throw new InsufficientBalanceException(
	                        "Minimum balance of $" + minimumBalance
	                                + " must be maintained");
	            }

	            // Step 6: Update both accounts
	            String sql2 = "UPDATE accounts SET balance = ? WHERE account_number = ?";

	            try (PreparedStatement statement2 = conn.prepareStatement(sql2)) {

	                // Update sender
	                statement2.setBigDecimal(1, senderBalance);
	                statement2.setLong(2, sender_account);

	                if (statement2.executeUpdate() != 1) {
	                    throw new SQLException("Sender update failed");
	                }

	                // Update receiver
	                statement2.setBigDecimal(1, receiverBalance);
	                statement2.setLong(2, receiver_account);

	                if (statement2.executeUpdate() != 1) {
	                    throw new SQLException("Receiver update failed");
	                }
	            }

	            // Step 7: Generate a common transaction reference
	            String reference = UUID.randomUUID().toString();

	            Timestamp date = Timestamp.valueOf(LocalDateTime.now());

	            // Step 8: Insert transaction records
	            String sql3 = "INSERT INTO transactions "
	                    + "(account_number, transaction_type, amount, "
	                    + "transaction_reference, transaction_date) "
	                    + "VALUES (?, ?, ?, ?, ?)";

	            try (PreparedStatement statement3 = conn.prepareStatement(sql3)) {

	                // Sender transaction
	                statement3.setLong(1, sender_account);
	                statement3.setString(2, "TRANSFER");
	                statement3.setBigDecimal(3, transfer_amount.negate());
	                statement3.setString(4, reference);
	                statement3.setTimestamp(5, date);

	                if (statement3.executeUpdate() != 1) {
	                    throw new SQLException("Sender transaction failed");
	                }

	                // Receiver transaction
	                statement3.setLong(1, receiver_account);
	                statement3.setString(2, "TRANSFER");
	                statement3.setBigDecimal(3, transfer_amount);
	                statement3.setString(4, reference);
	                statement3.setTimestamp(5, date);

	                if (statement3.executeUpdate() != 1) {
	                    throw new SQLException("Receiver transaction failed");
	                }
	            }

	            // Step 9: Save all changes
	            conn.commit();
	            logger.info("Transfer completed successfully");

	            System.out.println("Transfer successful!");
	            System.out.println("Transfer Amount: $" + transfer_amount);
	            System.out.println("Sender Balance: $" + senderBalance);
	            System.out.println("Receiver Balance: $" + receiverBalance);
	            System.out.println("Transaction Reference: " + reference);

	        } catch (SQLException | InvalidAccountException
	                | InsufficientBalanceException e) {

	            // Undo all changes if something fails
	            conn.rollback();
	            logger.warn("Transfer failed. Transaction rolled back");

	            System.out.println(e.getMessage());
	            System.out.println("Transfer failed");

	            conn.setAutoCommit(true);

	            return false;
	        }

	        // Restore auto-commit
	        conn.setAutoCommit(true);

	        return true;

	    } catch (SQLException e) {
	    	logger.error("Transfer database error. SQLState: {}",
	                e.getSQLState());

	        System.out.println(e.getMessage());
	        System.out.println("Database transaction or connection error");
	        System.out.println("Verify the transfer status before retrying");

	        // Close the database connection
	        try {
	            conn.close();

	        } catch (SQLException ex) {
	            System.out.println(ex.getMessage());
	        }

	        return false;
	    }
	}
	
	/**
	 * Retrieves and displays the transaction history of a bank account.
	 * Uses collections and the Stream API to filter transactions
	 * by type and calculate summary totals for deposits, withdrawals,
	 * incoming transfers, and outgoing transfers.
	 *
	 * @param sc Scanner used to read account number and filter choice
	 * @param conn Database connection
	 */
	@Override
	public void viewTransactionHistory(Scanner sc, Connection conn) {
		logger.info("Transaction history retrieval started");
	    System.out.println("Please enter your account number:");
	    long account_number = InputUtility.readLong(sc);

	    List<Transaction> transactions = new ArrayList<>();

	    String sql = "SELECT t.* FROM transactions t "
	               + "INNER JOIN accounts a "
	               + "ON t.account_number = a.account_number "
	               + "WHERE a.account_number = ? "
	               + "ORDER BY t.transaction_date DESC";

	    try {
	        PreparedStatement statement = conn.prepareStatement(sql);
	        statement.setLong(1, account_number);

	        ResultSet rs = statement.executeQuery();

	        while (rs.next()) {
	            int transaction_id = rs.getInt("transaction_id");
	            long acc_number = rs.getLong("account_number");
	            String transaction_type = rs.getString("transaction_type");
	            BigDecimal amount = rs.getBigDecimal("amount");
	            String reference = rs.getString("transaction_reference");
	            String date = rs.getString("transaction_date");
	            // Create a Transaction object
	            Transaction t = new Transaction(
	                    transaction_id,
	                    acc_number,
	                    transaction_type,
	                    amount,
	                    reference,
	                    date
	            );
	            // Add the object to the collection
	            transactions.add(t);
	        }

	        rs.close();
	        statement.close();

	        if (transactions.isEmpty()) {
	        	logger.info("No transactions found");
	            System.out.println("No transactions found");
	            return;
	        }
	        
	        //transaction filtering using Stream API 
	        //Adding a filtering menu
	        System.out.println("\nSelect Transaction Type:");
	        System.out.println("1. All Transactions");
	        System.out.println("2. Deposits");
	        System.out.println("3. Withdrawals");
	        System.out.println("4. Transfers");

	        System.out.print("Enter your choice: ");
	        int filterChoice = InputUtility.readInt(sc);

	        while (filterChoice < 1 || filterChoice > 4) {
	        	logger.warn("Invalid transaction filter selected");
	            System.out.println("Invalid choice. Please enter 1-4:");
	            filterChoice = InputUtility.readInt(sc);
	        }	        
	        List<Transaction> filteredTransactions = transactions;

	        switch (filterChoice) {
	            case 1:
	                break;
	            case 2:
	                filteredTransactions = transactions.stream()
	                        .filter(t -> t.getTransaction_type().equals("DEPOSIT"))
	                        .collect(Collectors.toList());
	                break;
	            case 3:
	                filteredTransactions = transactions.stream()
	                        .filter(t -> t.getTransaction_type().equals("WITHDRAWAL"))
	                        .collect(Collectors.toList());
	                break;
	            case 4:
	                filteredTransactions = transactions.stream()
	                        .filter(t -> t.getTransaction_type().equals("TRANSFER"))
	                        .collect(Collectors.toList());
	                break;
	        }
	        System.out.println("\n========== TRANSACTION HISTORY ==========");
	        System.out.println("--------------------------------------------------------------------------------------------------------------");
	        System.out.printf(
	            "%-6s %-12s %-12s %12s   %-38s %-20s%n",
	            "ID", "Account", "Type", "Amount", "Reference", "Date"
	        );
	        System.out.println("--------------------------------------------------------------------------------------------------------------");
	        
	        if (filteredTransactions.isEmpty()) {
	            System.out.println("No transactions found for the selected type.");
	        } else {
	            filteredTransactions.stream()
	                    .forEach(t -> System.out.println(t));
	        }

	        System.out.println("--------------------------------------------------------------------------------------------------------------");

	       
	        BigDecimal totalDeposits = transactions.stream()
	                .filter(t -> t.getTransaction_type().equals("DEPOSIT"))
	                .map(t -> t.getAmount())
	                .reduce(BigDecimal.ZERO, BigDecimal::add);
	        
	        //calculating total withdrawals
	        BigDecimal totalWithdrawals = transactions.stream()
	                .filter(t -> t.getTransaction_type().equals("WITHDRAWAL"))
	                .map(t -> t.getAmount())
	                .reduce(BigDecimal.ZERO, BigDecimal::add);
	        
	        //calculating incoming transfers
	        BigDecimal totalTransferIn = transactions.stream()
	                .filter(t -> t.getTransaction_type().equals("TRANSFER"))
	                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) > 0)
	                .map(t -> t.getAmount())
	                .reduce(BigDecimal.ZERO, BigDecimal::add);
	       
	        //calculating outgoing transfers
	        BigDecimal totalTransferOut = transactions.stream()
	                .filter(t -> t.getTransaction_type().equals("TRANSFER"))
	                .filter(t -> t.getAmount().compareTo(BigDecimal.ZERO) < 0)
	                .map(t -> t.getAmount().abs())
	                .reduce(BigDecimal.ZERO, BigDecimal::add);
	        
	        //count transactions
	        long totalTransactions = transactions.stream().count();
	        
	        System.out.println("\n========== TRANSACTION SUMMARY (ALL TYPES) ==========");
	        System.out.println("Total Transactions : " + totalTransactions);
	        System.out.printf("Total Deposits     : $%.2f%n", totalDeposits);
	        System.out.printf("Total Withdrawals  : $%.2f%n", totalWithdrawals);
	        System.out.printf("Total Transfer In  : $%.2f%n", totalTransferIn);
	        System.out.printf("Total Transfer Out : $%.2f%n", totalTransferOut);
	        System.out.println("=========================================");
	        logger.info("Transaction history displayed successfully");
	    } catch (SQLException e) {
	    	logger.error("Transaction history retrieval failed. SQLState: {}",e.getSQLState());
	        System.out.println(e.getMessage());
	        System.out.println("Unable to retrieve transaction history");
	    }
	}
}
