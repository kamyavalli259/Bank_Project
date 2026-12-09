package com.banking.utility;
import java.math.BigDecimal;
import java.util.InputMismatchException;
import java.util.Scanner;

//reads from the Scanner safely
/**
 * Reads and validates integer input from the user.
 * Repeatedly prompts the user until a valid integer is entered.
 *
 * @param sc Scanner object used to read user input
 * @return the valid integer entered by the user
 */

//Reads a valid integer from the user.
//If the user enters invalid input, displays an error message
//and repeatedly asks for input until a valid integer is entered.

public class InputUtility {
	public static int readInt(Scanner sc) {
		boolean notEnterANumber = true;
		int value = 0;
		while(notEnterANumber) {
			try {
				value = sc.nextInt();
				notEnterANumber = false;	
			}catch (InputMismatchException e) {
				//System.out.println(e.getMessage());
				System.out.println("Invalid input. Please enter an integer:");
				sc.nextLine(); //remove the invalid input from the scanner
			}
			
		}
		sc.nextLine();
		return value; 	
	}
	
	public static double readDouble(Scanner sc) {
		boolean notEnterANumber = true;
		double value = 0.0;
		while(notEnterANumber) {
			try {
				value = sc.nextDouble();
				notEnterANumber = false;	
			}catch (InputMismatchException e) {
				//System.out.println(e.getMessage());
				System.out.println("Invalid input. Please enter an double value:");
				sc.nextLine(); //remove the invalid input from the scanner
			}
			
		}
		sc.nextLine();
		return value; 	
	}
	
	public static long readLong(Scanner sc) {
	    boolean notEnterANumber = true;
	    long value = 0L;
	    while (notEnterANumber) {
	    	try {
	            value = sc.nextLong();
	            notEnterANumber = false;
	        } catch (InputMismatchException e) {
	            System.out.println("Invalid input. Please enter a long value:");
	            sc.nextLine();
	        }
	    }
	    sc.nextLine();
	    return value;
	}
	
	public static BigDecimal readBigDecimal(Scanner sc) {
	    boolean notEnterANumber = true;
	    BigDecimal value = BigDecimal.ZERO;
	    while (notEnterANumber) {
	        try {
	            value = sc.nextBigDecimal();
	            notEnterANumber = false;
	        } catch (InputMismatchException e) {
	            System.out.println("Invalid input. Please enter a decimal value:");
	            sc.nextLine();
	        }
	    }
	    sc.nextLine();
	    return value;
	}	
}
