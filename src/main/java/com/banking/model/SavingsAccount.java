package com.banking.model;

import java.math.BigDecimal;


/**
 * Represents a savings account that extends Account
 * and requires a minimum balance of $100.
 */
public class SavingsAccount extends Account{

	public SavingsAccount(int customer_id, BigDecimal balance, String created_date) {
		super(customer_id, "Savings", balance, created_date);
	}
	
	
	//Balance must be $100
	@Override
    public BigDecimal getMinimumBalance() {
        return new BigDecimal("100.00");
    }
	

}
