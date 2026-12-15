package com.banking.exception;




/**
 * Represents an exception raised when a bank account
 * is invalid or does not exist.
 */
public class InvalidAccountException extends Exception {
	
	//constructor with string message
	public InvalidAccountException(String message) {
		super(message);
	}

}
