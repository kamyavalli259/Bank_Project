package com.banking.utility;
import java.math.BigDecimal;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Provides reusable methods for reading and validating
 * user input in the Banking Management System.
 * Handles invalid input and prompts users to enter valid values.
 */
public class InputUtility {
	
	
	/**
	 * Reads and validates an integer value.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid integer value
	 */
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
	
	
	/**
	 * Reads and validates a double value.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid double value
	 */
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
	
	/**
	 * Reads and validates a long integer value.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid long value
	 */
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
	
	/**
	 * Reads a BigDecimal value for precise monetary calculations.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid BigDecimal value
	 */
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
	
	
	/**
	 * Validates that the customer name is not empty
	 * and does not exceed 100 characters.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid customer name
	 */
	public static String readName(Scanner sc) {
	    String name = sc.nextLine().trim();
	    while (name.isEmpty() || name.length() > 100) {
	        System.out.println("Invalid name. Please enter again:");
	        name = sc.nextLine().trim();
	    }
	    return name;
	}

	/**
	 * Validates the email address format and length.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid email address
	 */
	public static String readEmail(Scanner sc) {
	    String email = sc.nextLine().trim();
	    while (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
	            || email.length() > 100) {
	        System.out.println("Invalid email. Please enter a valid email:");
	        email = sc.nextLine().trim();
	    }
	    return email;
	}
	
	/**
	 * Validates that the phone number contains exactly ten digits.
	 *
	 * @param sc Scanner used to read user input
	 * @return Valid phone number
	 */
	public static String readPhoneNumber(Scanner sc) {
	    String phone = sc.nextLine().trim();
	    while (!phone.matches("[0-9]{10}")) {
	        System.out.println("Invalid phone number. Please enter 10 digits:");
	        phone = sc.nextLine().trim();
	    }
	    return phone;
	}
}
