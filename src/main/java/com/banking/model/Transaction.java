package com.banking.model;

import java.math.BigDecimal;


/**
 * Represents a banking transaction containing a transaction ID,
 * account number, transaction type, amount, reference, and date.
 */
public class Transaction {
	//MYSQL generates the transactionID
	//static int transcation_count = 0;
	private int transaction_id;
	private long account_number;
	private String transaction_type;
	private BigDecimal amount;
	private String transaction_reference;
	private String transaction_date;
	
	public Transaction(int transaction_id, long account_number, String transaction_type, BigDecimal amount, String transaction_reference,
			String transaction_date) {
		this.transaction_id = transaction_id;
		//transaction_id = transcation_count;
		//transcation_count++;
		this.account_number = account_number;
		this.transaction_type = transaction_type;
		this.amount = amount;
		this.transaction_reference = transaction_reference;
		this.transaction_date = transaction_date;
	}
	
	public int getTransactionID() {
		return transaction_id;
	}

	public long getAccount_number() {
		return account_number;
	}

	public void setAccount_number(long account_number) {
		this.account_number = account_number;
	}

	public String getTransaction_type() {
		return transaction_type;
	}

	public void setTransaction_type(String transaction_type) {
		this.transaction_type = transaction_type;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getTransaction_reference() {
		return transaction_reference;
	}

	public void setTransaction_reference(String transaction_reference) {
		this.transaction_reference = transaction_reference;
	}

	public String getTransaction_date() {
		return transaction_date;
	}

	public void setTransaction_date(String transaction_date) {
		this.transaction_date = transaction_date;
	}
	
	/*@Override
	public String toString() {

	    return "Transaction ID: " + transaction_id
	         + " | Account Number: " + account_number
	         + " | Type: " + transaction_type
	         + " | Amount: " + amount
	         + " | Reference: " + transaction_reference
	         + " | Date: " + transaction_date;
	}
	
	@Override
	public String toString() {
	    return "Transaction ID   : " + transaction_id
	         + "\nAccount Number   : " + account_number
	         + "\nTransaction Type : " + transaction_type
	         + "\nAmount           : $" + amount
	         + "\nReference        : " + transaction_reference
	         + "\nDate             : " + transaction_date
	         + "\n------------------------------------------";
	}*/
	
	//table format 
	@Override
	public String toString() {
	    return String.format(
	        "%-6d %-12d %-12s %12.2f   %-38s %-20s",
	        transaction_id,
	        account_number,
	        transaction_type,
	        amount,
	        transaction_reference,
	        transaction_date
	    );
	}
	
	

}
