package com.banking.exception;



/**
 * Represents an exception raised when an account has
 * insufficient funds or cannot maintain its minimum balance.
 */
public class InsufficientBalanceException extends Exception{
	public InsufficientBalanceException(String message) {
		super(message);		
	}
}
