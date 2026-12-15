package com.banking.model;
//import java.time.LocalDate;

import java.math.BigDecimal;


/**
 * Represents a bank account with an account number,
 * customer ID, account type, balance, and creation date.
 * Provides common properties and behavior for bank accounts.
 */
public class Account {
	static int account_count = 0; 
	private long account_number;
	private int customer_id;
	private String account_type;
	private BigDecimal balance;
	private String created_date;
	
	
	//constructor
	public Account(int customer_id,String account_type, BigDecimal balance, String created_date){
		//customer_id = c_id; 
		//account_number = account_count;
		//account_count++; //every object has unique number
		
		this.customer_id = customer_id;
		this.account_type = account_type;
		this.balance = balance;
		this.created_date = created_date;	
	}
	
	//getters
	public long getAccountNumber() {
		return account_number;
	}
	
	public int getCustomerId() {
		return customer_id;
	}
	
	public String getAccountType() {
		return account_type;
	}
	
	public BigDecimal getBalance() {
		return balance;
	}
	
	public String getDate() {
		return created_date;
	}
	
	
	
	public void setAccountNumber(long account_number) {
	    this.account_number = account_number;
	}
	
	//setters
	public void setCustomerId(int c_id) {
		customer_id = c_id;
	}
	
	public void setAccountType(String acc_type) {
		account_type = acc_type;
	}
	
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	
	public void setDate(String date) {
		created_date = date;
	}
	
	//Default minimum balance
	public BigDecimal getMinimumBalance() {
		return BigDecimal.ZERO;
	}
	
	
	
	

}
