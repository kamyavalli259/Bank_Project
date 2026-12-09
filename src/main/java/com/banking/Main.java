package com.banking;

import java.sql.Connection;
import java.sql.SQLException;
//importing the Scanner class
import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

public class Main {
	public static void main(String[] args) {
		int choice;
		Connection conn = null;
		
		System.out.println("====================================");
		System.out.println("     BANKING MANAGEMENT SYSTEM    ");
		System.out.println("====================================");

		
		//create and scanner object to take in the keyboard input from the console 
		Scanner keyboard = new Scanner(System.in);
		
		BankOperations bo = new BankingOperations();
		
		//creating connection to the database
		try{
			conn = DBConnection.getConnection();
			System.out.println("Database connection successful");
			
			
		}catch(SQLException e) {
			System.out.println(e.getMessage());
			System.out.println("Connection with the database failed");
			return;
			
		}
		
		do {
			
			//Step 1: Display the banking Menu
			System.out.println("1. Create Customer");
			System.out.println("2. Create Bank Account");
			System.out.println("3. View Customer Details");
			System.out.println("4. Deposit Money");
			System.out.println("5. Withdraw Money");
			System.out.println("6. Check Account Balance");
			System.out.println("7. Transfer Money");
			System.out.println("8. View Transaction History");
			System.out.println("9. Exit");
			System.out.println();
			System.out.print("Enter your choice: ");
			//choice = keyboard.nextInt(); //step 2: read in the choice
			choice = InputUtility.readInt(keyboard);
			
			//step 3: handle the user's choice
			switch(choice) {
			case 1: 
				System.out.println("You selected Create Customer");
				bo.createCustomer(keyboard, conn);
				break;
			case 2: 
				System.out.println("You selected Create Bank Account");
				bo.createBankAccount(keyboard, conn);
				break;
			case 3:
				System.out.println("You selected View Customer Details");
				bo.viewCustomerDetails(keyboard, conn);
				break;
			case 4:
				System.out.println("You selected Deposit Money");
				bo.depositMoney(keyboard, conn);
				break;
				
			case 5: 
				System.out.println("You selected Withdraw Money");
				bo.withdrawMoney(keyboard, conn);
				break;
			
			case 6: 
				System.out.println("You selected Check Account Balance");
				bo.checkAccountBalance(keyboard, conn);
				break;
			case 7: 
				System.out.println("You selected Transfer Money");
				bo.transferMoney(keyboard, conn);
				break;
			case 8: 
				System.out.println("You selected View Transaction History");
				bo.viewTransactionHistory(keyboard, conn);
				break;
			case 9:
				break;
			default:
				System.out.println("Error: Invalid choice number");
				break;	
				
			
			}
			
		}while(choice!=9);
		
		keyboard.close();
	}

}
