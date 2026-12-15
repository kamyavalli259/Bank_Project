package com.banking.model;

import java.math.BigDecimal;


/**
 * Represents a current account that extends Account
 * and allows a minimum balance of zero.
 */
public class CurrentAccount extends Account{

	public CurrentAccount(int customer_id, BigDecimal balance, String created_date) {
		super(customer_id, "Current", balance, created_date);
	}
	
	
	//no overdrafts allowed
	//Balance must be $0
	@Override
	public BigDecimal getMinimumBalance() {
		return BigDecimal.ZERO;
	}
	

}
