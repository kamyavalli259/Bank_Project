package com.banking.model;


/**
 * Represents a bank customer with a unique customer ID,
 * name, email address, and phone number.
 */
public class Customer {
	
	private int customer_id;
	private String customer_name;
	private String email;
	private String phone;
	
	public Customer(String customer_name,String email, String phone ) {
		this.customer_name = customer_name;
		this.email = email;
		this.phone = phone;
	}
	
	public int getCustomerId() {
		return customer_id;
	}

	public String getCustomer_name() {
		return customer_name;
	}

	public void setCustomer_name(String customer_name) {
		this.customer_name = customer_name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
	
	public void setCustomerId(int customerId) {
	    this.customer_id = customerId;
	}
}
