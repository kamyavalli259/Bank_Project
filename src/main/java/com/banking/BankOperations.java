package com.banking;
import com.banking.model.*;

import java.sql.Connection;
import java.util.Scanner;


/**
 * Defines the abstract operations required by the
 * Banking Management System.
 * Provides a common contract for banking implementations.
 */
public abstract class BankOperations {
	
	public abstract Customer createCustomer(Scanner sc, Connection conn);
	
	public abstract Account createBankAccount(Scanner sc, Connection conn);
	
	public abstract void viewCustomerDetails(Scanner sc, Connection conn);
	
	public abstract boolean depositMoney(Scanner sc, Connection conn);
	
	public abstract boolean withdrawMoney(Scanner sc, Connection conn);
	
	public abstract void checkAccountBalance(Scanner sc, Connection conn);
	
	public abstract boolean transferMoney(Scanner sc, Connection conn); 
		
	public abstract void viewTransactionHistory(Scanner sc, Connection conn);	

}
